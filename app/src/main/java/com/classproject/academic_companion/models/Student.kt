package com.classproject.academic_companion.models

/**
 * Student profile details used across dashboard and attendance modules.
 */
data class Student(
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val enrollmentNo: String = "",
    val semester: Int = 0,
    val section: String = ""
)
