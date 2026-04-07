package com.classproject.academic_companion.firebase

import com.classproject.academic_companion.models.User
import com.classproject.academic_companion.utils.Constants
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Firestore-only helper for users collection operations.
 */
class FirestoreHelper(
    private val firestore: FirebaseFirestore = FirebaseManager.firestore
) {

    suspend fun saveUser(user: User) {
        firestore.collection(Constants.COLLECTION_USERS)
            .document(user.userId)
            .set(user)
            .await()
    }

    suspend fun getUser(userId: String): User? {
        val snapshot = firestore.collection(Constants.COLLECTION_USERS)
            .document(userId)
            .get()
            .await()
        return snapshot.toObject(User::class.java)
    }

    suspend fun updateLastLogin(userId: String) {
        firestore.collection(Constants.COLLECTION_USERS)
            .document(userId)
            .update("lastLogin", System.currentTimeMillis())
            .await()
    }
}
