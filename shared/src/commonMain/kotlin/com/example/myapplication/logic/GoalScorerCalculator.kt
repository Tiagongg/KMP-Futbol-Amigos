package com.example.myapplication.logic

import com.example.myapplication.model.GoalScorerStanding
import com.example.myapplication.model.MatchFormat
import com.example.myapplication.model.PlayerGoalHistoryEntry
import com.example.myapplication.model.SavedMatch

object GoalScorerCalculator {

    fun standings(matches: List<SavedMatch>, format: MatchFormat): List<GoalScorerStanding> {
        val accumulator = mutableMapOf<String, MutableScorerAccum>()

        matches.filter { it.isFinalized && it.matchFormat == format }.forEach { match ->
            match.roster.forEach { player ->
                val goals = match.goalsFor(player.playerId)
                if (goals <= 0) return@forEach
                val entry = accumulator.getOrPut(player.playerId) {
                    MutableScorerAccum(
                        playerId = player.playerId,
                        name = player.name,
                        imageUri = player.imageUri,
                    )
                }
                entry.name = player.name
                entry.imageUri = player.imageUri ?: entry.imageUri
                entry.totalGoals += goals
                entry.matchesPlayed += 1
            }
        }

        return accumulator.values
            .map {
                GoalScorerStanding(
                    playerId = it.playerId,
                    name = it.name,
                    imageUri = it.imageUri,
                    totalGoals = it.totalGoals,
                    matchesPlayed = it.matchesPlayed,
                )
            }
            .sortedWith(compareByDescending<GoalScorerStanding> { it.totalGoals }.thenBy { it.name })
    }

    fun historyForPlayer(
        playerId: String,
        matches: List<SavedMatch>,
        format: MatchFormat,
    ): List<PlayerGoalHistoryEntry> =
        matches.filter { it.isFinalized && it.matchFormat == format }
            .mapNotNull { match ->
                val goals = match.goalsFor(playerId)
                if (goals <= 0) return@mapNotNull null
                val player = match.roster.find { it.playerId == playerId } ?: return@mapNotNull null
                PlayerGoalHistoryEntry(
                    matchId = match.id,
                    matchDateMillis = match.finalizedAtMillis ?: match.createdAtMillis,
                    goals = goals,
                    matchFormat = match.matchFormat,
                    playerName = player.name,
                )
            }
            .sortedByDescending { it.matchDateMillis }

    private data class MutableScorerAccum(
        val playerId: String,
        var name: String,
        var imageUri: String? = null,
        var totalGoals: Int = 0,
        var matchesPlayed: Int = 0,
    )
}
