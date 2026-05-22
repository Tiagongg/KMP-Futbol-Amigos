package com.example.myapplication.platform

import androidx.compose.runtime.Composable

@Composable
actual fun AmiguisBackHandler(enabled: Boolean, onBack: () -> Unit) {
    // En iOS el gesto atrás del sistema se maneja desde la navegación nativa más adelante.
}
