package com.example.myapplication.data

object CloudSyncErrors {

    fun message(error: Throwable): String {
        val text = error.message.orEmpty()
        return when {
            text.contains("PERMISSION_DENIED", ignoreCase = true) ->
                "Sin permiso en Firestore. Publicá firestore.rules, activá Email/Password " +
                    "y unite a un torneo desde Mis torneos."
            text.contains("object does not exist", ignoreCase = true) ->
                "Storage: el archivo no se subió. En Firebase → Storage → Empezar (crear bucket) " +
                    "y publicá storage.rules. Volvé a guardar la foto."
            text.contains("bucket", ignoreCase = true) ->
                "Firebase Storage no está activo. En la consola: Storage → Empezar, luego publicá storage.rules."
            text.contains("not authorized", ignoreCase = true) ->
                "Storage bloqueó la subida. Publicá storage.rules en Storage → Reglas."
            else -> text.ifBlank { "Error al sincronizar con la nube" }
        }
    }
}
