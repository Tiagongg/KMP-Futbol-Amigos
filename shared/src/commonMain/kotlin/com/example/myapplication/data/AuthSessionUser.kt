package com.example.myapplication.data

data class AuthSessionUser(
    val uid: String,
    val email: String,
    val isEmailVerified: Boolean,
)
