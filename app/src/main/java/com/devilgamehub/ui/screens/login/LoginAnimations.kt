package com.devilgamehub.ui.screens.login

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devilgamehub.ui.theme.*

@Composable
fun GoogleButtonRippleAnimation(
    isAnimating: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "btnRipple")
    val rippleScale by if (isAnimating) {
        infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.45f,
            animationSpec = infiniteRepeatable(
                animation = tween(450, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "rippleScale"
        )
    } else {
        rememberUpdatedState(1f)
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        if (isAnimating) {
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(NeonCyan.copy(alpha = 0.6f), NeonPink.copy(alpha = 0.6f))),
                topLeft = Offset(-12f * rippleScale, -12f * rippleScale),
                size = Size(w + 24f * rippleScale, h + 24f * rippleScale),
                cornerRadius = CornerRadius(60f, 60f),
                style = Stroke(width = 3.dp.toPx())
            )
        }

        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(NeonCyan.copy(alpha = 0.4f), NeonPink.copy(alpha = 0.4f))),
            topLeft = Offset(-6f, -6f),
            size = Size(w + 12f, h + 12f),
            cornerRadius = CornerRadius(50f, 50f)
        )
    }
}

@Composable
fun NeonCircularLoadingProgress(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "ringRotate")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Canvas(modifier = modifier) {
        val strokeWidth = 5.dp.toPx()
        drawArc(
            brush = Brush.sweepGradient(
                colors = listOf(
                    NeonCyan,
                    NeonPurple,
                    NeonPink,
                    NeonCyan
                )
            ),
            startAngle = rotationAngle,
            sweepAngle = 280f,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun NeonLoginLoadingView(
    progress: Float,
    verifyingStep: Boolean,
    syncingStep: Boolean,
    preparingStep: Boolean
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "progressAnim"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth()
        ) {
            // Animated Neon Ring around Devil Game Hub Logo
            Box(
                modifier = Modifier.size(220.dp),
                contentAlignment = Alignment.Center
            ) {
                NeonCircularLoadingProgress(modifier = Modifier.fillMaxSize())
                DevilGameHubBrandLogo(size = 110.dp)
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Logging you in...",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(SurfaceBorder)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(animatedProgress)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(NeonCyan, NeonPurple, NeonPink)
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(36.dp))

            // Checklist Steps (Verifying Account, Syncing Profile, Preparing Your Hub)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StepStatusItem(
                    icon = Icons.Default.Security,
                    label = "Verifying\nAccount",
                    isComplete = verifyingStep,
                    tint = NeonCyan
                )

                StepStatusItem(
                    icon = Icons.Default.Cloud,
                    label = "Syncing\nProfile",
                    isComplete = syncingStep,
                    tint = NeonPurple
                )

                StepStatusItem(
                    icon = Icons.Default.SportsEsports,
                    label = "Preparing\nYour Hub",
                    isComplete = preparingStep,
                    tint = NeonPink
                )
            }
        }
    }
}
