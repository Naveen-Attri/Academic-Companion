package com.classproject.academic_companion.utils

import androidx.appcompat.app.AppCompatDelegate

/**
 * Theme helper for applying and persisting dark/light mode preferences.
 */
object ThemeUtils {

    fun applySystemDefaultTheme() {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
    }
}

