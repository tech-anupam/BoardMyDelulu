package dev.boardmydelulu.anupam.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_wallpapers")
data class FavoriteWallpaperEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val thumbUrl: String,
    val fullUrl: String,
    val resolution: String,
    val width: Int,
    val height: Int,
    val fileSizeBytes: Long,
    val colorsJson: String,
    val category: String,
    val sourceUrl: String,
    val savedAt: Long = System.currentTimeMillis()
)
