package dev.boardmydelulu.anupam.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import dev.boardmydelulu.anupam.data.model.Wallpaper
import dev.boardmydelulu.anupam.data.scraper.WallpaperCategory
import dev.boardmydelulu.anupam.ui.BoardViewModel
import dev.boardmydelulu.anupam.ui.components.CompactSearchFilterBar
import dev.boardmydelulu.anupam.ui.components.InfiniteStaggeredGridPaginationEffect
import dev.boardmydelulu.anupam.ui.components.StudioTopHeader
import dev.boardmydelulu.anupam.util.LocalLowBatteryMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WallpapersScreen(
    onOpenSaved: () -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: BoardViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val gridState = rememberLazyStaggeredGridState()

    InfiniteStaggeredGridPaginationEffect(
        gridState = gridState,
        isLoading = uiState.isWallpapersLoading,
        isLoadingMore = uiState.isLoadingMoreWallpapers,
        hasMore = uiState.hasMoreWallpapers,
        itemCount = uiState.wallpapers.size,
        onLoadMore = { viewModel.loadMoreWallpapers() }
    )

    Column(modifier = modifier.fillMaxSize()) {
        StudioTopHeader(
            title = "Wallpapers",
            onOpenSaved = onOpenSaved,
            onOpenSettings = onOpenSettings
        )

        CompactSearchFilterBar(
            query = uiState.wallpaperQuery,
            onQueryChange = { viewModel.updateWallpaperSearch(it) },
            placeholder = "Search spiderman, anime, amoled, cars...",
            activeFilterLabel = if (uiState.wallpaperQuery.isBlank()) uiState.wallpaperCategory.label else "Filter",
            filterOptions = WallpaperCategory.entries.map { it to it.label },
            selectedFilter = uiState.wallpaperCategory,
            onSelectFilter = { viewModel.switchWallpaperCategory(it) }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (uiState.wallpaperQuery.isNotBlank()) "Search · ${uiState.wallpaperQuery}" else "${uiState.wallpaperCategory.label} · ${uiState.wallpapers.size}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Tap & swipe up/down",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
            )
        }

        PullToRefreshBox(
            isRefreshing = uiState.isWallpapersLoading && uiState.wallpapers.isNotEmpty(),
            onRefresh = {
                if (uiState.wallpaperQuery.isNotBlank()) viewModel.updateWallpaperSearch(uiState.wallpaperQuery)
                else viewModel.switchWallpaperCategory(uiState.wallpaperCategory, forceRefresh = true)
            },
            modifier = Modifier.weight(1f)
        ) {
            when {
                uiState.isWallpapersLoading && uiState.wallpapers.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(30.dp),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.5.dp
                        )
                    }
                }
                uiState.wallpapers.isEmpty() && uiState.wallpaperError != null -> {
                    Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Filled.CloudOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = uiState.wallpaperError ?: "No wallpapers found",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(onClick = { viewModel.switchWallpaperCategory(uiState.wallpaperCategory, forceRefresh = true) }) {
                                Text("Retry")
                            }
                        }
                    }
                }
                else -> {
                    // Edge-to-edge 2-Column Natural-Aspect Wallpaper Cards (Zero black edges/padding!)
                    LazyVerticalStaggeredGrid(
                        state = gridState,
                        columns = StaggeredGridCells.Fixed(2),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 2.dp, bottom = 92.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalItemSpacing = 8.dp
                    ) {
                        itemsIndexed(
                            items = uiState.wallpapers,
                            key = { _, wp -> "wp_${wp.id}" }
                        ) { index, wallpaper ->
                            FullFitWallpaperCard(
                                wallpaper = wallpaper,
                                onClick = { viewModel.openWallpaperPreview(uiState.wallpapers, index) }
                            )
                        }

                        if (uiState.wallpapers.isNotEmpty() && uiState.hasMoreWallpapers) {
                            item(span = StaggeredGridItemSpan.FullLine) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (uiState.isLoadingMoreWallpapers) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(22.dp),
                                            color = MaterialTheme.colorScheme.primary,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Button(
                                            onClick = { viewModel.loadMoreWallpapers() },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                                contentColor = MaterialTheme.colorScheme.onSurface
                                            )
                                        ) {
                                            Text("Load More", style = MaterialTheme.typography.labelLarge)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FullFitWallpaperCard(
    wallpaper: Wallpaper,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lowBattery = LocalLowBatteryMode.current
    val request = remember(wallpaper.thumbUrl, lowBattery) {
        ImageRequest.Builder(context)
            .data(wallpaper.thumbUrl)
            .crossfade(if (lowBattery) 0 else 140)
            .build()
    }

    // Match container shape to the wallpaper's natural aspect ratio so there are zero black bars/edges
    val naturalRatio = remember(wallpaper.width, wallpaper.height) {
        if (wallpaper.width > 0 && wallpaper.height > 0) {
            (wallpaper.width.toFloat() / wallpaper.height.toFloat()).coerceIn(0.48f, 1.42f)
        } else {
            0.62f
        }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(naturalRatio)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = request,
                contentDescription = wallpaper.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            if (wallpaper.width >= 2000 || wallpaper.height >= 3000) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.Black.copy(alpha = 0.58f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(7.dp)
                ) {
                    Text(
                        text = "4K",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}
