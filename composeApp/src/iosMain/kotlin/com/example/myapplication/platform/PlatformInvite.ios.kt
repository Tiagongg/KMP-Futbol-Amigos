package com.example.myapplication.platform

import com.example.myapplication.util.buildTournamentShareMessage
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIPasteboard

actual fun copyInviteCodeToClipboard(inviteCode: String) {
    UIPasteboard.generalPasteboard.string = inviteCode
}

actual fun shareTournamentInvite(tournamentName: String, inviteCode: String) {
    val message = buildTournamentShareMessage(tournamentName, inviteCode)
    val controller = UIActivityViewController(
        activityItems = listOf(message),
        applicationActivities = null,
    )
    val root = UIApplication.sharedApplication.keyWindow?.rootViewController
    root?.presentViewController(controller, animated = true, completion = null)
}
