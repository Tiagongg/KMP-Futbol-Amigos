package com.example.myapplication.model

data class TournamentInfo(
    val id: String,
    val name: String,
    val inviteCode: String,
    val isActive: Boolean = false,
)
