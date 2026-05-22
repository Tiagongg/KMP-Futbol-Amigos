package com.example.myapplication.model

import kotlinx.serialization.Serializable

@Serializable
data class GoalScorerStanding(
    val playerId: String,
    val name: String,
    val imageUri: String? = null,
    val totalGoals: Int,
    val matchesPlayed: Int,
)

@Serializable
data class PlayerGoalHistoryEntry(
    val matchId: String,
    val matchDateMillis: Long,
    val goals: Int,
    val matchFormat: MatchFormat,
    val playerName: String,
)
