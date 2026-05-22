package com.example.myapplication.model

import kotlinx.serialization.Serializable

@Serializable
enum class MatchFormat {
    FIVE_VS_FIVE,
    SIX_VS_SIX,
    ;

    val playersPerTeam: Int
        get() = when (this) {
            FIVE_VS_FIVE -> 5
            SIX_VS_SIX -> 6
        }

    val squadSize: Int
        get() = playersPerTeam * 2

    val label: String
        get() = when (this) {
            FIVE_VS_FIVE -> "5 vs 5"
            SIX_VS_SIX -> "6 vs 6"
        }
}

object TeamNames {
    const val OSCURA = "Oscura"
    const val CLARA = "Clara"
}
