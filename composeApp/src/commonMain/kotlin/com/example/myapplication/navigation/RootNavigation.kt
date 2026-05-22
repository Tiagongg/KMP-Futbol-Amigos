package com.example.myapplication.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import com.example.myapplication.platform.rememberAuthViewModel
import com.example.myapplication.platform.rememberTeamViewModel
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.ui.screens.ForgotPasswordScreen
import com.example.myapplication.ui.screens.LoginScreen
import com.example.myapplication.ui.screens.MyTournamentsScreen
import com.example.myapplication.ui.screens.RegisterScreen
import com.example.myapplication.ui.screens.VerifyEmailScreen
import com.example.myapplication.ui.viewmodel.AppSession
import com.example.myapplication.ui.viewmodel.AuthViewModel
import com.example.myapplication.ui.viewmodel.TeamViewModel

private object AuthRoutes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val FORGOT = "forgot"
}

@Composable
fun RootNavigation(
    authViewModel: AuthViewModel = rememberAuthViewModel(),
    teamViewModel: TeamViewModel = rememberTeamViewModel(),
) {
    val authState by authViewModel.uiState.collectAsState()
    val authNav = rememberNavController()
    var showTournamentPicker by remember { mutableStateOf(false) }

    LaunchedEffect(authState.session, authState.activeTournamentId) {
        when (authState.session) {
            AppSession.Ready -> {
                val activeId = authState.activeTournamentId ?: return@LaunchedEffect
                val name = authState.tournaments.find { it.id == activeId }?.name ?: activeId
                teamViewModel.loadTournament(activeId, name)
                showTournamentPicker = false
            }
            AppSession.PickTournament -> {
                teamViewModel.stop()
                showTournamentPicker = true
            }
            AppSession.LoggedOut, AppSession.EmailVerificationPending -> {
                teamViewModel.stop()
                showTournamentPicker = false
            }
            AppSession.Loading -> Unit
        }
    }

    when (authState.session) {
        AppSession.Loading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        AppSession.EmailVerificationPending -> {
            VerifyEmailScreen(
                email = authState.userEmail,
                isBusy = authState.isBusy,
                errorMessage = authState.errorMessage,
                successMessage = authState.successMessage,
                onResendEmail = authViewModel::resendVerificationEmail,
                onCheckVerified = authViewModel::checkEmailVerified,
                onSignOut = authViewModel::signOut,
                onClearMessages = authViewModel::clearMessages,
            )
        }
        AppSession.LoggedOut -> {
            NavHost(authNav, startDestination = AuthRoutes.LOGIN) {
                composable(AuthRoutes.LOGIN) {
                    LoginScreen(
                        isBusy = authState.isBusy,
                        errorMessage = authState.errorMessage,
                        successMessage = authState.successMessage,
                        onSignIn = authViewModel::signIn,
                        onGoToRegister = { authNav.navigate(AuthRoutes.REGISTER) },
                        onGoToForgotPassword = { authNav.navigate(AuthRoutes.FORGOT) },
                        onClearMessages = authViewModel::clearMessages,
                    )
                }
                composable(AuthRoutes.REGISTER) {
                    RegisterScreen(
                        isBusy = authState.isBusy,
                        errorMessage = authState.errorMessage,
                        onSignUp = authViewModel::signUp,
                        onBack = { authNav.popBackStack() },
                        onClearMessages = authViewModel::clearMessages,
                    )
                }
                composable(AuthRoutes.FORGOT) {
                    ForgotPasswordScreen(
                        isBusy = authState.isBusy,
                        errorMessage = authState.errorMessage,
                        successMessage = authState.successMessage,
                        onSendReset = authViewModel::sendPasswordReset,
                        onBack = { authNav.popBackStack() },
                        onClearMessages = authViewModel::clearMessages,
                    )
                }
            }
        }
        AppSession.PickTournament, AppSession.Ready -> {
            if (showTournamentPicker || authState.session == AppSession.PickTournament) {
                MyTournamentsScreen(
                    userEmail = authState.userEmail,
                    tournaments = authState.tournaments,
                    isBusy = authState.isBusy,
                    errorMessage = authState.errorMessage,
                    successMessage = authState.successMessage,
                    allowBackToApp = authState.session == AppSession.Ready,
                    onSelectTournament = { tournament ->
                        if (tournament.isActive && authState.session == AppSession.Ready) {
                            showTournamentPicker = false
                        } else {
                            authViewModel.switchTournament(tournament.id) {
                                showTournamentPicker = false
                            }
                        }
                    },
                    onCreateTournament = authViewModel::createTournament,
                    onJoinTournament = authViewModel::joinTournament,
                    onSignOut = authViewModel::signOut,
                    onClearMessages = authViewModel::clearMessages,
                )
            } else {
                AppNavigation(
                    viewModel = teamViewModel,
                    userEmail = authState.userEmail,
                    inviteCode = authState.tournaments
                        .find { it.id == authState.activeTournamentId }
                        ?.inviteCode
                        .orEmpty(),
                    onOpenTournaments = { showTournamentPicker = true },
                    onSignOut = authViewModel::signOut,
                )
            }
        }
    }
}
