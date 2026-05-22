package com.example.myapplication.data

object AuthErrors {

    fun message(error: Throwable): String {
        val text = error.message.orEmpty()
        return when {
            text.contains("ERROR_INVALID_EMAIL", ignoreCase = true) -> "El correo no es válido"
            text.contains("ERROR_WRONG_PASSWORD", ignoreCase = true) -> "Contraseña incorrecta"
            text.contains("ERROR_USER_NOT_FOUND", ignoreCase = true) -> "No hay cuenta con ese correo"
            text.contains("ERROR_EMAIL_ALREADY_IN_USE", ignoreCase = true) -> "Ese correo ya está registrado"
            text.contains("ERROR_WEAK_PASSWORD", ignoreCase = true) ->
                "La contraseña debe tener al menos 6 caracteres"
            text.contains("ERROR_TOO_MANY_REQUESTS", ignoreCase = true) ->
                "Demasiados intentos. Probá más tarde"
            text.contains("ERROR_INVALID_CREDENTIAL", ignoreCase = true) ->
                "Correo o contraseña incorrectos"
            text.contains("invalid-email", ignoreCase = true) -> "El correo no es válido"
            text.contains("wrong-password", ignoreCase = true) -> "Contraseña incorrecta"
            text.contains("user-not-found", ignoreCase = true) -> "No hay cuenta con ese correo"
            text.contains("email-already-in-use", ignoreCase = true) -> "Ese correo ya está registrado"
            text.contains("weak-password", ignoreCase = true) ->
                "La contraseña debe tener al menos 6 caracteres"
            else -> text.ifBlank { "Error de autenticación" }
        }
    }
}
