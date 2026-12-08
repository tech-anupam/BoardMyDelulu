package dev.boardmydelulu.anupam.ui.screen

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed as staggeredItemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.boardmydelulu.anupam.ui.BoardViewModel
import dev.boardmydelulu.anupam.util.DownloadItem
import dev.boardmydelulu.anupam.util.DownloadUtil
import dev.boardmydelulu.anupam.util.RingtoneKind
import dev.boardmydelulu.anupam.util.RingtoneUtil
import dev.boardmydelulu.anupam.util.SoundPlayer
import kotlinx.coroutines.delay

@Composable
fun SavedLibraryScreen(
    onSoundClick: (String) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: BoardViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val playingSoundId by SoundPlayer.playingSoundId.collectAsStateWithLifecycle()
    val bufferingSoundId by SoundPlayer.bufferingSoundId.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    var downloads by remember { mutableStateOf(emptyList<DownloadItem>()) }

    DisposableEffect(context) {
        downloads = runCatching { DownloadUtil.getTrackedDownloads(context) }.getOrDefault(emptyList())
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                downloads = runCatching { DownloadUtil.getTrackedDownloads(context) }.getOrDefault(emptyList())
            }
        }
        val filter = IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE)
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        onDispose { context.unregisterReceiver(receiver) }
    }

    val hasActiveDownloads = downloads.any {
        it.status == DownloadManager.STATUS_RUNNING || it.status == DownloadManager.STATUS_PENDING
    }

    LaunchedEffect(hasActiveDownloads, selectedTab) {
        if (hasActiveDownloads && selectedTab == 2) {
            while (true) {
                delay(1500)
                val updated = runCatching { DownloadUtil.getTrackedDownloads(context) }.getOrDefault(emptyList())
                downloads = updated
                val stillActive = updated.any {
                    it.status == DownloadManager.STATUS_RUNNING || it.status == DownloadManager.STATUS_PENDING
                }
                if (!stillActive) break
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 6.dp, end = 12.dp, top = 8.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = "Saved",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            if (selectedTab == 2) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(
                        onClick = { DownloadUtil.openDownloadsFolder(context) },
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Folder", style = MaterialTheme.typography.labelSmall)
                    }
                    IconButton(onClick = {
                        downloads = runCatching { DownloadUtil.getTrackedDownloads(context) }.getOrDefault(emptyList())
                    }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        PrimaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Sounds (${uiState.favorites.size})", maxLines = 1) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Walls (${uiState.favoriteWallpapers.size})", maxLines = 1) }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = {
                    selectedTab = 2
                    downloads = runCatching { DownloadUtil.getTrackedDownloads(context) }.getOrDefault(emptyList())
                },
                text = { Text("Offline (${downloads.size})", maxLines = 1) }
            )
        }

        when (selectedTab) {
            0 -> {
                if (uiState.favorites.isEmpty()) {
                    EmptyVaultState(
                        icon = Icons.Outlined.FavoriteBorder,
                        title = "No favorite sounds yet",
                        subtitle = "Hold any sound card to add it to favorites"
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        itemsIndexed(
                            items = uiState.favorites,
                            key = { _, sound -> "fav_${sound.id}" }
                        ) { index, sound ->
                            SoundCard(
                                sound = sound,
                                index = index,
                                isFavorite = true,
                                isPlaying = playingSoundId == sound.id,
                                isBuffering = bufferingSoundId == sound.id,
                                onTap = { SoundPlayer.play(context, sound.id, sound.mp3, sound.title) },
                                onOpenDetail = { onSoundClick(sound.id) },
                                onFavoriteClick = { viewModel.toggleFavorite(sound) }
                            )
                        }
                    }
                }
            }
            1 -> {
                if (uiState.favoriteWallpapers.isEmpty()) {
                    EmptyVaultState(
                        icon = Icons.Outlined.Wallpaper,
                        title = "No favorite wallpapers yet",
                        subtitle = "Like wallpapers while previewing to save them here"
                    )
                } else {
                    LazyVerticalStaggeredGrid(
                        columns = StaggeredGridCells.Fixed(2),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalItemSpacing = 8.dp
                    ) {
                        staggeredItemsIndexed(
                            items = uiState.favoriteWallpapers,
                            key = { _, wp -> "fav_wp_${wp.id}" }
                        ) { index, wallpaper ->
                            FullFitWallpaperCard(
                                wallpaper = wallpaper,
                                onClick = {
                                    viewModel.openWallpaperPreview(uiState.favoriteWallpapers, index)
                                }
                            )
                        }
                    }
                }
            }
            2 -> {
                if (downloads.isEmpty()) {
                    EmptyVaultState(
                        icon = Icons.Filled.Download,
                        title = "No offline MP3s",
                        subtitle = "Hold any sound card and tap Save Offline MP3"
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 10.dp)
                    ) {
                        items(downloads, key = { "dl_${it.id}" }) { item ->
                            val soundKey = "download_${item.id}"
                            OfflineDownloadRow(
                                item = item,
                                isPlaying = playingSoundId == soundKey,
                                onPlayPause = {
                                    item.uri?.let { uri ->
                                        SoundPlayer.play(
                                            context = context,
                                            soundId = soundKey,
                                            urlOrPath = uri.toString(),
                                            title = item.title,
                                            isLocalUri = true
                                        )
                                    }
                                },
                                onShare = { DownloadUtil.shareFile(context, item.id) },
                                onSetRingtone = { kind ->
                                    item.uri?.let { uri ->
                                        RingtoneUtil.applySound(
                                            context = context,
                                            mp3UrlOrUri = uri.toString(),
                                            title = item.title,
                                            kind = kind,
                                            isLocalUri = true
                                        )
                                    }
                                },
                                onDelete = {
                                    if (playingSoundId == soundKey) SoundPlayer.stop()
                                    DownloadUtil.removeDownload(context, item.id)
                                    downloads = DownloadUtil.getTrackedDownloads(context)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyVaultState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
            modifier = Modifier.size(48.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun OfflineDownloadRow(
    item: DownloadItem,
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    onShare: () -> Unit,
    onSetRingtone: (RingtoneKind) -> Unit,
    onDelete: () -> Unit
) {
    val isDownloading = item.status == DownloadManager.STATUS_RUNNING || item.status == DownloadManager.STATUS_PENDING
    val isComplete = item.status == DownloadManager.STATUS_SUCCESSFUL
    val isFailed = item.status == DownloadManager.STATUS_FAILED
    val progress = if (item.totalBytes > 0) item.bytesDownloaded.toFloat() / item.totalBytes else 0f
    var showAudioMenu by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isPlaying) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onPlayPause,
                    enabled = isComplete,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = when {
                            isPlaying -> Icons.Filled.Pause
                            isDownloading -> Icons.Filled.Download
                            isFailed -> Icons.Filled.MusicNote
                            else -> Icons.Filled.PlayArrow
                        },
                        contentDescription = "Play",
                        tint = when {
                            isFailed -> MaterialTheme.colorScheme.error
                            isDownloading -> MaterialTheme.colorScheme.tertiary
                            isPlaying -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                    )
                }

                Spacer(Modifier.width(8.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = when {
                            isFailed -> "Download failed"
                            isDownloading -> "${formatBytes(item.bytesDownloaded)} / ${formatBytes(item.totalBytes)}"
                            else -> formatBytes(item.totalBytes)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isFailed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (isComplete) {
                    IconButton(onClick = onShare) {
                        Icon(Icons.Filled.Share, contentDescription = "Share", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Box {
                        IconButton(onClick = { showAudioMenu = true }) {
                            Icon(
                                imageVector = Icons.Filled.MoreVert,
                                contentDescription = "Audio Tone Options",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        DropdownMenu(
                            expanded = showAudioMenu,
                            onDismissRequest = { showAudioMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Set as Call Ringtone") },
                                leadingIcon = {
                                    Icon(Icons.Filled.PhoneInTalk, contentDescription = null, modifier = Modifier.size(18.dp))
                                },
                                onClick = {
                                    showAudioMenu = false
                                    onSetRingtone(RingtoneKind.CALL_RINGTONE)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Set as Notification Sound") },
                                leadingIcon = {
                                    Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                                },
                                onClick = {
                                    showAudioMenu = false
                                    onSetRingtone(RingtoneKind.NOTIFICATION)
                                }
                            )
                        }
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }

            if (isDownloading) {
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(4.dp),
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0) return "--"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    return when {
        mb >= 1.0 -> String.format("%.1f MB", mb)
        kb >= 1.0 -> String.format("%.0f KB", kb)
        else -> "$bytes B"
    }
}
