package dev.boardmydelulu.anupam.data.repository

import dev.boardmydelulu.anupam.data.BoardDatabase
import dev.boardmydelulu.anupam.data.FavoriteEntity
import dev.boardmydelulu.anupam.data.FavoriteWallpaperEntity
import dev.boardmydelulu.anupam.data.model.Sound
import dev.boardmydelulu.anupam.data.model.Wallpaper
import dev.boardmydelulu.anupam.data.network.NetworkModule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoriteRepository(private val db: BoardDatabase) {

    val allFavorites: Flow<List<Sound>> =
        db.favoriteDao().getAll().map { entities ->
            entities.map { it.toSound() }
        }

    val favoriteIds: Flow<List<String>> = db.favoriteDao().getAllIds()

    val allFavoriteWallpapers: Flow<List<Wallpaper>> =
        db.favoriteWallpaperDao().getAll().map { entities ->
            entities.map { it.toWallpaper() }
        }

    val favoriteWallpaperIds: Flow<List<String>> = db.favoriteWallpaperDao().getAllIds()

    val count: Flow<Int> = db.favoriteDao().count()

    fun isFavorite(soundId: String): Flow<Boolean> = db.favoriteDao().isFavorite(soundId)

    suspend fun addFavorite(sound: Sound) {
        db.favoriteDao().insert(
            FavoriteEntity(
                soundId = sound.id,
                title = sound.title,
                url = sound.url,
                mp3 = sound.mp3,
                padColorHex = sound.padColorHex
            )
        )
    }

    suspend fun removeFavorite(soundId: String) {
        db.favoriteDao().deleteById(soundId)
    }

    suspend fun toggleFavorite(sound: Sound, isFavorite: Boolean) {
        if (isFavorite) removeFavorite(sound.id) else addFavorite(sound)
    }

    suspend fun toggleWallpaperFavorite(wallpaper: Wallpaper, isFavorite: Boolean) {
        if (isFavorite) {
            db.favoriteWallpaperDao().deleteById(wallpaper.id)
        } else {
            db.favoriteWallpaperDao().insert(
                FavoriteWallpaperEntity(
                    id = wallpaper.id,
                    title = wallpaper.title,
                    thumbUrl = wallpaper.thumbUrl,
                    fullUrl = wallpaper.fullUrl,
                    resolution = wallpaper.resolution,
                    width = wallpaper.width,
                    height = wallpaper.height,
                    fileSizeBytes = wallpaper.fileSizeBytes,
                    colorsJson = NetworkModule.json.encodeToString(wallpaper.colors),
                    category = wallpaper.category,
                    sourceUrl = wallpaper.sourceUrl
                )
            )
        }
    }

    suspend fun clearAll() {
        db.favoriteDao().clearAll()
    }

    suspend fun clearAllWallpapers() {
        db.favoriteWallpaperDao().clearAll()
    }

    private fun FavoriteEntity.toSound() = Sound(
        id = soundId,
        title = title,
        url = url,
        mp3 = mp3,
        padColorHex = padColorHex
    )

    private fun FavoriteWallpaperEntity.toWallpaper(): Wallpaper {
        val parsedColors = runCatching {
            NetworkModule.json.decodeFromString<List<String>>(colorsJson)
        }.getOrDefault(emptyList())
        return Wallpaper(
            id = id,
            title = title,
            thumbUrl = thumbUrl,
            fullUrl = fullUrl,
            resolution = resolution,
            width = width,
            height = height,
            fileSizeBytes = fileSizeBytes,
            colors = parsedColors,
            category = category,
            sourceUrl = sourceUrl
        )
    }
}
