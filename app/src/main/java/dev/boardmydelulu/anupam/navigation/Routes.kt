package dev.boardmydelulu.anupam.navigation

import android.net.Uri

object Routes {
    const val HOME = "home"
    const val MEMES = "memes"
    const val WALLPAPERS = "wallpapers"
    const val STICKERS = "stickers"
    const val LIBRARY = "library"
    const val SETTINGS = "settings"
    const val PLAYER = "player/{soundId}"

    fun playerRoute(soundId: String) = "player/${Uri.encode(soundId)}"
}
