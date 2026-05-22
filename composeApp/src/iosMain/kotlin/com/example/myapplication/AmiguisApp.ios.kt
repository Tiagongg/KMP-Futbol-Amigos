package com.example.myapplication

import androidx.compose.runtime.Composable
import com.example.myapplication.navigation.RootNavigation
import com.example.myapplication.ui.theme.MyApplicationTheme

@Composable
actual fun AmiguisApp() {
    MyApplicationTheme {
        RootNavigation()
    }
}
