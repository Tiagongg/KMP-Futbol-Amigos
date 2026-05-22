package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.myapplication.data.AppDataRepository
import com.example.myapplication.data.AuthRepository
import com.example.myapplication.data.TournamentRepository

class TeamViewModelFactory(
    private val repository: AppDataRepository,
    private val auth: AuthRepository,
    private val tournament: TournamentRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TeamViewModel::class.java)) {
            return TeamViewModel(repository, auth, tournament) as T
        }
        throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}
