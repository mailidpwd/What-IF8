package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SimulationDao {

    @Query("SELECT * FROM simulations ORDER BY timestamp DESC")
    fun getAllSimulations(): Flow<List<SimulationEntity>>

    @Query("SELECT * FROM simulations WHERE isSaved = 1 ORDER BY timestamp DESC")
    fun getSavedSimulations(): Flow<List<SimulationEntity>>

    @Query("SELECT * FROM simulations WHERE categoryId = :categoryId ORDER BY timestamp DESC")
    fun getSimulationsByCategory(categoryId: String): Flow<List<SimulationEntity>>

    @Query("SELECT * FROM simulations WHERE id = :id LIMIT 1")
    fun getSimulationById(id: Long): Flow<SimulationEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSimulation(simulation: SimulationEntity): Long

    @Update
    suspend fun updateSimulation(simulation: SimulationEntity)

    @Query("DELETE FROM simulations WHERE id = :id")
    suspend fun deleteSimulationById(id: Long)

    @Query("UPDATE simulations SET isSaved = :isSaved WHERE id = :id")
    suspend fun setSavedStatus(id: Long, isSaved: Boolean)

    @Query("UPDATE simulations SET actualOutcomeText = :outcome, actualOutcomeTimestamp = :timestamp, reflectionScore = :score WHERE id = :id")
    suspend fun updateOutcomeReflection(id: Long, outcome: String, timestamp: Long, score: Int)
}
