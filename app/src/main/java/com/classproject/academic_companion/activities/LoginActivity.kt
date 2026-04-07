package com.classproject.academic_companion.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.classproject.academic_companion.R
import com.classproject.academic_companion.ui.AuthDestination
import com.classproject.academic_companion.utils.ValidationUtils
import com.classproject.academic_companion.viewmodel.AuthViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout

/**
 * Handles email/password login, forgot password flow, and role-based routing.
 */
class LoginActivity : AppCompatActivity() {

    private val authViewModel: AuthViewModel by viewModels()

    private lateinit var tilEmail: TextInputLayout
    private lateinit var tilPassword: TextInputLayout
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: MaterialButton
    private lateinit var progress: CircularProgressIndicator

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        bindViews()
        setupClicks()
        observeUiState()
    }

    private fun bindViews() {
        tilEmail = findViewById(R.id.tilLoginEmail)
        tilPassword = findViewById(R.id.tilLoginPassword)
        etEmail = findViewById(R.id.etLoginEmail)
        etPassword = findViewById(R.id.etLoginPassword)
        btnLogin = findViewById(R.id.btnLogin)
        progress = findViewById(R.id.progressLogin)
    }

    private fun setupClicks() {
        btnLogin.setOnClickListener {
            clearFieldErrors()
            val email = etEmail.text?.toString().orEmpty()
            val password = etPassword.text?.toString().orEmpty()
            if (!isLoginInputValid(email, password)) {
                return@setOnClickListener
            }
            authViewModel.login(email, password)
        }

        findViewById<TextView>(R.id.tvForgotPassword).setOnClickListener {
            authViewModel.sendPasswordReset(etEmail.text?.toString().orEmpty())
        }

        findViewById<TextView>(R.id.tvGoToSignup).setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }
    }

    private fun observeUiState() {
        authViewModel.uiState.observe(this) { state ->
            progress.visibility = if (state.isLoading) View.VISIBLE else View.GONE
            btnLogin.isEnabled = !state.isLoading

            state.errorMessage?.let {
                Snackbar.make(findViewById(android.R.id.content), it, Snackbar.LENGTH_LONG).show()
                authViewModel.consumeTransientState()
                return@observe
            }

            state.infoMessage?.let {
                Snackbar.make(findViewById(android.R.id.content), it, Snackbar.LENGTH_SHORT).show()
            }

            state.destination?.let { destination ->
                navigateTo(destination)
                authViewModel.consumeTransientState()
                return@observe
            }

            if (state.infoMessage != null) {
                authViewModel.consumeTransientState()
            }
        }
    }

    private fun isLoginInputValid(email: String, password: String): Boolean {
        var isValid = true
        if (!ValidationUtils.isValidEmail(email)) {
            tilEmail.error = "Enter a valid email"
            isValid = false
        }
        if (password.isBlank()) {
            tilPassword.error = "Password is required"
            isValid = false
        }
        return isValid
    }

    private fun clearFieldErrors() {
        tilEmail.error = null
        tilPassword.error = null
    }

    private fun navigateTo(destination: AuthDestination) {
        when (destination) {
            AuthDestination.LOGIN -> Unit
            AuthDestination.STUDENT_MAIN -> openMainScreen(StudentMainActivity::class.java)
            AuthDestination.TEACHER_MAIN -> openMainScreen(TeacherMainActivity::class.java)
        }
    }

    private fun openMainScreen(target: Class<*>) {
        val intent = Intent(this, target).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}
