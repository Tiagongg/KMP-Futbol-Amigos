package com.example.myapplication.data

import com.example.myapplication.model.Player
import com.example.myapplication.util.formatPlayerName

/** Plantel inicial solo para el torneo legacy (`futbol-amigos-2026` / código AMIG2026). */
object DefaultRoster {

    /** Versión del plantel definitivo; al subir, se reemplaza la lista guardada. */
    const val VERSION = 3

    private val roster: List<Pair<String, Int>> = listOf(
        "Alu" to 8,
        "Lago" to 9,
        "Vig" to 7,
        "Axel" to 4,
        "Nahue" to 3,
        "Tiago" to 6,
        "Telmo" to 4,
        "Lucas" to 8,
        "Cabre" to 6,
        "Ingiu" to 6,
        "Rasey" to 4,
        "Regni" to 6,
        "Cati" to 6,
        "Bun" to 6,
        "Joaco" to 7,
        "Delga" to 3,
        "Juli" to 7,
    )

    fun players(): List<Player> = roster.map { (name, score) ->
        Player(name = formatPlayerName(name), score = score)
    }
}
