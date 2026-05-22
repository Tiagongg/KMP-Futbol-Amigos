package com.example.myapplication.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.myapplication.platform.AndroidContextHolder
import kotlinx.coroutines.flow.first

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "amiguis_prefs")

private class AndroidDataStoreLocal(
    private val context: Context,
) : LocalTournamentStore {

    override suspend fun readPayload(tournamentId: String): String? {
        val prefs = context.dataStore.data.first()
        return prefs[stringPreferencesKey("app_data_$tournamentId")]
    }

    override suspend fun writePayload(tournamentId: String, payload: String) {
        context.dataStore.edit { prefs ->
            prefs[stringPreferencesKey("app_data_$tournamentId")] = payload
        }
    }

    override suspend fun readRemoteUpdatedAt(tournamentId: String): Long {
        val prefs = context.dataStore.data.first()
        return prefs[longPreferencesKey("remote_updated_at_$tournamentId")] ?: 0L
    }

    override suspend fun writeRemoteUpdatedAt(tournamentId: String, millis: Long) {
        context.dataStore.edit { prefs ->
            prefs[longPreferencesKey("remote_updated_at_$tournamentId")] = millis
        }
    }
}

internal actual fun createLocalTournamentStore(): LocalTournamentStore =
    AndroidDataStoreLocal(AndroidContextHolder.requireContext())
