package com.example.myapplication.ui.screens

import android.net.Uri
import com.example.myapplication.platform.AmiguisBackHandler
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.example.myapplication.data.LocalPlayerPhotoStore
import com.example.myapplication.data.PlayerPhotoStorage
import com.example.myapplication.platform.randomUuid
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.model.Player
import com.example.myapplication.ui.components.PlayerAvatar
import com.example.myapplication.util.formatPlayerName

@OptIn(ExperimentalMaterial3Api::class)
@Composable
actual fun PlayerFormScreen(
    existingPlayer: Player?,
    isNew: Boolean,
    onSave: suspend (Player) -> Boolean,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val photoStore = remember { LocalPlayerPhotoStore(context) }
    val playerId = remember(existingPlayer?.id) {
        existingPlayer?.id ?: randomUuid()
    }
    val scope = rememberCoroutineScope()
    var name by rememberSaveable { mutableStateOf(existingPlayer?.name ?: "") }
    var score by rememberSaveable { mutableIntStateOf(existingPlayer?.score ?: 5) }
    var description by rememberSaveable { mutableStateOf(existingPlayer?.description ?: "") }
    var imageUri by rememberSaveable { mutableStateOf(existingPlayer?.imageUri) }
    var nameError by rememberSaveable { mutableStateOf(false) }
    var isSaving by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(existingPlayer?.imageUri) {
        val stored = existingPlayer?.imageUri ?: return@LaunchedEffect
        if (PlayerPhotoStorage.isCloudUrl(stored) || LocalPlayerPhotoStore.isAppLocalUri(stored)) return@LaunchedEffect
        val local = withContext(Dispatchers.IO) {
            photoStore.importPhoto(playerId, stored)
        }
        if (local != null) imageUri = local
    }

    AmiguisBackHandler(onBack = onBack)

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        uri ?: return@rememberLauncherForActivityResult
        scope.launch {
            imageUri = withContext(Dispatchers.IO) {
                photoStore.importPhoto(playerId, uri.toString())
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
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
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable {
                    photoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                    )
                },
            ) {
                PlayerAvatar(imageUri = imageUri, size = 120.dp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Tocá para elegir foto",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Icon(
                    imageVector = Icons.Default.PhotoCamera,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
            }

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    nameError = false
                },
                label = { Text("Nombre") },
                singleLine = true,
                isError = nameError,
                supportingText = if (nameError) {
                    { Text("El nombre es obligatorio") }
                } else null,
                modifier = Modifier.fillMaxWidth(),
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Puntaje: $score",
                    style = MaterialTheme.typography.titleMedium,
                )
                Slider(
                    value = score.toFloat(),
                    onValueChange = { score = it.toInt() },
                    valueRange = 1f..10f,
                    steps = 8,
                )
                Text(
                    text = "1 = principiante · 10 = experto",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descripción breve") },
                placeholder = { Text("Ej: zurdo, buen pase, arquero…") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth(),
            )

            Button(
                onClick = {
                    if (name.isBlank()) {
                        nameError = true
                        return@Button
                    }
                    val formattedName = formatPlayerName(name)
                    val player = if (existingPlayer != null) {
                        existingPlayer.copy(
                            name = formattedName,
                            score = score,
                            description = description.trim(),
                            imageUri = imageUri,
                        )
                    } else {
                        Player(
                            id = playerId,
                            name = formattedName,
                            score = score,
                            description = description.trim(),
                            imageUri = imageUri,
                        )
                    }
                    scope.launch {
                        isSaving = true
                        val ok = onSave(player)
                        isSaving = false
                        if (ok) {
                            onBack()
                        } else {
                            snackbarHostState.showSnackbar(
                                "No se pudo sincronizar. Revisá Firestore y Storage en Firebase.",
                            )
                        }
                    }
                },
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    when {
                        isSaving -> "Subiendo a la nube…"
                        isNew -> "Agregar jugador"
                        else -> "Guardar cambios"
                    },
                )
            }
        }
    }
}
