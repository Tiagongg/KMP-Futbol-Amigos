package com.example.myapplication.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent

object TournamentInvite {

    fun copyCodeToClipboard(context: Context, inviteCode: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Código de torneo", inviteCode))
    }

    fun buildShareMessage(tournamentName: String, inviteCode: String): String =
        "¡Sumate a «$tournamentName» en Amiguis!\n\n" +
            "Código de invitación: $inviteCode\n\n" +
            "1. Abrí la app Amiguis\n" +
            "2. Iniciá sesión o creá cuenta\n" +
            "3. Mis torneos → Unirme → pegá el código"

    fun shareInvite(context: Context, tournamentName: String, inviteCode: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, buildShareMessage(tournamentName, inviteCode))
        }
        context.startActivity(
            Intent.createChooser(intent, "Compartir invitación"),
        )
    }
}
