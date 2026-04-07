package com.classproject.academic_companion.models

/**
 * Weekly schedule structure for a class or student.
 */
data class Timetable(
    val id: String = "",
    val ownerId: String = "",
    val entries: List<ClassSession> = emptyList()
)

