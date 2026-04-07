package com.classproject.academic_companion.firebase

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

/**
 * Authentication-only Firebase helper. No UI logic should live here.
 */
class FirebaseAuthHelper(
    private val auth: FirebaseAuth = FirebaseManager.auth
) {

    fun getCurrentUserId(): String? = auth.currentUser?.uid

    suspend fun signUpWithEmail(email: String, password: String): String {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        return result.user?.uid ?: error("User creation returned null user")
    }

    suspend fun loginWithEmail(email: String, password: String): String {
        val result = auth.signInWithEmailAndPassword(email, password).await()
        return result.user?.uid ?: error("Login returned null user")
    }

    suspend fun sendPasswordReset(email: String) {
        auth.sendPasswordResetEmail(email).await()
    }

    fun logout() {
        auth.signOut()
    }
}

