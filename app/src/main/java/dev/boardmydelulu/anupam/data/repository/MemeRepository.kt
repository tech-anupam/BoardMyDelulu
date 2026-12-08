package dev.boardmydelulu.anupam.data.repository

import android.content.Context
import dev.boardmydelulu.anupam.data.cache.FeedCache
import dev.boardmydelulu.anupam.data.model.MemeCategory
import dev.boardmydelulu.anupam.data.model.MemeItem
import dev.boardmydelulu.anupam.data.scraper.MemeStickerScraper
import dev.boardmydelulu.anupam.util.ConnectivityUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MemeRepository(private val context: Context) {

    private val cache = FeedCache(context)

    suspend fun getCachedCategory(category: MemeCategory): List<MemeItem> =
        cache.readMemes("cat_${category.name.lowercase()}")

    suspend fun fetchCategory(
        category: MemeCategory,
        page: Int = 1,
        forceNetwork: Boolean = false
    ): Result<List<MemeItem>> = withContext(Dispatchers.IO) {
        val cacheKey = "cat_${category.name.lowercase()}"
        if (!ConnectivityUtil.isOnline(context)) {
            val cached = cache.readMemes(cacheKey)
            return@withContext if (cached.isNotEmpty()) Result.success(cached)
            else Result.failure(IllegalStateException("Internet required to fetch memes & stickers"))
        }
        if (page == 1 && !forceNetwork) {
            val fresh = cache.readFreshMemes(cacheKey, maxAgeMs = 8 * 60 * 1000L)
            if (fresh.isNotEmpty()) return@withContext Result.success(fresh)
        }
        try {
            val items = MemeStickerScraper.fetchCategory(category, page)
            if (page == 1 && items.isNotEmpty()) cache.writeMemes(cacheKey, items)
            Result.success(items)
        } catch (e: Exception) {
            val stale = if (page == 1) cache.readMemes(cacheKey) else emptyList()
            if (stale.isNotEmpty()) Result.success(stale) else Result.failure(e)
        }
    }

    suspend fun search(query: String, page: Int = 1): Result<List<MemeItem>> = withContext(Dispatchers.IO) {
        if (!ConnectivityUtil.isOnline(context)) {
            return@withContext Result.failure(IllegalStateException("Internet required to search stickers & GIFs"))
        }
        runCatching { MemeStickerScraper.search(query, page) }
    }
}
