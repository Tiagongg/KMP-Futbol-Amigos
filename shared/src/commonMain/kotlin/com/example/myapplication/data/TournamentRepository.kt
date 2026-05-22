package com.example.myapplication.data

import com.example.myapplication.model.TournamentInfo
import com.example.myapplication.model.UserProfile
import com.example.myapplication.platform.currentTimeMillis
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.auth.auth
import dev.gitlive.firebase.firestore.FieldValue
import dev.gitlive.firebase.firestore.firestore
import kotlin.random.Random

class TournamentRepository {

    private val firestore get() = Firebase.firestore
    private val auth get() = Firebase.auth

    private fun requireUid(): String =
        auth.currentUser?.uid ?: error("Tenés que iniciar sesión")

    suspend fun loadUserProfile(): UserProfile {
        val uid = requireUid()
        val snap = userDocument(uid).get()
        if (!snap.exists) {
            val profile = defaultProfile(uid)
            userDocument(uid).set(profileToMap(profile))
            return profile
        }
        return snap.toUserProfile()
    }

    suspend fun updateDisplayName(name: String) {
        val uid = requireUid()
        userDocument(uid).set(
            mapOf(FIELD_DISPLAY_NAME to name.trim()),
            merge = true,
        )
    }

    suspend fun listMyTournaments(): List<TournamentInfo> {
        val profile = loadUserProfile()
        val activeId = profile.activeTournamentId
        return profile.tournamentIds.mapNotNull { id ->
            val snap = tournamentDocument(id).get()
            if (!snap.exists) return@mapNotNull null
            TournamentInfo(
                id = id,
                name = snap.stringField(FIELD_NAME) ?: id,
                inviteCode = snap.stringField(FIELD_INVITE_CODE).orEmpty(),
                isActive = id == activeId,
            )
        }
    }

    suspend fun createTournament(name: String): TournamentInfo {
        val uid = requireUid()
        val trimmed = name.trim()
        require(trimmed.isNotBlank()) { "El nombre del torneo no puede estar vacío" }

        val tournamentId = buildTournamentId(trimmed)
        val inviteCode = generateInviteCode()

        val tournamentData = mapOf(
            FIELD_NAME to trimmed,
            FIELD_INVITE_CODE to inviteCode,
            FIELD_CREATED_BY to uid,
            FIELD_CREATED_AT to currentTimeMillis(),
        )

        val batch = firestore.batch()
        batch.set(tournamentDocument(tournamentId), tournamentData)
        batch.set(
            memberDocument(tournamentId, uid),
            mapOf(
                FIELD_ROLE to ROLE_ADMIN,
                FIELD_JOINED_AT to currentTimeMillis(),
            ),
        )
        batch.set(
            inviteCodeDocument(inviteCode),
            mapOf(
                FIELD_TOURNAMENT_ID to tournamentId,
                FIELD_NAME to trimmed,
            ),
        )
        batch.commit()
        addTournamentToUser(uid, tournamentId, setActive = true)

        return TournamentInfo(
            id = tournamentId,
            name = trimmed,
            inviteCode = inviteCode,
            isActive = true,
        )
    }

    suspend fun joinByInviteCode(rawCode: String): TournamentInfo {
        val uid = requireUid()
        val code = rawCode.trim().uppercase().replace(" ", "")
        require(code.length >= 4) { "Código de invitación inválido" }

        val lookup = inviteCodeDocument(code).get()
        val tournamentId = lookup.stringField(FIELD_TOURNAMENT_ID)
            ?: tournamentByInviteQuery(code)
            ?: throw IllegalArgumentException("No existe un torneo con ese código")

        val tournamentName = lookup.stringField(FIELD_NAME)
            ?: tournamentDocument(tournamentId).get()
                .takeIf { it.exists }
                ?.stringField(FIELD_NAME)
            ?: tournamentId

        memberDocument(tournamentId, uid).set(
            mapOf(
                FIELD_ROLE to ROLE_MEMBER,
                FIELD_JOINED_AT to currentTimeMillis(),
            ),
            merge = true,
        )
        addTournamentToUser(uid, tournamentId, setActive = true)

        return TournamentInfo(
            id = tournamentId,
            name = tournamentName,
            inviteCode = code,
            isActive = true,
        )
    }

    suspend fun setActiveTournament(tournamentId: String) {
        val uid = requireUid()
        val profile = loadUserProfile()
        require(tournamentId in profile.tournamentIds) {
            "No pertenecés a ese torneo"
        }
        userDocument(uid).set(
            mapOf(FIELD_ACTIVE_TOURNAMENT_ID to tournamentId),
            merge = true,
        )
    }

    suspend fun getActiveTournamentId(): String? = loadUserProfile().activeTournamentId

    private suspend fun addTournamentToUser(uid: String, tournamentId: String, setActive: Boolean) {
        val updates = mutableMapOf<String, Any>(
            FIELD_TOURNAMENT_IDS to FieldValue.arrayUnion(tournamentId),
        )
        if (setActive) {
            updates[FIELD_ACTIVE_TOURNAMENT_ID] = tournamentId
        }
        userDocument(uid).set(updates, merge = true)
    }

    private suspend fun tournamentByInviteQuery(code: String): String? {
        val result = firestore.collection(COLLECTION_TOURNAMENTS)
            .where { FIELD_INVITE_CODE equalTo code }
            .limit(1)
            .get()
        return result.documents.firstOrNull()?.id
    }

    private fun defaultProfile(uid: String): UserProfile {
        val email = auth.currentUser?.email.orEmpty()
        return UserProfile(email = email, displayName = email.substringBefore("@"))
    }

    private fun dev.gitlive.firebase.firestore.DocumentSnapshot.toUserProfile(): UserProfile {
        val fallbackEmail = auth.currentUser?.email.orEmpty()
        val fromDoc = runCatching { data<UserProfileDocument>() }.getOrNull()
        if (fromDoc != null) {
            return fromDoc.toUserProfile(fallbackEmail)
        }
        return UserProfile(
            email = stringField(FIELD_EMAIL) ?: fallbackEmail,
            displayName = stringField(FIELD_DISPLAY_NAME).orEmpty(),
            activeTournamentId = stringField(FIELD_ACTIVE_TOURNAMENT_ID),
            tournamentIds = stringListField(FIELD_TOURNAMENT_IDS),
        )
    }

    private fun profileToMap(profile: UserProfile): Map<String, Any?> = mapOf(
        FIELD_EMAIL to profile.email,
        FIELD_DISPLAY_NAME to profile.displayName,
        FIELD_ACTIVE_TOURNAMENT_ID to profile.activeTournamentId,
        FIELD_TOURNAMENT_IDS to profile.tournamentIds,
        FIELD_CREATED_AT to currentTimeMillis(),
    )

    private fun buildTournamentId(name: String): String {
        val slug = name.lowercase()
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .take(24)
        val suffix = Random.nextInt(1000, 9999)
        return if (slug.isBlank()) "torneo-$suffix" else "$slug-$suffix"
    }

    private fun generateInviteCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return (1..6).map { chars.random() }.joinToString("")
    }

    private fun userDocument(uid: String) =
        firestore.collection(COLLECTION_USERS).document(uid)

    private fun tournamentDocument(id: String) =
        firestore.collection(COLLECTION_TOURNAMENTS).document(id)

    private fun memberDocument(tournamentId: String, uid: String) =
        tournamentDocument(tournamentId).collection(COLLECTION_MEMBERS).document(uid)

    private fun inviteCodeDocument(code: String) =
        firestore.collection(COLLECTION_INVITE_CODES).document(code)

    companion object {
        const val LEGACY_TOURNAMENT_ID = "futbol-amigos-2026"
        const val LEGACY_INVITE_CODE = "AMIG2026"

        private const val COLLECTION_USERS = "users"
        private const val COLLECTION_TOURNAMENTS = "tournaments"
        private const val COLLECTION_MEMBERS = "members"
        private const val COLLECTION_INVITE_CODES = "inviteCodes"

        private const val FIELD_EMAIL = "email"
        private const val FIELD_DISPLAY_NAME = "displayName"
        private const val FIELD_ACTIVE_TOURNAMENT_ID = "activeTournamentId"
        private const val FIELD_TOURNAMENT_IDS = "tournamentIds"
        private const val FIELD_CREATED_AT = "createdAt"
        private const val FIELD_NAME = "name"
        private const val FIELD_INVITE_CODE = "inviteCode"
        private const val FIELD_CREATED_BY = "createdBy"
        private const val FIELD_TOURNAMENT_ID = "tournamentId"
        private const val FIELD_ROLE = "role"
        private const val FIELD_JOINED_AT = "joinedAt"

        private const val ROLE_ADMIN = "admin"
        private const val ROLE_MEMBER = "member"
    }
}
