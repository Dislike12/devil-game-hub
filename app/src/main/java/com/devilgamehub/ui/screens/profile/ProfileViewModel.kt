package com.devilgamehub.ui.screens.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.devilgamehub.data.local.SettingsRepository
import com.devilgamehub.data.model.UserPreferences
import com.devilgamehub.data.repository.AuthRepository
import com.devilgamehub.data.repository.FriendsRepository
import com.devilgamehub.data.repository.GameRepository
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val authRepository = AuthRepository.getInstance(application)
    private val settingsRepository = SettingsRepository.getInstance(application)
    val gameRepository = GameRepository.getInstance(application)
    val friendsRepository = FriendsRepository.getInstance(application)

    val userPreferences: StateFlow<UserPreferences> = settingsRepository.userPreferences

    val currentUser: FirebaseUser?
        get() = authRepository.currentUser

    val userDisplayName: String
        get() {
            val fbUser = currentUser
            return fbUser?.displayName?.ifBlank { null }
                ?: userPreferences.value.userName.ifBlank { "Gamer" }
        }

    val userEmail: String
        get() {
            val fbUser = currentUser
            return fbUser?.email?.ifBlank { null }
                ?: userPreferences.value.userEmail
        }

    val userPhotoUrl: String
        get() {
            val fbUser = currentUser
            return fbUser?.photoUrl?.toString() ?: ""
        }

    val uniqueUid: String
        get() {
            val custom = friendsRepository.currentCustomUid.value
            if (custom.isNotBlank()) return custom
            val fbUid = currentUser?.uid
            return if (!fbUid.isNullOrBlank()) {
                "DGH" + fbUid.takeLast(6).uppercase()
            } else {
                "DGH00001"
            }
        }

    val gamesPlayedCount: Int
        get() = userPreferences.value.recentlyPlayedMap.size

    val achievementsCount: Int
        get() = userPreferences.value.favoriteIds.size

    val friendsCount: Int
        get() = friendsRepository.onlineFriends.value.size + friendsRepository.offlineFriends.value.size

    val dayStreak: Int
        get() = if (userPreferences.value.recentlyPlayedMap.isNotEmpty()) 1 else 0

    val level: Int
        get() = 1 + (gamesPlayedCount * 2)

    val currentXp: Int
        get() = (gamesPlayedCount * 250) % 1000

    val nextLevelXp: Int
        get() = 1000

    fun updateDisplayName(newName: String) {
        if (newName.isNotBlank()) {
            viewModelScope.launch {
                settingsRepository.setLoggedInUser(newName.trim(), userEmail)
            }
        }
    }

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            authRepository.signOut()
            onComplete()
        }
    }
}
