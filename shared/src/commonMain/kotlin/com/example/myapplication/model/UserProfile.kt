package com.example.myapplication.model

import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    val email: String = "",
    val displayName: String = "",
    val activeTournamentId: String? = null,
    val tournamentIds: List<String> = emptyList(),
)
