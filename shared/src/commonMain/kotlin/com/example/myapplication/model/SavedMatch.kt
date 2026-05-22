package com.example.myapplication.model

import com.example.myapplication.platform.currentTimeMillis
import com.example.myapplication.platform.randomUuid
import kotlinx.serialization.Serializable

@Serializable
enum class TeamSide {
    OSCURA,
    CLARA,
}

@Serializable
data class MatchPlayerEntry(
    val playerId: String,
    val name: String,
    val skillScore: Int,
    val imageUri: String? = null,
    val team: TeamSide,
)

@Serializable
data class SavedMatch(
    val id: String = randomUuid(),
    val createdAtMillis: Long = currentTimeMillis(),
    val matchFormat: MatchFormat,
    val roster: List<MatchPlayerEntry>,
    val goalsByPlayerId: Map<String, Int> = emptyMap(),
    val isFinalized: Boolean = false,
    val finalizedAtMillis: Long? = null,
    val createdBy: MatchUserInfo = MatchUserInfo(),
    val finalizedBy: MatchUserInfo? = null,
) {
    val teamOscura: List<MatchPlayerEntry>
        get() = roster.filter { it.team == TeamSide.OSCURA }

    val teamClara: List<MatchPlayerEntry>
        get() = roster.filter { it.team == TeamSide.CLARA }

    fun goalsFor(playerId: String): Int = goalsByPlayerId[playerId] ?: 0

    fun totalGoalsOscura(): Int = teamOscura.sumOf { goalsFor(it.playerId) }

    fun totalGoalsClara(): Int = teamClara.sumOf { goalsFor(it.playerId) }
}

fun BalancedTeams.toSavedMatch(createdBy: MatchUserInfo): SavedMatch {
    val entries = teamOscura.map { player ->
        MatchPlayerEntry(
            playerId = player.id,
            name = player.name,
            skillScore = player.score,
            imageUri = player.imageUri,
            team = TeamSide.OSCURA,
        )
    } + teamClara.map { player ->
        MatchPlayerEntry(
            playerId = player.id,
            name = player.name,
            skillScore = player.score,
            imageUri = player.imageUri,
            team = TeamSide.CLARA,
        )
    }
    return SavedMatch(
        matchFormat = matchFormat,
        roster = entries,
        goalsByPlayerId = entries.associate { it.playerId to 0 },
        createdBy = createdBy,
    )
}
