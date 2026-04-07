package com.classproject.academic_companion.models

/**
 * Announcement item shown to students and teachers.
 */
data class Notice(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    val postedBy: String = "",
    val postedAt: Long = 0L
)

