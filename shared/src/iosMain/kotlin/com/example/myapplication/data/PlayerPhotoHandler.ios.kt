package com.example.myapplication.data

import com.example.myapplication.model.Player
import com.example.myapplication.model.SavedMatch
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.storage.Data
import dev.gitlive.firebase.storage.storage
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.dataWithContentsOfURL

private class IosPlayerPhotoHandler : PlayerPhotoHandler {

    override fun importAllPlayers(players: List<Player>): List<Player> = players

    override suspend fun uploadAllPlayerPhotos(
        tournamentId: String,
        players: List<Player>,
        onPhotoError: ((Throwable) -> Unit)?,
    ): List<Player> = players.map { player ->
        runCatching { uploadPlayerPhotoIfNeeded(tournamentId, player) }
            .onFailure { onPhotoError?.invoke(it) }
            .getOrDefault(player)
    }

    override fun syncMatchPhotosWithPlayers(
        savedMatches: List<SavedMatch>,
        players: List<Player>,
    ): List<SavedMatch> {
        val photoByPlayerId = players.mapNotNull { p ->
            p.imageUri?.takeIf { PlayerPhotoHandler.isCloudUrl(it) }?.let { p.id to it }
        }.toMap()
        return savedMatches.map { match ->
            match.copy(
                roster = match.roster.map { entry ->
                    val cloudUrl = photoByPlayerId[entry.playerId]
                    if (cloudUrl != null) entry.copy(imageUri = cloudUrl) else entry
                },
            )
        }
    }

    private suspend fun uploadPlayerPhotoIfNeeded(tournamentId: String, player: Player): Player {
        val uri = player.imageUri ?: return player
        if (PlayerPhotoHandler.isCloudUrl(uri)) return player
        val fileUrl = NSURL.URLWithString(uri) ?: return player
        val data: NSData = NSData.dataWithContentsOfURL(fileUrl) ?: return player
        val ref = Firebase.storage.reference.child("tournaments/$tournamentId/players/${player.id}.jpg")
        ref.putData(Data(data))
        val downloadUrl = ref.getDownloadUrl()
        return player.copy(imageUri = downloadUrl)
    }
}

internal actual fun createPlayerPhotoHandler(): PlayerPhotoHandler = IosPlayerPhotoHandler()
