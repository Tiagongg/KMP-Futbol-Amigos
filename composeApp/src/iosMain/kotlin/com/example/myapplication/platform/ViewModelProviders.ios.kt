package com.example.myapplication.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.RepositoryProvider
import com.example.myapplication.initializeAmiguisSdk
import com.example.myapplication.ui.viewmodel.AuthViewModel
import com.example.myapplication.ui.viewmodel.AuthViewModelFactory
import com.example.myapplication.ui.viewmodel.TeamViewModel
import com.example.myapplication.ui.viewmodel.TeamViewModelFactory

@Composable
actual fun rememberAuthViewModel(): AuthViewModel {
    LaunchedEffect(Unit) { initializeAmiguisSdk() }
    return viewModel(
        factory = AuthViewModelFactory(
            RepositoryProvider.auth,
            RepositoryProvider.tournaments,
        ),
    )
}

@Composable
actual fun rememberTeamViewModel(): TeamViewModel {
    LaunchedEffect(Unit) { initializeAmiguisSdk() }
    return viewModel(
        factory = TeamViewModelFactory(
            RepositoryProvider.appData,
            RepositoryProvider.auth,
            RepositoryProvider.tournaments,
        ),
    )
}
