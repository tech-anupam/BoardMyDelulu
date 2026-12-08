package dev.boardmydelulu.anupam.data.cache

import android.content.Context
import dev.boardmydelulu.anupam.data.model.MemeItem
import dev.boardmydelulu.anupam.data.model.Sound
import dev.boardmydelulu.anupam.data.model.Wallpaper
import dev.boardmydelulu.anupam.data.network.NetworkModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class FeedCache(context: Context) {

    private val cacheDir = File(context.applicationContext.filesDir, "feed_cache").apply { mkdirs() }
    private val json = NetworkModule.json

    suspend fun readSounds(key: String): List<Sound> = withContext(Dispatchers.IO) {
        val file = fileFor("sounds_$key.json")
        if (!file.exists()) return@withContext emptyList()
        runCatching { json.decodeFromString<List<Sound>>(file.readText()) }.getOrDefault(emptyList())
    }

    suspend fun readFreshSounds(key: String, maxAgeMs: Long): List<Sound> = withContext(Dispatchers.IO) {
        val file = fileFor("sounds_$key.json")
        if (!file.exists()) return@withContext emptyList()
        if (System.currentTimeMillis() - file.lastModified() > maxAgeMs) return@withContext emptyList()
        runCatching { json.decodeFromString<List<Sound>>(file.readText()) }.getOrDefault(emptyList())
    }

    suspend fun writeSounds(key: String, sounds: List<Sound>) = withContext(Dispatchers.IO) {
        if (sounds.isEmpty()) return@withContext
        runCatching { fileFor("sounds_$key.json").writeText(json.encodeToString(sounds.take(45))) }
    }

    suspend fun readWallpapers(key: String): List<Wallpaper> = withContext(Dispatchers.IO) {
        val file = fileFor("wallpapers_$key.json")
        if (!file.exists()) return@withContext emptyList()
        runCatching { json.decodeFromString<List<Wallpaper>>(file.readText()) }.getOrDefault(emptyList())
    }

    suspend fun readFreshWallpapers(key: String, maxAgeMs: Long): List<Wallpaper> = withContext(Dispatchers.IO) {
        val file = fileFor("wallpapers_$key.json")
        if (!file.exists()) return@withContext emptyList()
        if (System.currentTimeMillis() - file.lastModified() > maxAgeMs) return@withContext emptyList()
        runCatching { json.decodeFromString<List<Wallpaper>>(file.readText()) }.getOrDefault(emptyList())
    }

    suspend fun writeWallpapers(key: String, wallpapers: List<Wallpaper>) = withContext(Dispatchers.IO) {
        if (wallpapers.isEmpty()) return@withContext
        runCatching { fileFor("wallpapers_$key.json").writeText(json.encodeToString(wallpapers.take(45))) }
    }

    suspend fun readMemes(key: String): List<MemeItem> = withContext(Dispatchers.IO) {
        val file = fileFor("memes_$key.json")
        if (!file.exists()) return@withContext emptyList()
        runCatching { json.decodeFromString<List<MemeItem>>(file.readText()) }.getOrDefault(emptyList())
    }

    suspend fun readFreshMemes(key: String, maxAgeMs: Long): List<MemeItem> = withContext(Dispatchers.IO) {
        val file = fileFor("memes_$key.json")
        if (!file.exists()) return@withContext emptyList()
        if (System.currentTimeMillis() - file.lastModified() > maxAgeMs) return@withContext emptyList()
        runCatching { json.decodeFromString<List<MemeItem>>(file.readText()) }.getOrDefault(emptyList())
    }

    suspend fun writeMemes(key: String, items: List<MemeItem>) = withContext(Dispatchers.IO) {
        if (items.isEmpty()) return@withContext
        runCatching { fileFor("memes_$key.json").writeText(json.encodeToString(items.take(45))) }
    }

    private fun fileFor(name: String): File {
        val safeName = name.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        return File(cacheDir, safeName)
    }

    companion object {
        fun calculateCacheSizeBytes(context: Context): Long {
            val dirs = listOf(context.cacheDir, File(context.filesDir, "feed_cache"))
            return dirs.sumOf { dirSize(it) }
        }

        fun clearAllCaches(context: Context) {
            runCatching { context.cacheDir.deleteRecursively() }
            runCatching { File(context.filesDir, "feed_cache").deleteRecursively() }
            runCatching { File(context.filesDir, "feed_cache").mkdirs() }
        }

        private fun dirSize(file: File): Long {
            if (!file.exists()) return 0L
            if (file.isFile) return file.length()
            return file.listFiles()?.sumOf { dirSize(it) } ?: 0L
        }
    }
}
