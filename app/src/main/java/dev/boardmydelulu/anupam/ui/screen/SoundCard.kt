package dev.boardmydelulu.anupam.ui.screen

import android.widget.Toast
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.ColorUtils
import dev.boardmydelulu.anupam.data.model.Sound
import dev.boardmydelulu.anupam.util.DownloadUtil
import dev.boardmydelulu.anupam.util.LocalLowBatteryMode
import dev.boardmydelulu.anupam.util.MemeShareUtil
import dev.boardmydelulu.anupam.util.RingtoneKind
import dev.boardmydelulu.anupam.util.RingtoneUtil

private data class PadPalette(
    val topColor: Color,
    val bottomColor: Color,
    val lipColor: Color
)

private val studioPadColors = listOf(
    Color(0xFFFF3366),
    Color(0xFF00B4D8),
    Color(0xFFFFA500),
    Color(0xFF10B981),
    Color(0xFF6366F1),
    Color(0xFFF97316),
    Color(0xFF3B82F6),
    Color(0xFFEC4899),
    Color(0xFF14B8A6),
    Color(0xFF8B5CF6)
)

private fun resolvePadPalette(hex: String?, index: Int): PadPalette {
    val parsed = hex?.let {
        runCatching { Color(android.graphics.Color.parseColor(it)) }.getOrNull()
    }
    val base = if (parsed == null || parsed.luminance() < 0.04f) {
        studioPadColors[index % studioPadColors.size]
    } else {
        parsed
    }
    val argb = base.toArgb()
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(argb, hsl)
    val topHsl = hsl.copyOf().apply { this[2] = (this[2] + 0.08f).coerceAtMost(0.68f) }
    val bottomHsl = hsl.copyOf().apply { this[2] = (this[2] - 0.14f).coerceAtLeast(0.22f) }
    val lipHsl = hsl.copyOf().apply { this[2] = (this[2] - 0.28f).coerceAtLeast(0.12f) }

    return PadPalette(
        topColor = Color(ColorUtils.HSLToColor(topHsl)),
        bottomColor = Color(ColorUtils.HSLToColor(bottomHsl)),
        lipColor = Color(ColorUtils.HSLToColor(lipHsl))
    )
}

/**
 * Compact, clutter-free studio sound pad card:
 * - No inner action buttons; clean 3-column-friendly footprint
 * - Tap to play/stop; hold (long-press) to open Share / Save / Favorite / Studio sheet
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SoundCard(
    sound: Sound,
    index: Int,
    isFavorite: Boolean,
    isPlaying: Boolean,
    isBuffering: Boolean = false,
    onTap: () -> Unit,
    onOpenDetail: () -> Unit,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val lowBattery = LocalLowBatteryMode.current
    var showSheet by remember { mutableStateOf(false) }

    val palette = remember(sound.padColorHex, index) {
        resolvePadPalette(sound.padColorHex, index)
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = if (lowBattery) tween(50) else spring(dampingRatio = 0.65f, stiffness = 550f),
        label = "padScale"
    )

    val capDepressionDp by animateFloatAsState(
        targetValue = if (isPressed || isPlaying) 3f else 0f,
        animationSpec = if (lowBattery) tween(50) else spring(stiffness = 700f),
        label = "capPress"
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = if (isPlaying) 2.dp else 0.dp,
        border = BorderStroke(
            width = if (isPlaying) 1.5.dp else 1.dp,
            color = if (isPlaying) palette.topColor else MaterialTheme.colorScheme.outline
        ),
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .shadow(
                elevation = if (isPlaying) 6.dp else 1.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = palette.topColor.copy(alpha = 0.16f),
                spotColor = palette.topColor.copy(alpha = 0.16f)
            )
            .clip(RoundedCornerShape(18.dp))
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onTap()
                },
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    showSheet = true
                }
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            if (isFavorite) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = "Favorited",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(13.dp)
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(2.dp))

                // Compact Tactile 3D Sound Button
                Box(
                    modifier = Modifier.size(56.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Base shadow lip
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .padding(top = 3.dp)
                            .clip(CircleShape)
                            .background(palette.lipColor)
                    )

                    // Domed button cap
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .graphicsLayer {
                                translationY = capDepressionDp.dp.toPx() - 1.5.dp.toPx()
                            }
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(palette.topColor, palette.bottomColor)
                                )
                            )
                            .border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = 0.45f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            isBuffering -> {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            }
                            isPlaying && !lowBattery -> {
                                ActiveEqualizerBars()
                            }
                            isPlaying -> {
                                Icon(
                                    imageVector = Icons.Filled.Stop,
                                    contentDescription = "Stop",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            else -> {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = "Play",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                Text(
                    text = sound.title,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 14.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 28.dp)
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(palette.topColor, palette.bottomColor))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = sound.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outline
                )

                SheetActionRow(
                    icon = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                    label = if (isPlaying) "Stop Sound" else "Play Sound"
                ) {
                    showSheet = false
                    onTap()
                }
                SheetActionRow(Icons.Filled.PhoneInTalk, "Set as Call Ringtone") {
                    showSheet = false
                    RingtoneUtil.applySound(context, sound.mp3, sound.title, RingtoneKind.CALL_RINGTONE)
                }
                SheetActionRow(Icons.Filled.NotificationsActive, "Set as Notification Sound") {
                    showSheet = false
                    RingtoneUtil.applySound(context, sound.mp3, sound.title, RingtoneKind.NOTIFICATION)
                }
                SheetActionRow(Icons.Filled.Share, "Share Audio File (WhatsApp, Discord...)") {
                    showSheet = false
                    DownloadUtil.shareSoundFile(context, sound.mp3, sound.title)
                }
                SheetActionRow(Icons.Filled.Share, "Share Link") {
                    showSheet = false
                    DownloadUtil.shareSoundLink(context, sound.title, sound.url)
                }
                SheetActionRow(Icons.Filled.ContentCopy, "Copy Sound Link to Clipboard") {
                    showSheet = false
                    MemeShareUtil.copyTextToClipboard(context, sound.title, sound.url)
                    Toast.makeText(context, "Copied sound link!", Toast.LENGTH_SHORT).show()
                }
                SheetActionRow(Icons.Filled.Download, "Save Offline MP3") {
                    showSheet = false
                    DownloadUtil.downloadSound(context, sound.mp3, sound.title)
                }
                SheetActionRow(
                    icon = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    label = if (isFavorite) "Remove from Favorites" else "Add to Favorites"
                ) {
                    showSheet = false
                    onFavoriteClick()
                }
                SheetActionRow(Icons.Filled.Info, "Sound Details & Tags") {
                    showSheet = false
                    onOpenDetail()
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun ActiveEqualizerBars() {
    val transition = rememberInfiniteTransition(label = "eq")
    val bar1 by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(240, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "b1"
    )
    val bar2 by transition.animateFloat(
        initialValue = 0.9f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(320, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "b2"
    )
    val bar3 by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(270, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "b3"
    )
    val bar4 by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(tween(350, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "b4"
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.height(18.dp)
    ) {
        listOf(bar1, bar2, bar3, bar4).forEach { fraction ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(18.dp)
                    .graphicsLayer { scaleY = fraction }
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.White)
            )
        }
    }
}

@Composable
private fun SheetActionRow(icon: ImageVector, label: String, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(21.dp)
            )
            Spacer(Modifier.width(16.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
