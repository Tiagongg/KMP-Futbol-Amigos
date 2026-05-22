package com.example.myapplication.data

import com.russhwolf.settings.Settings

private class SettingsLocalTournamentStore(
    private val settings: Settings,
) : LocalTournamentStore {

    override suspend fun readPayload(tournamentId: String): String? =
        settings.getStringOrNull(payloadKey(tournamentId))

    override suspend fun writePayload(tournamentId: String, payload: String) {
        settings.putString(payloadKey(tournamentId), payload)
    }

    override suspend fun readRemoteUpdatedAt(tournamentId: String): Long =
        settings.getLongOrNull(updatedAtKey(tournamentId)) ?: 0L

    override suspend fun writeRemoteUpdatedAt(tournamentId: String, millis: Long) {
        settings.putLong(updatedAtKey(tournamentId), millis)
    }

    private fun payloadKey(tournamentId: String) = "app_data_$tournamentId"
    private fun updatedAtKey(tournamentId: String) = "remote_updated_at_$tournamentId"
}

internal actual fun createLocalTournamentStore(): LocalTournamentStore =
    SettingsLocalTournamentStore(Settings())
