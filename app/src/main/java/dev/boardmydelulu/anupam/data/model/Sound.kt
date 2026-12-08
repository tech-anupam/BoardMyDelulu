package dev.boardmydelulu.anupam.data.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class Sound(
    val id: String,
    val title: String,
    val url: String,
    val mp3: String,
    val padColorHex: String? = null
)
