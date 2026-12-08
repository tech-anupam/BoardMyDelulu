package dev.boardmydelulu.anupam.data.scraper

import dev.boardmydelulu.anupam.data.model.Wallpaper
import dev.boardmydelulu.anupam.data.network.NetworkModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.jsoup.Jsoup
import java.io.IOException
import java.net.URLEncoder

object WallpapersCraftScraper {

    private const val BASE = "https://wallpaperscraft.com"
    private const val UA =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

    private val sizeSuffixRegex = Regex("""_\d+x\d+(\.[a-zA-Z]+)$""")

    private fun categorySlug(category: WallpaperCategory): String = when (category) {
        WallpaperCategory.TRENDING -> "all"
        WallpaperCategory.AMOLED -> "black"
        WallpaperCategory.ANIME -> "anime"
        WallpaperCategory.CYBERPUNK -> "dark"
        WallpaperCategory.MINIMAL -> "minimalism"
        WallpaperCategory.GAMING -> "games"
        WallpaperCategory.NATURE -> "nature"
        WallpaperCategory.ABSTRACT -> "abstract"
    }

    suspend fun fetchCategory(category: WallpaperCategory, page: Int = 1): List<Wallpaper> {
        val slug = categorySlug(category)
        val basePath = if (slug == "all") "$BASE/all/1080x1920" else "$BASE/catalog/$slug/1080x1920"
        val url = if (page > 1) "$basePath/page$page" else basePath
        return fetchAndParse(url, category.label)
    }

    suspend fun search(query: String, page: Int = 1): List<Wallpaper> {
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        val pagePart = if (page > 1) "&page=$page" else ""
        val url = "$BASE/search/?query=$encoded$pagePart"
        return fetchAndParse(url, "Search")
    }

    private suspend fun fetchAndParse(url: String, categoryLabel: String): List<Wallpaper> =
        withContext(Dispatchers.IO) {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", UA)
                .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                .header("Referer", "$BASE/")
                .build()

            NetworkModule.okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IOException("WallpapersCraft HTTP ${response.code}")
                }
                val html = response.body?.string() ?: throw IOException("Empty response")
                val doc = Jsoup.parse(html, BASE)

                val items = ArrayList<Wallpaper>(16)
                val seen = HashSet<String>(16)

                doc.select("a.wallpapers__link").forEach { anchor ->
                    val img = anchor.selectFirst("img.wallpapers__image") ?: return@forEach
                    val rawThumb = img.attr("src").trim().ifBlank { img.attr("data-src").trim() }
                    if (!rawThumb.contains("images.wallpaperscraft.com")) return@forEach

                    // Upgrade blurry 168x300 preview to sharp 720x1280 for grid and 1080x1920 for full apply
                    val sharpThumb = rawThumb.replace(sizeSuffixRegex, "_720x1280$1")
                    val fullUrl = rawThumb.replace(sizeSuffixRegex, "_1080x1920$1")
                    val href = anchor.attr("href").trim()
                    val id = "wc_" + href.substringAfterLast("/").ifBlank { fullUrl.hashCode().toString() }
                    if (!seen.add(id)) return@forEach

                    val alt = img.attr("alt")
                        .replace("Wallpaper", "", ignoreCase = true)
                        .trim()
                        .ifBlank { categoryLabel }

                    items.add(
                        Wallpaper(
                            id = id,
                            title = "$alt · 1080x1920",
                            thumbUrl = sharpThumb,
                            fullUrl = fullUrl,
                            resolution = "1080x1920",
                            width = 1080,
                            height = 1920,
                            colors = emptyList(),
                            category = categoryLabel,
                            sourceUrl = if (href.startsWith("http")) href else BASE + href
                        )
                    )
                }
                items
            }
        }
}
