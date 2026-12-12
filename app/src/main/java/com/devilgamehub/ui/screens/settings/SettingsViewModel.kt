package com.devilgamehub.ui.screens.settings

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.devilgamehub.data.local.SettingsRepository
import com.devilgamehub.data.model.UserPreferences
import com.devilgamehub.data.repository.AuthRepository
import com.devilgamehub.data.repository.GameRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    val repository = GameRepository.getInstance(application)
    val settingsRepo = SettingsRepository.getInstance(application)
    val authRepository = AuthRepository.getInstance(application)

    val userPreferences: StateFlow<UserPreferences> = settingsRepo.userPreferences

    private val _isDeletingAccount = MutableStateFlow(false)
    val isDeletingAccount: StateFlow<Boolean> = _isDeletingAccount.asStateFlow()

    private val _deletionError = MutableStateFlow<String?>(null)
    val deletionError: StateFlow<String?> = _deletionError.asStateFlow()

    fun setPushNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.setPushNotificationsEnabled(enabled)
        }
    }

    fun setGameUpdatesEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.setGameUpdatesEnabled(enabled)
        }
    }

    fun setEventsRewardsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.setEventsRewardsEnabled(enabled)
        }
    }

    fun setAutoUpdateGamesEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.setAutoUpdateGamesEnabled(enabled)
        }
    }

    fun setGameBoostEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.setGameBoostEnabled(enabled)
        }
    }

    fun setDownloadLocation(location: String) {
        viewModelScope.launch {
            settingsRepo.setDownloadLocation(location)
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.setSoundEnabled(enabled)
        }
    }

    fun setBgMusicEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.setBgMusicEnabled(enabled)
        }
    }

    fun setLanguage(lang: String) {
        viewModelScope.launch {
            settingsRepo.setLanguage(lang)
        }
    }

    fun setAutoRotateEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.setAutoRotateEnabled(enabled)
        }
    }

    fun setHapticFeedbackEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.setHapticFeedbackEnabled(enabled)
        }
    }

    fun setFastLoadingEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.setFastLoadingEnabled(enabled)
        }
    }

    fun setAccentTheme(theme: String) {
        viewModelScope.launch {
            settingsRepo.setAccentTheme(theme)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            settingsRepo.clearHistory()
            repository.clearHistory()
        }
    }

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            authRepository.signOut()
            onComplete()
        }
    }

    fun deleteAccount(context: Context, onComplete: () -> Unit) {
        if (_isDeletingAccount.value) return
        viewModelScope.launch {
            _isDeletingAccount.value = true
            _deletionError.value = null
            val result = authRepository.deleteAccount(context)
            _isDeletingAccount.value = false
            if (result.isSuccess) {
                onComplete()
            } else {
                _deletionError.value = result.exceptionOrNull()?.message ?: "Failed to delete account. Please try again."
            }
        }
    }

    fun clearDeletionError() {
        _deletionError.value = null
    }
}
