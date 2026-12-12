package com.devilgamehub.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector? = null) {
    object Login : Screen("login", "Login")
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Friends : Screen("friends", "Friends", Icons.Default.People)
    object MyFriends : Screen("my_friends", "My Friends")
    object Chat : Screen("chat/{friendUid}", "Chat") {
        fun createRoute(friendUid: String) = "chat/$friendUid"
    }
    object Library : Screen("library", "Games", Icons.Default.SportsEsports)
    object Notifications : Screen("notifications", "Notifications", Icons.Default.Notifications)
    object Profile : Screen("profile", "Profile", Icons.Default.Person)
    object Favorites : Screen("favorites", "Favorites", Icons.Default.Favorite)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
    object Player : Screen("player/{gameId}", "Player") {
        fun createRoute(gameId: String) = "player/$gameId"
    }

    // Isolated Ludo Module Screens
    object LudoMenu : Screen("ludo_menu", "Ludo")
    object LudoOnlineSelection : Screen("ludo_online_selection", "Ludo Online")
    object LudoPlayWithFriends : Screen("ludo_play_with_friends", "Play with Friends")
    object LudoGame : Screen("ludo_game/{mode}/{playerCount}", "Ludo Game") {
        fun createRoute(mode: String, playerCount: Int) = "ludo_game/$mode/$playerCount"
    }

    companion object {
        val bottomNavItems: List<Screen>
            get() = listOf(Home, Friends, Library, Notifications, Profile)
    }
}
