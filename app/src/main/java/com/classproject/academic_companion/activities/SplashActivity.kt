package com.classproject.academic_companion.activities

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.classproject.academic_companion.R
import com.classproject.academic_companion.ui.AuthDestination
import com.classproject.academic_companion.utils.Constants
import com.classproject.academic_companion.viewmodel.AuthViewModel

/**
 * Entry activity that performs session check and routes user by role.
 */
class SplashActivity : AppCompatActivity() {

    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        observeUiState()
        Handler(Looper.getMainLooper()).postDelayed(
            { authViewModel.resolveSessionAndRoute() },
            Constants.SPLASH_DELAY_MS
        )
    }

    private fun observeUiState() {
        authViewModel.uiState.observe(this) { state ->
            state.destination?.let {
                navigateTo(it)
                authViewModel.consumeTransientState()
            }
        }
    }

    private fun navigateTo(destination: AuthDestination) {
        val target = when (destination) {
            AuthDestination.LOGIN -> LoginActivity::class.java
            AuthDestination.STUDENT_MAIN -> StudentMainActivity::class.java
            AuthDestination.TEACHER_MAIN -> TeacherMainActivity::class.java
        }

        val intent = Intent(this, target).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}
