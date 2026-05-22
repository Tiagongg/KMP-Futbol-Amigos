package com.example.myapplication.data

internal interface LocalTournamentStore {
    suspend fun readPayload(tournamentId: String): String?
    suspend fun writePayload(tournamentId: String, payload: String)
    suspend fun readRemoteUpdatedAt(tournamentId: String): Long
    suspend fun writeRemoteUpdatedAt(tournamentId: String, millis: Long)
}

internal expect fun createLocalTournamentStore(): LocalTournamentStore
