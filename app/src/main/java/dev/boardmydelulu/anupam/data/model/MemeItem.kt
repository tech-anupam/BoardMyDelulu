package dev.boardmydelulu.anupam.data.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
enum class MemeCategory(val label: String) {
    WORLDWIDE("Worldwide"),
    INDIAN_MEMES("Indian Memes"),
    INDIAN_STICKERS("Indian Stickers"),
    MEME_STICKERS("Stickers"),
    GIFS("Animated GIFs"),
    ANIME("Anime Memes"),
    TEMPLATES("Templates")
}

@Immutable
@Serializable
data class MemeItem(
    val id: String,
    val title: String,
    val thumbUrl: String,
    val mediaUrl: String,
    val source: String,
    val isAnimated: Boolean = false,
    val ups: Int = 0
)

@Serializable
data class MemeApiBatch(
    val count: Int = 0,
    val memes: List<MemeApiPost> = emptyList()
)

@Serializable
data class MemeApiPost(
    val postLink: String = "",
    val subreddit: String = "",
    val title: String = "",
    val url: String = "",
    val nsfw: Boolean = false,
    val spoiler: Boolean = false,
    val ups: Int = 0,
    val preview: List<String> = emptyList()
)

@Serializable
data class ImgflipResponse(
    val success: Boolean = false,
    val data: ImgflipData? = null
)

@Serializable
data class ImgflipData(
    val memes: List<ImgflipMeme> = emptyList()
)

@Serializable
data class ImgflipMeme(
    val id: String = "",
    val name: String = "",
    val url: String = ""
)
