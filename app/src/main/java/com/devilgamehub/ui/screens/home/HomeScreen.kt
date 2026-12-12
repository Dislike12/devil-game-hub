package com.devilgamehub.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devilgamehub.data.model.Category
import com.devilgamehub.data.model.Game
import com.devilgamehub.data.repository.GamesState
import com.devilgamehub.ui.components.*
import com.devilgamehub.ui.theme.*

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onPlayGame: (Game) -> Unit,
    onNavigateToLibrary: (Category?) -> Unit,
    onNavigateToFavorites: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {}
) {
    val state by viewModel.gamesState.collectAsState()
    val featuredGames by viewModel.featuredGames.collectAsState()
    val popularGames by viewModel.popularGames.collectAsState()
    val recentlyPlayed by viewModel.recentlyPlayedGames.collectAsState()
    val userPrefs by viewModel.repository.userPreferences.collectAsState()

    var selectedDetailGame by remember { mutableStateOf<Game?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        when (state) {
            is GamesState.Loading -> {
                LoadingScreen(message = "Loading Games...")
            }
            is GamesState.Error -> {
                val errorMsg = (state as GamesState.Error).message
                ErrorMessage(message = errorMsg, onRetry = { viewModel.refreshGames() })
            }
            is GamesState.Success -> {
                val allGames = (state as GamesState.Success).games

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(bottom = 115.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Top App Bar
                    item(span = { GridItemSpan(2) }) {
                        GlassHeader(
                            userName = userPrefs.userName,
                            subtitle = "DYNAMIC GAME PLATFORM",
                            onProfileClick = { onNavigateToProfile() }
                        )
                    }

                    // Featured Hero Carousel
                    if (featuredGames.isNotEmpty()) {
                        item(span = { GridItemSpan(2) }) {
                            FeaturedCarousel(
                                featuredGames = featuredGames,
                                onPlayClick = { game ->
                                    viewModel.recordGamePlay(game)
                                    onPlayGame(game)
                                },
                                onCardClick = { selectedDetailGame = it }
                            )
                        }
                    }

                    // Recently Played Section (Directly below Featured Carousel)
                    item(span = { GridItemSpan(2) }) {
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            SectionTitle(
                                title = "RECENTLY PLAYED",
                                onSeeAll = { onNavigateToFavorites() }
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            if (recentlyPlayed.isNotEmpty()) {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(recentlyPlayed) { game ->
                                        GameCard(
                                            game = game,
                                            onPlayClick = {
                                                viewModel.recordGamePlay(game)
                                                onPlayGame(game)
                                            },
                                            onCardClick = { selectedDetailGame = it },
                                            onFavoriteClick = { viewModel.toggleFavorite(it) },
                                            modifier = Modifier.width(170.dp)
                                        )
                                    }
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(SurfaceDark)
                                        .border(1.dp, SurfaceBorder, RoundedCornerShape(16.dp))
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "No games played recently. Tap any game to start playing!",
                                        fontSize = 12.sp,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    // Popular Games Grid Title
                    item(span = { GridItemSpan(2) }) {
                        SectionTitle(
                            title = "POPULAR GAMES",
                            onSeeAll = { onNavigateToLibrary(null) }
                        )
                    }

                    // Popular Games Grid Items
                    items(popularGames.ifEmpty { allGames.take(6) }) { game ->
                        Box(modifier = Modifier.padding(horizontal = 8.dp)) {
                            GameCard(
                                game = game,
                                onPlayClick = {
                                    viewModel.recordGamePlay(game)
                                    onPlayGame(game)
                                },
                                onCardClick = { selectedDetailGame = it },
                                onFavoriteClick = { viewModel.toggleFavorite(it) }
                            )
                        }
                    }
                }
            }
        }

        // Game Detail Bottom Sheet
        if (selectedDetailGame != null) {
            GameDetailBottomSheet(
                game = selectedDetailGame,
                onDismiss = { selectedDetailGame = null },
                onPlayClick = { game ->
                    viewModel.recordGamePlay(game)
                    onPlayGame(game)
                },
                onFavoriteClick = { viewModel.toggleFavorite(it) }
            )
        }
    }
}

@Composable
fun SectionTitle(
    title: String,
    onSeeAll: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(NeonCyan)
            )
            Text(
                text = title.uppercase(),
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                color = TextPrimary,
                letterSpacing = 0.5.sp
            )
        }

        onSeeAll?.let {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { it() }
                    .padding(4.dp)
            ) {
                Text(
                    text = "See All",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeonPink
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = NeonPink,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}
