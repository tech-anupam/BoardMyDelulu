package dev.boardmydelulu.anupam.data.repository

import android.content.Context
import dev.boardmydelulu.anupam.data.cache.FeedCache
import dev.boardmydelulu.anupam.data.model.Sound
import dev.boardmydelulu.anupam.data.model.SoundDetail
import dev.boardmydelulu.anupam.data.network.NetworkModule
import dev.boardmydelulu.anupam.data.scraper.LocalScraper
import dev.boardmydelulu.anupam.util.ConnectivityUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SoundRepository(private val context: Context) {

    private val primary = NetworkModule.primaryApi
    private val cache = FeedCache(context)

    private fun resolveRegion(region: String): String =
        if (region.isBlank() || region.equals("global", ignoreCase = true) || region.equals("all", ignoreCase = true)) {
            "us"
        } else {
            region.lowercase()
        }

    suspend fun getCachedTrending(region: String): List<Sound> =
        cache.readSounds("trending_${resolveRegion(region)}")

    suspend fun getCachedRecent(): List<Sound> =
        cache.readSounds("recent")

    suspend fun getCachedBest(region: String): List<Sound> =
        cache.readSounds("best_${resolveRegion(region)}")

    suspend fun getCachedCategory(slug: String): List<Sound> =
        cache.readSounds("cat_$slug")

    suspend fun getTrending(region: String = "global", page: Int = 1, forceNetwork: Boolean = false): Result<List<Sound>> {
        val r = resolveRegion(region)
        val cacheKey = "trending_$r"
        if (!ConnectivityUtil.isOnline(context)) {
            val cached = cache.readSounds(cacheKey)
            return if (cached.isNotEmpty()) Result.success(cached)
            else Result.failure(IllegalStateException("Internet required to scrape trending sounds"))
        }
        if (page == 1 && !forceNetwork) {
            val fresh = cache.readFreshSounds(cacheKey, maxAgeMs = 10 * 60 * 1000L)
            if (fresh.isNotEmpty()) return Result.success(fresh)
        }
        val result = scrapeFirst(
            scraper = { LocalScraper.getTrending(r, page) },
            apiFallback = { primary.getTrending(r, page).data ?: emptyList() }
        )
        if (page == 1) {
            result.getOrNull()?.takeIf { it.isNotEmpty() }?.let { cache.writeSounds(cacheKey, it) }
        }
        return if (result.isFailure && page == 1) {
            val stale = cache.readSounds(cacheKey)
            if (stale.isNotEmpty()) Result.success(stale) else result
        } else {
            result
        }
    }

    suspend fun getRecent(page: Int = 1, forceNetwork: Boolean = false): Result<List<Sound>> {
        val cacheKey = "recent"
        if (!ConnectivityUtil.isOnline(context)) {
            val cached = cache.readSounds(cacheKey)
            return if (cached.isNotEmpty()) Result.success(cached)
            else Result.failure(IllegalStateException("Internet required to scrape recent sounds"))
        }
        if (page == 1 && !forceNetwork) {
            val fresh = cache.readFreshSounds(cacheKey, maxAgeMs = 8 * 60 * 1000L)
            if (fresh.isNotEmpty()) return Result.success(fresh)
        }
        val result = scrapeFirst(
            scraper = { LocalScraper.getRecent(page) },
            apiFallback = { primary.getRecent(page).data ?: emptyList() }
        )
        if (page == 1) {
            result.getOrNull()?.takeIf { it.isNotEmpty() }?.let { cache.writeSounds(cacheKey, it) }
        }
        return if (result.isFailure && page == 1) {
            val stale = cache.readSounds(cacheKey)
            if (stale.isNotEmpty()) Result.success(stale) else result
        } else {
            result
        }
    }

    suspend fun getBest(region: String = "global", page: Int = 1, forceNetwork: Boolean = false): Result<List<Sound>> {
        val r = resolveRegion(region)
        val cacheKey = "best_$r"
        if (!ConnectivityUtil.isOnline(context)) {
            val cached = cache.readSounds(cacheKey)
            return if (cached.isNotEmpty()) Result.success(cached)
            else Result.failure(IllegalStateException("Internet required to scrape best sounds"))
        }
        if (page == 1 && !forceNetwork) {
            val fresh = cache.readFreshSounds(cacheKey, maxAgeMs = 30 * 60 * 1000L)
            if (fresh.isNotEmpty()) return Result.success(fresh)
        }
        val result = scrapeFirst(
            scraper = { LocalScraper.getBest(r, page) },
            apiFallback = { primary.getBest(r, page).data ?: emptyList() }
        )
        if (page == 1) {
            result.getOrNull()?.takeIf { it.isNotEmpty() }?.let { cache.writeSounds(cacheKey, it) }
        }
        return if (result.isFailure && page == 1) {
            val stale = cache.readSounds(cacheKey)
            if (stale.isNotEmpty()) Result.success(stale) else result
        } else {
            result
        }
    }

    suspend fun getByCategory(categorySlug: String, page: Int = 1): Result<List<Sound>> {
        val cacheKey = "cat_$categorySlug"
        if (!ConnectivityUtil.isOnline(context)) {
            val cached = cache.readSounds(cacheKey)
            return if (cached.isNotEmpty()) Result.success(cached)
            else Result.failure(IllegalStateException("Internet required to browse category"))
        }
        if (page == 1) {
            val fresh = cache.readFreshSounds(cacheKey, maxAgeMs = 15 * 60 * 1000L)
            if (fresh.isNotEmpty()) return Result.success(fresh)
        }
        val result = scrapeFirst(
            scraper = { LocalScraper.getCategory(categorySlug, page) },
            apiFallback = { LocalScraper.search(categorySlug, page) }
        )
        if (page == 1) {
            result.getOrNull()?.takeIf { it.isNotEmpty() }?.let { cache.writeSounds(cacheKey, it) }
        }
        return result
    }

    suspend fun search(query: String, page: Int = 1): Result<List<Sound>> {
        val cacheKey = "search_${query.lowercase().trim()}"
        if (!ConnectivityUtil.isOnline(context)) {
            val cached = cache.readSounds(cacheKey)
            return if (cached.isNotEmpty()) Result.success(cached)
            else Result.failure(IllegalStateException("Internet required to search online sounds"))
        }
        val result = scrapeFirst(
            scraper = { LocalScraper.search(query, page) },
            apiFallback = { primary.search(query, page).data ?: emptyList() }
        )
        if (page == 1) {
            result.getOrNull()?.takeIf { it.isNotEmpty() }?.let { cache.writeSounds(cacheKey, it) }
        }
        return result
    }

    suspend fun getDetail(id: String): Result<SoundDetail> {
        if (!ConnectivityUtil.isOnline(context)) {
            return Result.failure(IllegalStateException("Internet required to load sound details"))
        }
        return scrapeFirst(
            scraper = { LocalScraper.getDetail(id) },
            apiFallback = { primary.getDetail(id).data ?: throw Exception("Not found") }
        )
    }

    private suspend fun <T> scrapeFirst(
        scraper: suspend () -> T,
        apiFallback: suspend () -> T
    ): Result<T> = withContext(Dispatchers.IO) {
        try {
            Result.success(scraper())
        } catch (primaryErr: Exception) {
            try {
                Result.success(apiFallback())
            } catch (_: Exception) {
                Result.failure(primaryErr)
            }
        }
    }
}
