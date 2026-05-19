package com.example.kreeda_prerana_scout

import kotlinx.coroutines.flow.Flow

class AthleteRepository(private val dao: AthleteDao) {
    val allAthletes: Flow<List<Athlete>> = dao.getAllAthletes()

    fun searchAthletes(query: String): Flow<List<Athlete>> = dao.searchAthletes(query)

    suspend fun insertAthlete(athlete: Athlete) = dao.insertAthlete(athlete)
    
    suspend fun updateAthlete(athlete: Athlete) = dao.updateAthlete(athlete)
    
    suspend fun deleteAthlete(athlete: Athlete) = dao.deleteAthlete(athlete)

    suspend fun insertRecord(record: PerformanceRecord) = dao.insertRecord(record)

    fun getRecordsForAthlete(athleteId: Int): Flow<List<PerformanceRecord>> =
        dao.getRecordsForAthlete(athleteId)

    fun getSprintLeaderboard(): Flow<List<PerformanceRecord>> =
        dao.getSprintLeaderboard()
}
