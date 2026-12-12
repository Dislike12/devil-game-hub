package com.devilgamehub.ui.screens.login

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.devilgamehub.ui.theme.*

@Composable
fun CyberBackgroundGlow(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Top-left purple neon streak / ambient light
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonPurple.copy(alpha = 0.35f), Color.Transparent),
                    center = Offset(width * 0.1f, height * 0.15f),
                    radius = width * 0.7f
                )
            )

            // Bottom-right cyan/blue neon accent light
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonCyan.copy(alpha = 0.30f), Color.Transparent),
                    center = Offset(width * 0.9f, height * 0.85f),
                    radius = width * 0.7f
                )
            )

            // Center subtle background radial halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF2A085C).copy(alpha = 0.25f), Color.Transparent),
                    center = Offset(width * 0.5f, height * 0.42f),
                    radius = width * 0.6f
                )
            )
        }

        content()
    }
}

@Composable
fun DevilGameHubBrandLogo(
    modifier: Modifier = Modifier,
    size: Dp = 100.dp,
    glowPulse: Boolean = true
) {
    val infiniteTransition = rememberInfiniteTransition(label = "logoGlow")
    val glowAlpha by if (glowPulse) {
        infiniteTransition.animateFloat(
            initialValue = 0.4f,
            targetValue = 0.9f,
            animationSpec = infiniteRepeatable(
                animation = tween(1800, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "alpha"
        )
    } else {
        rememberUpdatedState(0.6f)
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // Outer Glow Layer
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonCyan.copy(alpha = glowAlpha * 0.5f), NeonPurple.copy(alpha = glowAlpha * 0.3f), Color.Transparent),
                    center = center,
                    radius = this.size.minDimension * 0.75f
                )
            )
        }

        // Rounded Container Box matching Image 1
        Box(
            modifier = Modifier
                .size(size * 0.82f)
                .clip(RoundedCornerShape(26.dp))
                .background(Color(0xFF0F0B1C))
                .border(
                    width = 3.dp,
                    brush = Brush.sweepGradient(
                        listOf(
                            NeonCyan,
                            NeonPurple,
                            NeonPink,
                            NeonCyan
                        )
                    ),
                    shape = RoundedCornerShape(26.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                val w = this.size.width
                val h = this.size.height

                // Draw Devil Controller Horns & Silhouette
                val path = Path().apply {
                    // Left Horn
                    moveTo(w * 0.22f, h * 0.12f)
                    cubicTo(w * 0.26f, h * 0.28f, w * 0.38f, h * 0.35f, w * 0.42f, h * 0.38f)
                    
                    // Top Head curve
                    cubicTo(w * 0.48f, h * 0.36f, w * 0.52f, h * 0.36f, w * 0.58f, h * 0.38f)
                    
                    // Right Horn
                    cubicTo(w * 0.62f, h * 0.35f, w * 0.74f, h * 0.28f, w * 0.78f, h * 0.12f)
                    
                    // Outer Body Right
                    cubicTo(w * 0.88f, h * 0.45f, w * 0.95f, h * 0.72f, w * 0.82f, h * 0.88f)
                    cubicTo(w * 0.72f, h * 0.95f, w * 0.60f, h * 0.82f, w * 0.50f, h * 0.78f)
                    
                    // Inner Arch
                    cubicTo(w * 0.40f, h * 0.82f, w * 0.28f, h * 0.95f, w * 0.18f, h * 0.88f)
                    cubicTo(w * 0.05f, h * 0.72f, w * 0.12f, h * 0.45f, w * 0.22f, h * 0.12f)
                    close()
                }

                drawPath(
                    path = path,
                    brush = Brush.verticalGradient(
                        colors = listOf(NeonRed, NeonPink, NeonPurple)
                    )
                )

                // D-Pad dots (Left)
                val dotRadius = w * 0.045f
                drawCircle(color = Color.White.copy(alpha = 0.9f), radius = dotRadius, center = Offset(w * 0.30f, h * 0.60f))
                drawCircle(color = Color.White.copy(alpha = 0.9f), radius = dotRadius, center = Offset(w * 0.24f, h * 0.66f))
                drawCircle(color = Color.White.copy(alpha = 0.9f), radius = dotRadius, center = Offset(w * 0.36f, h * 0.66f))
                drawCircle(color = Color.White.copy(alpha = 0.9f), radius = dotRadius, center = Offset(w * 0.30f, h * 0.72f))

                // Action Buttons dots (Right)
                drawCircle(color = Color.White.copy(alpha = 0.9f), radius = dotRadius, center = Offset(w * 0.70f, h * 0.60f))
                drawCircle(color = Color.White.copy(alpha = 0.9f), radius = dotRadius, center = Offset(w * 0.64f, h * 0.66f))
                drawCircle(color = Color.White.copy(alpha = 0.9f), radius = dotRadius, center = Offset(w * 0.76f, h * 0.66f))
                drawCircle(color = Color.White.copy(alpha = 0.9f), radius = dotRadius, center = Offset(w * 0.70f, h * 0.72f))
            }
        }
    }
}

@Composable
fun GamingController3DArtwork(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val center = Offset(w / 2f, h * 0.48f)

            // 1. Neon Circular Halos / Rings Behind Controller
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonPurple.copy(alpha = 0.5f), Color.Transparent),
                    center = center,
                    radius = w * 0.45f
                )
            )

            drawArc(
                brush = Brush.sweepGradient(
                    listOf(NeonCyan, NeonPurple, NeonPink, NeonCyan)
                ),
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                topLeft = Offset(center.x - w * 0.36f, center.y - w * 0.36f),
                size = Size(w * 0.72f, w * 0.72f),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )

            drawArc(
                brush = Brush.sweepGradient(
                    listOf(NeonPink, NeonPurple, NeonCyan, NeonPink)
                ),
                startAngle = 160f,
                sweepAngle = 220f,
                useCenter = false,
                topLeft = Offset(center.x - w * 0.28f, center.y - w * 0.28f),
                size = Size(w * 0.56f, w * 0.56f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )

            // 2. Dark Rocky Base Silhouette at the bottom
            val rockyPath = Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.72f)
                lineTo(w * 0.15f, h * 0.65f)
                lineTo(w * 0.32f, h * 0.70f)
                lineTo(w * 0.50f, h * 0.62f)
                lineTo(w * 0.68f, h * 0.68f)
                lineTo(w * 0.85f, h * 0.64f)
                lineTo(w, h * 0.75f)
                lineTo(w, h)
                close()
            }
            drawPath(
                path = rockyPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF161128), Color(0xFF0A0714))
                )
            )

            // 3. Gaming Controller Body
            val ctrlW = w * 0.58f
            val ctrlH = h * 0.55f
            val ctrlLeft = center.x - ctrlW / 2f
            val ctrlTop = center.y - ctrlH / 2f

            // Controller Body Shadow / Glow
            drawRoundRect(
                brush = Brush.radialGradient(
                    colors = listOf(NeonPurple.copy(alpha = 0.6f), Color.Transparent),
                    center = center,
                    radius = ctrlW * 0.7f
                ),
                topLeft = Offset(ctrlLeft - 10f, ctrlTop - 10f),
                size = Size(ctrlW + 20f, ctrlH + 20f),
                cornerRadius = CornerRadius(40f, 40f)
            )

            // Main Controller Chassis Path
            val ctrlPath = Path().apply {
                addRoundRect(
                    RoundRect(
                        rect = Rect(ctrlLeft, ctrlTop, ctrlLeft + ctrlW, ctrlTop + ctrlH),
                        cornerRadius = CornerRadius(ctrlH * 0.35f, ctrlH * 0.35f)
                    )
                )
            }

            drawPath(
                path = ctrlPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF282240), Color(0xFF120E22))
                )
            )

            // Controller Cyan/Magenta Edge Lighting Outlines
            drawPath(
                path = ctrlPath,
                brush = Brush.horizontalGradient(
                    colors = listOf(NeonCyan, NeonPurple, NeonPink)
                ),
                style = Stroke(width = 2.5.dp.toPx())
            )

            // D-Pad (Left Side)
            val dpadX = ctrlLeft + ctrlW * 0.22f
            val dpadY = ctrlTop + ctrlH * 0.45f
            val dpadSize = ctrlW * 0.16f
            
            drawRect(
                color = Color(0xFF3B3358),
                topLeft = Offset(dpadX - dpadSize / 6f, dpadY - dpadSize / 2f),
                size = Size(dpadSize / 3f, dpadSize)
            )
            drawRect(
                color = Color(0xFF3B3358),
                topLeft = Offset(dpadX - dpadSize / 2f, dpadY - dpadSize / 6f),
                size = Size(dpadSize, dpadSize / 3f)
            )

            // Thumbsticks (Bottom Center Left & Right)
            drawCircle(color = Color(0xFF1B162E), radius = ctrlW * 0.08f, center = Offset(ctrlLeft + ctrlW * 0.38f, ctrlTop + ctrlH * 0.68f))
            drawCircle(color = NeonCyan, radius = ctrlW * 0.075f, center = Offset(ctrlLeft + ctrlW * 0.38f, ctrlTop + ctrlH * 0.68f), style = Stroke(width = 1.5.dp.toPx()))

            drawCircle(color = Color(0xFF1B162E), radius = ctrlW * 0.08f, center = Offset(ctrlLeft + ctrlW * 0.62f, ctrlTop + ctrlH * 0.68f))
            drawCircle(color = NeonPurple, radius = ctrlW * 0.075f, center = Offset(ctrlLeft + ctrlW * 0.62f, ctrlTop + ctrlH * 0.68f), style = Stroke(width = 1.5.dp.toPx()))

            // Action Buttons (Right Side - Y, X, A, B)
            val btnX = ctrlLeft + ctrlW * 0.78f
            val btnY = ctrlTop + ctrlH * 0.45f
            val btnR = ctrlW * 0.038f

            drawCircle(color = NeonCyan, radius = btnR, center = Offset(btnX, btnY - btnR * 2.2f)) // Y - Top
            drawCircle(color = NeonPink, radius = btnR, center = Offset(btnX - btnR * 2.2f, btnY)) // X - Left
            drawCircle(color = NeonGreen, radius = btnR, center = Offset(btnX + btnR * 2.2f, btnY)) // B - Right
            drawCircle(color = NeonAmber, radius = btnR, center = Offset(btnX, btnY + btnR * 2.2f)) // A - Bottom
        }
    }
}

@Composable
fun GoogleGLogo(
    modifier: Modifier = Modifier,
    size: Dp = 22.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val center = Offset(w / 2f, h / 2f)
        val stroke = w * 0.22f
        val rect = Rect(stroke / 2f, stroke / 2f, w - stroke / 2f, h - stroke / 2f)

        // 1. Red Top Arc
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = 205f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = rect.topLeft,
            size = rect.size,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )

        // 2. Yellow Left Arc
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 125f,
            sweepAngle = 85f,
            useCenter = false,
            topLeft = rect.topLeft,
            size = rect.size,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )

        // 3. Green Bottom Arc
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 35f,
            sweepAngle = 92f,
            useCenter = false,
            topLeft = rect.topLeft,
            size = rect.size,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )

        // 4. Blue Right Arc & Horizontal Bar
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -25f,
            sweepAngle = 65f,
            useCenter = false,
            topLeft = rect.topLeft,
            size = rect.size,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )

        // Blue Horizontal Bar
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(center.x, center.y),
            end = Offset(w * 0.92f, center.y),
            strokeWidth = stroke
        )
    }
}
