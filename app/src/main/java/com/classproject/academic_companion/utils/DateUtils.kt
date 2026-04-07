package com.classproject.academic_companion.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Date formatting utilities for attendance and notice timestamps.
 */
object DateUtils {

    fun formatDate(timestamp: Long, pattern: String = "dd MMM yyyy"): String {
        val formatter = SimpleDateFormat(pattern, Locale.getDefault())
        return formatter.format(Date(timestamp))
    }
}

