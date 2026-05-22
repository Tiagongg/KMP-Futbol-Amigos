package com.example.myapplication.data

import com.example.myapplication.model.Player
import com.example.myapplication.model.SavedMatch

internal interface PlayerPhotoHandler {
    fun importAllPlayers(players: List<Player>): List<Player>
    suspend fun uploadAllPlayerPhotos(
        tournamentId: String,
        players: List<Player>,
        onPhotoError: ((Throwable) -> Unit)?,
    ): List<Player>
    fun syncMatchPhotosWithPlayers(
        savedMatches: List<SavedMatch>,
        players: List<Player>,
    ): List<SavedMatch>

    companion object {
        fun isCloudUrl(uri: String): Boolean =
            uri.startsWith("https://") || uri.startsWith("http://")
    }
}

internal expect fun createPlayerPhotoHandler(): PlayerPhotoHandler
