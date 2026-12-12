package com.devilgamehub.ui.screens.library

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.devilgamehub.data.model.Categories
import com.devilgamehub.data.model.Category
import com.devilgamehub.data.model.Game
import com.devilgamehub.data.repository.GamesState
import com.devilgamehub.ui.components.*
import com.devilgamehub.ui.theme.*

@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel,
    onPlayGame: (Game) -> Unit,
    initialCategory: Category? = null,
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {}
) {
    val gamesState by viewModel.gamesState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val filteredGames by viewModel.filteredGames.collectAsState()
    val sortOption by viewModel.sortOption.collectAsState()
    val userPrefs by viewModel.repository.userPreferences.collectAsState()

    var selectedDetailGame by remember { mutableStateOf<Game?>(null) }
    var selectedShortcut by remember { mutableStateOf("Trending") }
    var sortDropdownExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(initialCategory) {
        if (initialCategory != null) {
            viewModel.selectCategory(initialCategory)
        } else {
            viewModel.selectCategory(Categories.ALL)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        when (gamesState) {
            is GamesState.Loading -> {
                LoadingScreen(message = "Loading Games...")
            }
            else -> {
                val rawGames = (gamesState as? GamesState.Success)?.games ?: emptyList()
                val featuredList = rawGames.filter { it.isFeatured }.ifEmpty { rawGames.take(3) }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    contentPadding = PaddingValues(bottom = 115.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    // 1. Top App Header & Hero Banner
                    item(span = { GridItemSpan(3) }) {
                        Column {
                            GlassHeader(
                                userName = userPrefs.userName,
                                subtitle = "DYNAMIC GAME PLATFORM",
                                onProfileClick = onNavigateToProfile
                            )

                            GamesHeroBanner(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // 2. Search Bar with Filter/Tune Button
                    item(span = { GridItemSpan(3) }) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(SurfaceDark)
                                .border(1.dp, SurfaceBorder, RoundedCornerShape(20.dp))
                                .padding(horizontal = 14.dp, vertical = 2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { viewModel.updateSearchQuery(it) },
                                    placeholder = {
                                        Text(
                                            text = "Search games, categories or tags...",
                                            fontSize = 12.sp,
                                            color = TextMuted
                                        )
                                    },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color.Transparent,
                                        unfocusedBorderColor = Color.Transparent,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(SurfaceLightDark)
                                        .border(1.dp, SurfaceBorder, RoundedCornerShape(12.dp))
                                        .clickable {
                                            sortDropdownExpanded = !sortDropdownExpanded
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Tune,
                                        contentDescription = "Filter",
                                        tint = NeonCyan,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    // 3. Category Shortcuts Row (Trending, Popular, Multiplayer, Offline, Events, All Games)
                    item(span = { GridItemSpan(3) }) {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            val shortcuts = listOf(
                                ShortcutItem("Trending", Icons.Default.Whatshot, NeonCyan),
                                ShortcutItem("Popular", Icons.Default.Star, NeonPurple),
                                ShortcutItem("Multiplayer", Icons.Default.SportsEsports, NeonPink),
                                ShortcutItem("Offline", Icons.Default.WifiOff, NeonGreen),
                                ShortcutItem("Events", Icons.Default.EmojiEvents, NeonAmber),
                                ShortcutItem("All Games", Icons.Default.GridView, TextPrimary)
                            )

                            items(shortcuts) { item ->
                                val isSelected = selectedShortcut == item.label
                                ShortcutBadgeCard(
                                    shortcut = item,
                                    isSelected = isSelected,
                                    onClick = {
                                        selectedShortcut = item.label
                                        if (item.label == "All Games") viewModel.selectCategory(Categories.ALL)
                                        else if (item.label == "Popular") viewModel.setSortOption(SortOption.POPULAR)
                                    }
                                )
                            }
                        }
                    }

                    // 4. Featured Games Banner Carousel (King of Mumbai Lead)
                    if (featuredList.isNotEmpty()) {
                        item(span = { GridItemSpan(3) }) {
                            GamesFeaturedBanner(
                                featuredGame = featuredList.first(),
                                onPlayClick = { game ->
                                    viewModel.recordGamePlay(game)
                                    onPlayGame(game)
                                },
                                onCardClick = { selectedDetailGame = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }
                    }

                    // 5. Game Categories Section
                    item(span = { GridItemSpan(3) }) {
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            SectionHeaderRow(
                                title = "Game Categories",
                                icon = Icons.Default.SportsEsports,
                                onSeeAll = { viewModel.selectCategory(Categories.ALL) }
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                val catList = listOf(
                                    Categories.ACTION,
                                    Categories.ARCADE,
                                    Categories.RACING,
                                    Categories.PUZZLE,
                                    Categories.SPORTS,
                                    Categories.STRATEGY
                                )

                                items(catList) { cat ->
                                    val isSelected = selectedCategory.id == cat.id
                                    GameCategoryIconCard(
                                        category = cat,
                                        isSelected = isSelected,
                                        onClick = { viewModel.selectCategory(cat) }
                                    )
                                }
                            }
                        }
                    }

                    // 6. All Games Section Header + Sort Dropdown
                    item(span = { GridItemSpan(3) }) {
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
                                Icon(
                                    imageVector = Icons.Default.SportsEsports,
                                    contentDescription = null,
                                    tint = NeonCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "All Games (${filteredGames.size})",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    color = TextPrimary
                                )
                            }

                            // Sort Dropdown Button
                            Box {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(SurfaceDark)
                                        .border(1.dp, SurfaceBorder, RoundedCornerShape(10.dp))
                                        .clickable { sortDropdownExpanded = !sortDropdownExpanded }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = when (sortOption) {
                                            SortOption.POPULAR -> "Sort: Popular"
                                            SortOption.RATING -> "Sort: Rating"
                                            SortOption.TITLE_AZ -> "Sort: Title"
                                        },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextSecondary
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = null,
                                        tint = TextSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                DropdownMenu(
                                    expanded = sortDropdownExpanded,
                                    onDismissRequest = { sortDropdownExpanded = false },
                                    modifier = Modifier.background(SurfaceDark)
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Sort by Popularity", color = TextPrimary, fontSize = 12.sp) },
                                        onClick = {
                                            viewModel.setSortOption(SortOption.POPULAR)
                                            sortDropdownExpanded = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Sort by Rating", color = TextPrimary, fontSize = 12.sp) },
                                        onClick = {
                                            viewModel.setSortOption(SortOption.RATING)
                                            sortDropdownExpanded = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Sort Title A-Z", color = TextPrimary, fontSize = 12.sp) },
                                        onClick = {
                                            viewModel.setSortOption(SortOption.TITLE_AZ)
                                            sortDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Empty state
                    if (filteredGames.isEmpty()) {
                        item(span = { GridItemSpan(3) }) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(250.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.SearchOff,
                                        contentDescription = null,
                                        tint = TextMuted,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "No Games Found",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Try adjusting your search terms or category filter.",
                                        fontSize = 12.sp,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    // 7. All Games Responsive Grid (3 Columns)
                    items(filteredGames) { game ->
                        GridGameCard(
                            game = game,
                            onPlayClick = {
                                viewModel.recordGamePlay(game)
                                onPlayGame(game)
                            },
                            onCardClick = { selectedDetailGame = it }
                        )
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

data class ShortcutItem(
    val label: String,
    val icon: ImageVector,
    val tint: Color
)

@Composable
fun GamesHeroBanner(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color(0xFF1E1035), Color(0xFF0F0B1C))
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(listOf(NeonPurple, NeonCyan)),
                shape = RoundedCornerShape(22.dp)
            )
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(NeonPurple.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SportsEsports,
                            contentDescription = "Games Icon",
                            tint = NeonPurple,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Text(
                        text = "Games",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Explore, Play and Collect Your Favorite Games!",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }

            // Dual Controllers Graphic
            Canvas(modifier = Modifier.size(56.dp)) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(NeonCyan.copy(alpha = 0.4f), Color.Transparent)
                    ),
                    radius = 32.dp.toPx()
                )
                drawArc(
                    brush = Brush.sweepGradient(listOf(NeonPurple, NeonPink, NeonCyan)),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
    }
}

@Composable
fun ShortcutBadgeCard(
    shortcut: ShortcutItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) Color(0x3300F0FF) else SurfaceDark)
            .border(
                width = 1.dp,
                color = if (isSelected) NeonCyan else SurfaceBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = shortcut.icon,
                contentDescription = shortcut.label,
                tint = if (isSelected) NeonCyan else shortcut.tint,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = shortcut.label,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) NeonCyan else TextPrimary
            )
        }
    }
}

@Composable
fun GamesFeaturedBanner(
    featuredGame: Game,
    onPlayClick: (Game) -> Unit,
    onCardClick: (Game) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(22.dp))
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(listOf(NeonPurple, NeonPink, NeonCyan)),
                shape = RoundedCornerShape(22.dp)
            )
            .clickable { onCardClick(featuredGame) },
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(featuredGame.thumbnailUrl.ifEmpty { "https://images.unsplash.com/photo-1518709268805-4e9042af9f23" })
                    .crossfade(true)
                    .build(),
                contentDescription = featuredGame.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Cyber Ambient Gradient Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x2208080E),
                                Color(0xDD08080E)
                            )
                        )
                    )
            )

            // Featured Tag Badge (Top Left)
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(NeonPurple.copy(alpha = 0.85f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "★ Featured",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            // Title & Play Now Button (Bottom Row)
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = featuredGame.title.uppercase(),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = NeonAmber,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Cyan Play Now Pill Button
                Button(
                    onClick = { onPlayClick(featuredGame) },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play",
                        tint = VoidBlack,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Play Now",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = VoidBlack
                    )
                }
            }
        }
    }
}

@Composable
fun GameCategoryIconCard(
    category: Category,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val icon = when (category.id.lowercase()) {
        "action" -> Icons.Default.LocalFireDepartment
        "arcade" -> Icons.Default.SportsEsports
        "racing" -> Icons.Default.DirectionsCar
        "puzzle" -> Icons.Default.Extension
        "sports" -> Icons.Default.SportsSoccer
        "strategy" -> Icons.Default.Psychology
        else -> Icons.Default.SportsEsports
    }

    Box(
        modifier = Modifier
            .size(72.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (isSelected) Color(0x3300F0FF) else SurfaceDark)
            .border(
                width = 1.dp,
                color = if (isSelected) NeonCyan else SurfaceBorder,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = category.name,
                tint = if (isSelected) NeonCyan else NeonPurple,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = category.name,
                fontSize = 10.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) NeonCyan else TextPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
fun GridGameCard(
    game: Game,
    onPlayClick: (Game) -> Unit,
    onCardClick: (Game) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = 1.dp,
                color = SurfaceBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onCardClick(game) },
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(105.dp)
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(game.thumbnailUrl.ifEmpty { "https://images.unsplash.com/photo-1550745165-9bc0b252726f" })
                        .crossfade(true)
                        .build(),
                    contentDescription = game.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Bottom Gradient Shadow Overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0xDD08080E))
                            )
                        )
                )

                // Circular Cyan Play Button (Bottom Right)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(NeonCyan)
                        .clickable { onPlayClick(game) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play",
                        tint = VoidBlack,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(8.dp)) {
                Text(
                    text = game.title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "★ ${game.rating}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeonAmber
                    )
                    Text(
                        text = " • 120 MB",
                        fontSize = 10.sp,
                        color = TextMuted
                    )
                }
            }
        }
    }
}

@Composable
fun SectionHeaderRow(
    title: String,
    icon: ImageVector,
    onSeeAll: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = NeonCyan,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                color = TextPrimary
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { onSeeAll() }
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
