package dev.boardmydelulu.anupam.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.boardmydelulu.anupam.ui.BoardViewModel
import dev.boardmydelulu.anupam.ui.HomeCategory
import dev.boardmydelulu.anupam.ui.components.CompactSearchFilterBar
import dev.boardmydelulu.anupam.ui.components.InfiniteGridPaginationEffect
import dev.boardmydelulu.anupam.ui.components.StudioTopHeader
import dev.boardmydelulu.anupam.ui.regions
import dev.boardmydelulu.anupam.util.ConnectivityUtil
import dev.boardmydelulu.anupam.util.SoundPlayer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onSoundClick: (String) -> Unit,
    onOpenSaved: () -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: BoardViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val playingSoundId by SoundPlayer.playingSoundId.collectAsStateWithLifecycle()
    val bufferingSoundId by SoundPlayer.bufferingSoundId.collectAsStateWithLifecycle()

    var showRegionSheet by remember { mutableStateOf(false) }
    var regionSearch by remember { mutableStateOf("") }
    val gridState = rememberLazyGridState()
    val isOnline = remember(uiState.homeSounds, uiState.isRefreshingHome) {
        ConnectivityUtil.isOnline(context)
    }

    InfiniteGridPaginationEffect(
        gridState = gridState,
        isLoading = uiState.isHomeLoading,
        isLoadingMore = uiState.isLoadingMoreHome,
        hasMore = uiState.hasMoreHome,
        itemCount = uiState.homeSounds.size,
        onLoadMore = { viewModel.loadNextHomePage() }
    )

    Column(modifier = modifier.fillMaxSize()) {
        StudioTopHeader(
            title = "BoardMyDelulu",
            onOpenSaved = onOpenSaved,
            onOpenSettings = onOpenSettings,
            trailingExtra = {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .clickable { showRegionSheet = true }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = uiState.selectedRegion.flag,
                            fontSize = 17.sp
                        )
                    }
                }
            }
        )

        CompactSearchFilterBar(
            query = uiState.homeSearchQuery,
            onQueryChange = { viewModel.updateHomeSearch(it) },
            placeholder = "Search sounds, memes...",
            activeFilterLabel = if (uiState.homeSearchQuery.isBlank()) uiState.homeCategory.label else "Filter",
            filterOptions = HomeCategory.entries.map { it to it.label },
            selectedFilter = uiState.homeCategory,
            onSelectFilter = { viewModel.switchCategory(it) }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (uiState.homeSearchQuery.isNotBlank()) {
                    "Results for \"${uiState.homeSearchQuery}\""
                } else {
                    "${uiState.homeCategory.label} · ${uiState.selectedRegion.name}"
                },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (!isOnline) "Offline cache" else "Hold pad to share",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = if (!isOnline) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .clickable { viewModel.shuffleVisibleSounds() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Shuffle,
                            contentDescription = "Shuffle",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        PullToRefreshBox(
            isRefreshing = uiState.isRefreshingHome,
            onRefresh = { viewModel.refreshHome() },
            modifier = Modifier.weight(1f)
        ) {
            when {
                uiState.isHomeLoading && uiState.homeSounds.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(30.dp),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.5.dp
                        )
                    }
                }
                uiState.homeSounds.isEmpty() && uiState.homeError != null -> {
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
                                text = uiState.homeError ?: "Connect to internet to load sounds",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(onClick = { viewModel.refreshHome() }) { Text("Retry") }
                        }
                    }
                }
                else -> {
                    LazyVerticalGrid(
                        state = gridState,
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 2.dp, bottom = 92.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        itemsIndexed(
                            items = uiState.homeSounds,
                            key = { _, sound -> "home_${sound.id}" }
                        ) { index, sound ->
                            SoundCard(
                                sound = sound,
                                index = index,
                                isFavorite = uiState.favoriteIds.contains(sound.id),
                                isPlaying = playingSoundId == sound.id,
                                isBuffering = bufferingSoundId == sound.id,
                                onTap = { SoundPlayer.play(context, sound.id, sound.mp3, sound.title) },
                                onOpenDetail = { onSoundClick(sound.id) },
                                onFavoriteClick = { viewModel.toggleFavorite(sound) }
                            )
                        }

                        if (uiState.homeSounds.isNotEmpty() && uiState.hasMoreHome) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (uiState.isLoadingMoreHome) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(22.dp),
                                            color = MaterialTheme.colorScheme.primary,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Button(
                                            onClick = { viewModel.loadNextHomePage() },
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

    if (showRegionSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showRegionSheet = false
                regionSearch = ""
            },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(horizontal = 18.dp)) {
                Text(
                    text = "Select Region",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = regionSearch,
                    onValueChange = { regionSearch = it },
                    placeholder = { Text("Search country...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                val filtered = remember(regionSearch) {
                    if (regionSearch.isBlank()) regions
                    else regions.filter {
                        it.name.contains(regionSearch, ignoreCase = true) ||
                            it.code.contains(regionSearch, ignoreCase = true)
                    }
                }
                LazyColumn(
                    modifier = Modifier.height(360.dp),
                    contentPadding = PaddingValues(bottom = 20.dp)
                ) {
                    items(filtered, key = { it.code }) { region ->
                        val selected = region.code == uiState.selectedRegion.code
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    viewModel.changeRegion(region)
                                    showRegionSheet = false
                                    regionSearch = ""
                                }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${region.flag}  ${region.name}",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            if (selected) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}
