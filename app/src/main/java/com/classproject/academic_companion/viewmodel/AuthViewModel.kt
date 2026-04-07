package com.classproject.academic_companion.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.classproject.academic_companion.repository.AuthRepository
import com.classproject.academic_companion.ui.AuthDestination
import com.classproject.academic_companion.ui.AuthUiState
import com.classproject.academic_companion.utils.Constants
import com.classproject.academic_companion.utils.ValidationUtils
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.launch

/**
 * Coordinates signup/login/session checks and exposes UI-ready auth states.
 */
class AuthViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableLiveData(AuthUiState())
    val uiState: LiveData<AuthUiState> = _uiState

    fun signup(
        name: String,
        email: String,
        password: String,
        confirmPassword: String,
        role: String?
    ) {
        when {
            !ValidationUtils.isValidName(name) -> emitError("Please enter your full name")
            !ValidationUtils.isValidEmail(email) -> emitError("Please enter a valid email")
            !ValidationUtils.isValidPassword(password) -> emitError("Password must be at least 6 characters")
            !ValidationUtils.doPasswordsMatch(password, confirmPassword) -> emitError("Passwords do not match")
            role.isNullOrBlank() -> emitError("Please select your role")
            else -> {
                setLoading(true)
                viewModelScope.launch {
                    runCatching {
                        authRepository.signup(name.trim(), email.trim(), password, role)
                    }.onSuccess { userRole ->
                        emitInfo("Signup successful")
                        emitDestination(mapRoleToDestination(userRole))
                    }.onFailure { throwable ->
                        emitError(mapAuthExceptionToMessage(throwable))
                    }
                    setLoading(false)
                }
            }
        }
    }

    fun login(email: String, password: String) {
        when {
            !ValidationUtils.isValidEmail(email) -> emitError("Please enter a valid email")
            password.isBlank() -> emitError("Please enter your password")
            else -> {
                setLoading(true)
                viewModelScope.launch {
                    runCatching {
                        authRepository.login(email.trim(), password)
                    }.onSuccess { role ->
                        emitInfo("Login successful")
                        emitDestination(mapRoleToDestination(role))
                    }.onFailure { throwable ->
                        emitError(mapAuthExceptionToMessage(throwable))
                    }
                    setLoading(false)
                }
            }
        }
    }

    fun sendPasswordReset(email: String) {
        if (!ValidationUtils.isValidEmail(email)) {
            emitError("Enter a valid email to reset password")
            return
        }

        setLoading(true)
        viewModelScope.launch {
            runCatching {
                authRepository.sendPasswordReset(email.trim())
            }.onSuccess {
                emitInfo("Password reset email sent")
            }.onFailure { throwable ->
                emitError(mapAuthExceptionToMessage(throwable))
            }
            setLoading(false)
        }
    }

    fun resolveSessionAndRoute() {
        if (!authRepository.hasActiveSession()) {
            emitDestination(AuthDestination.LOGIN)
            return
        }

        setLoading(true)
        viewModelScope.launch {
            runCatching {
                authRepository.getCurrentUserRole()
            }.onSuccess { role ->
                emitDestination(mapRoleToDestination(role))
            }.onFailure {
                authRepository.logout()
                emitDestination(AuthDestination.LOGIN)
            }
            setLoading(false)
        }
    }

    fun consumeTransientState() {
        _uiState.value = _uiState.value?.copy(
            errorMessage = null,
            infoMessage = null,
            destination = null
        )
    }

    private fun setLoading(isLoading: Boolean) {
        _uiState.value = _uiState.value?.copy(isLoading = isLoading)
    }

    private fun emitError(message: String) {
        _uiState.value = _uiState.value?.copy(errorMessage = message)
    }

    private fun emitInfo(message: String) {
        _uiState.value = _uiState.value?.copy(infoMessage = message)
    }

    private fun emitDestination(destination: AuthDestination) {
        _uiState.value = _uiState.value?.copy(destination = destination)
    }

    private fun mapRoleToDestination(role: String): AuthDestination {
        return if (role.equals(Constants.ROLE_TEACHER, ignoreCase = true)) {
            AuthDestination.TEACHER_MAIN
        } else {
            AuthDestination.STUDENT_MAIN
        }
    }

    private fun mapAuthExceptionToMessage(throwable: Throwable): String {
        return when (throwable) {
            is FirebaseAuthWeakPasswordException -> "Weak password. Use at least 6 characters."
            is FirebaseAuthUserCollisionException -> "This email is already registered."
            is FirebaseAuthInvalidUserException -> "No account found with this email."
            is FirebaseAuthInvalidCredentialsException -> "Invalid email or password."
            is FirebaseNetworkException -> "Network error. Please check your internet connection."
            is FirebaseAuthException -> throwable.localizedMessage ?: "Authentication failed"
            is IllegalStateException -> throwable.message ?: "Profile not found"
            else -> throwable.localizedMessage ?: "Something went wrong"
        }
    }
}
