package dev.boardmydelulu.anupam.navigation

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dev.boardmydelulu.anupam.ui.BoardViewModel
import dev.boardmydelulu.anupam.ui.screen.HomeScreen
import dev.boardmydelulu.anupam.ui.screen.MemePreviewOverlay
import dev.boardmydelulu.anupam.ui.screen.MemesScreen
import dev.boardmydelulu.anupam.ui.screen.PlayerScreen
import dev.boardmydelulu.anupam.ui.screen.SavedLibraryScreen
import dev.boardmydelulu.anupam.ui.screen.SettingsScreen
import dev.boardmydelulu.anupam.ui.screen.StickersScreen
import dev.boardmydelulu.anupam.ui.screen.WallpaperPreviewOverlay
import dev.boardmydelulu.anupam.ui.screen.WallpapersScreen
import dev.boardmydelulu.anupam.util.LocalLowBatteryMode
import dev.boardmydelulu.anupam.util.SoundPlayer

@Composable
fun BoardApp(viewModel: BoardViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showMainNav = currentRoute in BottomNavItem.entries.map { it.route }
    val lowBattery = LocalLowBatteryMode.current

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val playingSoundId by SoundPlayer.playingSoundId.collectAsStateWithLifecycle()
    val bufferingSoundId by SoundPlayer.bufferingSoundId.collectAsStateWithLifecycle()
    val playingTitle by SoundPlayer.playingSoundTitle.collectAsStateWithLifecycle()
    val isAudioActive = playingSoundId != null || bufferingSoundId != null

    // Auto-hide pilled navbar when user drags up (scrolling down) and reveal when dragging down
    var isNavBarVisible by remember { mutableStateOf(true) }
    LaunchedEffect(currentRoute) {
        isNavBarVisible = true
    }

    val autoHideConnection = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (consumed.y < -12f) {
                    isNavBarVisible = false
                } else if (consumed.y > 10f) {
                    isNavBarVisible = true
                }
                return Offset.Zero
            }
        }
    }

    val navigateTab: (String) -> Unit = { route ->
        isNavBarVisible = true
        navController.navigate(route) {
            popUpTo(navController.graph.startDestinationId) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .nestedScroll(autoHideConnection)
    ) {
        val useRail = maxWidth >= 600.dp

        Box(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                if (showMainNav && useRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        BottomNavItem.entries.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTab(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.icon,
                                        contentDescription = item.label
                                    )
                                }
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME,
                    enterTransition = { if (lowBattery) EnterTransition.None else fadeIn(tween(140)) },
                    exitTransition = { if (lowBattery) ExitTransition.None else fadeOut(tween(100)) },
                    modifier = Modifier.weight(1f)
                ) {
                    composable(Routes.HOME) {
                        HomeScreen(
                            onSoundClick = { id -> navController.navigate(Routes.playerRoute(id)) },
                            onOpenSaved = { navController.navigate(Routes.LIBRARY) },
                            onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                            viewModel = viewModel
                        )
                    }
                    composable(Routes.MEMES) {
                        MemesScreen(
                            onOpenSaved = { navController.navigate(Routes.LIBRARY) },
                            onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                            viewModel = viewModel
                        )
                    }
                    composable(Routes.WALLPAPERS) {
                        WallpapersScreen(
                            onOpenSaved = { navController.navigate(Routes.LIBRARY) },
                            onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                            viewModel = viewModel
                        )
                    }
                    composable(Routes.STICKERS) {
                        StickersScreen(
                            onOpenSaved = { navController.navigate(Routes.LIBRARY) },
                            onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                            viewModel = viewModel
                        )
                    }
                    composable(Routes.LIBRARY) {
                        SavedLibraryScreen(
                            onSoundClick = { id -> navController.navigate(Routes.playerRoute(id)) },
                            onNavigateBack = { navController.popBackStack() },
                            viewModel = viewModel
                        )
                    }
                    composable(Routes.SETTINGS) {
                        SettingsScreen(
                            onNavigateBack = { navController.popBackStack() },
                            viewModel = viewModel
                        )
                    }
                    composable(
                        route = Routes.PLAYER,
                        arguments = listOf(navArgument("soundId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val encoded = backStackEntry.arguments?.getString("soundId") ?: ""
                        val soundId = Uri.decode(encoded)
                        PlayerScreen(
                            soundId = soundId,
                            onNavigateBack = { navController.popBackStack() },
                            onTagSearch = { tag ->
                                viewModel.searchSoundsFromTag(tag)
                                navController.popBackStack()
                                navigateTab(Routes.HOME)
                            },
                            viewModel = viewModel
                        )
                    }
                }
            }

            // Floating Dock: Now Playing Stop Bar + Auto-Hiding Icon-Only Instagram Pilled Navbar
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AnimatedVisibility(
                    visible = isAudioActive,
                    enter = fadeIn(tween(150)) + slideInVertically(tween(150)) { it / 2 },
                    exit = fadeOut(tween(120)) + slideOutVertically(tween(120)) { it / 2 }
                ) {
                    NowPlayingBar(
                        title = playingTitle ?: "Playing audio",
                        isBuffering = bufferingSoundId != null && playingSoundId == null,
                        onStop = { SoundPlayer.stop() }
                    )
                }

                AnimatedVisibility(
                    visible = showMainNav && !useRail && isNavBarVisible,
                    enter = fadeIn(tween(160)) + slideInVertically(tween(180)) { it },
                    exit = fadeOut(tween(140)) + slideOutVertically(tween(160)) { it }
                ) {
                    InstagramPilledNavBar(
                        currentRoute = currentRoute,
                        onSelectRoute = navigateTab
                    )
                }
            }
        }
    }

    // Full-Fit Vertical Swipeable Wallpaper Preview
    uiState.previewSession?.let { session ->
        WallpaperPreviewOverlay(
            items = session.items,
            initialIndex = session.initialIndex,
            favoriteIds = uiState.favoriteWallpaperIds,
            onDismiss = { viewModel.closeWallpaperPreview() },
            onToggleFavorite = { wp -> viewModel.toggleFavoriteWallpaper(wp) },
            onLoadMore = { viewModel.loadMoreWallpapers() }
        )
    }

    // Fullscreen Vertical Swipeable Meme / Sticker / GIF Preview
    uiState.memePreviewSession?.let { session ->
        MemePreviewOverlay(
            items = session.items,
            initialIndex = session.initialIndex,
            onDismiss = { viewModel.closeMemePreview() },
            onLoadMore = {
                if (session.fromStickers) viewModel.loadMoreStickers()
                else viewModel.loadMoreMemes()
            }
        )
    }
}

@Composable
private fun NowPlayingBar(
    title: String,
    isBuffering: Boolean,
    onStop: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(50))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.GraphicEq,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.background,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.background,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isBuffering) "Buffering audio..." else "Playing · Background ready",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.background.copy(alpha = 0.72f),
                    maxLines = 1
                )
            }
            Spacer(Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFFEF4444),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onStop)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Stop,
                        contentDescription = "Stop Audio",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Stop",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun InstagramPilledNavBar(
    currentRoute: String?,
    onSelectRoute: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .widthIn(min = 240.dp, max = 300.dp)
            .height(54.dp)
            .shadow(12.dp, RoundedCornerShape(32.dp), ambientColor = Color.Black.copy(alpha = 0.08f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem.entries.forEach { item ->
                val selected = currentRoute == item.route
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(
                            if (selected) MaterialTheme.colorScheme.primaryContainer
                            else Color.Transparent
                        )
                        .clickable { onSelectRoute(item.route) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.icon,
                        contentDescription = item.label,
                        tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }
        }
    }
}
