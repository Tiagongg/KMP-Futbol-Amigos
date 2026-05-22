package com.example.myapplication

import com.example.myapplication.data.AppDataRepository
import com.example.myapplication.data.AuthRepository
import com.example.myapplication.data.TournamentRepository
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.initialize

actual fun initializeAmiguisSdk() {
    Firebase.initialize()
    if (RepositoryProvider.isReady) return
    RepositoryProvider.install(
        authRepository = AuthRepository(),
        tournamentRepository = TournamentRepository(),
        appDataRepository = AppDataRepository(),
    )
}
