package com.example.myapplication.data

import com.example.myapplication.model.UserProfile
import kotlinx.serialization.Serializable

/** Formato en Firestore: campos pueden venir ausentes o en `null`. */
@Serializable
internal data class UserProfileDocument(
    val email: String? = null,
    val displayName: String? = null,
    val activeTournamentId: String? = null,
    val tournamentIds: List<String?>? = null,
) {
    fun toUserProfile(fallbackEmail: String): UserProfile = UserProfile(
        email = email.orEmpty().ifBlank { fallbackEmail },
        displayName = displayName.orEmpty(),
        activeTournamentId = activeTournamentId,
        tournamentIds = tournamentIds.orEmpty().filterNotNull().filter { it.isNotBlank() },
    )
}
