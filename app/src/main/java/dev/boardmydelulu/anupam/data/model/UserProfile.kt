package dev.boardmydelulu.anupam.data.model

import androidx.compose.runtime.Immutable

@Immutable
data class AppPreferences(
    val themeMode: String = "LIGHT",
    val dynamicColor: Boolean = false,
    val batterySaverMode: Boolean = false,
    val backgroundPlayback: Boolean = true,
    val hasAskedNotifPermission: Boolean = false,
    val regionCode: String = "global"
)
