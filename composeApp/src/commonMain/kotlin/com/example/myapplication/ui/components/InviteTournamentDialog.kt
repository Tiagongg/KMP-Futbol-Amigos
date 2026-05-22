package com.example.myapplication.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.myapplication.platform.copyInviteCodeToClipboard
import com.example.myapplication.platform.shareTournamentInvite

@Composable
fun InviteTournamentDialog(
    tournamentName: String,
    inviteCode: String,
    onDismiss: () -> Unit,
    onCopied: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Invitar al grupo") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = tournamentName,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = inviteCode,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                )
                Text(
                    text = "Compartí este código por WhatsApp u otra app. " +
                        "Quien se una debe crear cuenta e ingresar el código en «Unirme».",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { shareTournamentInvite(tournamentName, inviteCode) },
            ) {
                Text("Compartir")
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    copyInviteCodeToClipboard(inviteCode)
                    onCopied()
                    onDismiss()
                },
            ) {
                Text("Copiar código")
            }
        },
    )
}
