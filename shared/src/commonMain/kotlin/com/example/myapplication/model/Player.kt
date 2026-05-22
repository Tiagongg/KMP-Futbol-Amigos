package com.example.myapplication.model

import com.example.myapplication.platform.randomUuid
import kotlinx.serialization.Serializable

@Serializable
data class Player(
    val id: String = randomUuid(),
    val name: String,
    val score: Int,
    val imageUri: String? = null,
    val description: String = "",
) {
    init {
        require(score in 1..10) { "El puntaje debe estar entre 1 y 10" }
        require(name.isNotBlank()) { "El nombre no puede estar vacío" }
    }
}

data class BalancedTeams(
    val matchFormat: MatchFormat,
    val teamOscura: List<Player>,
    val teamClara: List<Player>,
    val totalOscura: Int,
    val totalClara: Int,
    val difference: Int,
)

@Serializable
data class PersistedAppData(
    val players: List<Player> = emptyList(),
    val selectedPlayerIds: List<String> = emptyList(),
    val matchFormat: MatchFormat = MatchFormat.FIVE_VS_FIVE,
    val rosterVersion: Int = 0,
    val savedMatches: List<SavedMatch> = emptyList(),
)
