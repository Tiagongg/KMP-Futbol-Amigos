package com.example.myapplication.data

import dev.gitlive.firebase.firestore.DocumentSnapshot

internal fun DocumentSnapshot.stringField(field: String): String? =
    runCatching { get<String?>(field) }.getOrNull()

internal fun DocumentSnapshot.stringListField(field: String): List<String> =
    runCatching { get<List<String?>>(field) }
        .getOrDefault(emptyList())
        .filterNotNull()
        .filter { it.isNotBlank() }
