package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.RepositoryProvider
import com.example.myapplication.data.AuthErrors
import com.example.myapplication.data.AuthRepository
import com.example.myapplication.data.CloudSyncErrors
import com.example.myapplication.data.TournamentRepository
import com.example.myapplication.model.TournamentInfo
import com.example.myapplication.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppSession {
    Loading,
    LoggedOut,
    EmailVerificationPending,
    PickTournament,
    Ready,
}

data class AuthUiState(
    val session: AppSession = AppSession.Loading,
    val userEmail: String = "",
    val displayName: String = "",
    val activeTournamentId: String? = null,
    val tournaments: List<TournamentInfo> = emptyList(),
    val isBusy: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
)

class AuthViewModel(
    private val auth: AuthRepository = RepositoryProvider.auth,
    private val tournament: TournamentRepository = RepositoryProvider.tournaments,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            auth.authState.collect { user ->
                if (user == null) {
                    _uiState.value = AuthUiState(session = AppSession.LoggedOut)
                } else {
                    handleAuthenticatedUser()
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, errorMessage = null) }
            runCatching { auth.signIn(email, password) }
                .onSuccess { handleAuthenticatedUser() }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isBusy = false, errorMessage = AuthErrors.message(e))
                    }
                }
        }
    }

    fun signUp(email: String, password: String, displayName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, errorMessage = null) }
            runCatching {
                auth.signUp(email, password)
            }.onSuccess {
                val email = auth.currentUser?.email.orEmpty()
                _uiState.update {
                    it.copy(
                        session = AppSession.EmailVerificationPending,
                        userEmail = email,
                        isBusy = false,
                        successMessage = "Te enviamos un correo de verificación a $email",
                        errorMessage = null,
                    )
                }
                if (displayName.isNotBlank()) {
                    runCatching {
                        tournament.loadUserProfile()
                        tournament.updateDisplayName(displayName)
                    }
                }
            }.onFailure { e ->
                _uiState.update {
                    it.copy(isBusy = false, errorMessage = AuthErrors.message(e))
                }
            }
        }
    }

    fun resendVerificationEmail() {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, errorMessage = null) }
            runCatching { auth.sendEmailVerification() }
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            successMessage = "Correo de verificación reenviado",
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isBusy = false, errorMessage = AuthErrors.message(e))
                    }
                }
        }
    }

    fun checkEmailVerified() {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, errorMessage = null) }
            runCatching { auth.reloadUser() }
                .onSuccess {
                    if (auth.isEmailVerified) {
                        handleAuthenticatedUser()
                    } else {
                        _uiState.update {
                            it.copy(
                                session = AppSession.EmailVerificationPending,
                                userEmail = auth.currentUser?.email.orEmpty(),
                                isBusy = false,
                                errorMessage = "Todavía no verificamos el correo. Revisá tu bandeja y spam.",
                            )
                        }
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isBusy = false, errorMessage = AuthErrors.message(e))
                    }
                }
        }
    }

    private fun handleAuthenticatedUser() {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, errorMessage = null) }
            runCatching { auth.reloadUser() }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isBusy = false, errorMessage = AuthErrors.message(e))
                    }
                    return@launch
                }
            if (!auth.isEmailVerified) {
                _uiState.update {
                    it.copy(
                        session = AppSession.EmailVerificationPending,
                        userEmail = auth.currentUser?.email.orEmpty(),
                        isBusy = false,
                    )
                }
                return@launch
            }
            refreshSession()
        }
    }

    fun sendPasswordReset(email: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, errorMessage = null) }
            runCatching { auth.sendPasswordReset(email) }
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            successMessage = "Te enviamos un correo para restablecer la contraseña",
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isBusy = false, errorMessage = AuthErrors.message(e))
                    }
                }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            auth.signOut()
        }
    }

    fun refreshSession() {
        viewModelScope.launch {
            _uiState.update { it.copy(session = AppSession.Loading, isBusy = true) }
            runCatching {
                val profile = tournament.loadUserProfile()
                val tournaments = tournament.listMyTournaments()
                profile to tournaments
            }.onSuccess { (profile, tournaments) ->
                val active = profile.activeTournamentId
                val session = when {
                    tournaments.isEmpty() -> AppSession.PickTournament
                    active.isNullOrBlank() || tournaments.none { it.id == active } ->
                        AppSession.PickTournament
                    else -> AppSession.Ready
                }
                _uiState.update {
                    it.copy(
                        session = session,
                        userEmail = profile.email,
                        displayName = profile.displayName,
                        activeTournamentId = active,
                        tournaments = tournaments.map { t ->
                            t.copy(isActive = t.id == active)
                        },
                        isBusy = false,
                        errorMessage = null,
                    )
                }
            }.onFailure { e ->
                _uiState.update {
                    it.copy(
                        session = AppSession.PickTournament,
                        isBusy = false,
                        errorMessage = e.message,
                    )
                }
            }
        }
    }

    fun createTournament(name: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, errorMessage = null) }
            runCatching { tournament.createTournament(name) }
                .onSuccess { created ->
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            successMessage = "Torneo creado · código ${created.inviteCode}",
                        )
                    }
                    refreshSession()
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isBusy = false, errorMessage = CloudSyncErrors.message(e))
                    }
                }
        }
    }

    fun joinTournament(inviteCode: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, errorMessage = null) }
            runCatching { tournament.joinByInviteCode(inviteCode) }
                .onSuccess { info ->
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            successMessage = "Te uniste a ${info.name}",
                        )
                    }
                    refreshSession()
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isBusy = false, errorMessage = CloudSyncErrors.message(e))
                    }
                }
        }
    }

    fun switchTournament(tournamentId: String, onReady: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, errorMessage = null) }
            runCatching { tournament.setActiveTournament(tournamentId) }
                .onSuccess {
                    refreshSession()
                    onReady()
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isBusy = false, errorMessage = e.message)
                    }
                }
        }
    }
}
