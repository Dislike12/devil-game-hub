package com.devilgamehub.data.model

data class UserPreferences(
    val isLoggedIn: Boolean = false,
    val userName: String = "Gamer",
    val userEmail: String = "",
    val isDarkMode: Boolean = true,
    val soundEnabled: Boolean = true,
    val bgMusicEnabled: Boolean = true,
    val language: String = "English",
    val autoRotateEnabled: Boolean = true,
    val hapticFeedbackEnabled: Boolean = true,
    val fastLoadingEnabled: Boolean = true,
    val accentTheme: String = "Dark (Neon)",
    val fullScreenEnabled: Boolean = true,
    val pushNotificationsEnabled: Boolean = true,
    val gameUpdatesEnabled: Boolean = true,
    val eventsRewardsEnabled: Boolean = true,
    val autoUpdateGamesEnabled: Boolean = false,
    val gameBoostEnabled: Boolean = true,
    val downloadLocation: String = "Internal Storage / DevilGameHub",
    val favoriteIds: Set<String> = emptySet(),
    val mutedGameIds: Set<String> = emptySet(),
    val recentlyPlayedMap: Map<String, Long> = emptyMap() // gameId -> timestamp
) {
    fun isGameAudioMuted(gameId: String): Boolean {
        if (!bgMusicEnabled) return true
        return mutedGameIds.contains(gameId)
    }

    companion object {
        val LANGUAGES = listOf("English", "Español", "Français", "Deutsch", "日本語", "Português", "हिन्दी")
        val ACCENT_THEMES = listOf("Dark (Neon)", "Cyber Pink", "Matrix Green")
        val DOWNLOAD_LOCATIONS = listOf("Internal Storage / DevilGameHub", "SD Card / Games", "Custom Path")
    }
}
