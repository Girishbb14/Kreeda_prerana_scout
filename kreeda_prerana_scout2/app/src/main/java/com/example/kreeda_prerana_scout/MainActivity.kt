package com.example.kreeda_prerana_scout

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.kreeda_prerana_scout.ui.theme.Kreeda_prerana_scoutTheme
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Kreeda_prerana_scoutTheme {
                MainNavigation()
            }
        }
    }
}

@Composable
fun MainNavigation() {
    val navController = rememberNavController()
    val viewModel: AthleteViewModel = viewModel()

    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") {
            SplashScreen(onTimeout = { navController.navigate("dashboard") { popUpTo("splash") { inclusive = true } } })
        }
        composable("dashboard") {
            DashboardScreen(
                onNavigateToAddAthlete = { navController.navigate("athlete_form") },
                onNavigateToAthletes = { navController.navigate("athlete_list") },
                onNavigateToLogger = { navController.navigate("trial_logger") },
                onNavigateToLeaderboard = { navController.navigate("leaderboard") },
                onNavigateToAchievements = { navController.navigate("achievements") }
            )
        }
        composable("athlete_list") {
            AthleteListScreen(
                viewModel = viewModel,
                onAddAthlete = { navController.navigate("athlete_form") },
                onEditAthlete = { id -> navController.navigate("athlete_form?athleteId=$id") },
                onViewCurve = { id -> navController.navigate("talent_curve/$id") },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            "athlete_form?athleteId={athleteId}",
            arguments = listOf(navArgument("athleteId") { type = NavType.IntType; defaultValue = -1 })
        ) { backStackEntry ->
            val athleteId = backStackEntry.arguments?.getInt("athleteId") ?: -1
            AthleteFormScreen(
                athleteId = athleteId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable("trial_logger") {
            TrialLoggerScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        }
        composable("leaderboard") {
            LeaderboardScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        }
        composable("achievements") {
            AchievementsScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        }
        composable(
            "talent_curve/{athleteId}",
            arguments = listOf(navArgument("athleteId") { type = NavType.IntType })
        ) { backStackEntry ->
            val athleteId = backStackEntry.arguments?.getInt("athleteId") ?: 0
            TalentCurveScreen(athleteId = athleteId, viewModel = viewModel, onBack = { navController.popBackStack() })
        }
    }
}

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(3000)
        onTimeout()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1A237E), Color(0xFF3F51B5)))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.SportsScore,
                contentDescription = null,
                modifier = Modifier.size(120.dp),
                tint = Color.White
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Kreeda-Prerana Scout",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Igniting Sports Talent",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 16.sp
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToAddAthlete: () -> Unit,
    onNavigateToAthletes: () -> Unit,
    onNavigateToLogger: () -> Unit,
    onNavigateToLeaderboard: () -> Unit,
    onNavigateToAchievements: () -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("KREEDA SCOUT", fontWeight = FontWeight.Black) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "Welcome, Coach!",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            val menuItems = listOf(
                DashboardItem("Add Athlete", Icons.Default.PersonAdd, Color(0xFF4CAF50), onNavigateToAddAthlete),
                DashboardItem("View Athletes", Icons.Default.People, Color(0xFF2196F3), onNavigateToAthletes),
                DashboardItem("Record Performance", Icons.Default.Timer, Color(0xFFFF9800), onNavigateToLogger),
                DashboardItem("Leaderboard", Icons.Default.Leaderboard, Color(0xFF9C27B0), onNavigateToLeaderboard),
                DashboardItem("Talent Curve", Icons.AutoMirrored.Filled.TrendingUp, Color(0xFFE91E63), onNavigateToAthletes),
                DashboardItem("Achievements", Icons.Default.EmojiEvents, Color(0xFFFFC107), onNavigateToAchievements)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(menuItems) { item ->
                    DashboardCard(item)
                }
            }
        }
    }
}

data class DashboardItem(val title: String, val icon: ImageVector, val color: Color, val onClick: () -> Unit)

@Composable
fun DashboardCard(item: DashboardItem) {
    Card(
        onClick = item.onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = item.color.copy(alpha = 0.1f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(item.color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(item.icon, contentDescription = null, tint = item.color, modifier = Modifier.size(32.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(item.title, fontWeight = FontWeight.Bold, color = item.color)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AthleteListScreen(
    viewModel: AthleteViewModel,
    onAddAthlete: () -> Unit,
    onEditAthlete: (Int) -> Unit,
    onViewCurve: (Int) -> Unit,
    onBack: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val athletes by viewModel.athletes.collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { 
                            searchQuery = it
                            viewModel.setSearchQuery(it)
                        },
                        placeholder = { Text("Search Athletes...") },
                        modifier = Modifier.fillMaxWidth().padding(end = 16.dp),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        shape = RoundedCornerShape(32.dp)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddAthlete, containerColor = MaterialTheme.colorScheme.primary) {
                Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White)
            }
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize()) {
            items(athletes) { athlete ->
                Card(
                    modifier = Modifier.padding(8.dp).fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    ListItem(
                        headlineContent = { Text(athlete.name, fontWeight = FontWeight.Bold) },
                        supportingContent = { Text("${athlete.sport} | ${athlete.school}") },
                        trailingContent = {
                            Row {
                                IconButton(onClick = { onViewCurve(athlete.id) }) {
                                    Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = "Graph", tint = Color.Blue)
                                }
                                IconButton(onClick = { onEditAthlete(athlete.id) }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit")
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AthleteFormScreen(athleteId: Int, viewModel: AthleteViewModel, onBack: () -> Unit) {
    val athletes by viewModel.allAthletes.collectAsState(initial = emptyList())
    val existingAthlete = remember(athletes, athleteId) { athletes.find { it.id == athleteId } }

    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Male") }
    var school by remember { mutableStateOf("") }
    var sport by remember { mutableStateOf("Athletics") }
    var height by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    // Logical Error Fix: Clear fields when existingAthlete is null (Add New mode)
    LaunchedEffect(existingAthlete) {
        if (existingAthlete != null) {
            name = existingAthlete.name
            age = existingAthlete.age.toString()
            gender = existingAthlete.gender
            school = existingAthlete.school
            sport = existingAthlete.sport
            height = existingAthlete.height.toString()
            weight = existingAthlete.weight.toString()
            phone = existingAthlete.phone
        } else {
            name = ""
            age = ""
            gender = "Male"
            school = ""
            sport = "Athletics"
            height = ""
            weight = ""
            phone = ""
        }
    }

    val sports = listOf("Athletics", "Kabaddi", "Cricket", "Volleyball", "Football")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (athleteId == -1) "New Athlete Profile" else "Edit Profile") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                },
                actions = {
                    if (athleteId != -1) {
                        IconButton(onClick = {
                            existingAthlete?.let { viewModel.deleteAthlete(it) }
                            onBack()
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Athlete Name") }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = age, onValueChange = { age = it }, label = { Text("Age") }, modifier = Modifier.weight(1f))
                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }, modifier = Modifier.weight(1f)) {
                    OutlinedTextField(value = gender, onValueChange = {}, readOnly = true, label = { Text("Gender") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }, modifier = Modifier.menuAnchor(type = MenuAnchorType.PrimaryNotEditable, enabled = true))
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        listOf("Male", "Female", "Other").forEach { g ->
                            DropdownMenuItem(text = { Text(g) }, onClick = { gender = g; expanded = false })
                        }
                    }
                }
            }
            OutlinedTextField(value = school, onValueChange = { school = it }, label = { Text("School Name") }, modifier = Modifier.fillMaxWidth())
            
            var sportExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(expanded = sportExpanded, onExpandedChange = { sportExpanded = !sportExpanded }) {
                OutlinedTextField(value = sport, onValueChange = {}, readOnly = true, label = { Text("Sport Type") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sportExpanded) }, modifier = Modifier.fillMaxWidth().menuAnchor(type = MenuAnchorType.PrimaryNotEditable, enabled = true))
                ExposedDropdownMenu(expanded = sportExpanded, onDismissRequest = { sportExpanded = false }) {
                    sports.forEach { s ->
                        DropdownMenuItem(text = { Text(s) }, onClick = { sport = s; sportExpanded = false })
                    }
                }
            }
            
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = height, onValueChange = { height = it }, label = { Text("Height (cm)") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Weight (kg)") }, modifier = Modifier.weight(1f))
            }
            OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Mobile Number") }, modifier = Modifier.fillMaxWidth())

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    val athlete = Athlete(
                        id = if (athleteId == -1) 0 else athleteId,
                        name = name,
                        age = age.toIntOrNull() ?: 0,
                        gender = gender,
                        school = school,
                        sport = sport,
                        height = height.toDoubleOrNull() ?: 0.0,
                        weight = weight.toDoubleOrNull() ?: 0.0,
                        phone = phone
                    )
                    if (athleteId == -1) viewModel.addAthlete(athlete) else viewModel.updateAthlete(athlete)
                    onBack()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (athleteId == -1) "Save Profile" else "Update Profile")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrialLoggerScreen(viewModel: AthleteViewModel, onBack: () -> Unit) {
    val athletes by viewModel.allAthletes.collectAsState(initial = emptyList())
    var selectedAthlete by remember { mutableStateOf<Athlete?>(null) }
    var timeInMillis by remember { mutableLongStateOf(0L) }
    var isRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning) {
        if (isRunning) {
            val startTime = System.currentTimeMillis() - timeInMillis
            while (isRunning) {
                timeInMillis = System.currentTimeMillis() - startTime
                delay(10)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Performance Stopwatch") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (selectedAthlete == null) {
                Text("Select Athlete to Record Trial", fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(athletes) { athlete ->
                        ListItem(
                            headlineContent = { Text(athlete.name) },
                            supportingContent = { Text(athlete.sport) },
                            modifier = Modifier.clickable { selectedAthlete = athlete }
                        )
                        HorizontalDivider()
                    }
                }
            } else {
                Text("Athlete: ${selectedAthlete?.name}", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(40.dp))
                
                val seconds = (timeInMillis / 1000) % 60
                val minutes = (timeInMillis / 1000) / 60
                val millis = (timeInMillis % 1000) / 10
                Text(
                    text = String.format(Locale.US, "%02d:%02d.%02d", minutes, seconds, millis),
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                )
                
                Spacer(modifier = Modifier.height(40.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Button(onClick = { isRunning = !isRunning }, colors = ButtonDefaults.buttonColors(containerColor = if (isRunning) Color.Red else Color.Green)) {
                        Text(if (isRunning) "STOP" else "START")
                    }
                    Button(onClick = { isRunning = false; timeInMillis = 0L }, colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)) {
                        Text("RESET")
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = {
                        viewModel.addRecord(PerformanceRecord(
                            athleteId = selectedAthlete!!.id,
                            sprintTime = timeInMillis / 1000.0,
                            longJump = 0.0, highJump = 0.0, pushups = 0, runningDistance = 0.0
                        ))
                        selectedAthlete = null
                        timeInMillis = 0L
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isRunning && timeInMillis > 0
                ) {
                    Text("Save Record")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardScreen(viewModel: AthleteViewModel, onBack: () -> Unit) {
    val leaderboard by viewModel.getSprintLeaderboard().collectAsState(initial = emptyList())
    val athletes by viewModel.allAthletes.collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Global Leaderboard") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            Text("100m Sprint - Top Rankings", modifier = Modifier.padding(16.dp), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            LazyColumn {
                items(leaderboard) { record ->
                    val athlete = athletes.find { it.id == record.athleteId }
                    val rank = leaderboard.indexOf(record) + 1
                    ListItem(
                        headlineContent = { Text(athlete?.name ?: "Unknown") },
                        supportingContent = { Text("${record.sprintTime}s | ${athlete?.school}") },
                        leadingContent = {
                            Text("#$rank", fontWeight = FontWeight.Black, fontSize = 24.sp, color = if (rank == 1) Color(0xFFFFD700) else Color.Gray)
                        }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementsScreen(viewModel: AthleteViewModel, onBack: () -> Unit) {
    val athletes by viewModel.allAthletes.collectAsState(initial = emptyList())
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Athlete Achievements") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                }
            )
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            items(athletes) { athlete ->
                Card(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(athlete.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            BadgeCard("Beginner", Color.Gray)
                            if (athlete.id % 2 == 0) BadgeCard("District Ready", Color.Blue)
                            if (athlete.id % 5 == 0) BadgeCard("National Talent", Color(0xFFFFD700))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BadgeCard(text: String, color: Color) {
    Surface(color = color.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp)) {
        Text(text, color = color, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TalentCurveScreen(athleteId: Int, viewModel: AthleteViewModel, onBack: () -> Unit) {
    val records by viewModel.getRecordsForAthlete(athleteId).collectAsState(initial = emptyList())
    val athletes by viewModel.allAthletes.collectAsState(initial = emptyList())
    val athlete = athletes.find { it.id == athleteId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Talent Analytics") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize()) {
            Text("${athlete?.name}'s Progress Curve", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(24.dp))
            
            if (records.size < 2) {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    Text("Need more data points to plot curve.", textAlign = TextAlign.Center)
                }
            } else {
                TalentCurveGraph(records.reversed())
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            Text("Recent Trials", fontWeight = FontWeight.Bold)
            LazyColumn {
                items(records) { record ->
                    val date = SimpleDateFormat("dd MMM, yyyy", Locale.getDefault()).format(Date(record.date))
                    ListItem(
                        headlineContent = { Text("${record.sprintTime}s") },
                        supportingContent = { Text(date) }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
fun TalentCurveGraph(records: List<PerformanceRecord>) {
    // Requirement: Use MPAndroidChart library
    AndroidView(
        factory = { context ->
            LineChart(context).apply {
                description.isEnabled = false
                setTouchEnabled(true)
                setPinchZoom(true)
                xAxis.position = XAxis.XAxisPosition.BOTTOM
                xAxis.setDrawGridLines(false)
                axisRight.isEnabled = false
                legend.isEnabled = true
                animateX(1000)
            }
        },
        update = { chart ->
            val entries = records.mapIndexed { index, record ->
                Entry(index.toFloat(), record.sprintTime.toFloat())
            }
            val dataSet = LineDataSet(entries, "Sprint Time (s)").apply {
                color = Color(0xFF3F51B5).toArgb()
                setCircleColor(Color(0xFF3F51B5).toArgb())
                lineWidth = 2f
                circleRadius = 4f
                setDrawCircleHole(false)
                valueTextSize = 10f
                setDrawFilled(true)
                fillColor = Color(0xFF3F51B5).toArgb()
                mode = LineDataSet.Mode.CUBIC_BEZIER
            }
            chart.data = LineData(dataSet)
            chart.invalidate()
        },
        modifier = Modifier.fillMaxWidth().height(250.dp)
    )
}
