package com.example.myapplication.platform

expect fun mapAuthError(error: Throwable): String

expect fun mapCloudError(error: Throwable): String
