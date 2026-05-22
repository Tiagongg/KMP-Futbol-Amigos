package com.example.myapplication.model

import kotlinx.serialization.Serializable

@Serializable
data class MatchUserInfo(
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
) {
    fun hasData(): Boolean = userId.isNotBlank() || email.isNotBlank() || displayName.isNotBlank()

    fun shortName(): String = displayName.ifBlank {
        email.substringBefore("@").ifBlank { "Usuario" }
    }

    fun fullLabel(): String = when {
        email.isNotBlank() && displayName.isNotBlank() && !displayName.equals(email, ignoreCase = true) ->
            "${shortName()} · $email"
        email.isNotBlank() -> email
        displayName.isNotBlank() -> displayName
        else -> "Sin registrar"
    }
}
