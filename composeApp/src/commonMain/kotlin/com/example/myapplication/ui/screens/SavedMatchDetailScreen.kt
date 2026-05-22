package com.example.myapplication.ui.screens

import com.example.myapplication.platform.AmiguisBackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.model.MatchPlayerEntry
import com.example.myapplication.model.SavedMatch
import com.example.myapplication.model.TeamNames
import com.example.myapplication.ui.components.MatchUserAuditLine
import com.example.myapplication.ui.components.PlayerAvatar
import com.example.myapplication.ui.theme.TeamClaraColor
import com.example.myapplication.ui.theme.TeamOscuraColor
import com.example.myapplication.util.formatMatchDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedMatchDetailScreen(
    match: SavedMatch,
    onBack: () -> Unit,
    onGoalsChange: (playerId: String, goals: Int) -> Unit,
    onFinalizeMatch: () -> Unit,
) {
    AmiguisBackHandler(onBack = onBack)
    var showFinalizeDialog by remember { mutableStateOf(false) }

    if (showFinalizeDialog) {
        AlertDialog(
            onDismissRequest = { showFinalizeDialog = false },
            title = { Text("Guardar resultado") },
            text = {
                Text(
                    "El marcador y los goles de cada jugador quedarán fijos para siempre y sumarán en la tabla de goleadores del torneo. ¿Confirmás?",
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showFinalizeDialog = false
                        onFinalizeMatch()
                    },
                ) {
                    Text("Guardar resultado")
                }
            },
            dismissButton = {
                TextButton(onClick = { showFinalizeDialog = false }) {
                    Text("Cancelar")
                }
            },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (match.isFinalized) "Partido finalizado" else "Goles del partido")
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
            )
        },
        bottomBar = {
            if (!match.isFinalized) {
                Surface(tonalElevation = 3.dp) {
                    Button(
                        onClick = { showFinalizeDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    ) {
                        Text("Guardar resultado definitivo")
                    }
                }
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                    ),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        if (match.isFinalized) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                                Text(
                                    text = "Resultado definitivo",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                        Text(
                            text = formatMatchDate(
                                match.finalizedAtMillis ?: match.createdAtMillis,
                            ),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = match.matchFormat.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            text = "${TeamNames.OSCURA} ${match.totalGoalsOscura()} - ${match.totalGoalsClara()} ${TeamNames.CLARA}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                        MatchUserAuditLine(
                            label = "Creado por",
                            user = match.createdBy,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                        match.finalizedBy?.let { closer ->
                            MatchUserAuditLine(
                                label = "Cerrado por",
                                user = closer,
                            )
                        }
                    }
                }
            }
            item {
                GoalsTeamSection(
                    title = TeamNames.OSCURA,
                    color = TeamOscuraColor,
                    players = match.teamOscura,
                    match = match,
                    readOnly = match.isFinalized,
                    onGoalsChange = onGoalsChange,
                )
            }
            item {
                GoalsTeamSection(
                    title = TeamNames.CLARA,
                    color = TeamClaraColor,
                    players = match.teamClara,
                    match = match,
                    readOnly = match.isFinalized,
                    onGoalsChange = onGoalsChange,
                )
            }
        }
    }
}

@Composable
private fun GoalsTeamSection(
    title: String,
    color: Color,
    players: List<MatchPlayerEntry>,
    match: SavedMatch,
    readOnly: Boolean,
    onGoalsChange: (String, Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = color,
            )
            val total = if (title == TeamNames.OSCURA) match.totalGoalsOscura() else match.totalGoalsClara()
            Surface(shape = MaterialTheme.shapes.small, color = color.copy(alpha = 0.2f)) {
                Text(
                    text = "Goles: $total",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                )
            }
        }
        players.forEach { player ->
            GoalPlayerRow(
                player = player,
                goals = match.goalsFor(player.playerId),
                accentColor = color,
                readOnly = readOnly,
                onGoalsChange = { onGoalsChange(player.playerId, it) },
            )
        }
    }
}

@Composable
private fun GoalPlayerRow(
    player: MatchPlayerEntry,
    goals: Int,
    accentColor: Color,
    readOnly: Boolean,
    onGoalsChange: (Int) -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PlayerAvatar(imageUri = player.imageUri, size = 44.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = player.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Nivel ${player.skillScore}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (!readOnly) {
                IconButton(
                    onClick = { if (goals > 0) onGoalsChange(goals - 1) },
                    enabled = goals > 0,
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Menos goles")
                }
            }
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = accentColor.copy(alpha = 0.25f),
            ) {
                Text(
                    text = "$goals",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
            if (!readOnly) {
                IconButton(onClick = { onGoalsChange(goals + 1) }) {
                    Icon(Icons.Default.Add, contentDescription = "Más goles")
                }
            }
        }
    }
}
