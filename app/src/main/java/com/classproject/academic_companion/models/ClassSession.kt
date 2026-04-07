package com.classproject.academic_companion.models

/**
 * Single class slot with timing and classroom metadata.
 */
data class ClassSession(
    val id: String = "",
    val subjectId: String = "",
    val dayOfWeek: String = "",
    val startTime: String = "",
    val endTime: String = "",
    val room: String = ""
)

