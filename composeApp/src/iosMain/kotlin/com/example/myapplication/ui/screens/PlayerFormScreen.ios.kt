package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.model.Player
import com.example.myapplication.platform.AmiguisBackHandler
import com.example.myapplication.platform.randomUuid
import com.example.myapplication.util.formatPlayerName
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
actual fun PlayerFormScreen(
    existingPlayer: Player?,
    isNew: Boolean,
    onSave: suspend (Player) -> Boolean,
    onBack: () -> Unit,
) {
    val playerId = existingPlayer?.id ?: randomUuid()
    val scope = rememberCoroutineScope()
    var name by rememberSaveable { mutableStateOf(existingPlayer?.name ?: "") }
    var score by rememberSaveable { mutableIntStateOf(existingPlayer?.score ?: 5) }
    var description by rememberSaveable { mutableStateOf(existingPlayer?.description ?: "") }

    AmiguisBackHandler(onBack = onBack)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isNew) "Nuevo jugador" else "Editar jugador") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "Fotos de jugador: disponible en Android por ahora.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre") },
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descripción") },
                modifier = Modifier.fillMaxWidth(),
            )
            Text("Puntaje: $score (edición completa en Android)")
            Button(
                onClick = {
                    scope.launch {
                        val player = existingPlayer?.copy(
                            name = formatPlayerName(name),
                            score = score,
                            description = description.trim(),
                        ) ?: Player(
                            id = playerId,
                            name = formatPlayerName(name),
                            score = score,
                            description = description.trim(),
                        )
                        if (onSave(player)) onBack()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (isNew) "Agregar jugador" else "Guardar")
            }
        }
    }
}
