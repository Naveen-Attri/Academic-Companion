package com.classproject.academic_companion.utils

/**
 * QR helper placeholders for attendance check-in flows.
 */
object QRCodeUtils {

    fun buildAttendancePayload(sessionId: String, studentId: String): String {
        // TODO: Replace with encrypted/signed payload generation.
        return "$sessionId|$studentId"
    }
}

