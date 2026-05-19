package com.example.kreeda_prerana_scout

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "athletes")
data class Athlete(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val age: Int,
    val gender: String,
    val school: String,
    val sport: String,
    val height: Double,
    val weight: Double,
    val phone: String
)

@Entity(tableName = "performance_records")
data class PerformanceRecord(
    @PrimaryKey(autoGenerate = true) val performanceId: Int = 0,
    val athleteId: Int,
    val sprintTime: Double,
    val longJump: Double,
    val highJump: Double,
    val pushups: Int,
    val runningDistance: Double,
    val date: Long = System.currentTimeMillis()
)

@Dao
interface AthleteDao {
    @Insert
    suspend fun insertAthlete(athlete: Athlete): Long

    @Update
    suspend fun updateAthlete(athlete: Athlete)

    @Delete
    suspend fun deleteAthlete(athlete: Athlete)

    @Query("SELECT * FROM athletes")
    fun getAllAthletes(): Flow<List<Athlete>>

    @Query("SELECT * FROM athletes WHERE name LIKE :query OR school LIKE :query OR sport LIKE :query")
    fun searchAthletes(query: String): Flow<List<Athlete>>

    @Insert
    suspend fun insertRecord(record: PerformanceRecord)

    @Query("SELECT * FROM performance_records WHERE athleteId = :athleteId ORDER BY date DESC")
    fun getRecordsForAthlete(athleteId: Int): Flow<List<PerformanceRecord>>

    // Get the best record for each athlete for the leaderboard
    @Query("SELECT * FROM (SELECT * FROM performance_records ORDER BY sprintTime ASC) GROUP BY athleteId ORDER BY sprintTime ASC")
    fun getSprintLeaderboard(): Flow<List<PerformanceRecord>>
}
