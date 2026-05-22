package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.myapplication.model.MatchFormat
import com.example.myapplication.model.Player
import androidx.compose.material.icons.automirrored.filled.Logout
import com.example.myapplication.ui.components.InviteTournamentDialog
import com.example.myapplication.ui.components.PlayerListItem
import com.example.myapplication.ui.components.SignOutConfirmDialog
import com.example.myapplication.ui.components.SyncErrorBanner

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerListScreen(
    players: List<Player>,
    selectedPlayerIds: Set<String>,
    matchFormat: MatchFormat,
    showSelectionMode: Boolean,
    canBalance: Boolean,
    isLoading: Boolean,
    errorMessage: String?,
    successMessage: String?,
    savedMatchesCount: Int,
    tournamentId: String,
    tournamentName: String,
    inviteCode: String,
    userEmail: String,
    syncError: String?,
    onMatchFormatChange: (MatchFormat) -> Unit,
    onOpenMatches: () -> Unit,
    onOpenTournaments: () -> Unit,
    onSignOut: () -> Unit,
    onClearSyncError: () -> Unit,
    onAddPlayer: () -> Unit,
    onEditPlayer: (String) -> Unit,
    onDeletePlayer: (String) -> Unit,
    onToggleSelection: (String) -> Unit,
    onBalanceTeams: () -> Unit,
    onClearError: () -> Unit,
    onClearSuccess: () -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showInviteDialog by remember { mutableStateOf(false) }
    var showSignOutDialog by remember { mutableStateOf(false) }
    val squadSize = matchFormat.squadSize
    val selectedCount = selectedPlayerIds.size
    val progress = (selectedCount.toFloat() / squadSize).coerceIn(0f, 1f)

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            onClearError()
        }
    }

    LaunchedEffect(successMessage) {
        successMessage?.let {
            snackbarHostState.showSnackbar(it)
            onClearSuccess()
        }
    }

    SignOutConfirmDialog(
        visible = showSignOutDialog,
        onDismiss = { showSignOutDialog = false },
        onConfirm = onSignOut,
    )

    if (showInviteDialog && inviteCode.isNotBlank()) {
        InviteTournamentDialog(
            tournamentName = tournamentName.ifBlank { "Torneo" },
            inviteCode = inviteCode,
            onDismiss = { showInviteDialog = false },
            onCopied = {
                scope.launch {
                    snackbarHostState.showSnackbar("Código copiado")
                }
            },
        )
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Amiguis")
                        Text(
                            text = when {
                                showSelectionMode ->
                                    "$selectedCount/$squadSize elegidos · ${players.size} en plantel"
                                else ->
                                    "${players.size} jugadores · ${tournamentName.ifBlank { tournamentId }}"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (userEmail.isNotBlank()) {
                            Text(
                                text = userEmail,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
                actions = {
                    if (inviteCode.isNotBlank()) {
                        IconButton(onClick = { showInviteDialog = true }) {
                            Icon(Icons.Default.PersonAdd, contentDescription = "Invitar al grupo")
                        }
                    }
                    IconButton(onClick = onOpenTournaments) {
                        Icon(Icons.Default.Cloud, contentDescription = "Mis torneos")
                    }
                    IconButton(onClick = { showSignOutDialog = true }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Cerrar sesión")
                    }
                    IconButton(onClick = onOpenMatches) {
                        Icon(Icons.Default.SportsSoccer, contentDescription = "Partidos")
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (!isLoading) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.End,
                ) {
                    if (canBalance) {
                        ExtendedFloatingActionButton(
                            onClick = onBalanceTeams,
                            icon = { Icon(Icons.Default.Groups, contentDescription = null) },
                            text = { Text("Armar equipos") },
                        )
                    }
                    FloatingActionButton(onClick = onAddPlayer) {
                        Icon(Icons.Default.Add, contentDescription = "Agregar jugador")
                    }
                }
            }
        },
    ) { padding ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                MatchFormat.entries.forEachIndexed { index, format ->
                    SegmentedButton(
                        selected = matchFormat == format,
                        onClick = { onMatchFormatChange(format) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = MatchFormat.entries.size,
                        ),
                    ) {
                        Text(format.label)
                    }
                }
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
            )
            if (!syncError.isNullOrBlank()) {
                SyncErrorBanner(
                    message = syncError,
                    onDismiss = onClearSyncError,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
            if (showSelectionMode) {
                Text(
                    text = "Tocá exactamente $squadSize jugadores para el partido (${matchFormat.label}).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }
            if (players.isEmpty()) {
                Text(
                    text = "Agregá jugadores con puntaje (1–10), foto y descripción. Con $squadSize listos armamos Oscura vs Clara.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(players, key = { it.id }) { player ->
                        PlayerListItem(
                            player = player,
                            selectable = showSelectionMode,
                            isSelected = player.id in selectedPlayerIds,
                            onToggleSelection = { onToggleSelection(player.id) },
                            onEdit = { onEditPlayer(player.id) },
                            onDelete = { onDeletePlayer(player.id) },
                        )
                    }
                }
            }
        }
    }
}
