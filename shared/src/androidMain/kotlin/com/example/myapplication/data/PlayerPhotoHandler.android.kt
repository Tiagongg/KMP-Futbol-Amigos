package com.example.myapplication.data

import com.example.myapplication.model.Player
import com.example.myapplication.model.SavedMatch
import com.example.myapplication.platform.AndroidContextHolder

private class AndroidPlayerPhotoHandler : PlayerPhotoHandler {
    private val storage = PlayerPhotoStorage(AndroidContextHolder.requireContext())

    override fun importAllPlayers(players: List<Player>): List<Player> {
        val local = LocalPlayerPhotoStore(AndroidContextHolder.requireContext())
        return local.importAllPlayers(players)
    }

    override suspend fun uploadAllPlayerPhotos(
        tournamentId: String,
        players: List<Player>,
        onPhotoError: ((Throwable) -> Unit)?,
    ): List<Player> = storage.uploadAllPlayerPhotos(tournamentId, players, onPhotoError)

    override fun syncMatchPhotosWithPlayers(
        savedMatches: List<SavedMatch>,
        players: List<Player>,
    ): List<SavedMatch> = storage.syncMatchPhotosWithPlayers(savedMatches, players)
}

internal actual fun createPlayerPhotoHandler(): PlayerPhotoHandler = AndroidPlayerPhotoHandler()
