package com.devilgamehub.ui.screens.settings

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.Logout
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devilgamehub.data.model.UserPreferences
import com.devilgamehub.ui.components.GlassHeader
import com.devilgamehub.ui.theme.*

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onLogout: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {}
) {
    val context = LocalContext.current
    val userPrefs by viewModel.userPreferences.collectAsState()
    val isDeletingAccount by viewModel.isDeletingAccount.collectAsState()
    val deletionError by viewModel.deletionError.collectAsState()

    var showLogoutDialog by remember { mutableStateOf(false) }
    var showStep1DeleteDialog by remember { mutableStateOf(false) }
    var showStep2DeleteDialog by remember { mutableStateOf(false) }
    var showClearCacheDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showDownloadLocationDialog by remember { mutableStateOf(false) }
    var modalTitle by remember { mutableStateOf<String?>(null) }
    var modalText by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 115.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // 1. Top Glass Header
            item {
                GlassHeader(
                    userName = userPrefs.userName,
                    subtitle = "DYNAMIC GAME PLATFORM",
                    onProfileClick = onNavigateToProfile
                )
            }

            // 2. Settings Hero Banner Card
            item {
                SettingsHeroBanner(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            // 3. Grouped Section: Account
            item {
                SettingsGroupCard(
                    groupIcon = Icons.Default.Person,
                    groupTitle = "Account",
                    borderColor = NeonPurple,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    SettingsNavigationRow(
                        icon = Icons.Default.Edit,
                        title = "Edit Profile",
                        subtitle = "Change your name, photo and bio",
                        iconTint = NeonPink,
                        onClick = {
                            modalTitle = "Edit Profile"
                            modalText = "Use the Profile tab to edit your displayName and view permanent UID."
                        }
                    )
                    HorizontalDivider(color = SurfaceBorder)
                    SettingsNavigationRow(
                        icon = Icons.Default.Security,
                        title = "Account & Security",
                        subtitle = "Password, linked accounts and security",
                        iconTint = NeonCyan,
                        onClick = {
                            modalTitle = "Account & Security"
                            modalText = "Account: ${userPrefs.userEmail}\nStatus: Protected via Google Authentication"
                        }
                    )
                    HorizontalDivider(color = SurfaceBorder)
                    SettingsNavigationRow(
                        icon = Icons.Default.Lock,
                        title = "Privacy",
                        subtitle = "Control your data and visibility",
                        iconTint = NeonPink,
                        onClick = {
                            modalTitle = "Privacy Policy"
                            modalText = "Your profile status and play statistics are protected by Devil Game Hub Privacy Policy."
                        }
                    )
                }
            }

            // 4. Grouped Section: App Preferences
            item {
                SettingsGroupCard(
                    groupIcon = Icons.Default.Tune,
                    groupTitle = "App Preferences",
                    borderColor = NeonCyan,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    SettingsValueRow(
                        icon = Icons.Default.Palette,
                        title = "Theme",
                        value = userPrefs.accentTheme,
                        iconTint = NeonCyan,
                        onClick = { showThemeDialog = true }
                    )
                    HorizontalDivider(color = SurfaceBorder)
                    SettingsValueRow(
                        icon = Icons.Default.Language,
                        title = "App Language",
                        value = userPrefs.language,
                        iconTint = NeonPurple,
                        onClick = { showLanguageDialog = true }
                    )
                    HorizontalDivider(color = SurfaceBorder)
                    SettingsValueRow(
                        icon = Icons.Default.Folder,
                        title = "Download Location",
                        value = userPrefs.downloadLocation,
                        iconTint = NeonCyan,
                        onClick = { showDownloadLocationDialog = true }
                    )
                }
            }

            // 5. Grouped Section: Notifications
            item {
                SettingsGroupCard(
                    groupIcon = Icons.Default.Notifications,
                    groupTitle = "Notifications",
                    borderColor = NeonPink,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    SettingsSwitchRow(
                        icon = Icons.Default.NotificationsActive,
                        title = "Push Notifications",
                        subtitle = "Get game updates, rewards and friend requests",
                        iconTint = NeonPink,
                        checked = userPrefs.pushNotificationsEnabled,
                        onCheckedChange = { viewModel.setPushNotificationsEnabled(it) }
                    )
                    HorizontalDivider(color = SurfaceBorder)
                    SettingsSwitchRow(
                        icon = Icons.Default.Download,
                        title = "Game Updates",
                        subtitle = "Notify when a game update is available",
                        iconTint = NeonCyan,
                        checked = userPrefs.gameUpdatesEnabled,
                        onCheckedChange = { viewModel.setGameUpdatesEnabled(it) }
                    )
                    HorizontalDivider(color = SurfaceBorder)
                    SettingsSwitchRow(
                        icon = Icons.Default.CardGiftcard,
                        title = "Events & Rewards",
                        subtitle = "Get notified about events and daily rewards",
                        iconTint = NeonPink,
                        checked = userPrefs.eventsRewardsEnabled,
                        onCheckedChange = { viewModel.setEventsRewardsEnabled(it) }
                    )
                }
            }

            // 6. Grouped Section: Gaming
            item {
                SettingsGroupCard(
                    groupIcon = Icons.Default.SportsEsports,
                    groupTitle = "Gaming",
                    borderColor = NeonPurple,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    SettingsSwitchRow(
                        icon = Icons.Default.Autorenew,
                        title = "Auto Update Games",
                        subtitle = "Automatically update downloaded games",
                        iconTint = NeonPurple,
                        checked = userPrefs.autoUpdateGamesEnabled,
                        onCheckedChange = { viewModel.setAutoUpdateGamesEnabled(it) }
                    )
                    HorizontalDivider(color = SurfaceBorder)
                    SettingsSwitchRow(
                        icon = Icons.Default.RocketLaunch,
                        title = "Game Boost",
                        subtitle = "Improve game performance and stability",
                        iconTint = NeonCyan,
                        checked = userPrefs.gameBoostEnabled,
                        onCheckedChange = { viewModel.setGameBoostEnabled(it) }
                    )
                    HorizontalDivider(color = SurfaceBorder)
                    SettingsValueRow(
                        icon = Icons.Default.Delete,
                        title = "Clear Cache",
                        subtitle = "Free up space and remove temporary files",
                        value = "128 MB",
                        iconTint = NeonPink,
                        onClick = { showClearCacheDialog = true }
                    )
                }
            }

            // 7. Grouped Section: Danger Zone (Delete Account)
            item {
                SettingsGroupCard(
                    groupIcon = Icons.Default.Warning,
                    groupTitle = "Danger Zone",
                    borderColor = NeonRed,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    SettingsNavigationRow(
                        icon = Icons.Default.DeleteForever,
                        title = "Delete My Account",
                        subtitle = "Permanently remove your profile and all data",
                        iconTint = NeonRed,
                        onClick = { showStep1DeleteDialog = true }
                    )
                }
            }

            // 8. Grouped Section: About
            item {
                SettingsGroupCard(
                    groupIcon = Icons.Default.Info,
                    groupTitle = "About",
                    borderColor = NeonCyan,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    SettingsValueRow(
                        icon = Icons.Default.Info,
                        title = "About Devil Game Hub",
                        subtitle = "App version, terms and privacy policy",
                        value = "v1.4.0",
                        iconTint = NeonCyan,
                        onClick = {
                            modalTitle = "About Devil Game Hub"
                            modalText = "Devil Game Hub v1.4.0\nDynamic Gaming Platform\nBuilt with Kotlin & Jetpack Compose"
                        }
                    )
                    HorizontalDivider(color = SurfaceBorder)
                    SettingsNavigationRow(
                        icon = Icons.AutoMirrored.Filled.Help,
                        title = "Help & Support",
                        subtitle = "Get help, report issues or contact us",
                        iconTint = NeonPurple,
                        onClick = {
                            modalTitle = "Help & Support"
                            modalText = "Email: support@devilgamehub.com\nDiscord: discord.gg/devilgamehub"
                        }
                    )
                }
            }

            // 9. Logout Button
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    OutlinedButton(
                        onClick = { showLogoutDialog = true },
                        shape = RoundedCornerShape(20.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, NeonRed),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonRed),
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .height(52.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Logout",
                            tint = NeonRed,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Log Out",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeonRed
                        )
                    }
                }
            }
        }

        // STEP 1: Delete Account Warning Dialog
        if (showStep1DeleteDialog) {
            AlertDialog(
                onDismissRequest = { showStep1DeleteDialog = false },
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = NeonRed)
                        Text("Permanently Delete Account?", color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 18.sp)
                    }
                },
                text = {
                    Text(
                        text = "Deleting your Devil Game Hub account is permanent. Your profile, friends list, friend requests, messages, account data and other associated personal data will be permanently deleted. You will no longer be able to access your account, and this action cannot be undone.\n\nAre you sure you want to permanently delete your account?",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showStep1DeleteDialog = false
                            showStep2DeleteDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonRed),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("I Understand", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showStep1DeleteDialog = false }) {
                        Text("Cancel", color = TextSecondary)
                    }
                },
                containerColor = SurfaceDark
            )
        }

        // STEP 2: Final Confirmation Dialog
        if (showStep2DeleteDialog) {
            AlertDialog(
                onDismissRequest = {
                    if (!isDeletingAccount) showStep2DeleteDialog = false
                },
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.DeleteForever, contentDescription = null, tint = NeonRed)
                        Text("Final Confirmation", color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 18.sp)
                    }
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "This action is permanent and irreversible. Tapping 'Delete My Account' will permanently wipe all your data from Firebase immediately.",
                            color = TextSecondary,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )

                        if (deletionError != null) {
                            Text(
                                text = deletionError!!,
                                color = NeonRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.deleteAccount(context) {
                                showStep2DeleteDialog = false
                                Toast.makeText(context, "Your account has been permanently deleted.", Toast.LENGTH_LONG).show()
                                onLogout()
                            }
                        },
                        enabled = !isDeletingAccount,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonRed),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        if (isDeletingAccount) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Delete My Account", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            viewModel.clearDeletionError()
                            showStep2DeleteDialog = false
                        },
                        enabled = !isDeletingAccount
                    ) {
                        Text("Cancel", color = TextSecondary)
                    }
                },
                containerColor = SurfaceDark
            )
        }

        // Logout Confirmation Dialog
        if (showLogoutDialog) {
            AlertDialog(
                onDismissRequest = { showLogoutDialog = false },
                title = { Text("Sign Out?", color = TextPrimary, fontWeight = FontWeight.Bold) },
                text = { Text("Are you sure you want to sign out of Devil Game Hub? You will need to sign in with Google again.", color = TextSecondary) },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showLogoutDialog = false
                            viewModel.logout { onLogout() }
                        }
                    ) {
                        Text("Sign Out", color = NeonRed, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showLogoutDialog = false }) {
                        Text("Cancel", color = TextSecondary)
                    }
                },
                containerColor = SurfaceDark
            )
        }

        // Theme Selection Dialog
        if (showThemeDialog) {
            AlertDialog(
                onDismissRequest = { showThemeDialog = false },
                title = { Text("Select Theme", color = TextPrimary, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        UserPreferences.ACCENT_THEMES.forEach { theme ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (theme == userPrefs.accentTheme) SurfaceLightDark else Color.Transparent)
                                    .clickable {
                                        viewModel.setAccentTheme(theme)
                                        showThemeDialog = false
                                        Toast.makeText(context, "Theme set to $theme", Toast.LENGTH_SHORT).show()
                                    }
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = theme,
                                    color = if (theme == userPrefs.accentTheme) NeonCyan else TextPrimary,
                                    fontWeight = if (theme == userPrefs.accentTheme) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showThemeDialog = false }) {
                        Text("Close", color = NeonCyan)
                    }
                },
                containerColor = SurfaceDark
            )
        }

        // Language Selection Dialog
        if (showLanguageDialog) {
            AlertDialog(
                onDismissRequest = { showLanguageDialog = false },
                title = { Text("Select App Language", color = TextPrimary, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        UserPreferences.LANGUAGES.forEach { lang ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (lang == userPrefs.language) SurfaceLightDark else Color.Transparent)
                                    .clickable {
                                        viewModel.setLanguage(lang)
                                        showLanguageDialog = false
                                        Toast.makeText(context, "Language set to $lang", Toast.LENGTH_SHORT).show()
                                    }
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = lang,
                                    color = if (lang == userPrefs.language) NeonCyan else TextPrimary,
                                    fontWeight = if (lang == userPrefs.language) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showLanguageDialog = false }) {
                        Text("Close", color = NeonCyan)
                    }
                },
                containerColor = SurfaceDark
            )
        }

        // Download Location Dialog
        if (showDownloadLocationDialog) {
            AlertDialog(
                onDismissRequest = { showDownloadLocationDialog = false },
                title = { Text("Select Download Location", color = TextPrimary, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        UserPreferences.DOWNLOAD_LOCATIONS.forEach { loc ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (loc == userPrefs.downloadLocation) SurfaceLightDark else Color.Transparent)
                                    .clickable {
                                        viewModel.setDownloadLocation(loc)
                                        showDownloadLocationDialog = false
                                        Toast.makeText(context, "Download path updated", Toast.LENGTH_SHORT).show()
                                    }
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = loc,
                                    color = if (loc == userPrefs.downloadLocation) NeonCyan else TextPrimary,
                                    fontWeight = if (loc == userPrefs.downloadLocation) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showDownloadLocationDialog = false }) {
                        Text("Close", color = NeonCyan)
                    }
                },
                containerColor = SurfaceDark
            )
        }

        // Clear Cache Confirmation Dialog
        if (showClearCacheDialog) {
            AlertDialog(
                onDismissRequest = { showClearCacheDialog = false },
                title = { Text("Clear Cache?", color = TextPrimary, fontWeight = FontWeight.Bold) },
                text = { Text("Are you sure you want to clear 128 MB of temporary game cache and WebGL buffers?", color = TextSecondary) },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showClearCacheDialog = false
                            viewModel.clearHistory()
                            Toast.makeText(context, "128 MB Cache Cleared!", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Text("Clear Cache", color = NeonRed, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showClearCacheDialog = false }) {
                        Text("Cancel", color = TextSecondary)
                    }
                },
                containerColor = SurfaceDark
            )
        }

        // Modal Sheet Info
        if (modalTitle != null) {
            AlertDialog(
                onDismissRequest = { modalTitle = null },
                title = { Text(modalTitle!!, color = TextPrimary, fontWeight = FontWeight.Bold) },
                text = { Text(modalText ?: "", color = TextSecondary, fontSize = 13.sp) },
                confirmButton = {
                    TextButton(onClick = { modalTitle = null }) {
                        Text("Close", color = NeonCyan, fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = SurfaceDark
            )
        }
    }
}

@Composable
fun SettingsHeroBanner(modifier: Modifier = Modifier) {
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
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings Icon",
                            tint = NeonPurple,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Text(
                        text = "Settings",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Customize your experience",
                    fontSize = 12.sp,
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
fun SettingsGroupCard(
    groupIcon: ImageVector,
    groupTitle: String,
    borderColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, borderColor.copy(alpha = 0.6f), RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = groupIcon,
                    contentDescription = null,
                    tint = borderColor,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = groupTitle,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            content()
        }
    }
}

@Composable
fun SettingsNavigationRow(
    icon: ImageVector,
    title: String,
    subtitle: String = "",
    iconTint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(SurfaceLightDark)
                    .border(1.dp, iconTint.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(14.dp)
        )
    }
}

@Composable
fun SettingsValueRow(
    icon: ImageVector,
    title: String,
    subtitle: String = "",
    value: String,
    iconTint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(SurfaceLightDark)
                    .border(1.dp, iconTint.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = value,
                fontSize = 12.sp,
                color = TextSecondary,
                fontWeight = FontWeight.Medium
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconTint: Color,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f).padding(end = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(SurfaceLightDark)
                    .border(1.dp, iconTint.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = VoidBlack,
                checkedTrackColor = NeonCyan,
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = SurfaceLightDark
            )
        )
    }
}
