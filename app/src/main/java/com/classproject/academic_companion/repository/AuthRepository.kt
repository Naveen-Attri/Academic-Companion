package com.classproject.academic_companion.repository

import com.classproject.academic_companion.firebase.FirebaseAuthHelper
import com.classproject.academic_companion.firebase.FirestoreHelper
import com.classproject.academic_companion.models.User

/**
 * Data gateway for authentication and user role lookups.
 */
class AuthRepository(
    private val authHelper: FirebaseAuthHelper = FirebaseAuthHelper(),
    private val firestoreHelper: FirestoreHelper = FirestoreHelper()
) {

    fun hasActiveSession(): Boolean = authHelper.getCurrentUserId() != null

    suspend fun signup(
        name: String,
        email: String,
        password: String,
        role: String
    ): String {
        val userId = authHelper.signUpWithEmail(email, password)
        val now = System.currentTimeMillis()
        val user = User(
            userId = userId,
            name = name,
            email = email,
            role = role,
            createdAt = now,
            lastLogin = now
        )
        firestoreHelper.saveUser(user)
        return user.role
    }

    suspend fun login(email: String, password: String): String {
        val userId = authHelper.loginWithEmail(email, password)
        val user = firestoreHelper.getUser(userId)
            ?: throw IllegalStateException("User profile missing. Please contact admin.")

        firestoreHelper.updateLastLogin(userId)
        return user.role
    }

    suspend fun getCurrentUserRole(): String {
        val userId = authHelper.getCurrentUserId()
            ?: throw IllegalStateException("No active session")
        val user = firestoreHelper.getUser(userId)
            ?: throw IllegalStateException("User profile missing. Please login again.")
        return user.role
    }

    suspend fun sendPasswordReset(email: String) {
        authHelper.sendPasswordReset(email)
    }

    fun logout() {
        authHelper.logout()
    }
}
