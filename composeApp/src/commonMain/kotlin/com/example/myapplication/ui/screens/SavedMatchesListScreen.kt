package com.example.myapplication.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication.model.SavedMatch
import com.example.myapplication.model.TeamNames
import com.example.myapplication.ui.components.CloudSyncBanner
import com.example.myapplication.ui.components.MatchUserAuditLine
import com.example.myapplication.util.formatMatchDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedMatchesListScreen(
    matches: List<SavedMatch>,
    tournamentId: String,
    finalizedCount: Int,
    onBack: () -> Unit,
    onOpenMatch: (String) -> Unit,
    onDeleteMatch: (String) -> Unit,
    onOpenTopScorers: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Partidos") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = onOpenTopScorers) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = "Goleadores")
                    }
                },
            )
        },
    ) { padding ->
        if (matches.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.SportsSoccer,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Todavía no hay partidos guardados.\nArmá equipos y tocá «Guardar partido».",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    CloudSyncBanner(
                        tournamentId = tournamentId,
                        detail = "Historial compartido: ${matches.size} partidos · $finalizedCount finalizados (cuentan en goleadores).",
                    )
                }
                items(matches, key = { it.id }) { match ->
                    SavedMatchCard(
                        match = match,
                        onClick = { onOpenMatch(match.id) },
                        onDelete = if (!match.isFinalized) {
                            { onDeleteMatch(match.id) }
                        } else null,
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedMatchCard(
    match: SavedMatch,
    onClick: () -> Unit,
    onDelete: (() -> Unit)?,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (match.isFinalized) {
                MaterialTheme.colorScheme.surfaceContainerHighest
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            },
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (match.isFinalized) {
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = null,
                            modifier = Modifier.padding(bottom = 2.dp),
                        )
                    }
                    Text(
                        text = formatMatchDate(match.createdAtMillis),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Text(
                    text = buildString {
                        append(match.matchFormat.label)
                        if (match.isFinalized) append(" · Finalizado")
                        else append(" · En curso")
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "${TeamNames.OSCURA} ${match.totalGoalsOscura()} - ${match.totalGoalsClara()} ${TeamNames.CLARA}",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(top = 4.dp),
                )
                MatchUserAuditLine(label = "Creado por", user = match.createdBy)
                match.finalizedBy?.let { closer ->
                    MatchUserAuditLine(label = "Cerrado por", user = closer)
                }
            }
            if (onDelete != null) {
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Eliminar partido",
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}
