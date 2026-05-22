package com.example.myapplication.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.unit.dp
import com.example.myapplication.model.TournamentInfo
import com.example.myapplication.ui.components.InviteTournamentDialog
import com.example.myapplication.ui.components.SignOutConfirmDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyTournamentsScreen(
    userEmail: String,
    tournaments: List<TournamentInfo>,
    isBusy: Boolean,
    errorMessage: String?,
    successMessage: String?,
    allowBackToApp: Boolean,
    onSelectTournament: (TournamentInfo) -> Unit,
    onCreateTournament: (name: String) -> Unit,
    onJoinTournament: (code: String) -> Unit,
    onSignOut: () -> Unit,
    onClearMessages: () -> Unit,
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var showJoinDialog by remember { mutableStateOf(false) }
    var showSignOutDialog by remember { mutableStateOf(false) }
    var createName by remember { mutableStateOf("") }
    var joinCode by remember { mutableStateOf("") }
    var pendingSwitch by remember { mutableStateOf<TournamentInfo?>(null) }
    var inviteTournament by remember { mutableStateOf<TournamentInfo?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(errorMessage, successMessage) {
        errorMessage?.let { snackbarHostState.showSnackbar(it); onClearMessages() }
        successMessage?.let { snackbarHostState.showSnackbar(it); onClearMessages() }
    }

    inviteTournament?.let { tournament ->
        if (tournament.inviteCode.isNotBlank()) {
            InviteTournamentDialog(
                tournamentName = tournament.name,
                inviteCode = tournament.inviteCode,
                onDismiss = { inviteTournament = null },
                onCopied = {
                    scope.launch {
                        snackbarHostState.showSnackbar("Código copiado")
                    }
                },
            )
        }
    }

    pendingSwitch?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingSwitch = null },
            title = { Text("Cambiar de torneo") },
            text = {
                Text(
                    "Vas a ver los datos de «${target.name}». " +
                        "Los demás integrantes del torneo verán tus cambios en la nube.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingSwitch = null
                        onSelectTournament(target)
                    },
                ) { Text("Continuar") }
            },
            dismissButton = {
                TextButton(onClick = { pendingSwitch = null }) { Text("Cancelar") }
            },
        )
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Nuevo torneo") },
            text = {
                OutlinedTextField(
                    value = createName,
                    onValueChange = { createName = it },
                    label = { Text("Nombre del grupo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCreateDialog = false
                        onCreateTournament(createName)
                        createName = ""
                    },
                ) { Text("Crear") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancelar") }
            },
        )
    }

    if (showJoinDialog) {
        AlertDialog(
            onDismissRequest = { showJoinDialog = false },
            title = { Text("Unirse con código") },
            text = {
                Column {
                    OutlinedTextField(
                        value = joinCode,
                        onValueChange = { joinCode = it.uppercase() },
                        label = { Text("Código de invitación") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        text = "Pedile el código a quien creó el grupo.",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showJoinDialog = false
                        onJoinTournament(joinCode)
                        joinCode = ""
                    },
                ) { Text("Unirme") }
            },
            dismissButton = {
                TextButton(onClick = { showJoinDialog = false }) { Text("Cancelar") }
            },
        )
    }

    SignOutConfirmDialog(
        visible = showSignOutDialog,
        onDismiss = { showSignOutDialog = false },
        onConfirm = onSignOut,
    )

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Mis torneos") },
                actions = {
                    IconButton(onClick = { showSignOutDialog = true }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Cerrar sesión")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
        ) {
            Text(
                text = userEmail,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "Elegí o creá un torneo. Solo ves los grupos donde sos miembro.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 8.dp),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = { showCreateDialog = true },
                    enabled = !isBusy,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Text(" Crear", modifier = Modifier.padding(start = 4.dp))
                }
                Button(
                    onClick = { showJoinDialog = true },
                    enabled = !isBusy,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Default.GroupAdd, contentDescription = null)
                    Text(" Unirme", modifier = Modifier.padding(start = 4.dp))
                }
            }
            if (isBusy) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    CircularProgressIndicator()
                }
            } else if (tournaments.isEmpty()) {
                Text(
                    text = "Todavía no tenés torneos. Creá uno o unite con un código.",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(top = 24.dp),
                )
            } else {
                LazyColumn(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(tournaments, key = { it.id }) { tournament ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (tournament.isActive && allowBackToApp) {
                                        onSelectTournament(tournament)
                                    } else {
                                        pendingSwitch = tournament
                                    }
                                },
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tournament.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "Código: ${tournament.inviteCode}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (tournament.inviteCode.isNotBlank()) {
                                        IconButton(
                                            onClick = { inviteTournament = tournament },
                                        ) {
                                            Icon(
                                                Icons.Default.PersonAdd,
                                                contentDescription = "Invitar",
                                                tint = MaterialTheme.colorScheme.primary,
                                            )
                                        }
                                    }
                                    if (tournament.isActive) {
                                        Icon(
                                            Icons.Default.Check,
                                            contentDescription = "Activo",
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
