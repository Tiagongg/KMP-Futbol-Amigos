package com.example.myapplication.util

fun formatPlayerName(raw: String): String {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return trimmed
    return trimmed.replaceFirstChar { it.uppercase() }
}
