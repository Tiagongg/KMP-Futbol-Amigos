package com.example.myapplication

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.example.myapplication.navigation.RootNavigation
import com.example.myapplication.platform.PlatformContextHolder
import com.example.myapplication.ui.theme.MyApplicationThemeAndroid

@Composable
actual fun AmiguisApp() {
    val context = LocalContext.current
    LaunchedEffect(context) {
        PlatformContextHolder.init(context)
    }
    MyApplicationThemeAndroid {
        RootNavigation()
    }
}
