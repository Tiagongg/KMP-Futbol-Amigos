package com.example.myapplication.platform

expect fun copyInviteCodeToClipboard(inviteCode: String)

expect fun shareTournamentInvite(tournamentName: String, inviteCode: String)
