package com.devilgamehub.ui.screens.login

import android.app.Application
import android.content.Context
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.devilgamehub.data.repository.AuthRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class LoginStage {
    LOGIN_SCREEN,           // Stage 1: Initial Login Screen
    BUTTON_RIPPLE,          // Stage 2: Tap on "Continue with Google" -> Instant Touch Feedback
    NEON_LOADING_ANIMATION, // Stage 4: Post-Account-Selection Full-Screen Loading Animation
    SUCCESS_TRANSITION      // Stage 5: Successful Transition to Game Hub Home Screen
}

class LoginViewModel(application: Application) : AndroidViewModel(application) {
    private val authRepository = AuthRepository.getInstance(application)

    private val _currentStage = MutableStateFlow(LoginStage.LOGIN_SCREEN)
    val currentStage: StateFlow<LoginStage> = _currentStage.asStateFlow()

    private val _loadingProgress = MutableStateFlow(0f) // 0.0 to 1.0
    val loadingProgress: StateFlow<Float> = _loadingProgress.asStateFlow()

    private val _verifyingStep = MutableStateFlow(false)
    val verifyingStep: StateFlow<Boolean> = _verifyingStep.asStateFlow()

    private val _syncingStep = MutableStateFlow(false)
    val syncingStep: StateFlow<Boolean> = _syncingStep.asStateFlow()

    private val _preparingStep = MutableStateFlow(false)
    val preparingStep: StateFlow<Boolean> = _preparingStep.asStateFlow()

    private var isNavigating = false

    /**
     * 1. GOOGLE BUTTON CLICK:
     * Immediately launches Google Sign-In account chooser with ZERO pre-delay.
     */
    fun onGoogleButtonTapped(context: Context, onLoginSuccess: () -> Unit) {
        if (_currentStage.value != LoginStage.LOGIN_SCREEN || isNavigating) return

        _currentStage.value = LoginStage.BUTTON_RIPPLE

        viewModelScope.launch {
            // Launch system Google Account Chooser immediately
            val result = authRepository.signInWithGoogle(context)

            if (result.isSuccess) {
                // 2. AFTER ACCOUNT SELECTION & FIREBASE AUTH SUCCESS:
                // Start custom 9-second post-login loading animation
                startPostLoginAnimation(onLoginSuccess)
            } else {
                // Auth failed or canceled -> Reset to Login Screen without starting animation or navigating
                val errorMsg = result.exceptionOrNull()?.message ?: "Google Sign-In canceled or failed."
                if (!errorMsg.contains("canceled", ignoreCase = true)) {
                    Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
                }
                _currentStage.value = LoginStage.LOGIN_SCREEN
            }
        }
    }

    /**
     * 3. POST-LOGIN ANIMATION:
     * Runs 3-stage visual loading sequence over 9.0s (3.0s per stage) ONLY after successful Firebase Auth.
     */
    private suspend fun startPostLoginAnimation(onLoginSuccess: () -> Unit) {
        _currentStage.value = LoginStage.NEON_LOADING_ANIMATION
        _loadingProgress.value = 0f
        _verifyingStep.value = false
        _syncingStep.value = false
        _preparingStep.value = false

        // Step 1 – Verifying Account: Progress 0% -> 35% (2.5s fill + 0.5s checkmark hold = 3.0s)
        animateProgressTo(0.35f, durationMs = 2500)
        _verifyingStep.value = true
        delay(500)

        // Step 2 – Syncing Profile: Progress 35% -> 70% (2.5s fill + 0.5s checkmark hold = 3.0s)
        animateProgressTo(0.70f, durationMs = 2500)
        _syncingStep.value = true
        delay(500)

        // Step 3 – Preparing Your Hub: Progress 70% -> 100% (2.5s fill + 0.5s checkmark hold = 3.0s)
        animateProgressTo(1.0f, durationMs = 2500)
        _preparingStep.value = true
        delay(500) // Hold all green checkmarks at 100%

        // 4. FINAL NAVIGATION: Open Game Library ONLY after Step 3 finishes completely
        if (!isNavigating) {
            isNavigating = true
            _currentStage.value = LoginStage.SUCCESS_TRANSITION
            onLoginSuccess()
        }
    }

    private suspend fun animateProgressTo(target: Float, durationMs: Long) {
        val start = _loadingProgress.value
        val steps = 30
        val stepDelay = durationMs / steps
        val delta = (target - start) / steps

        for (i in 1..steps) {
            _loadingProgress.value = (start + delta * i).coerceAtMost(1f)
            delay(stepDelay)
        }
        _loadingProgress.value = target
    }
}
