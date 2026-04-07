package com.classproject.academic_companion.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.classproject.academic_companion.R
import com.classproject.academic_companion.ui.AuthDestination
import com.classproject.academic_companion.utils.Constants
import com.classproject.academic_companion.utils.ValidationUtils
import com.classproject.academic_companion.viewmodel.AuthViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout

/**
 * Handles account creation, role selection, and initial role-based routing.
 */
class SignupActivity : AppCompatActivity() {

    private val authViewModel: AuthViewModel by viewModels()

    private lateinit var tilName: TextInputLayout
    private lateinit var tilEmail: TextInputLayout
    private lateinit var tilPassword: TextInputLayout
    private lateinit var tilConfirmPassword: TextInputLayout

    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var roleGroup: RadioGroup

    private lateinit var btnSignup: MaterialButton
    private lateinit var progress: CircularProgressIndicator

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        bindViews()
        setupClicks()
        observeUiState()
    }

    private fun bindViews() {
        tilName = findViewById(R.id.tilSignupName)
        tilEmail = findViewById(R.id.tilSignupEmail)
        tilPassword = findViewById(R.id.tilSignupPassword)
        tilConfirmPassword = findViewById(R.id.tilSignupConfirmPassword)

        etName = findViewById(R.id.etSignupName)
        etEmail = findViewById(R.id.etSignupEmail)
        etPassword = findViewById(R.id.etSignupPassword)
        etConfirmPassword = findViewById(R.id.etSignupConfirmPassword)
        roleGroup = findViewById(R.id.rgRole)

        btnSignup = findViewById(R.id.btnSignup)
        progress = findViewById(R.id.progressSignup)
    }

    private fun setupClicks() {
        btnSignup.setOnClickListener {
            clearFieldErrors()

            val name = etName.text?.toString().orEmpty()
            val email = etEmail.text?.toString().orEmpty()
            val password = etPassword.text?.toString().orEmpty()
            val confirmPassword = etConfirmPassword.text?.toString().orEmpty()
            val role = resolveSelectedRole()

            if (!isSignupInputValid(name, email, password, confirmPassword, role)) {
                return@setOnClickListener
            }

            authViewModel.signup(name, email, password, confirmPassword, role)
        }

        findViewById<TextView>(R.id.tvGoToLogin).setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun observeUiState() {
        authViewModel.uiState.observe(this) { state ->
            progress.visibility = if (state.isLoading) View.VISIBLE else View.GONE
            btnSignup.isEnabled = !state.isLoading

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

    private fun resolveSelectedRole(): String? {
        return when (roleGroup.checkedRadioButtonId) {
            R.id.rbStudent -> Constants.ROLE_STUDENT
            R.id.rbTeacher -> Constants.ROLE_TEACHER
            else -> null
        }
    }

    private fun isSignupInputValid(
        name: String,
        email: String,
        password: String,
        confirmPassword: String,
        role: String?
    ): Boolean {
        var isValid = true

        if (!ValidationUtils.isValidName(name)) {
            tilName.error = "Name is required"
            isValid = false
        }

        if (!ValidationUtils.isValidEmail(email)) {
            tilEmail.error = "Enter a valid email"
            isValid = false
        }

        if (!ValidationUtils.isValidPassword(password)) {
            tilPassword.error = "Minimum 6 characters"
            isValid = false
        }

        if (!ValidationUtils.doPasswordsMatch(password, confirmPassword)) {
            tilConfirmPassword.error = "Passwords do not match"
            isValid = false
        }

        if (role.isNullOrBlank()) {
            Snackbar.make(
                findViewById(android.R.id.content),
                "Please select your role",
                Snackbar.LENGTH_SHORT
            ).show()
            isValid = false
        }

        return isValid
    }

    private fun clearFieldErrors() {
        tilName.error = null
        tilEmail.error = null
        tilPassword.error = null
        tilConfirmPassword.error = null
    }

    private fun navigateTo(destination: AuthDestination) {
        when (destination) {
            AuthDestination.LOGIN -> {
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }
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
