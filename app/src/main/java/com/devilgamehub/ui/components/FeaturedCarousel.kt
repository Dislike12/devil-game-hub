package com.devilgamehub.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.devilgamehub.data.model.Game
import com.devilgamehub.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun FeaturedCarousel(
    featuredGames: List<Game>,
    onPlayClick: (Game) -> Unit,
    onCardClick: (Game) -> Unit,
    modifier: Modifier = Modifier
) {
    if (featuredGames.isEmpty()) return

    val pagerState = rememberPagerState(pageCount = { featuredGames.size })

    // Auto scroll timer
    LaunchedEffect(pagerState) {
        while (true) {
            delay(4000)
            if (featuredGames.isNotEmpty()) {
                val nextPage = (pagerState.currentPage + 1) % featuredGames.size
                pagerState.animateScrollToPage(nextPage)
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(205.dp)
                .padding(horizontal = 16.dp)
        ) { page ->
            val game = featuredGames[page]

            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(22.dp))
                    .border(
                        width = 1.dp,
                        brush = Brush.horizontalGradient(listOf(NeonPurple, NeonCyan)),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .clickable { onCardClick(game) },
                colors = CardDefaults.cardColors(containerColor = SurfaceDark)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Background Image
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(game.thumbnailUrl.ifEmpty { "https://images.unsplash.com/photo-1518709268805-4e9042af9f23" })
                            .crossfade(true)
                            .build(),
                        contentDescription = game.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Cyber Ambient Overlay Gradients
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0x3308080E),
                                        Color(0xBB08080E)
                                    )
                                )
                            )
                    )

                    // Game Title Overlay (Center/Left)
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 24.dp, end = 80.dp)
                    ) {
                        Text(
                            text = game.title.uppercase(),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = NeonAmber,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = game.description,
                            fontSize = 12.sp,
                            color = TextPrimary.copy(alpha = 0.9f),
                            maxLines = 2
                        )
                    }

                    // Cyan Play Button Circle (Bottom Right)
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(18.dp)
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(NeonCyan)
                            .clickable { onPlayClick(game) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Play Game",
                            tint = VoidBlack,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Pagination Dots Indicator below card
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(featuredGames.size) { index ->
                val isSelected = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .size(if (isSelected) 10.dp else 8.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) NeonCyan else NeonPurple.copy(alpha = 0.5f))
                )
            }
        }
    }
}
