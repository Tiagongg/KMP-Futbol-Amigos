package com.example.myapplication.platform

import com.example.myapplication.data.AuthErrors
import com.example.myapplication.data.CloudSyncErrors

actual fun mapAuthError(error: Throwable): String = AuthErrors.message(error)

actual fun mapCloudError(error: Throwable): String = CloudSyncErrors.message(error)
