package com.example.myapplication.platform

import android.content.Context

object AndroidContextHolder {
    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun requireContext(): Context =
        appContext ?: error("AndroidContextHolder no inicializado")
}
