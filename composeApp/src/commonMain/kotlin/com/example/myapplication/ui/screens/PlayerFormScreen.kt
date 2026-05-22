package com.example.myapplication.ui.screens

import androidx.compose.runtime.Composable
import com.example.myapplication.model.Player

@Composable
expect fun PlayerFormScreen(
    existingPlayer: Player?,
    isNew: Boolean,
    onSave: suspend (Player) -> Boolean,
    onBack: () -> Unit,
)
