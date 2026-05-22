package com.example.myapplication.ui.screens

import com.example.myapplication.platform.AmiguisBackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.model.BalancedTeams
import com.example.myapplication.model.Player
import com.example.myapplication.model.TeamNames
import com.example.myapplication.ui.components.PlayerAvatar
import com.example.myapplication.ui.theme.TeamClaraColor
import com.example.myapplication.ui.theme.TeamOscuraColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamsScreen(
    teams: BalancedTeams,
    onBack: () -> Unit,
    onRebalance: () -> Unit,
    onSaveMatch: () -> Unit,
) {
    AmiguisBackHandler(onBack = onBack)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Oscura vs Clara") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = onSaveMatch) {
                        Icon(Icons.Default.Save, contentDescription = "Guardar partido")
                    }
                    IconButton(onClick = onRebalance) {
                        Icon(Icons.Default.Refresh, contentDescription = "Recalcular")
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                BalanceSummaryCard(teams = teams)
            }
            item {
                TeamSection(
                    title = TeamNames.OSCURA,
                    accentColor = TeamOscuraColor,
                    players = teams.teamOscura,
                    total = teams.totalOscura,
                )
            }
            item {
                TeamSection(
                    title = TeamNames.CLARA,
                    accentColor = TeamClaraColor,
                    players = teams.teamClara,
                    total = teams.totalClara,
                )
            }
        }
    }
}

@Composable
private fun BalanceSummaryCard(teams: BalancedTeams) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = teams.matchFormat.label,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                ScoreBadge(label = TeamNames.OSCURA, score = teams.totalOscura, color = TeamOscuraColor)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Δ",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        text = "${teams.difference}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        text = if (teams.difference == 0) "¡Perfecto!" else "diferencia",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
                ScoreBadge(label = TeamNames.CLARA, score = teams.totalClara, color = TeamClaraColor)
            }
        }
    }
}

@Composable
private fun ScoreBadge(label: String, score: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = color.copy(alpha = 0.25f),
        ) {
            Text(
                text = "$score",
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun TeamSection(
    title: String,
    accentColor: Color,
    players: List<Player>,
    total: Int,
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
                color = accentColor,
            )
            Surface(
                shape = MaterialTheme.shapes.small,
                color = accentColor.copy(alpha = 0.2f),
            ) {
                Text(
                    text = "Total: $total",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
        players.forEach { player ->
            TeamPlayerCard(player = player, accentColor = accentColor)
        }
    }
}

@Composable
private fun TeamPlayerCard(player: Player, accentColor: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PlayerAvatar(imageUri = player.imageUri, size = 48.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = player.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (player.description.isNotBlank()) {
                    Text(
                        text = player.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Surface(
                shape = MaterialTheme.shapes.small,
                color = accentColor.copy(alpha = 0.3f),
            ) {
                Text(
                    text = "${player.score}",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
