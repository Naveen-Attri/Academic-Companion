package com.classproject.academic_companion.models

/**
 * Firestore user profile used for role-based navigation after authentication.
 */
data class User(
    var userId: String = "",
    var name: String = "",
    var email: String = "",
    var role: String = "",
    var createdAt: Long = 0L,
    var lastLogin: Long? = null
)
