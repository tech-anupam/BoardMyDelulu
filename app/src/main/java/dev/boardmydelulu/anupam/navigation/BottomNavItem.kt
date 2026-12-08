package dev.boardmydelulu.anupam.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.TheaterComedy
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.TheaterComedy
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Instagram-style peeling square smiley sticker icon (Outlined).
 */
private val InstagramStickerOutlined: ImageVector by lazy {
    ImageVector.Builder(
        name = "InstagramStickerOutlined",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        // Outer rounded square with peeled bottom-right corner
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.9f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(6.5f, 3f)
            lineTo(17.5f, 3f)
            quadTo(21f, 3f, 21f, 6.5f)
            lineTo(21f, 14.2f)
            lineTo(14.2f, 21f)
            lineTo(6.5f, 21f)
            quadTo(3f, 21f, 3f, 17.5f)
            lineTo(3f, 6.5f)
            quadTo(3f, 3f, 6.5f, 3f)
            close()
        }
        // Peeled fold inner crease
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.85f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(14.2f, 21f)
            lineTo(14.2f, 16.5f)
            quadTo(14.2f, 14.2f, 16.5f, 14.2f)
            lineTo(21f, 14.2f)
        }
        // Eyes
        path(fill = SolidColor(Color.Black)) {
            moveTo(9.2f, 8.7f)
            curveTo(9.9f, 8.7f, 10.45f, 9.25f, 10.45f, 9.95f)
            curveTo(10.45f, 10.65f, 9.9f, 11.2f, 9.2f, 11.2f)
            curveTo(8.5f, 11.2f, 7.95f, 10.65f, 7.95f, 9.95f)
            curveTo(7.95f, 9.25f, 8.5f, 8.7f, 9.2f, 8.7f)
            close()
            moveTo(14.6f, 8.7f)
            curveTo(15.3f, 8.7f, 15.85f, 9.25f, 15.85f, 9.95f)
            curveTo(15.85f, 10.65f, 15.3f, 11.2f, 14.6f, 11.2f)
            curveTo(13.9f, 11.2f, 13.35f, 10.65f, 13.35f, 9.95f)
            curveTo(13.35f, 9.25f, 13.9f, 8.7f, 14.6f, 8.7f)
            close()
        }
        // Smile
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.85f,
            strokeLineCap = StrokeCap.Round
        ) {
            moveTo(8.7f, 13.1f)
            quadTo(11.8f, 15.8f, 14.3f, 13.1f)
        }
    }.build()
}

/**
 * Instagram-style peeling square smiley sticker icon (Selected / Filled).
 */
private val InstagramStickerFilled: ImageVector by lazy {
    ImageVector.Builder(
        name = "InstagramStickerFilled",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        // Bold sticker fill with cutout eyes (EvenOdd)
        path(
            fill = SolidColor(Color.Black),
            pathFillType = PathFillType.EvenOdd
        ) {
            moveTo(6.5f, 3f)
            lineTo(17.5f, 3f)
            quadTo(21f, 3f, 21f, 6.5f)
            lineTo(21f, 14.2f)
            lineTo(16.5f, 14.2f)
            quadTo(14.2f, 14.2f, 14.2f, 16.5f)
            lineTo(14.2f, 21f)
            lineTo(6.5f, 21f)
            quadTo(3f, 21f, 3f, 17.5f)
            lineTo(3f, 6.5f)
            quadTo(3f, 3f, 6.5f, 3f)
            close()

            // Cutout Left Eye
            moveTo(9.2f, 8.6f)
            curveTo(9.95f, 8.6f, 10.55f, 9.2f, 10.55f, 9.95f)
            curveTo(10.55f, 10.7f, 9.95f, 11.3f, 9.2f, 11.3f)
            curveTo(8.45f, 11.3f, 7.85f, 10.7f, 7.85f, 9.95f)
            curveTo(7.85f, 9.2f, 8.45f, 8.6f, 9.2f, 8.6f)
            close()

            // Cutout Right Eye
            moveTo(14.6f, 8.6f)
            curveTo(15.35f, 8.6f, 15.95f, 9.2f, 15.95f, 9.95f)
            curveTo(15.95f, 10.7f, 15.35f, 11.3f, 14.6f, 11.3f)
            curveTo(13.85f, 11.3f, 13.25f, 10.7f, 13.25f, 9.95f)
            curveTo(13.25f, 9.2f, 13.85f, 8.6f, 14.6f, 8.6f)
            close()

            // Cutout Smile Pill
            moveTo(8.3f, 12.6f)
            curveTo(9.4f, 14.8f, 13.6f, 14.8f, 14.7f, 12.6f)
            curveTo(15.0f, 12.2f, 15.6f, 12.6f, 15.2f, 13.4f)
            curveTo(13.6f, 16.4f, 9.4f, 16.4f, 7.8f, 13.4f)
            curveTo(7.4f, 12.6f, 8.0f, 12.2f, 8.3f, 12.6f)
            close()
        }
        // Subtle peeled corner fold accent
        path(
            fill = SolidColor(Color.Black),
            fillAlpha = 0.45f
        ) {
            moveTo(14.2f, 21f)
            lineTo(14.2f, 16.5f)
            quadTo(14.2f, 14.2f, 16.5f, 14.2f)
            lineTo(21f, 14.2f)
            close()
        }
    }.build()
}

enum class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector
) {
    HOME(Routes.HOME, "Audio", Icons.Outlined.GraphicEq, Icons.Filled.GraphicEq),
    MEMES(Routes.MEMES, "Memes", Icons.Outlined.TheaterComedy, Icons.Filled.TheaterComedy),
    WALLPAPERS(Routes.WALLPAPERS, "Walls", Icons.Outlined.Wallpaper, Icons.Filled.Wallpaper),
    STICKERS(Routes.STICKERS, "Stickers", InstagramStickerOutlined, InstagramStickerFilled)
}
