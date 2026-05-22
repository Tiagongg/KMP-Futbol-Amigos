package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.platform.currentTimeMillis
import com.example.myapplication.RepositoryProvider
import com.example.myapplication.data.AppDataRepository
import com.example.myapplication.data.AuthRepository
import com.example.myapplication.data.CloudSaveResult
import com.example.myapplication.data.TournamentRepository
import com.example.myapplication.data.resolveCurrentMatchUser
import com.example.myapplication.model.MatchUserInfo
import com.example.myapplication.logic.GoalScorerCalculator
import com.example.myapplication.logic.TeamBalancer
import com.example.myapplication.model.GoalScorerStanding
import com.example.myapplication.model.PlayerGoalHistoryEntry
import com.example.myapplication.model.BalancedTeams
import com.example.myapplication.model.MatchFormat
import com.example.myapplication.model.Player
import com.example.myapplication.model.SavedMatch
import com.example.myapplication.model.toSavedMatch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TeamUiState(
    val players: List<Player> = emptyList(),
    val selectedPlayerIds: Set<String> = emptySet(),
    val matchFormat: MatchFormat = MatchFormat.FIVE_VS_FIVE,
    val balancedTeams: BalancedTeams? = null,
    val savedMatches: List<SavedMatch> = emptyList(),
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isLoading: Boolean = true,
    val tournamentId: String = "",
    val tournamentName: String = "",
    val syncError: String? = null,
    val isUploading: Boolean = false,
    val currentMatchUser: MatchUserInfo = MatchUserInfo(),
)

class TeamViewModel(
    private val repository: AppDataRepository = RepositoryProvider.appData,
    private val authRepository: AuthRepository = RepositoryProvider.auth,
    private val tournamentRepository: TournamentRepository = RepositoryProvider.tournaments,
) : ViewModel() {
    private val _uiState = MutableStateFlow(TeamUiState())
    val uiState: StateFlow<TeamUiState> = _uiState.asStateFlow()

    private val squadSize: Int
        get() = _uiState.value.matchFormat.squadSize

    val canBalance: Boolean
        get() = _uiState.value.selectedPlayerIds.size == squadSize

    val showSelectionMode: Boolean
        get() = _uiState.value.players.size > squadSize

    val selectedCount: Int
        get() = _uiState.value.selectedPlayerIds.size

    init {
        viewModelScope.launch {
            launch {
                repository.dataFlow.collectLatest { data ->
                    val selection = reconcileSelection(
                        players = data.players,
                        current = data.selectedPlayerIds.toSet(),
                        format = data.matchFormat,
                    )
                    _uiState.update { state ->
                        state.copy(
                            players = data.players,
                            selectedPlayerIds = selection,
                            matchFormat = data.matchFormat,
                            savedMatches = data.savedMatches,
                            isLoading = false,
                        )
                    }
                    if (selection != data.selectedPlayerIds.toSet()) {
                        persist()
                    }
                }
            }
            launch {
                repository.tournamentId.collectLatest { id ->
                    _uiState.update { it.copy(tournamentId = id) }
                }
            }
            launch {
                repository.syncError.collectLatest { err ->
                    _uiState.update { it.copy(syncError = err) }
                }
            }
        }
    }

    fun loadTournament(tournamentId: String, tournamentName: String) {
        viewModelScope.launch {
            val currentUser = resolveCurrentMatchUser(authRepository, tournamentRepository)
            _uiState.update {
                it.copy(
                    isLoading = true,
                    tournamentId = tournamentId,
                    tournamentName = tournamentName,
                    currentMatchUser = currentUser,
                )
            }
            runCatching { repository.start(tournamentId) }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            syncError = e.message ?: "Error al conectar con la nube",
                        )
                    }
                }
        }
    }

    fun stop() {
        repository.stop()
        _uiState.value = TeamUiState()
    }

    fun clearSyncError() {
        repository.clearSyncError()
    }

    fun setMatchFormat(format: MatchFormat) {
        if (format == _uiState.value.matchFormat) return
        _uiState.update { state ->
            val selection = reconcileSelection(
                players = state.players,
                current = state.selectedPlayerIds,
                format = format,
            )
            state.copy(
                matchFormat = format,
                selectedPlayerIds = selection,
                balancedTeams = null,
                errorMessage = null,
            )
        }
        persist()
    }

    suspend fun savePlayer(player: Player, isNew: Boolean): Boolean {
        _uiState.update { state ->
            if (isNew) {
                val players = state.players + player
                val selection = state.selectedPlayerIds.toMutableSet()
                if (players.size <= state.matchFormat.squadSize) {
                    selection.add(player.id)
                }
                state.copy(
                    players = players,
                    selectedPlayerIds = selection,
                    balancedTeams = null,
                    errorMessage = null,
                )
            } else {
                state.copy(
                    players = state.players.map { if (it.id == player.id) player else it },
                    balancedTeams = null,
                    errorMessage = null,
                )
            }
        }
        val result = persistAwait()
        if (result.success) {
            _uiState.update {
                it.copy(
                    successMessage = when {
                        result.photoWarning != null ->
                            "Jugador guardado. Foto: entrá a Firebase → Storage → Empezar (si aparece), publicá storage.rules y guardá otra vez."
                        player.imageUri != null ->
                            "Jugador guardado · foto en la nube"
                        else -> "Jugador guardado"
                    },
                )
            }
        }
        return result.success
    }

    fun removePlayer(playerId: String) {
        _uiState.update { state ->
            val players = state.players.filter { it.id != playerId }
            val selection = reconcileSelection(
                players = players,
                current = state.selectedPlayerIds - playerId,
                format = state.matchFormat,
            )
            state.copy(
                players = players,
                selectedPlayerIds = selection,
                balancedTeams = null,
                errorMessage = null,
            )
        }
        persist()
    }

    fun togglePlayerSelection(playerId: String) {
        if (!showSelectionMode) return
        val required = squadSize
        _uiState.update { state ->
            val selection = state.selectedPlayerIds.toMutableSet()
            when {
                playerId in selection -> selection.remove(playerId)
                selection.size >= required -> {
                    return@update state.copy(
                        errorMessage = "Ya elegiste $required jugadores para el partido",
                    )
                }
                else -> selection.add(playerId)
            }
            state.copy(selectedPlayerIds = selection, balancedTeams = null, errorMessage = null)
        }
        persist()
    }

    fun getPlayer(playerId: String): Player? =
        _uiState.value.players.find { it.id == playerId }

    fun getSavedMatch(matchId: String): SavedMatch? =
        _uiState.value.savedMatches.find { it.id == matchId }

    fun balanceTeams() {
        val state = _uiState.value
        val required = state.matchFormat.squadSize
        val squad = state.players.filter { it.id in state.selectedPlayerIds }
        if (squad.size != required) {
            _uiState.update {
                it.copy(
                    errorMessage = if (showSelectionMode) {
                        "Elegí exactamente $required jugadores para armar los equipos (${state.matchFormat.label})"
                    } else {
                        "Necesitás al menos $required jugadores en tu plantel"
                    },
                )
            }
            return
        }
        runCatching { TeamBalancer.balance(squad, state.matchFormat) }
            .onSuccess { teams ->
                _uiState.update { it.copy(balancedTeams = teams, errorMessage = null) }
            }
            .onFailure { e ->
                _uiState.update { it.copy(errorMessage = e.message, balancedTeams = null) }
            }
    }

    fun saveCurrentTeamsAsMatch(): String? {
        val teams = _uiState.value.balancedTeams ?: return null
        val saved = teams.toSavedMatch(createdBy = _uiState.value.currentMatchUser)
        _uiState.update { state ->
            state.copy(
                savedMatches = listOf(saved) + state.savedMatches,
                successMessage = "Partido guardado",
                errorMessage = null,
            )
        }
        persist()
        return saved.id
    }

    fun updateMatchPlayerGoals(matchId: String, playerId: String, goals: Int) {
        if (goals < 0) return
        val match = _uiState.value.savedMatches.find { it.id == matchId } ?: return
        if (match.isFinalized) {
            _uiState.update { it.copy(errorMessage = "Este partido ya está finalizado y no se puede modificar") }
            return
        }
        _uiState.update { state ->
            state.copy(
                savedMatches = state.savedMatches.map { m ->
                    if (m.id != matchId) m
                    else m.copy(goalsByPlayerId = m.goalsByPlayerId + (playerId to goals))
                },
                errorMessage = null,
            )
        }
        persist()
    }

    fun finalizeMatch(matchId: String) {
        val match = _uiState.value.savedMatches.find { it.id == matchId } ?: return
        if (match.isFinalized) return
        val closedBy = _uiState.value.currentMatchUser
        _uiState.update { state ->
            state.copy(
                savedMatches = state.savedMatches.map { m ->
                    if (m.id != matchId) m
                    else m.copy(
                        isFinalized = true,
                        finalizedAtMillis = currentTimeMillis(),
                        finalizedBy = closedBy,
                    )
                },
                successMessage = "Resultado en la nube · todos verán este partido y los goleadores",
                errorMessage = null,
            )
        }
        persist()
    }

    fun getGoalScorerStandings(format: MatchFormat): List<GoalScorerStanding> =
        GoalScorerCalculator.standings(_uiState.value.savedMatches, format)

    fun getPlayerGoalHistory(playerId: String, format: MatchFormat): List<PlayerGoalHistoryEntry> =
        GoalScorerCalculator.historyForPlayer(playerId, _uiState.value.savedMatches, format)

    fun getScorerStanding(playerId: String, format: MatchFormat): GoalScorerStanding? =
        getGoalScorerStandings(format).find { it.playerId == playerId }

    fun finalizedMatchesCount(format: MatchFormat): Int =
        _uiState.value.savedMatches.count { it.isFinalized && it.matchFormat == format }

    fun deleteSavedMatch(matchId: String) {
        val match = _uiState.value.savedMatches.find { it.id == matchId }
        if (match?.isFinalized == true) {
            _uiState.update { it.copy(errorMessage = "No se puede eliminar un partido finalizado") }
            return
        }
        _uiState.update { state ->
            state.copy(
                savedMatches = state.savedMatches.filter { it.id != matchId },
                successMessage = "Partido eliminado",
            )
        }
        persist()
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun clearSuccess() {
        _uiState.update { it.copy(successMessage = null) }
    }

    private fun reconcileSelection(
        players: List<Player>,
        current: Set<String>,
        format: MatchFormat,
    ): Set<String> {
        val squadSize = format.squadSize
        val validIds = players.map { it.id }.toSet()
        val orderedSelection = players.map { it.id }.filter { it in current }
        return when {
            players.size <= squadSize -> validIds
            orderedSelection.size <= squadSize -> orderedSelection.toSet()
            else -> orderedSelection.take(squadSize).toSet()
        }
    }

    private fun persist() {
        viewModelScope.launch { persistAwait() }
    }

    private suspend fun persistAwait(): CloudSaveResult {
        val state = _uiState.value
        _uiState.update { it.copy(isUploading = true) }
        val result = runCatching {
            repository.saveState(
                players = state.players,
                selectedPlayerIds = state.selectedPlayerIds,
                matchFormat = state.matchFormat,
                savedMatches = state.savedMatches,
            )
        }.getOrElse { e ->
            _uiState.update {
                it.copy(
                    isUploading = false,
                    errorMessage = e.message ?: "Error al sincronizar con la nube",
                )
            }
            return CloudSaveResult(success = false)
        }
        _uiState.update {
            it.copy(
                isUploading = false,
                errorMessage = if (!result.success) repository.syncError.value else null,
                syncError = if (result.success) null else it.syncError,
            )
        }
        return result
    }
}
