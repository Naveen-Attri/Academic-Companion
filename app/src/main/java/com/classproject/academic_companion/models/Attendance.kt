package com.classproject.academic_companion.models

/**
 * Attendance record for a student in a class session.
 */
data class Attendance(
    val id: String = "",
    val studentId: String = "",
    val subjectId: String = "",
    val sessionId: String = "",
    val status: String = "",
    val timestamp: Long = 0L
)

