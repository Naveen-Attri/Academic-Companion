package com.classproject.academic_companion.ui

/**
 * Auth screen state consumed by Activities.
 */
data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val destination: AuthDestination? = null
)

