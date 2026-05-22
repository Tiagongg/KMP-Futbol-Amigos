package com.example.myapplication.data

import com.example.myapplication.model.MatchFormat
import com.example.myapplication.model.PersistedAppData
import com.example.myapplication.model.Player
import com.example.myapplication.model.SavedMatch
import com.example.myapplication.platform.currentTimeMillis
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.auth.auth
import dev.gitlive.firebase.firestore.DocumentSnapshot
import dev.gitlive.firebase.firestore.firestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class AppDataRepository {

    private val localStore: LocalTournamentStore = createLocalTournamentStore()
    private val photoHandler: PlayerPhotoHandler = createPlayerPhotoHandler()

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val firestore get() = Firebase.firestore
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _dataFlow = MutableStateFlow(PersistedAppData())
    val dataFlow: StateFlow<PersistedAppData> = _dataFlow.asStateFlow()

    private val _syncError = MutableStateFlow<String?>(null)
    val syncError: StateFlow<String?> = _syncError.asStateFlow()

    private val _tournamentId = MutableStateFlow("")
    val tournamentId: StateFlow<String> = _tournamentId.asStateFlow()

    private var listenJob: Job? = null
    private var skipNextRemote = false
    private var currentTournamentId: String = ""
    private var lastReportedSyncError: String? = null

    private fun requireAuth() {
        check(Firebase.auth.currentUser != null) { "Sesión no iniciada" }
    }

    private fun reportSyncError(error: Throwable) {
        val message = CloudSyncErrors.message(error)
        if (message == lastReportedSyncError) return
        lastReportedSyncError = message
        _syncError.value = message
    }

    private fun clearReportedSyncError() {
        lastReportedSyncError = null
        _syncError.value = null
    }

    fun stop() {
        listenJob?.cancel()
        listenJob = null
        currentTournamentId = ""
        _tournamentId.value = ""
        _dataFlow.value = PersistedAppData()
        clearReportedSyncError()
    }

    suspend fun start(tournamentId: String) {
        requireAuth()
        require(tournamentId.isNotBlank()) { "Torneo no seleccionado" }
        listenJob?.cancel()
        currentTournamentId = tournamentId
        _tournamentId.value = tournamentId
        val initial = bootstrapCloud()
        _dataFlow.value = initial
        listenJob = attachListener()
    }

    suspend fun initializeIfNeeded(): PersistedAppData {
        val current = readLocal()
        val needsRoster = current.rosterVersion < DefaultRoster.VERSION
        if (!needsRoster) return current

        val seeded = PersistedAppData(
            players = DefaultRoster.players(),
            selectedPlayerIds = emptyList(),
            matchFormat = current.matchFormat,
            rosterVersion = DefaultRoster.VERSION,
            savedMatches = current.savedMatches,
        )
        saveLocal(seeded)
        return seeded
    }

    fun clearSyncError() {
        clearReportedSyncError()
    }

    suspend fun saveState(
        players: List<Player>,
        selectedPlayerIds: Set<String>,
        matchFormat: MatchFormat,
        savedMatches: List<SavedMatch>,
    ): CloudSaveResult {
        requireAuth()
        val playersNormalized = photoHandler.importAllPlayers(players)
        var photoSyncWarning: String? = null
        val playersWithPhotos = photoHandler.uploadAllPlayerPhotos(
            tournamentId = currentTournamentId,
            players = playersNormalized,
            onPhotoError = { e ->
                if (photoSyncWarning == null) {
                    photoSyncWarning = CloudSyncErrors.message(e)
                }
            },
        )
        val matchesWithPhotos = photoHandler.syncMatchPhotosWithPlayers(
            savedMatches = savedMatches,
            players = playersWithPhotos,
        )
        val data = PersistedAppData(
            players = playersWithPhotos,
            selectedPlayerIds = selectedPlayerIds.toList(),
            matchFormat = matchFormat,
            savedMatches = matchesWithPhotos,
            rosterVersion = readLocal().rosterVersion,
        )
        saveLocal(data)
        _dataFlow.value = data
        val firestoreOk = pushToCloudAwait(data)
        if (!firestoreOk) return CloudSaveResult(success = false)
        clearReportedSyncError()
        return CloudSaveResult(success = true, photoWarning = photoSyncWarning)
    }

    private suspend fun bootstrapCloud(): PersistedAppData {
        clearReportedSyncError()
        val local = readLocal()
        val remote = fetchRemote()

        val resolved = when {
            remote != null -> remote
            local.players.isNotEmpty() || local.savedMatches.isNotEmpty() -> local
            currentTournamentId == TournamentRepository.LEGACY_TOURNAMENT_ID ->
                initializeIfNeeded()
            else -> PersistedAppData()
        }
        val withLocalPhotos = resolved.copy(players = photoHandler.importAllPlayers(resolved.players))
        saveLocal(withLocalPhotos)
        _dataFlow.value = withLocalPhotos
        if (remote == null) {
            pushToCloudAwait(withLocalPhotos)
        }
        return withLocalPhotos
    }

    private suspend fun fetchRemote(): PersistedAppData? {
        return runCatching {
            val snapshot = document().get()
            if (!snapshot.exists) return@runCatching null
            val data = decodeSnapshot(snapshot) ?: return@runCatching null
            val updatedAt = snapshot.get<Long?>(FIELD_UPDATED_AT) ?: 0L
            localStore.writeRemoteUpdatedAt(currentTournamentId, updatedAt)
            data
        }.getOrElse {
            reportSyncError(it)
            null
        }
    }

    private fun attachListener(): Job = scope.launch {
        document().snapshots
            .catch { reportSyncError(it) }
            .collect { snapshot ->
                if (skipNextRemote) {
                    skipNextRemote = false
                    return@collect
                }
                if (!snapshot.exists) return@collect
                val data = decodeSnapshot(snapshot) ?: return@collect
                val migrated = data.copy(players = photoHandler.importAllPlayers(data.players))
                saveLocal(migrated)
                val updatedAt = snapshot.get<Long?>(FIELD_UPDATED_AT) ?: 0L
                localStore.writeRemoteUpdatedAt(currentTournamentId, updatedAt)
                _dataFlow.value = migrated
            }
    }

    private suspend fun pushToCloudAwait(data: PersistedAppData): Boolean {
        return runCatching {
            skipNextRemote = true
            val now = currentTimeMillis()
            document().set(
                mapOf(
                    FIELD_PAYLOAD to json.encodeToString(data),
                    FIELD_UPDATED_AT to now,
                ),
                merge = true,
            )
            localStore.writeRemoteUpdatedAt(currentTournamentId, now)
            clearReportedSyncError()
            true
        }.getOrElse { error ->
            skipNextRemote = false
            reportSyncError(error)
            false
        }
    }

    private fun document() =
        firestore.collection(COLLECTION_TOURNAMENTS).document(currentTournamentId)

    private fun decodeSnapshot(snapshot: DocumentSnapshot): PersistedAppData? {
        val payload = snapshot.stringField(FIELD_PAYLOAD) ?: return null
        return runCatching { json.decodeFromString<PersistedAppData>(payload) }.getOrNull()
    }

    private suspend fun readLocal(): PersistedAppData {
        val raw = localStore.readPayload(currentTournamentId)
        if (raw.isNullOrBlank()) return PersistedAppData()
        return runCatching { json.decodeFromString<PersistedAppData>(raw) }
            .getOrDefault(PersistedAppData())
    }

    private suspend fun saveLocal(data: PersistedAppData) {
        localStore.writePayload(currentTournamentId, json.encodeToString(data))
    }

    companion object {
        const val DEFAULT_TOURNAMENT_ID = TournamentRepository.LEGACY_TOURNAMENT_ID
        private const val COLLECTION_TOURNAMENTS = "tournaments"
        private const val FIELD_PAYLOAD = "payload"
        private const val FIELD_UPDATED_AT = "updatedAt"
    }
}
