package com.example.myapplication

import com.example.myapplication.data.AppDataRepository
import com.example.myapplication.data.AuthRepository
import com.example.myapplication.data.TournamentRepository

object RepositoryProvider {
    lateinit var auth: AuthRepository
        private set
    lateinit var tournaments: TournamentRepository
        private set
    lateinit var appData: AppDataRepository
        private set

    val isReady: Boolean
        get() = this::auth.isInitialized && this::tournaments.isInitialized && this::appData.isInitialized

    fun install(
        authRepository: AuthRepository,
        tournamentRepository: TournamentRepository,
        appDataRepository: AppDataRepository,
    ) {
        auth = authRepository
        tournaments = tournamentRepository
        appData = appDataRepository
    }
}

expect fun initializeAmiguisSdk()
