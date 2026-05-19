package com.example.kreeda_prerana_scout

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

class AthleteViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: AthleteRepository

    init {
        val dao = AppDatabase.getDatabase(application).athleteDao()
        repository = AthleteRepository(dao)
    }

    private val _searchQuery = MutableStateFlow("")
    
    @OptIn(ExperimentalCoroutinesApi::class)
    val athletes: Flow<List<Athlete>> = _searchQuery.flatMapLatest { query ->
        if (query.isEmpty()) repository.allAthletes
        else repository.searchAthletes("%$query%")
    }

    val allAthletes: Flow<List<Athlete>> = repository.allAthletes

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun addAthlete(athlete: Athlete) {
        viewModelScope.launch {
            repository.insertAthlete(athlete)
        }
    }

    fun updateAthlete(athlete: Athlete) {
        viewModelScope.launch {
            repository.updateAthlete(athlete)
        }
    }

    fun deleteAthlete(athlete: Athlete) {
        viewModelScope.launch {
            repository.deleteAthlete(athlete)
        }
    }

    fun addRecord(record: PerformanceRecord) {
        viewModelScope.launch {
            repository.insertRecord(record)
        }
    }

    fun getRecordsForAthlete(athleteId: Int): Flow<List<PerformanceRecord>> =
        repository.getRecordsForAthlete(athleteId)

    fun getSprintLeaderboard(): Flow<List<PerformanceRecord>> =
        repository.getSprintLeaderboard()

    fun seedSampleData() {
        viewModelScope.launch {
            // Athlete 1: Rapid Improvement
            val id1 = repository.insertAthlete(
                Athlete(
                    name = "Aryan Sharma",
                    age = 17,
                    gender = "Male",
                    school = "Model Sports School",
                    sport = "Athletics",
                    height = 182.0,
                    weight = 74.0,
                    phone = "9876501234"
                )
            ).toInt()

            val now = System.currentTimeMillis()
            val day = 24 * 60 * 60 * 1000L
            
            val times1 = listOf(14.5, 14.1, 13.7, 13.2, 12.8, 12.4, 12.1)
            times1.forEachIndexed { i, time ->
                repository.insertRecord(
                    PerformanceRecord(
                        athleteId = id1,
                        sprintTime = time,
                        longJump = 4.2 + (i * 0.15),
                        highJump = 1.2 + (i * 0.05),
                        pushups = 15 + (i * 3),
                        runningDistance = 100.0,
                        date = now - (35 - i * 5) * day
                    )
                )
            }

            // Athlete 2: Consistent Performance
            val id2 = repository.insertAthlete(
                Athlete(
                    name = "Sanya Gupta",
                    age = 16,
                    gender = "Female",
                    school = "Greenfield Academy",
                    sport = "Athletics",
                    height = 168.0,
                    weight = 58.0,
                    phone = "9123456789"
                )
            ).toInt()
            
            val times2 = listOf(15.8, 15.6, 15.7, 15.5, 15.4, 15.5, 15.3)
            times2.forEachIndexed { i, time ->
                repository.insertRecord(
                    PerformanceRecord(
                        athleteId = id2,
                        sprintTime = time,
                        longJump = 3.8 + (i * 0.05),
                        highJump = 1.1 + (i * 0.02),
                        pushups = 12 + (i * 1),
                        runningDistance = 100.0,
                        date = now - (30 - i * 4) * day
                    )
                )
            }

            // Athlete 3: New Talent
            repository.insertAthlete(
                Athlete(
                    name = "Rahul Dravid",
                    age = 15,
                    gender = "Male",
                    school = "Central High",
                    sport = "Cricket",
                    height = 170.0,
                    weight = 65.0,
                    phone = "8877665544"
                )
            )
        }
    }
}
