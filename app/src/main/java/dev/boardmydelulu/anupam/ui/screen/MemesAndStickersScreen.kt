package dev.boardmydelulu.anupam.ui.screen

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import dev.boardmydelulu.anupam.data.model.MemeCategory
import dev.boardmydelulu.anupam.data.model.MemeItem
import dev.boardmydelulu.anupam.ui.BoardViewModel
import dev.boardmydelulu.anupam.ui.StickerCategory
import dev.boardmydelulu.anupam.ui.components.CompactSearchFilterBar
import dev.boardmydelulu.anupam.ui.components.InfiniteGridPaginationEffect
import dev.boardmydelulu.anupam.ui.components.StudioTopHeader
import dev.boardmydelulu.anupam.util.LocalLowBatteryMode
import dev.boardmydelulu.anupam.util.MemeShareUtil
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemesScreen(
    onOpenSaved: () -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: BoardViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val gridState = rememberLazyGridState()

    InfiniteGridPaginationEffect(
        gridState = gridState,
        isLoading = uiState.isMemesLoading,
        isLoadingMore = uiState.isLoadingMoreMemes,
        hasMore = uiState.hasMoreMemes,
        itemCount = uiState.memes.size,
        onLoadMore = { viewModel.loadMoreMemes() }
    )

    Column(modifier = modifier.fillMaxSize()) {
        StudioTopHeader(
            title = "Memes & GIFs",
            onOpenSaved = onOpenSaved,
            onOpenSettings = onOpenSettings
        )

        CompactSearchFilterBar(
            query = uiState.memeQuery,
            onQueryChange = { viewModel.updateMemeSearch(it) },
            placeholder = "Search Indian & worldwide memes...",
            activeFilterLabel = if (uiState.memeQuery.isBlank()) uiState.memeCategory.label else "Filter",
            filterOptions = MemeCategory.entries.map { it to it.label },
            selectedFilter = uiState.memeCategory,
            onSelectFilter = { viewModel.switchMemeCategory(it) }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (uiState.memeQuery.isNotBlank()) "Search · ${uiState.memeQuery}" else uiState.memeCategory.label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Hold to copy / share",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
            )
        }

        PullToRefreshBox(
            isRefreshing = uiState.isMemesLoading && uiState.memes.isNotEmpty(),
            onRefresh = {
                if (uiState.memeQuery.isNotBlank()) viewModel.updateMemeSearch(uiState.memeQuery)
                else viewModel.switchMemeCategory(uiState.memeCategory, forceRefresh = true)
            },
            modifier = Modifier.weight(1f)
        ) {
            when {
                uiState.isMemesLoading && uiState.memes.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(30.dp), strokeWidth = 2.5.dp)
                    }
                }
                uiState.memes.isEmpty() && uiState.memeError != null -> {
                    MemeEmptyRetry(uiState.memeError ?: "Failed to load memes") {
                        viewModel.switchMemeCategory(uiState.memeCategory, forceRefresh = true)
                    }
                }
                else -> {
                    LazyVerticalGrid(
                        state = gridState,
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 2.dp, bottom = 92.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(
                            items = uiState.memes,
                            key = { _, item -> "meme_${item.id}" }
                        ) { index, item ->
                            MemeCardTile(
                                item = item,
                                aspectRatio = 0.86f,
                                onTap = { viewModel.openMemePreview(uiState.memes, index, fromStickers = false) }
                            )
                        }

                        if (uiState.memes.isNotEmpty() && uiState.hasMoreMemes) {
                            item(span = { GridItemSpan(2) }) {
                                LoadMoreFooter(isLoading = uiState.isLoadingMoreMemes) {
                                    viewModel.loadMoreMemes()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StickersScreen(
    onOpenSaved: () -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: BoardViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val gridState = rememberLazyGridState()

    InfiniteGridPaginationEffect(
        gridState = gridState,
        isLoading = uiState.isStickersLoading,
        isLoadingMore = uiState.isLoadingMoreStickers,
        hasMore = uiState.hasMoreStickers,
        itemCount = uiState.stickers.size,
        onLoadMore = { viewModel.loadMoreStickers() }
    )

    Column(modifier = modifier.fillMaxSize()) {
        StudioTopHeader(
            title = "Stickers",
            onOpenSaved = onOpenSaved,
            onOpenSettings = onOpenSettings
        )

        CompactSearchFilterBar(
            query = uiState.stickerQuery,
            onQueryChange = { viewModel.updateStickerSearch(it) },
            placeholder = "Search Indian, Bollywood, reaction stickers...",
            activeFilterLabel = if (uiState.stickerQuery.isBlank()) uiState.stickerCategory.label else "Filter",
            filterOptions = StickerCategory.entries.map { it to it.label },
            selectedFilter = uiState.stickerCategory,
            onSelectFilter = { viewModel.switchStickerCategory(it) }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (uiState.stickerQuery.isNotBlank()) "Stickers · ${uiState.stickerQuery}" else "${uiState.stickerCategory.label} Stickers",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Hold to copy sticker",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
            )
        }

        PullToRefreshBox(
            isRefreshing = uiState.isStickersLoading && uiState.stickers.isNotEmpty(),
            onRefresh = {
                if (uiState.stickerQuery.isNotBlank()) viewModel.updateStickerSearch(uiState.stickerQuery)
                else viewModel.switchStickerCategory(uiState.stickerCategory, forceRefresh = true)
            },
            modifier = Modifier.weight(1f)
        ) {
            when {
                uiState.isStickersLoading && uiState.stickers.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(30.dp), strokeWidth = 2.5.dp)
                    }
                }
                uiState.stickers.isEmpty() && uiState.stickerError != null -> {
                    MemeEmptyRetry(uiState.stickerError ?: "Failed to load stickers") {
                        viewModel.switchStickerCategory(uiState.stickerCategory, forceRefresh = true)
                    }
                }
                else -> {
                    LazyVerticalGrid(
                        state = gridState,
                        columns = GridCells.Fixed(3),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 2.dp, bottom = 92.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(
                            items = uiState.stickers,
                            key = { _, item -> "stk_${item.id}" }
                        ) { index, item ->
                            MemeCardTile(
                                item = item,
                                aspectRatio = 1f,
                                onTap = { viewModel.openMemePreview(uiState.stickers, index, fromStickers = true) }
                            )
                        }

                        if (uiState.stickers.isNotEmpty() && uiState.hasMoreStickers) {
                            item(span = { GridItemSpan(3) }) {
                                LoadMoreFooter(isLoading = uiState.isLoadingMoreStickers) {
                                    viewModel.loadMoreStickers()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun MemeCardTile(
    item: MemeItem,
    aspectRatio: Float,
    onTap: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val lowBattery = LocalLowBatteryMode.current
    val scope = rememberCoroutineScope()
    var showSheet by remember { mutableStateOf(false) }

    val request = remember(item.thumbUrl, lowBattery) {
        ImageRequest.Builder(context)
            .data(item.thumbUrl)
            .crossfade(if (lowBattery) 0 else 120)
            .build()
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(aspectRatio)
            .clip(RoundedCornerShape(14.dp))
            .combinedClickable(
                onClick = onTap,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    showSheet = true
                }
            )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = request,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            if (item.isAnimated) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.Black.copy(alpha = 0.58f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    Text(
                        text = if (item.source == "Sticker") "STICKER" else "GIF",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))))
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }

    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outline)

                MemeSheetOption(Icons.Filled.ContentCopy, "Copy Image / GIF to Clipboard") {
                    showSheet = false
                    scope.launch {
                        val res = MemeShareUtil.copyMediaToClipboard(context, item)
                        Toast.makeText(context, res.getOrElse { "Copy failed" }, Toast.LENGTH_SHORT).show()
                    }
                }
                MemeSheetOption(Icons.Filled.Link, "Copy Link to Clipboard") {
                    showSheet = false
                    MemeShareUtil.copyTextToClipboard(context, item.title, item.mediaUrl)
                    Toast.makeText(context, "Link copied!", Toast.LENGTH_SHORT).show()
                }
                MemeSheetOption(Icons.Filled.Share, "Share to WhatsApp, Instagram, Discord...") {
                    showSheet = false
                    scope.launch { MemeShareUtil.shareMedia(context, item) }
                }
                MemeSheetOption(Icons.Filled.Download, "Save to Gallery") {
                    showSheet = false
                    scope.launch {
                        val res = MemeShareUtil.saveToGallery(context, item)
                        Toast.makeText(
                            context,
                            res.fold(onSuccess = { "Saved to $it" }, onFailure = { "Save failed" }),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun MemePreviewOverlay(
    items: List<MemeItem>,
    initialIndex: Int,
    onDismiss: () -> Unit,
    onLoadMore: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(
        initialPage = initialIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0)),
        pageCount = { items.size }
    )
    var busyMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(pagerState.currentPage, items.size) {
        if (items.isNotEmpty() && pagerState.currentPage >= items.size - 3) {
            onLoadMore()
        }
    }

    val currentItem = items.getOrNull(pagerState.currentPage) ?: return

    Dialog(
        onDismissRequest = { if (busyMessage == null) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        BackHandler(enabled = busyMessage == null, onBack = onDismiss)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            VerticalPager(
                state = pagerState,
                beyondViewportPageCount = 1,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val meme = items[page]
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(meme.mediaUrl)
                            .placeholderMemoryCacheKey(meme.thumbUrl)
                            .crossfade(140)
                            .build(),
                        contentDescription = meme.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 76.dp, horizontal = 8.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = "${currentItem.source} · ${pagerState.currentPage + 1}/${items.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.9f))))
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = currentItem.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.KeyboardArrowUp, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                        Text("Swipe", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            scope.launch {
                                busyMessage = "Copying to clipboard..."
                                val res = MemeShareUtil.copyMediaToClipboard(context, currentItem)
                                busyMessage = null
                                Toast.makeText(context, res.getOrElse { "Copy failed" }, Toast.LENGTH_SHORT).show()
                            }
                        },
                        enabled = busyMessage == null,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                        modifier = Modifier.weight(1.3f).height(46.dp)
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copy", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.16f),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = busyMessage == null) {
                                scope.launch { MemeShareUtil.shareMedia(context, currentItem) }
                            }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Share", style = MaterialTheme.typography.labelLarge, color = Color.White)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.16f),
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = busyMessage == null) {
                                scope.launch {
                                    busyMessage = "Saving..."
                                    val res = MemeShareUtil.saveToGallery(context, currentItem)
                                    busyMessage = null
                                    Toast.makeText(
                                        context,
                                        res.fold(onSuccess = { "Saved!" }, onFailure = { "Save failed" }),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Download, contentDescription = "Save", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MemeSheetOption(icon: ImageVector, label: String, onClick: () -> Unit) {
    TextButton(onClick = onClick, modifier = Modifier.fillMaxWidth().height(46.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(14.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun MemeEmptyRetry(message: String, onRetry: () -> Unit) {
    Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Filled.CloudOff, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(40.dp))
            Spacer(Modifier.height(10.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))
            Button(onClick = onRetry) { Text("Retry") }
        }
    }
}

@Composable
private fun LoadMoreFooter(isLoading: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
        } else {
            Button(
                onClick = onClick,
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
