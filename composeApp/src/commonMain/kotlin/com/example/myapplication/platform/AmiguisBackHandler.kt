package com.example.myapplication.platform

import androidx.compose.runtime.Composable

@Composable
expect fun AmiguisBackHandler(enabled: Boolean = true, onBack: () -> Unit)
