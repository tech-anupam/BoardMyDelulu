package dev.boardmydelulu.anupam.data.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class Wallpaper(
    val id: String,
    val title: String,
    val thumbUrl: String,
    val fullUrl: String,
    val resolution: String,
    val width: Int,
    val height: Int,
    val fileSizeBytes: Long = 0L,
    val colors: List<String> = emptyList(),
    val category: String = "general",
    val sourceUrl: String = ""
)

@Serializable
data class WallhavenSearchResponse(
    val data: List<WallhavenItem> = emptyList(),
    val meta: WallhavenMeta? = null
)

@Serializable
data class WallhavenItem(
    val id: String,
    val url: String = "",
    @SerialName("short_url") val shortUrl: String = "",
    val views: Int = 0,
    val favorites: Int = 0,
    val category: String = "general",
    @SerialName("dimension_x") val dimensionX: Int = 1080,
    @SerialName("dimension_y") val dimensionY: Int = 1920,
    val resolution: String = "",
    @SerialName("file_size") val fileSize: Long = 0L,
    val colors: List<String> = emptyList(),
    val path: String = "",
    val thumbs: WallhavenThumbs = WallhavenThumbs()
) {
    fun toWallpaper(): Wallpaper {
        val label = buildString {
            append(category.replaceFirstChar { it.uppercase() })
            if (resolution.isNotBlank()) {
                append(" · ")
                append(resolution)
            }
        }
        return Wallpaper(
            id = id,
            title = label,
            thumbUrl = thumbs.original.ifBlank { thumbs.large.ifBlank { path } },
            fullUrl = path.ifBlank { thumbs.original.ifBlank { thumbs.large } },
            resolution = resolution.ifBlank { "${dimensionX}x${dimensionY}" },
            width = dimensionX,
            height = dimensionY,
            fileSizeBytes = fileSize,
            colors = colors,
            category = category,
            sourceUrl = shortUrl.ifBlank { url }
        )
    }
}

@Serializable
data class WallhavenThumbs(
    val large: String = "",
    val original: String = "",
    val small: String = ""
)

@Serializable
data class WallhavenMeta(
    @SerialName("current_page") val currentPage: Int = 1,
    @SerialName("last_page") val lastPage: Int = 1,
    val total: Int = 0
)
