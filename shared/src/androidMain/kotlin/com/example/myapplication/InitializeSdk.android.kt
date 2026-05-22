package com.example.myapplication

import com.example.myapplication.data.AppDataRepository
import com.example.myapplication.data.AuthRepository
import com.example.myapplication.data.TournamentRepository

actual fun initializeAmiguisSdk() {
    if (RepositoryProvider.isReady) return
    RepositoryProvider.install(
        authRepository = AuthRepository(),
        tournamentRepository = TournamentRepository(),
        appDataRepository = AppDataRepository(),
    )
}
