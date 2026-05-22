package com.example.myapplication

import com.example.myapplication.logic.TeamBalancer
import com.example.myapplication.model.MatchFormat
import com.example.myapplication.model.Player
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.random.Random

class TeamBalancerTest {

    @Test
    fun balance_fiveVsFive_staysWithinMaxExtraDifference() {
        val players = (1..10).map { i ->
            Player(name = "J$i", score = i)
        }
        repeat(30) {
            val result = TeamBalancer.balance(players, MatchFormat.FIVE_VS_FIVE, Random.Default)
            assertEquals(5, result.teamOscura.size)
            assertEquals(5, result.teamClara.size)
            assertEquals(55, result.totalOscura + result.totalClara)
            assertTrue(
                result.difference <= 1 + TeamBalancer.MAX_EXTRA_DIFFERENCE,
                "Δ=${result.difference} supera óptimo+${TeamBalancer.MAX_EXTRA_DIFFERENCE}",
            )
        }
    }

    @Test
    fun balance_sixVsSix_withTwelvePlayers() {
        val players = (1..12).map { i ->
            Player(name = "J$i", score = (i % 10) + 1)
        }
        val result = TeamBalancer.balance(players, MatchFormat.SIX_VS_SIX, Random(0))
        assertEquals(6, result.teamOscura.size)
        assertEquals(6, result.teamClara.size)
        assertEquals(MatchFormat.SIX_VS_SIX, result.matchFormat)
        assertTrue(result.difference <= 2 + TeamBalancer.MAX_EXTRA_DIFFERENCE)
    }

    @Test
    fun balance_withUnevenScores() {
        val scores = listOf(10, 10, 10, 10, 10, 1, 1, 1, 1, 1)
        val players = scores.mapIndexed { i, s ->
            Player(name = "P$i", score = s)
        }
        val result = TeamBalancer.balance(players, MatchFormat.FIVE_VS_FIVE, Random(0))
        assertTrue(result.difference <= 9 + TeamBalancer.MAX_EXTRA_DIFFERENCE)
        assertEquals(55, result.totalOscura + result.totalClara)
    }

    @Test
    fun balance_canPickDifferentPartitions() {
        val players = (1..10).map { i ->
            Player(name = "J$i", score = i)
        }
        val squads = (0 until 15).map {
            TeamBalancer.balance(players, MatchFormat.FIVE_VS_FIVE, Random.Default)
                .teamOscura
                .map { it.id }
                .toSet()
        }
        assertTrue(
            squads.distinct().size > 1,
            "Debería haber más de una combinación viable con variación",
        )
    }
}
