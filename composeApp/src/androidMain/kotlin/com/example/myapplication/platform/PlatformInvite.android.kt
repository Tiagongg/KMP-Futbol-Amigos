package com.example.myapplication.platform

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import com.example.myapplication.util.buildTournamentShareMessage

actual fun copyInviteCodeToClipboard(inviteCode: String) {
    val context = PlatformContextHolder.requireContext()
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Código de torneo", inviteCode))
}

actual fun shareTournamentInvite(tournamentName: String, inviteCode: String) {
    val context = PlatformContextHolder.requireContext()
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, buildTournamentShareMessage(tournamentName, inviteCode))
    }
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(Intent.createChooser(intent, "Compartir invitación").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}
