package dev.boardmydelulu.anupam.ui.screen

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.boardmydelulu.anupam.R
import dev.boardmydelulu.anupam.data.cache.FeedCache
import dev.boardmydelulu.anupam.ui.BoardViewModel
import dev.boardmydelulu.anupam.ui.regions
import dev.boardmydelulu.anupam.util.DownloadUtil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: BoardViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val prefs = uiState.appPreferences

    var showClearDialog by remember { mutableStateOf(false) }
    var showRegionSheet by remember { mutableStateOf(false) }
    var regionQuery by remember { mutableStateOf("") }
    var cacheBytes by remember { mutableLongStateOf(FeedCache.calculateCacheSizeBytes(context)) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Clean Creator Card ("Made By @tech.anupam · Anupam Jha") with crisp embedded normal icons
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.brand_logo),
                        contentDescription = "BoardMyDelulu",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Anupam Jha",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Made By @tech.anupam · App Creator",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Clean minimal embedded icon links (no blocky shapes)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EmbeddedLinkIcon(
                        label = "GitHub",
                        onClick = { openUrl(context, "https://github.com/tech-anupam") }
                    ) { color ->
                        GitHubMarkIcon(color = color, modifier = Modifier.size(22.dp))
                    }

                    EmbeddedLinkIcon(
                        label = "Instagram",
                        onClick = { openUrl(context, "https://instagram.com/tech.anupam") }
                    ) { color ->
                        InstagramMarkIcon(color = color, modifier = Modifier.size(22.dp))
                    }

                    EmbeddedLinkIcon(
                        label = "Website",
                        onClick = { openUrl(context, "https://anupambuilds.store/about") }
                    ) { color ->
                        Icon(Icons.Outlined.Language, contentDescription = "Website", tint = color, modifier = Modifier.size(22.dp))
                    }

                    EmbeddedLinkIcon(
                        label = "Email",
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:killerboy99126@gmail.com")))
                            }
                        }
                    ) { color ->
                        Icon(Icons.Outlined.Email, contentDescription = "Email", tint = color, modifier = Modifier.size(22.dp))
                    }
                }

                Spacer(Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("UPI ID", "anupambuilds@fam"))
                            Toast.makeText(context, "UPI ID copied: anupambuilds@fam", Toast.LENGTH_SHORT).show()
                            val upiUri = Uri.parse("upi://pay?pa=anupambuilds@fam&pn=Anupam%20Jha&cu=INR")
                            runCatching {
                                context.startActivity(Intent.createChooser(Intent(Intent.ACTION_VIEW, upiUri), "Donate with UPI"))
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Support App Creator", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "UPI: anupambuilds@fam · Tap to support",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        SectionHeaderLabel("Playback & Audio")

        SettingsGroupCard {
            Column {
                SettingsToggleRow(
                    icon = Icons.Filled.Headphones,
                    title = "Background Playback",
                    subtitle = "Keep playing when app is minimized or locked",
                    checked = prefs.backgroundPlayback,
                    onCheckedChange = { viewModel.setBackgroundPlayback(it) }
                )
                DividerRow()
                SettingsRow(
                    icon = Icons.Filled.Language,
                    title = "Sound Region",
                    subtitle = "${uiState.selectedRegion.flag}  ${uiState.selectedRegion.name}",
                    onClick = { showRegionSheet = true }
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        SectionHeaderLabel("Appearance & Battery")

        SettingsGroupCard {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = when (prefs.themeMode) {
                                "LIGHT" -> Icons.Filled.LightMode
                                "DARK" -> Icons.Filled.DarkMode
                                else -> Icons.Filled.Palette
                            },
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(14.dp))
                        Text("Theme", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("LIGHT" to "White", "DARK" to "Dark", "AUTO" to "Auto").forEach { (mode, label) ->
                            val isSelected = prefs.themeMode == mode
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { viewModel.setThemeMode(mode) }
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    DividerRow()
                    SettingsToggleRow(
                        icon = Icons.Filled.Wallpaper,
                        title = "Material You Colors",
                        subtitle = "Match system wallpaper palette",
                        checked = prefs.dynamicColor,
                        onCheckedChange = { viewModel.setDynamicColor(it) }
                    )
                }

                DividerRow()
                SettingsToggleRow(
                    icon = Icons.Filled.BatterySaver,
                    title = "Ultra-Low Battery Mode",
                    subtitle = "Reduces animations and image crossfades",
                    checked = prefs.batterySaverMode,
                    onCheckedChange = { viewModel.setBatterySaverMode(it) }
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        SectionHeaderLabel("Offline Cache & Storage")

        SettingsGroupCard {
            Column {
                SettingsRow(
                    icon = Icons.Filled.FolderOpen,
                    title = "Downloads Folder",
                    subtitle = "Downloads/BoardMyDelulu & Pictures/BoardMyDelulu",
                    onClick = { DownloadUtil.openDownloadsFolder(context) }
                )
                DividerRow()
                SettingsRow(
                    icon = Icons.Filled.ClearAll,
                    title = "Clear Media & Feed Cache",
                    subtitle = "${formatCacheMb(cacheBytes)} cached for instant offline load",
                    onClick = {
                        FeedCache.clearAllCaches(context)
                        cacheBytes = FeedCache.calculateCacheSizeBytes(context)
                        Toast.makeText(context, "Cache cleared", Toast.LENGTH_SHORT).show()
                    }
                )
                DividerRow()
                SettingsRow(
                    icon = Icons.Filled.Delete,
                    title = "Clear All Favorites",
                    subtitle = "${uiState.favorites.size} sounds · ${uiState.favoriteWallpapers.size} wallpapers",
                    onClick = { showClearDialog = true },
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        SectionHeaderLabel("About & Sharing")

        SettingsGroupCard {
            Column {
                SettingsRow(
                    icon = Icons.Filled.Share,
                    title = "Share BoardMyDelulu",
                    subtitle = "Share app link with friends",
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "Check out BoardMyDelulu v2.0 (Sounds, Memes, Stickers & 4K Wallpapers) Made By @tech.anupam:\nhttps://github.com/tech-anupam/BoardMyDelulu/releases"
                            )
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share BoardMyDelulu"))
                    }
                )
                DividerRow()
                SettingsRow(
                    icon = Icons.Filled.SystemUpdate,
                    title = "Check for Updates",
                    subtitle = "github.com/tech-anupam/BoardMyDelulu",
                    onClick = { openUrl(context, "https://github.com/tech-anupam/BoardMyDelulu/releases") }
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "BoardMyDelulu v2.0.0",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Made By @tech.anupam · Anupam Jha",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(Modifier.height(16.dp))
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear All Favorites?") },
            text = { Text("This removes all saved favorite sounds and favorite wallpapers.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clearAllFavorites()
                    showClearDialog = false
                    Toast.makeText(context, "Favorites cleared", Toast.LENGTH_SHORT).show()
                }) {
                    Text("Clear", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showRegionSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showRegionSheet = false
                regionQuery = ""
            },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(horizontal = 18.dp)) {
                Text("Select Sound Region", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = regionQuery,
                    onValueChange = { regionQuery = it },
                    placeholder = { Text("Search country...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                val filtered = remember(regionQuery) {
                    if (regionQuery.isBlank()) regions
                    else regions.filter {
                        it.name.contains(regionQuery, ignoreCase = true) || it.code.contains(regionQuery, ignoreCase = true)
                    }
                }
                LazyColumn(modifier = Modifier.height(340.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                    items(filtered, key = { it.code }) { region ->
                        val selected = region.code == uiState.selectedRegion.code
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    viewModel.changeRegion(region)
                                    showRegionSheet = false
                                    regionQuery = ""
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

@Composable
private fun EmbeddedLinkIcon(
    label: String,
    onClick: () -> Unit,
    iconContent: @Composable (Color) -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        iconContent(MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun GitHubMarkIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.50f, h * 0.08f)
            cubicTo(w * 0.25f, h * 0.08f, w * 0.08f, h * 0.26f, w * 0.08f, h * 0.51f)
            cubicTo(w * 0.08f, h * 0.71f, w * 0.21f, h * 0.87f, w * 0.38f, h * 0.93f)
            lineTo(w * 0.38f, h * 0.82f)
            cubicTo(w * 0.28f, h * 0.84f, w * 0.26f, h * 0.77f, w * 0.26f, h * 0.77f)
            cubicTo(w * 0.23f, h * 0.71f, w * 0.19f, h * 0.69f, w * 0.19f, h * 0.69f)
            cubicTo(w * 0.15f, h * 0.66f, w * 0.20f, h * 0.66f, w * 0.20f, h * 0.66f)
            cubicTo(w * 0.26f, h * 0.67f, w * 0.29f, h * 0.72f, w * 0.29f, h * 0.72f)
            cubicTo(w * 0.34f, h * 0.80f, w * 0.41f, h * 0.78f, w * 0.43f, h * 0.76f)
            lineTo(w * 0.43f, h * 0.67f)
            cubicTo(w * 0.31f, h * 0.66f, w * 0.24f, h * 0.60f, w * 0.24f, h * 0.48f)
            cubicTo(w * 0.24f, h * 0.41f, w * 0.27f, h * 0.36f, w * 0.30f, h * 0.32f)
            lineTo(w * 0.30f, h * 0.22f)
            lineTo(w * 0.39f, h * 0.27f)
            cubicTo(w * 0.46f, h * 0.25f, w * 0.54f, h * 0.25f, w * 0.61f, h * 0.27f)
            lineTo(w * 0.70f, h * 0.22f)
            lineTo(w * 0.70f, h * 0.32f)
            cubicTo(w * 0.73f, h * 0.36f, w * 0.76f, h * 0.41f, w * 0.76f, h * 0.48f)
            cubicTo(w * 0.76f, h * 0.60f, w * 0.69f, h * 0.66f, w * 0.57f, h * 0.67f)
            lineTo(w * 0.57f, h * 0.78f)
            lineTo(w * 0.62f, h * 0.93f)
            cubicTo(w * 0.79f, h * 0.87f, w * 0.92f, h * 0.71f, w * 0.92f, h * 0.51f)
            cubicTo(w * 0.92f, h * 0.26f, w * 0.75f, h * 0.08f, w * 0.50f, h * 0.08f)
            close()
        }
        drawPath(path = path, color = color)
    }
}

@Composable
private fun InstagramMarkIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = 1.9.dp.toPx()
        val pad = stroke * 0.75f
        val side = size.minDimension - pad * 2
        drawRoundRect(
            color = color,
            topLeft = Offset(pad, pad),
            size = Size(side, side),
            cornerRadius = CornerRadius(side * 0.28f, side * 0.28f),
            style = Stroke(width = stroke)
        )
        drawCircle(
            color = color,
            radius = side * 0.24f,
            center = center,
            style = Stroke(width = stroke)
        )
        drawCircle(
            color = color,
            radius = stroke * 0.75f,
            center = Offset(pad + side * 0.76f, pad + side * 0.24f)
        )
    }
}

private fun formatCacheMb(bytes: Long): String {
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb < 0.1) "< 0.1 MB" else String.format("%.1f MB", mb)
}

private fun openUrl(context: Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }.onFailure {
        Toast.makeText(context, "Could not open link", Toast.LENGTH_SHORT).show()
    }
}

@Composable
private fun SectionHeaderLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
    )
}

@Composable
private fun SettingsGroupCard(content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        content()
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    onClick: () -> Unit,
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Icon(
            Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun DividerRow() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = MaterialTheme.colorScheme.outline
    )
}
