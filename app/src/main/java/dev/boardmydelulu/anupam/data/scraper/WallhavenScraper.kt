package dev.boardmydelulu.anupam.data.scraper

import androidx.compose.runtime.Immutable
import dev.boardmydelulu.anupam.data.model.Wallpaper
import dev.boardmydelulu.anupam.data.model.WallhavenSearchResponse
import dev.boardmydelulu.anupam.data.network.NetworkModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import java.io.IOException
import java.net.URLEncoder

@Immutable
enum class WallpaperCategory(
    val id: String,
    val label: String,
    val query: String = "",
    val sorting: String = "toplist",
    val topRange: String = "1M",
    val categories: String = "111",
    val colorHex: String? = null
) {
    TRENDING("trending", "Trending", sorting = "toplist", topRange = "1M"),
    AMOLED("amoled", "AMOLED", sorting = "favorites", colorHex = "000000"),
    ANIME("anime", "Anime", sorting = "toplist", topRange = "3M", categories = "010"),
    CYBERPUNK("cyberpunk", "Cyberpunk", query = "cyberpunk neon", sorting = "toplist", topRange = "6M"),
    MINIMAL("minimal", "Minimal", query = "minimalist dark", sorting = "favorites"),
    GAMING("gaming", "Gaming", query = "gaming art", sorting = "toplist", topRange = "6M"),
    NATURE("nature", "Nature", query = "nature landscape", sorting = "toplist", topRange = "3M"),
    ABSTRACT("abstract", "Abstract", query = "abstract 3d", sorting = "favorites")
}

object WallhavenScraper {

    private const val API_BASE = "https://wallhaven.cc/api/v1/search"
    private const val UA = "BoardMyDelulu/2.0 (Android; by Anupam Jha)"

    suspend fun fetchCategory(category: WallpaperCategory, page: Int = 1): List<Wallpaper> {
        val params = buildList {
            if (category.query.isNotBlank()) {
                add("q=${URLEncoder.encode(category.query, "UTF-8")}")
            }
            add("categories=${category.categories}")
            add("purity=100")
            add("ratios=9x16,9x18,10x16")
            add("sorting=${category.sorting}")
            if (category.sorting == "toplist") {
                add("topRange=${category.topRange}")
            }
            if (!category.colorHex.isNullOrBlank()) {
                add("colors=${category.colorHex}")
            }
            add("page=$page")
        }.joinToString("&")

        return executeSearch("$API_BASE?$params")
    }

    /**
     * Search without strict ratio lock so specific terms (spiderman, naruto, bmw, etc.)
     * always return rich results instead of "No wallpapers found", prioritizing portrait items first.
     */
    suspend fun search(query: String, page: Int = 1): List<Wallpaper> {
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        val url = "$API_BASE?q=$encoded&categories=111&purity=100&sorting=relevance&page=$page"
        val items = executeSearch(url)
        val (portrait, other) = items.partition { it.height >= it.width }
        return portrait + other
    }

    private suspend fun executeSearch(url: String): List<Wallpaper> = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", UA)
            .header("Accept", "application/json")
            .build()

        NetworkModule.okHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("Wallhaven HTTP ${response.code}")
            }
            val body = response.body?.string() ?: throw IOException("Empty wallpaper response")
            val parsed = NetworkModule.json.decodeFromString<WallhavenSearchResponse>(body)
            parsed.data
                .filter { it.path.isNotBlank() }
                .map { it.toWallpaper() }
        }
    }
}
