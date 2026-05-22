package com.example.myapplication.data

import android.content.Context
import android.net.Uri
import androidx.core.net.toUri
import java.io.File

/**
 * Guarda fotos en el almacenamiento privado de la app.
 * Las URIs del selector de fotos de Android solo son válidas un rato;
 * al copiarlas acá se pueden mostrar siempre (lista, editar, subir a Storage).
 */
class LocalPlayerPhotoStore(private val context: Context) {

    private val photosDir: File
        get() = File(context.filesDir, PHOTOS_DIR).also { it.mkdirs() }

    fun photoFile(playerId: String): File = File(photosDir, "$playerId.jpg")

    fun localUriFor(playerId: String): String? {
        val file = photoFile(playerId)
        return if (file.exists()) file.toUri().toString() else null
    }

    /**
     * Devuelve una URI file:// propia de la app, o la URL de la nube sin cambios.
     * Si la fuente no es legible (p. ej. URI vieja del picker), devuelve null o la local existente.
     */
    fun importPhoto(playerId: String, sourceUri: String?): String? {
        if (sourceUri.isNullOrBlank()) return null
        if (PlayerPhotoStorage.isCloudUrl(sourceUri)) return sourceUri
        if (isAppLocalUri(sourceUri)) return sourceUri

        val dest = photoFile(playerId)
        return runCatching {
            context.contentResolver.openInputStream(Uri.parse(sourceUri)).use { input ->
                requireNotNull(input) { "No se pudo leer la imagen" }
                dest.outputStream().use { output -> input.copyTo(output) }
            }
            dest.toUri().toString()
        }.getOrElse {
            localUriFor(playerId)
        }
    }

    fun importAllPlayers(players: List<com.example.myapplication.model.Player>): List<com.example.myapplication.model.Player> =
        players.map { player ->
            val normalized = importPhoto(player.id, player.imageUri)
            if (normalized == player.imageUri) player else player.copy(imageUri = normalized)
        }

    companion object {
        private const val PHOTOS_DIR = "player_photos"

        fun isAppLocalUri(uri: String): Boolean {
            if (uri.startsWith("file://")) return true
            if (!uri.startsWith("content://")) return false
            return uri.contains("/player_photos/") ||
                uri.contains("com.example.myapplication")
        }
    }
}
