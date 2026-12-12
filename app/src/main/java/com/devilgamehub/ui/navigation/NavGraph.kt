package com.devilgamehub.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.devilgamehub.data.model.Categories
import com.devilgamehub.games.ludo.ui.LudoGameScreen
import com.devilgamehub.games.ludo.ui.LudoMenuScreen
import com.devilgamehub.games.ludo.ui.LudoOnlineSelectionScreen
import com.devilgamehub.games.ludo.ui.LudoPlayWithFriendsScreen
import com.devilgamehub.games.ludo.ui.LudoViewModel
import com.devilgamehub.ui.screens.chat.ChatScreen
import com.devilgamehub.ui.screens.chat.ChatViewModel
import com.devilgamehub.ui.screens.favorites.FavoritesScreen
import com.devilgamehub.ui.screens.favorites.FavoritesViewModel
import com.devilgamehub.ui.screens.friends.FriendsScreen
import com.devilgamehub.ui.screens.friends.FriendsViewModel
import com.devilgamehub.ui.screens.friends.MyFriendsScreen
import com.devilgamehub.ui.screens.home.HomeScreen
import com.devilgamehub.ui.screens.home.HomeViewModel
import com.devilgamehub.ui.screens.library.LibraryScreen
import com.devilgamehub.ui.screens.library.LibraryViewModel
import com.devilgamehub.ui.screens.login.LoginScreen
import com.devilgamehub.ui.screens.login.LoginViewModel
import com.devilgamehub.ui.screens.notifications.NotificationsScreen
import com.devilgamehub.ui.screens.notifications.NotificationsViewModel
import com.devilgamehub.ui.screens.player.GamePlayerScreen
import com.devilgamehub.ui.screens.player.GamePlayerViewModel
import com.devilgamehub.ui.screens.profile.ProfileScreen
import com.devilgamehub.ui.screens.profile.ProfileViewModel
import com.devilgamehub.ui.screens.settings.SettingsScreen
import com.devilgamehub.ui.screens.settings.SettingsViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Login.route,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        enterTransition = { fadeIn() },
        exitTransition = { fadeOut() }
    ) {
        composable(Screen.Login.route) {
            val viewModel: LoginViewModel = viewModel()
            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            val viewModel: HomeViewModel = viewModel()
            HomeScreen(
                viewModel = viewModel,
                onPlayGame = { game ->
                    if (game.id.equals("game_ludo", ignoreCase = true)) {
                        navController.navigate(Screen.LudoMenu.route)
                    } else {
                        navController.navigate(Screen.Player.createRoute(game.id))
                    }
                },
                onNavigateToLibrary = { category ->
                    val categoryId = category?.id ?: Categories.ALL.id
                    navController.navigate("${Screen.Library.route}?categoryId=$categoryId")
                },
                onNavigateToFavorites = {
                    navController.navigate(Screen.Favorites.route)
                },
                onNavigateToNotifications = {
                    navController.navigate(Screen.Notifications.route)
                },
                onNavigateToProfile = {
                    navController.navigate(Screen.Profile.route)
                }
            )
        }

        composable(
            route = "${Screen.Library.route}?categoryId={categoryId}",
            arguments = listOf(
                navArgument("categoryId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val categoryId = backStackEntry.arguments?.getString("categoryId")
            val initialCategory = categoryId?.let { id ->
                Categories.list.find {
                    it.id.equals(id, ignoreCase = true) || it.name.equals(id, ignoreCase = true)
                }
            }

            val viewModel: LibraryViewModel = viewModel()
            LibraryScreen(
                viewModel = viewModel,
                onPlayGame = { game ->
                    if (game.id.equals("game_ludo", ignoreCase = true)) {
                        navController.navigate(Screen.LudoMenu.route)
                    } else {
                        navController.navigate(Screen.Player.createRoute(game.id))
                    }
                },
                initialCategory = initialCategory
            )
        }

        composable(Screen.Friends.route) {
            val viewModel: FriendsViewModel = viewModel()
            FriendsScreen(
                viewModel = viewModel,
                onPlayTogether = { gameId ->
                    if (gameId.equals("game_ludo", ignoreCase = true)) {
                        navController.navigate(Screen.LudoMenu.route)
                    } else {
                        navController.navigate(Screen.Player.createRoute(gameId))
                    }
                },
                onNavigateToMyFriends = {
                    navController.navigate(Screen.MyFriends.route)
                },
                onNavigateToNotifications = {
                    navController.navigate(Screen.Notifications.route)
                },
                onNavigateToProfile = {
                    navController.navigate(Screen.Profile.route)
                }
            )
        }

        composable(Screen.MyFriends.route) {
            val viewModel: FriendsViewModel = viewModel()
            MyFriendsScreen(
                viewModel = viewModel,
                onBack = {
                    navController.popBackStack()
                },
                onNavigateToChat = { friendUid ->
                    navController.navigate(Screen.Chat.createRoute(friendUid))
                },
                onPlayTogether = { gameId ->
                    if (gameId.equals("game_ludo", ignoreCase = true)) {
                        navController.navigate(Screen.LudoMenu.route)
                    } else {
                        navController.navigate(Screen.Player.createRoute(gameId))
                    }
                },
                onNavigateToNotifications = {
                    navController.navigate(Screen.Notifications.route)
                },
                onNavigateToProfile = {
                    navController.navigate(Screen.Profile.route)
                }
            )
        }

        composable(
            route = Screen.Chat.route,
            arguments = listOf(
                navArgument("friendUid") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val friendUid = backStackEntry.arguments?.getString("friendUid") ?: ""
            val viewModel: ChatViewModel = viewModel()

            ChatScreen(
                friendUid = friendUid,
                viewModel = viewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Notifications.route) {
            val viewModel: NotificationsViewModel = viewModel()
            NotificationsScreen(
                viewModel = viewModel,
                onNavigateToGame = { gameId ->
                    if (gameId.equals("game_ludo", ignoreCase = true)) {
                        navController.navigate(Screen.LudoMenu.route)
                    } else {
                        navController.navigate(Screen.Player.createRoute(gameId))
                    }
                },
                onNavigateToLibrary = {
                    navController.navigate(Screen.Library.route)
                },
                onNavigateToProfile = {
                    navController.navigate(Screen.Profile.route)
                }
            )
        }

        composable(Screen.Profile.route) {
            val viewModel: ProfileViewModel = viewModel()
            ProfileScreen(
                viewModel = viewModel,
                onNavigateToLibrary = {
                    navController.navigate(Screen.Library.route)
                },
                onNavigateToFavorites = {
                    navController.navigate(Screen.Favorites.route)
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Favorites.route) {
            val viewModel: FavoritesViewModel = viewModel()
            FavoritesScreen(
                viewModel = viewModel,
                onPlayGame = { game ->
                    if (game.id.equals("game_ludo", ignoreCase = true)) {
                        navController.navigate(Screen.LudoMenu.route)
                    } else {
                        navController.navigate(Screen.Player.createRoute(game.id))
                    }
                }
            )
        }

        composable(Screen.Settings.route) {
            val viewModel: SettingsViewModel = viewModel()
            SettingsScreen(
                viewModel = viewModel,
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.Player.route,
            arguments = listOf(
                navArgument("gameId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val gameId = backStackEntry.arguments?.getString("gameId") ?: ""
            if (gameId.equals("game_ludo", ignoreCase = true)) {
                LaunchedEffect(Unit) {
                    navController.navigate(Screen.LudoMenu.route) {
                        popUpTo(Screen.Player.route) { inclusive = true }
                    }
                }
            } else {
                val viewModel: GamePlayerViewModel = viewModel()

                GamePlayerScreen(
                    gameId = gameId,
                    viewModel = viewModel,
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
        }

        // --- Isolated Ludo Game Navigation ---
        composable(Screen.LudoMenu.route) {
            LudoMenuScreen(
                onBackClick = { navController.popBackStack() },
                onPlayOnlineClick = { navController.navigate(Screen.LudoOnlineSelection.route) },
                onPlayOfflineClick = { navController.navigate(Screen.LudoGame.createRoute("offline", 4)) },
                onPlayWithFriendsClick = { navController.navigate(Screen.LudoPlayWithFriends.route) }
            )
        }

        composable(Screen.LudoOnlineSelection.route) {
            val ludoViewModel: LudoViewModel = viewModel()
            LudoOnlineSelectionScreen(
                onBackClick = { navController.popBackStack() },
                onStartMatchClick = { mode, playerCount ->
                    ludoViewModel.startMatch(mode, playerCount)
                    navController.navigate(Screen.LudoGame.createRoute(mode, playerCount))
                }
            )
        }

        composable(Screen.LudoPlayWithFriends.route) {
            val friendsViewModel: FriendsViewModel = viewModel()
            val ludoViewModel: LudoViewModel = viewModel()
            val onlineFriends by friendsViewModel.rawOnlineFriends.collectAsState()
            val offlineFriends by friendsViewModel.rawOfflineFriends.collectAsState()
            val selectedFriendUids by ludoViewModel.selectedFriendUids.collectAsState()
            val selectedPlayerCount by ludoViewModel.selectedPlayerCount.collectAsState()

            LudoPlayWithFriendsScreen(
                friendsList = onlineFriends + offlineFriends,
                selectedFriendUids = selectedFriendUids,
                selectedPlayerCount = selectedPlayerCount,
                onBackClick = { navController.popBackStack() },
                onToggleFriendSelection = { uid -> ludoViewModel.toggleFriendSelection(uid) },
                onSelectPlayerCount = { count -> ludoViewModel.selectPlayerCount(count) },
                onStartMatchClick = {
                    ludoViewModel.startMatch("friends", selectedPlayerCount)
                    navController.navigate(Screen.LudoGame.createRoute("friends", selectedPlayerCount))
                }
            )
        }

        composable(
            route = Screen.LudoGame.route,
            arguments = listOf(
                navArgument("mode") { type = NavType.StringType; defaultValue = "online" },
                navArgument("playerCount") { type = NavType.IntType; defaultValue = 4 }
            )
        ) { backStackEntry ->
            val mode = backStackEntry.arguments?.getString("mode") ?: "online"
            val playerCount = backStackEntry.arguments?.getInt("playerCount") ?: 4
            val ludoViewModel: LudoViewModel = viewModel()

            LaunchedEffect(mode, playerCount) {
                ludoViewModel.startMatch(mode, playerCount)
            }

            LudoGameScreen(
                viewModel = ludoViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
