package com.example.myapplication.platform

actual fun mapAuthError(error: Throwable): String =
    error.message ?: "Error de autenticación"

actual fun mapCloudError(error: Throwable): String =
    error.message ?: "Error de sincronización"
