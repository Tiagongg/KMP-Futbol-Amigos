package com.example.myapplication.data

import android.content.Context
import android.net.Uri
import androidx.core.net.toUri
import com.example.myapplication.model.Player
import com.google.firebase.FirebaseApp
import com.example.myapplication.model.SavedMatch
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata
import kotlinx.coroutines.tasks.await
import java.io.File

class PlayerPhotoStorage(context: Context) {

    private val appContext = context.applicationContext
    private val localPhotos = LocalPlayerPhotoStore(appContext)
    private val bucketCandidates: List<String> = buildBucketCandidates()

    suspend fun uploadPlayerPhotoIfNeeded(
        tournamentId: String,
        player: Player,
    ): Player {
        val uri = player.imageUri ?: return player
        if (isCloudUrl(uri)) return player

        val localUri = localPhotos.importPhoto(player.id, uri) ?: return player
        val downloadUrl = uploadToStorage(tournamentId, player.id, localUri)
        return player.copy(imageUri = downloadUrl)
    }

    suspend fun uploadAllPlayerPhotos(
        tournamentId: String,
        players: List<Player>,
        onPhotoError: ((Throwable) -> Unit)? = null,
    ): List<Player> = players.map { player ->
        runCatching { uploadPlayerPhotoIfNeeded(tournamentId, player) }
            .onFailure { onPhotoError?.invoke(it) }
            .getOrDefault(player)
    }

    fun syncMatchPhotosWithPlayers(
        savedMatches: List<SavedMatch>,
        players: List<Player>,
    ): List<SavedMatch> {
        val photoByPlayerId = players.mapNotNull { p ->
            p.imageUri?.takeIf { isCloudUrl(it) }?.let { p.id to it }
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

    private fun buildBucketCandidates(): List<String> {
        val options = FirebaseApp.getInstance().options
        val primary = options.storageBucket.orEmpty()
        val projectId = options.projectId.orEmpty()
        return listOf(
            primary,
            "$projectId.firebasestorage.app",
            "$projectId.appspot.com",
        ).filter { it.isNotBlank() }.distinct()
    }

    private suspend fun uploadToStorage(
        tournamentId: String,
        playerId: String,
        localUri: String,
    ): String {
        val file = resolveLocalFile(playerId, localUri)
        require(file.exists() && file.length() > 0L) {
            "No hay archivo de foto local para subir"
        }

        var lastError: Throwable? = null
        for (bucket in bucketCandidates) {
            runCatching {
                return uploadFileToBucket(
                    gsUrl = "gs://$bucket",
                    tournamentId = tournamentId,
                    playerId = playerId,
                    file = file,
                )
            }.onFailure { lastError = it }
        }
        throw lastError ?: IllegalStateException("No se pudo subir la foto a Storage")
    }

    private fun resolveLocalFile(playerId: String, localUri: String): File {
        val fromStore = localPhotos.photoFile(playerId)
        if (fromStore.exists()) return fromStore
        val uri = Uri.parse(localUri)
        if (uri.scheme == "file") {
            val path = uri.path ?: error("Ruta de imagen inválida")
            return File(path)
        }
        val dest = localPhotos.photoFile(playerId)
        appContext.contentResolver.openInputStream(uri).use { input ->
            requireNotNull(input) { "No se pudo leer la imagen" }
            dest.outputStream().use { output -> input.copyTo(output) }
        }
        return dest
    }

    private suspend fun uploadFileToBucket(
        gsUrl: String,
        tournamentId: String,
        playerId: String,
        file: File,
    ): String {
        val storage = FirebaseStorage.getInstance(gsUrl)
        val path = "tournaments/$tournamentId/players/$playerId.jpg"
        val ref = storage.reference.child(path)
        val metadata = StorageMetadata.Builder()
            .setContentType("image/jpeg")
            .build()

        val uploadTask = ref.putFile(file.toUri(), metadata)
        uploadTask.await()
        return uploadTask.continueWithTask { task ->
            if (!task.isSuccessful) {
                throw task.exception ?: IllegalStateException("Subida a Storage falló ($gsUrl)")
            }
            ref.downloadUrl
        }.await().toString()
    }

    companion object {
        fun isCloudUrl(uri: String): Boolean =
            uri.startsWith("https://") || uri.startsWith("http://")
    }
}
