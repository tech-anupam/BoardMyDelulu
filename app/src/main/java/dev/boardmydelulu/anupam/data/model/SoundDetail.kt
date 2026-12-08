package dev.boardmydelulu.anupam.data.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class SoundDetail(
    val id: String,
    val url: String,
    val title: String,
    val mp3: String,
    val description: String,
    val tags: List<String>,
    val favorites: String,
    val views: String,
    val uploader: Uploader,
    val padColorHex: String? = null
)

@Immutable
@Serializable
data class Uploader(
    val username: String,
    val url: String
)
