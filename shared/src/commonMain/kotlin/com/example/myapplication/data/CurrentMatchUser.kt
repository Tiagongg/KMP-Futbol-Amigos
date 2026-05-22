package com.example.myapplication.data

import com.example.myapplication.model.MatchUserInfo

suspend fun resolveCurrentMatchUser(
    authRepository: AuthRepository,
    tournamentRepository: TournamentRepository,
): MatchUserInfo {
    val user = authRepository.currentUser ?: return MatchUserInfo()
    val profile = runCatching { tournamentRepository.loadUserProfile() }.getOrNull()
    return MatchUserInfo(
        userId = user.uid,
        email = user.email.orEmpty(),
        displayName = profile?.displayName?.takeIf { it.isNotBlank() }
            ?: user.email.orEmpty().substringBefore("@"),
    )
}
