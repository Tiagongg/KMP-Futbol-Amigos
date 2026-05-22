package com.example.myapplication.platform

import androidx.compose.runtime.Composable
import com.example.myapplication.ui.viewmodel.AuthViewModel
import com.example.myapplication.ui.viewmodel.TeamViewModel

@Composable
expect fun rememberAuthViewModel(): AuthViewModel

@Composable
expect fun rememberTeamViewModel(): TeamViewModel
