package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "simulations")
data class SimulationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val categoryId: String,
    val decisionTitle: String,
    val userAge: Int,
    val userOccupation: String,
    val userIncome: String,
    val userSavings: String,
    val targetGoal: String,
    val rawUserInputsJson: String,
    val rawSimulationResultJson: String,
    val probabilityConfidence: Int,
    val isSaved: Boolean = false,
    val actualOutcomeText: String? = null,
    val actualOutcomeTimestamp: Long? = null,
    val reflectionScore: Int? = null
)
