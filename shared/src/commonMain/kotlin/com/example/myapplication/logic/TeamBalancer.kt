package com.example.myapplication.logic

import com.example.myapplication.model.BalancedTeams
import com.example.myapplication.model.MatchFormat
import com.example.myapplication.model.Player
import kotlin.random.Random

object TeamBalancer {

    /** Cuánto puede empeorar la diferencia respecto al óptimo (puntos totales entre equipos). */
    const val MAX_EXTRA_DIFFERENCE = 2

    fun balance(
        players: List<Player>,
        matchFormat: MatchFormat,
        random: Random = Random,
    ): BalancedTeams {
        val teamSize = matchFormat.playersPerTeam
        val required = matchFormat.squadSize
        require(players.size == required) {
            "Se necesitan exactamente $required jugadores (tienes ${players.size})"
        }

        val candidates = mutableListOf<Pair<List<Player>, Int>>()

        for (indices in combinations(players.size, teamSize)) {
            val teamOscura = indices.map { players[it] }
            val totalOscura = teamOscura.sumOf { it.score }
            val totalClara = players.asSequence()
                .filterIndexed { index, _ -> index !in indices }
                .sumOf { it.score }
            val difference = kotlin.math.abs(totalOscura - totalClara)
            candidates.add(teamOscura to difference)
        }

        val minDifference = candidates.minOf { it.second }
        val viable = candidates.filter { it.second <= minDifference + MAX_EXTRA_DIFFERENCE }
        val (teamOscura, difference) = viable.random(random)

        val teamClara = players.filter { it !in teamOscura }
        val totalOscura = teamOscura.sumOf { it.score }
        val totalClara = teamClara.sumOf { it.score }

        return BalancedTeams(
            matchFormat = matchFormat,
            teamOscura = teamOscura,
            teamClara = teamClara,
            totalOscura = totalOscura,
            totalClara = totalClara,
            difference = difference,
        )
    }

    private fun combinations(n: Int, k: Int): Sequence<List<Int>> = sequence {
        val combo = IntArray(k) { it }
        while (true) {
            yield(combo.toList())
            var i = k - 1
            while (i >= 0 && combo[i] == n - k + i) i--
            if (i < 0) break
            combo[i]++
            for (j in i + 1 until k) combo[j] = combo[j - 1] + 1
        }
    }
}
