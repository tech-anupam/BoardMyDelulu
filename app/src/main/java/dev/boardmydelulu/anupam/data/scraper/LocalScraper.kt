package dev.boardmydelulu.anupam.data.scraper

import dev.boardmydelulu.anupam.data.model.Sound
import dev.boardmydelulu.anupam.data.model.SoundDetail
import dev.boardmydelulu.anupam.data.model.Uploader
import dev.boardmydelulu.anupam.data.network.NetworkModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import java.io.IOException
import java.net.URLEncoder

object LocalScraper {

    private const val BASE = "https://www.myinstants.com"
    private const val UA =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

    private val playUrlRegex = Regex("""play\(\s*['"]([^'"]+)['"]""")
    private val hexColorRegex = Regex("""#[0-9a-fA-F]{6}|#[0-9a-fA-F]{3}""")
    private val rgbColorRegex = Regex("""rgb\(\s*(\d+)\s*,\s*(\d+)\s*,\s*(\d+)\s*\)""")
    private val slugRegex = Regex("""^/(?:[a-z]{2}(?:-[a-z]{2})?/)?instant/([^/?#]+)""", RegexOption.IGNORE_CASE)
    private val viewsRegex = Regex("""([\d,.KkMm]+)\s*views""", RegexOption.IGNORE_CASE)

    private suspend fun fetchDocument(url: String): Document = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", UA)
            .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
            .header("Accept-Language", "en-US,en;q=0.9")
            .header("Referer", "$BASE/")
            .build()

        NetworkModule.okHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("HTTP ${response.code} fetching $url")
            }
            val body = response.body?.string() ?: throw IOException("Empty response from $url")
            Jsoup.parse(body, BASE)
        }
    }

    private fun resolveUrl(pathOrUrl: String): String {
        val trimmed = pathOrUrl.trim()
        if (trimmed.isEmpty()) return ""
        return when {
            trimmed.startsWith("http://") || trimmed.startsWith("https://") -> trimmed
            trimmed.startsWith("//") -> "https:$trimmed"
            trimmed.startsWith("/") -> BASE + trimmed
            else -> "$BASE/$trimmed"
        }
    }

    private fun extractNormalizedHex(styleAttr: String?): String? {
        if (styleAttr.isNullOrBlank()) return null
        hexColorRegex.find(styleAttr)?.value?.let { hex ->
            return if (hex.length == 4) {
                val r = hex[1]; val g = hex[2]; val b = hex[3]
                "#$r$r$g$g$b$b".uppercase()
            } else {
                hex.uppercase()
            }
        }
        rgbColorRegex.find(styleAttr)?.let { match ->
            val r = match.groupValues[1].toIntOrNull()?.coerceIn(0, 255) ?: return null
            val g = match.groupValues[2].toIntOrNull()?.coerceIn(0, 255) ?: return null
            val b = match.groupValues[3].toIntOrNull()?.coerceIn(0, 255) ?: return null
            return "#%02X%02X%02X".format(r, g, b)
        }
        return null
    }

    private fun parseSoundsFromDoc(doc: Document): List<Sound> {
        val sounds = ArrayList<Sound>(36)
        val seenIds = HashSet<String>(36)

        val elements = doc.select("div.instant").ifEmpty { doc.select("div[class*=instant]") }
        for (el in elements) {
            val link = el.selectFirst("a.instant-link")
                ?: el.selectFirst("a[href*=/instant/]")
                ?: continue
            val title = link.text().trim()
            if (title.isEmpty()) continue

            val href = link.attr("href").trim()
            val soundUrl = resolveUrl(href)
            val id = slugRegex.find(href)?.groupValues?.getOrNull(1)?.trimEnd('/')
                ?: href.substringAfter("/instant/", "").trimEnd('/').ifBlank {
                    title.lowercase().replace(Regex("[^a-z0-9]+"), "-")
                }

            val btn = el.selectFirst("button.small-button")
                ?: el.selectFirst("button[onclick*=play]")
                ?: el.selectFirst("[data-url]")
            val onclick = btn?.attr("onclick").orEmpty()
            val dataUrl = btn?.attr("data-url").orEmpty()
            val rawMp3 = playUrlRegex.find(onclick)?.groupValues?.getOrNull(1)
                ?: dataUrl.takeIf { it.isNotBlank() }
                ?: continue

            val mp3Url = resolveUrl(rawMp3)
            if (mp3Url.isEmpty() || !seenIds.add(id)) continue

            val colorHex = extractNormalizedHex(
                el.selectFirst("div.small-button-background")?.attr("style")
                    ?: el.selectFirst("div.circle")?.attr("style")
            )

            sounds.add(
                Sound(
                    id = id,
                    title = title,
                    url = soundUrl,
                    mp3 = mp3Url,
                    padColorHex = colorHex
                )
            )
        }
        return sounds
    }

    private fun resolveRegion(region: String): String =
        if (region.isBlank() || region.equals("global", ignoreCase = true) || region.equals("all", ignoreCase = true)) {
            "us"
        } else {
            region.lowercase()
        }

    suspend fun getTrending(region: String, page: Int = 1): List<Sound> {
        val r = resolveRegion(region)
        val pageParam = if (page > 1) "?page=$page" else ""
        return parseSoundsFromDoc(fetchDocument("$BASE/en/index/$r/$pageParam"))
    }

    suspend fun getRecent(page: Int = 1): List<Sound> {
        val pageParam = if (page > 1) "?page=$page" else ""
        return parseSoundsFromDoc(fetchDocument("$BASE/en/recent/$pageParam"))
    }

    suspend fun getBest(region: String, page: Int = 1): List<Sound> {
        val r = resolveRegion(region)
        val pageParam = if (page > 1) "?page=$page" else ""
        return parseSoundsFromDoc(fetchDocument("$BASE/en/best_of_all_time/$r/$pageParam"))
    }

    suspend fun getCategory(categorySlug: String, page: Int = 1): List<Sound> {
        val encoded = URLEncoder.encode(categorySlug, "UTF-8").replace("+", "%20")
        val pageParam = if (page > 1) "?page=$page" else ""
        return parseSoundsFromDoc(fetchDocument("$BASE/en/categories/$encoded/$pageParam"))
    }

    suspend fun search(query: String, page: Int = 1): List<Sound> {
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        val pageParam = if (page > 1) "&page=$page" else ""
        return parseSoundsFromDoc(fetchDocument("$BASE/en/search/?name=$encoded$pageParam"))
    }

    suspend fun getUploaded(username: String, page: Int = 1): List<Sound> {
        val encoded = URLEncoder.encode(username.trim(), "UTF-8")
        val pageParam = if (page > 1) "?page=$page" else ""
        return parseSoundsFromDoc(fetchDocument("$BASE/en/profile/$encoded/uploaded/$pageParam"))
    }

    suspend fun getUserFavorites(username: String, page: Int = 1): List<Sound> {
        val encoded = URLEncoder.encode(username.trim(), "UTF-8")
        val pageParam = if (page > 1) "?page=$page" else ""
        return parseSoundsFromDoc(fetchDocument("$BASE/en/profile/$encoded/$pageParam"))
    }

    suspend fun getDetail(id: String): SoundDetail {
        val cleanId = id.trim().trim('/')
        val pageUrl = "$BASE/en/instant/$cleanId/"
        val doc = fetchDocument(pageUrl)

        val title = doc.selectFirst("h1#instant-page-title")?.text()?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: doc.selectFirst("meta[property=og:title]")?.attr("content")
                ?.replace(" - Instant Sound Button | Myinstants", "")
                ?.trim()
                .orEmpty()

        val mainBtn = doc.selectFirst("button#instant-page-button-element")
            ?: doc.selectFirst("button.large-button")
        val rawMp3 = mainBtn?.attr("data-url")?.takeIf { it.isNotBlank() }
            ?: playUrlRegex.find(mainBtn?.attr("onclick").orEmpty())?.groupValues?.getOrNull(1)
            ?: doc.selectFirst("meta[property=og:audio]")?.attr("content")
            ?: ""

        val mp3Url = resolveUrl(rawMp3)
        if (title.isEmpty() && mp3Url.isEmpty()) {
            throw IOException("Sound detail not found for $cleanId")
        }

        val description = doc.select("div#instant-page-description p")
            .joinToString("\n") { it.text().trim() }
            .trim()

        val tags = doc.select("div#instant-page-tags a")
            .map { it.text().trim() }
            .filter { it.isNotEmpty() }

        val favText = doc.selectFirst("div#instant-page-likes b")?.text()?.trim() ?: "0"
        val favorites = favText.replace("users", "", ignoreCase = true).trim()

        // Find the sibling div containing "Uploaded by" or profile link (was broken at getOrNull(1))
        val siblingDivs = doc.select("div#instant-page-likes ~ div")
        val authorDiv = siblingDivs.firstOrNull { div ->
            div.text().contains("Uploaded by", ignoreCase = true) ||
                div.selectFirst("a[href*=/profile/]") != null
        } ?: siblingDivs.firstOrNull()

        val uploaderLink = authorDiv?.selectFirst("a[href*=/profile/]")
            ?: authorDiv?.selectFirst("a")
        val username = uploaderLink?.text()?.trim().orEmpty()
        val uploaderUrl = uploaderLink?.attr("href")?.let(::resolveUrl).orEmpty()
        val authorText = authorDiv?.text()?.trim().orEmpty()
        val views = viewsRegex.find(authorText)?.groupValues?.getOrNull(1)
            ?: authorText.substringAfter("-", "").replace("views", "", ignoreCase = true).trim()

        val padColorHex = extractNormalizedHex(
            doc.selectFirst("div#instant-page-button-background")?.attr("style")
                ?: doc.selectFirst("div.large-button-background")?.attr("style")
        )

        return SoundDetail(
            id = cleanId,
            url = pageUrl,
            title = title,
            mp3 = mp3Url,
            description = description,
            tags = tags,
            favorites = favorites.ifBlank { "0" },
            views = views.ifBlank { "0" },
            uploader = Uploader(username = username, url = uploaderUrl),
            padColorHex = padColorHex
        )
    }
}
