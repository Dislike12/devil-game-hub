package com.devilgamehub.ui.screens.login

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devilgamehub.ui.theme.*
import com.devilgamehub.util.GoogleAuthManager

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onLoginSuccess: () -> Unit
) {
    val context = LocalContext.current
    val currentStage by viewModel.currentStage.collectAsState()
    val progress by viewModel.loadingProgress.collectAsState()
    val verifyingStep by viewModel.verifyingStep.collectAsState()
    val syncingStep by viewModel.syncingStep.collectAsState()
    val preparingStep by viewModel.preparingStep.collectAsState()

    // Pre-warm CredentialManager instance when LoginScreen loads for instant Google button response
    LaunchedEffect(Unit) {
        GoogleAuthManager.getInstance(context).prepare(context)
    }

    CyberBackgroundGlow {
        // Stage 1 & Stage 2 Main Login View
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Spacing & Brand Logo
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 12.dp)
            ) {
                DevilGameHubBrandLogo(size = 96.dp)

                Spacer(modifier = Modifier.height(14.dp))

                // DEVIL GAME HUB Title
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "DEVIL ",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary
                    )
                    Text(
                        text = "GAME HUB",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        style = LocalTextStyle.current.copy(
                            brush = Brush.horizontalGradient(
                                colors = listOf(NeonCyan, NeonPurple, NeonPink)
                            )
                        )
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Tagline with thin decorative side lines
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(28.dp)
                            .height(1.dp)
                            .background(NeonPurple.copy(alpha = 0.6f))
                    )
                    Text(
                        text = "DYNAMIC GAME PLATFORM",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        letterSpacing = 2.sp
                    )
                    Box(
                        modifier = Modifier
                            .width(28.dp)
                            .height(1.dp)
                            .background(NeonPurple.copy(alpha = 0.6f))
                    )
                }
            }

            // Middle 3D Gaming Controller Artwork
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(vertical = 12.dp)
            ) {
                GamingController3DArtwork()
            }

            // Login Headings & Google Button
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Text(
                    text = "Sign in to Continue",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Access your games, friends and more",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Google Login Pill Button (Triggers Real Google Sign-In)
                GoogleLoginPillButton(
                    isAnimating = currentStage == LoginStage.BUTTON_RIPPLE,
                    onClick = { viewModel.onGoogleButtonTapped(context, onLoginSuccess) }
                )
            }

            // Bottom Feature Icons Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FeatureItem(icon = Icons.Default.SportsEsports, tint = NeonCyan, label = "Play Games")
                VerticalDivider(modifier = Modifier.height(28.dp), color = SurfaceBorder)
                FeatureItem(icon = Icons.Default.People, tint = NeonPurple, label = "Add Friends")
                VerticalDivider(modifier = Modifier.height(28.dp), color = SurfaceBorder)
                FeatureItem(icon = Icons.Default.Notifications, tint = NeonPink, label = "Get Updates")
            }
        }

        // STAGE 4: Neon Login & Loading Animation View (Image 2 Stage 4)
        AnimatedVisibility(
            visible = currentStage == LoginStage.NEON_LOADING_ANIMATION,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            NeonLoginLoadingView(
                progress = progress,
                verifyingStep = verifyingStep,
                syncingStep = syncingStep,
                preparingStep = preparingStep
            )
        }
    }
}
