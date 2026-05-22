package com.example.myapplication.data

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.auth.FirebaseUser
import dev.gitlive.firebase.auth.auth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AuthRepository {

    private val firebaseAuth get() = Firebase.auth

    val currentUser: AuthSessionUser?
        get() = firebaseAuth.currentUser?.toSessionUser()

    val isEmailVerified: Boolean
        get() = currentUser?.isEmailVerified == true

    val authState: Flow<AuthSessionUser?> =
        firebaseAuth.authStateChanged.map { it?.toSessionUser() }

    suspend fun reloadUser() {
        firebaseAuth.currentUser?.reload()
    }

    suspend fun signIn(email: String, password: String) {
        firebaseAuth.signInWithEmailAndPassword(email.trim(), password)
        reloadUser()
    }

    suspend fun signUp(email: String, password: String) {
        firebaseAuth.createUserWithEmailAndPassword(email.trim(), password)
        sendEmailVerification()
    }

    suspend fun sendEmailVerification() {
        val user = firebaseAuth.currentUser ?: error("No hay sesión activa")
        user.sendEmailVerification()
    }

    suspend fun sendPasswordReset(email: String) {
        firebaseAuth.sendPasswordResetEmail(email.trim())
    }

    suspend fun signOut() {
        firebaseAuth.signOut()
    }

    private fun FirebaseUser.toSessionUser(): AuthSessionUser = AuthSessionUser(
        uid = uid,
        email = email.orEmpty(),
        isEmailVerified = isEmailVerified,
    )
}
