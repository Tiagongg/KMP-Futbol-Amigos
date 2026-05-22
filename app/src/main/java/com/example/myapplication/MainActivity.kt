package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.myapplication.platform.AndroidContextHolder
import com.example.myapplication.platform.PlatformContextHolder

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AndroidContextHolder.init(applicationContext)
        PlatformContextHolder.init(applicationContext)
        initializeAmiguisSdk()
        enableEdgeToEdge()
        setContent {
            AmiguisApp()
        }
    }
}
