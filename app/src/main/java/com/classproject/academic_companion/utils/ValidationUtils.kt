package com.classproject.academic_companion.utils

import android.util.Patterns

/**
 * Input validation helpers for auth forms.
 */
object ValidationUtils {

    fun isValidEmail(email: String): Boolean =
        email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()

    fun isValidPassword(password: String): Boolean = password.length >= 6

    fun isValidName(name: String): Boolean = name.trim().length >= 2

    fun doPasswordsMatch(password: String, confirmPassword: String): Boolean =
        password == confirmPassword
}
