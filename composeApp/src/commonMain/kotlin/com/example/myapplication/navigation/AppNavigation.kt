package com.example.myapplication.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.myapplication.model.MatchFormat
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapplication.logic.GoalScorerCalculator
import com.example.myapplication.ui.screens.PlayerFormScreen
import com.example.myapplication.ui.screens.PlayerListScreen
import com.example.myapplication.ui.screens.SavedMatchDetailScreen
import com.example.myapplication.ui.screens.SavedMatchesListScreen
import com.example.myapplication.ui.screens.ScorerHistoryScreen
import com.example.myapplication.ui.screens.TeamsScreen
import com.example.myapplication.ui.screens.TopScorersScreen
import com.example.myapplication.ui.viewmodel.TeamViewModel

object Routes {
    const val LIST = "list"
    const val FORM_NEW = "form/new"
    const val FORM_EDIT = "form/{playerId}"
    const val TEAMS = "teams"
    const val MATCHES = "matches"
    const val MATCH_DETAIL = "match/{matchId}"
    const val TOP_SCORERS = "top_scorers"
    const val SCORER_HISTORY = "scorer/{format}/{playerId}"

    fun formEdit(playerId: String) = "form/$playerId"
    fun matchDetail(matchId: String) = "match/$matchId"
    fun scorerHistory(format: MatchFormat, playerId: String) =
        "scorer/${format.name}/$playerId"
}

@Composable
fun AppNavigation(
    viewModel: TeamViewModel,
    userEmail: String = "",
    inviteCode: String = "",
    onOpenTournaments: () -> Unit = {},
    onSignOut: () -> Unit = {},
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()

    NavHost(navController = navController, startDestination = Routes.LIST) {
        composable(Routes.LIST) {
            PlayerListScreen(
                players = uiState.players,
                selectedPlayerIds = uiState.selectedPlayerIds,
                matchFormat = uiState.matchFormat,
                showSelectionMode = viewModel.showSelectionMode,
                canBalance = viewModel.canBalance,
                isLoading = uiState.isLoading,
                errorMessage = uiState.errorMessage,
                successMessage = uiState.successMessage,
                savedMatchesCount = uiState.savedMatches.size,
                tournamentId = uiState.tournamentId,
                tournamentName = uiState.tournamentName,
                inviteCode = inviteCode,
                userEmail = userEmail,
                syncError = uiState.syncError,
                onMatchFormatChange = viewModel::setMatchFormat,
                onOpenTournaments = onOpenTournaments,
                onSignOut = onSignOut,
                onClearSyncError = viewModel::clearSyncError,
                onOpenMatches = { navController.navigate(Routes.MATCHES) },
                onAddPlayer = { navController.navigate(Routes.FORM_NEW) },
                onEditPlayer = { playerId ->
                    navController.navigate(Routes.formEdit(playerId))
                },
                onDeletePlayer = viewModel::removePlayer,
                onToggleSelection = viewModel::togglePlayerSelection,
                onBalanceTeams = {
                    viewModel.balanceTeams()
                    if (viewModel.uiState.value.balancedTeams != null) {
                        navController.navigate(Routes.TEAMS)
                    }
                },
                onClearError = viewModel::clearError,
                onClearSuccess = viewModel::clearSuccess,
            )
        }

        composable(Routes.FORM_NEW) {
            PlayerFormScreen(
                existingPlayer = null,
                isNew = true,
                onSave = { player -> viewModel.savePlayer(player, isNew = true) },
                onBack = { navController.popBackStack() },
            )
        }

        composable(
            route = Routes.FORM_EDIT,
            arguments = listOf(navArgument("playerId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val playerId = backStackEntry.arguments?.getString("playerId")
            if (playerId == null) {
                LaunchedEffect(Unit) { navController.popBackStack() }
                return@composable
            }
            val player = viewModel.getPlayer(playerId)
            if (player == null) {
                LaunchedEffect(Unit) { navController.popBackStack() }
                return@composable
            }
            PlayerFormScreen(
                existingPlayer = player,
                isNew = false,
                onSave = { updated -> viewModel.savePlayer(updated, isNew = false) },
                onBack = { navController.popBackStack() },
            )
        }

        composable(Routes.TEAMS) {
            val teams = uiState.balancedTeams
            if (teams == null) {
                LaunchedEffect(Unit) { navController.popBackStack() }
                return@composable
            }
            TeamsScreen(
                teams = teams,
                onBack = { navController.popBackStack() },
                onRebalance = { viewModel.balanceTeams() },
                onSaveMatch = {
                    val matchId = viewModel.saveCurrentTeamsAsMatch()
                    if (matchId != null) {
                        navController.navigate(Routes.matchDetail(matchId)) {
                            popUpTo(Routes.TEAMS) { inclusive = true }
                        }
                    }
                },
            )
        }

        composable(Routes.MATCHES) {
            SavedMatchesListScreen(
                matches = uiState.savedMatches,
                tournamentId = uiState.tournamentId,
                finalizedCount = uiState.savedMatches.count { it.isFinalized },
                onBack = { navController.popBackStack() },
                onOpenMatch = { matchId ->
                    navController.navigate(Routes.matchDetail(matchId))
                },
                onDeleteMatch = viewModel::deleteSavedMatch,
                onOpenTopScorers = { navController.navigate(Routes.TOP_SCORERS) },
            )
        }

        composable(Routes.TOP_SCORERS) {
            var scorersFormat by rememberSaveable { mutableStateOf(MatchFormat.FIVE_VS_FIVE) }
            TopScorersScreen(
                selectedFormat = scorersFormat,
                onFormatChange = { scorersFormat = it },
                standings = GoalScorerCalculator.standings(uiState.savedMatches, scorersFormat),
                finalizedMatchesCount = uiState.savedMatches.count {
                    it.isFinalized && it.matchFormat == scorersFormat
                },
                tournamentId = uiState.tournamentId,
                onBack = { navController.popBackStack() },
                onOpenScorer = { playerId ->
                    navController.navigate(Routes.scorerHistory(scorersFormat, playerId))
                },
            )
        }

        composable(
            route = Routes.SCORER_HISTORY,
            arguments = listOf(
                navArgument("format") { type = NavType.StringType },
                navArgument("playerId") { type = NavType.StringType },
            ),
        ) { backStackEntry ->
            val formatName = backStackEntry.arguments?.getString("format") ?: return@composable
            val playerId = backStackEntry.arguments?.getString("playerId") ?: return@composable
            val format = runCatching { MatchFormat.valueOf(formatName) }.getOrNull() ?: return@composable
            val standings = GoalScorerCalculator.standings(uiState.savedMatches, format)
            val standing = standings.find { it.playerId == playerId }
            if (standing == null) {
                LaunchedEffect(Unit) { navController.popBackStack() }
                return@composable
            }
            ScorerHistoryScreen(
                matchFormat = format,
                standing = standing,
                history = GoalScorerCalculator.historyForPlayer(
                    playerId,
                    uiState.savedMatches,
                    format,
                ),
                onBack = { navController.popBackStack() },
            )
        }

        composable(
            route = Routes.MATCH_DETAIL,
            arguments = listOf(navArgument("matchId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val matchId = backStackEntry.arguments?.getString("matchId")
            if (matchId == null) {
                LaunchedEffect(Unit) { navController.popBackStack() }
                return@composable
            }
            val match = uiState.savedMatches.find { it.id == matchId }
            if (match == null) {
                LaunchedEffect(Unit) { navController.popBackStack() }
                return@composable
            }
            SavedMatchDetailScreen(
                match = match,
                onBack = { navController.popBackStack() },
                onGoalsChange = { playerId, goals ->
                    viewModel.updateMatchPlayerGoals(matchId, playerId, goals)
                },
                onFinalizeMatch = { viewModel.finalizeMatch(matchId) },
            )
        }
    }
}
