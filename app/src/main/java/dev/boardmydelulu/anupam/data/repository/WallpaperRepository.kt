package dev.boardmydelulu.anupam.data.repository

import android.content.Context
import dev.boardmydelulu.anupam.data.cache.FeedCache
import dev.boardmydelulu.anupam.data.model.Wallpaper
import dev.boardmydelulu.anupam.data.scraper.WallpaperCategory
import dev.boardmydelulu.anupam.data.scraper.WallhavenScraper
import dev.boardmydelulu.anupam.data.scraper.WallpapersCraftScraper
import dev.boardmydelulu.anupam.util.ConnectivityUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext

class WallpaperRepository(private val context: Context) {

    private val cache = FeedCache(context)

    suspend fun getCachedCategory(category: WallpaperCategory): List<Wallpaper> =
        cache.readWallpapers("cat_${category.id}")

    suspend fun fetchCategory(
        category: WallpaperCategory,
        page: Int = 1,
        forceNetwork: Boolean = false
    ): Result<List<Wallpaper>> = withContext(Dispatchers.IO) {
        if (!ConnectivityUtil.isOnline(context)) {
            val cached = cache.readWallpapers("cat_${category.id}")
            return@withContext if (cached.isNotEmpty()) {
                Result.success(cached)
            } else {
                Result.failure(IllegalStateException("Offline · Internet required for new wallpapers"))
            }
        }

        if (page == 1 && !forceNetwork) {
            val freshCached = cache.readFreshWallpapers("cat_${category.id}", maxAgeMs = 15 * 60 * 1000L)
            if (freshCached.isNotEmpty()) {
                return@withContext Result.success(freshCached)
            }
        }

        coroutineScope {
            val whDeferred = async { runCatching { WallhavenScraper.fetchCategory(category, page) } }
            val wcDeferred = async { runCatching { WallpapersCraftScraper.fetchCategory(category, page) } }

            val wh = whDeferred.await().getOrDefault(emptyList())
            val wc = wcDeferred.await().getOrDefault(emptyList())
            val merged = interleaveUnique(wh, wc)

            if (merged.isNotEmpty()) {
                if (page == 1) cache.writeWallpapers("cat_${category.id}", merged)
                Result.success(merged)
            } else {
                val stale = if (page == 1) cache.readWallpapers("cat_${category.id}") else emptyList()
                if (stale.isNotEmpty()) Result.success(stale)
                else Result.failure(IllegalStateException("Unable to load wallpapers right now"))
            }
        }
    }

    suspend fun search(query: String, page: Int = 1): Result<List<Wallpaper>> = withContext(Dispatchers.IO) {
        val cacheKey = "search_${query.lowercase().trim()}"
        if (!ConnectivityUtil.isOnline(context)) {
            val cached = cache.readWallpapers(cacheKey)
            return@withContext if (cached.isNotEmpty()) {
                Result.success(cached)
            } else {
                Result.failure(IllegalStateException("Offline · Connect to internet to search wallpapers"))
            }
        }

        val whResult = runCatching { WallhavenScraper.search(query, page) }
        val whItems = whResult.getOrDefault(emptyList())
        if (whItems.isNotEmpty()) {
            if (page == 1) cache.writeWallpapers(cacheKey, whItems)
            return@withContext Result.success(whItems)
        }

        val wcItems = runCatching { WallpapersCraftScraper.search(query, page) }.getOrDefault(emptyList())
        if (wcItems.isNotEmpty()) {
            if (page == 1) cache.writeWallpapers(cacheKey, wcItems)
            Result.success(wcItems)
        } else {
            Result.success(emptyList())
        }
    }

    private fun interleaveUnique(primary: List<Wallpaper>, secondary: List<Wallpaper>): List<Wallpaper> {
        val result = ArrayList<Wallpaper>(primary.size + secondary.size)
        val seen = HashSet<String>()
        var i = 0
        var j = 0
        while (i < primary.size || j < secondary.size) {
            if (i < primary.size) {
                val p = primary[i++]
                if (seen.add(p.id)) result.add(p)
            }
            if (i < primary.size) {
                val p2 = primary[i++]
                if (seen.add(p2.id)) result.add(p2)
            }
            if (j < secondary.size) {
                val s = secondary[j++]
                if (seen.add(s.id)) result.add(s)
            }
        }
        return result
    }
}
