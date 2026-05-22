package com.example.myapplication

import com.example.myapplication.logic.GoalScorerCalculator
import com.example.myapplication.model.MatchFormat
import com.example.myapplication.model.MatchPlayerEntry
import com.example.myapplication.model.SavedMatch
import com.example.myapplication.model.TeamSide
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GoalScorerCalculatorTest {

    @Test
    fun standings_sumsGoalsFromFinalizedMatchesOnly() {
        val playerId = "p1"
        val finalized = SavedMatch(
            isFinalized = true,
            matchFormat = MatchFormat.FIVE_VS_FIVE,
            roster = listOf(
                MatchPlayerEntry(playerId, "Alu", 8, team = TeamSide.OSCURA),
            ),
            goalsByPlayerId = mapOf(playerId to 2),
        )
        val draft = finalized.copy(
            id = "draft",
            isFinalized = false,
            goalsByPlayerId = mapOf(playerId to 10),
        )
        val standings = GoalScorerCalculator.standings(
            matches = listOf(finalized, draft),
            format = MatchFormat.FIVE_VS_FIVE,
        )
        assertEquals(1, standings.size)
        assertEquals(2, standings[0].totalGoals)

        val sixVsSix = finalized.copy(matchFormat = MatchFormat.SIX_VS_SIX)
        assertEquals(2, GoalScorerCalculator.standings(listOf(sixVsSix), MatchFormat.SIX_VS_SIX).single().totalGoals)
        assertTrue(GoalScorerCalculator.standings(listOf(sixVsSix), MatchFormat.FIVE_VS_FIVE).isEmpty())
    }
}
