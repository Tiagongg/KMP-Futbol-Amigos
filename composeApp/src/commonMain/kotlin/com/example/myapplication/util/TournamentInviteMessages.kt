package com.example.myapplication.util

fun buildTournamentShareMessage(tournamentName: String, inviteCode: String): String =
    "¡Sumate a «$tournamentName» en Amiguis!\n\n" +
        "Código de invitación: $inviteCode\n\n" +
        "1. Abrí la app Amiguis\n" +
        "2. Iniciá sesión o creá cuenta\n" +
        "3. Mis torneos → Unirme → pegá el código"
