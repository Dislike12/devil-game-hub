package com.devilgamehub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.navigation.compose.rememberNavController
import com.devilgamehub.data.local.SettingsRepository
import com.devilgamehub.data.repository.AuthRepository
import com.devilgamehub.data.repository.PresenceManager
import com.devilgamehub.ui.navigation.AppNavigation
import com.devilgamehub.ui.navigation.BottomNavBar
import com.devilgamehub.ui.navigation.Screen
import com.devilgamehub.ui.theme.DevilGameHubTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settingsRepo = SettingsRepository.getInstance(applicationContext)
            val authRepo = AuthRepository.getInstance(applicationContext)
            val userPrefs by settingsRepo.userPreferences.collectAsState()

            DisposableEffect(Unit) {
                val presenceManager = PresenceManager.getInstance(applicationContext)
                val observer = object : DefaultLifecycleObserver {
                    override fun onStart(owner: LifecycleOwner) {
                        presenceManager.setAppForeground()
                    }

                    override fun onStop(owner: LifecycleOwner) {
                        presenceManager.setAppBackground()
                    }
                }

                ProcessLifecycleOwner.get().lifecycle.addObserver(observer)
                onDispose {
                    ProcessLifecycleOwner.get().lifecycle.removeObserver(observer)
                }
            }

            DevilGameHubTheme(accentTheme = userPrefs.accentTheme) {
                val navController = rememberNavController()

                // Session Persistence Check: DataStore + Firebase Auth
                val isUserLoggedIn = userPrefs.isLoggedIn || authRepo.isAuthenticated
                val startDestination = if (isUserLoggedIn) Screen.Home.route else Screen.Login.route

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets(0, 0, 0, 0)
                ) { innerPadding ->
                    Box(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        AppNavigation(
                            navController = navController,
                            startDestination = startDestination,
                            modifier = Modifier.fillMaxSize()
                        )

                        BottomNavBar(
                            navController = navController,
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }
            }
        }
    }
}
