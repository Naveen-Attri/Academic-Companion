package com.classproject.academic_companion.models

/**
 * Teacher profile details used for class control and analytics.
 */
data class Teacher(
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val employeeId: String = "",
    val department: String = ""
)
