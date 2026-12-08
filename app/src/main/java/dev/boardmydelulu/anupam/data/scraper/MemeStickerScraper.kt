package dev.boardmydelulu.anupam.data.scraper

import dev.boardmydelulu.anupam.data.model.ImgflipResponse
import dev.boardmydelulu.anupam.data.model.MemeApiBatch
import dev.boardmydelulu.anupam.data.model.MemeCategory
import dev.boardmydelulu.anupam.data.model.MemeItem
import dev.boardmydelulu.anupam.data.network.NetworkModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.jsoup.Jsoup
import java.io.IOException
import java.net.URLEncoder

object MemeStickerScraper {

    private const val UA =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

    suspend fun fetchCategory(category: MemeCategory, page: Int = 1): List<MemeItem> = when (category) {
        MemeCategory.WORLDWIDE -> coroutineScope {
            val sub = if (page % 2 == 1) "memes" else "dankmemes"
            val r1 = async { runCatching { fetchMemeApi(sub, 16) }.getOrDefault(emptyList()) }
            val r2 = async { runCatching { fetchMemeApi("wholesomememes", 10) }.getOrDefault(emptyList()) }
            mergeUnique(r1.await(), r2.await())
        }
        MemeCategory.INDIAN_MEMES -> coroutineScope {
            val subs = if (page % 2 == 1) listOf("IndianMeyMeys", "indiameme") else listOf("IndianDankMemes", "bollywoodmemes")
            val r1 = async { runCatching { fetchMemeApi(subs[0], 14) }.getOrDefault(emptyList()) }
            val r2 = async { runCatching { fetchMemeApi(subs[1], 14) }.getOrDefault(emptyList()) }
            mergeUnique(r1.await(), r2.await())
        }
        MemeCategory.INDIAN_STICKERS -> {
            val queries = listOf("indian meme", "hera pheri", "jethalal", "bollywood meme")
            val q = queries[(page - 1).coerceAtLeast(0) % queries.size]
            fetchTenor(q, stickers = true)
        }
        MemeCategory.MEME_STICKERS -> {
            val queries = listOf("meme", "reaction", "cat meme", "funny")
            val q = queries[(page - 1).coerceAtLeast(0) % queries.size]
            fetchTenor(q, stickers = true)
        }
        MemeCategory.GIFS -> coroutineScope {
            val q = if (page % 2 == 1) "meme reaction" else "indian funny"
            val r1 = async { runCatching { fetchTenor(q, stickers = false) }.getOrDefault(emptyList()) }
            val r2 = async { runCatching { fetchMemeApi("gifs", 10) }.getOrDefault(emptyList()) }
            mergeUnique(r1.await(), r2.await())
        }
        MemeCategory.ANIME -> coroutineScope {
            val r1 = async { runCatching { fetchMemeApi("animemes", 15) }.getOrDefault(emptyList()) }
            val r2 = async { runCatching { fetchTenor("anime meme", stickers = true) }.getOrDefault(emptyList()) }
            mergeUnique(r1.await(), r2.await())
        }
        MemeCategory.TEMPLATES -> fetchImgflipTemplates()
    }

    suspend fun search(query: String, page: Int = 1): List<MemeItem> = coroutineScope {
        val clean = query.trim().ifBlank { "meme" }
        val pagedQuery = if (page > 1) "$clean ${listOf("funny", "reaction", "viral")[page % 3]}" else clean
        val stickers = async { runCatching { fetchTenor(pagedQuery, stickers = true) }.getOrDefault(emptyList()) }
        val gifs = async { runCatching { fetchTenor(pagedQuery, stickers = false) }.getOrDefault(emptyList()) }
        mergeUnique(stickers.await(), gifs.await())
    }

    private suspend fun fetchMemeApi(subreddit: String, count: Int): List<MemeItem> =
        withContext(Dispatchers.IO) {
            val url = "https://meme-api.com/gimme/$subreddit/$count"
            val body = executeGet(url)
            val parsed = NetworkModule.json.decodeFromString<MemeApiBatch>(body)
            parsed.memes
                .filter { !it.nsfw && it.url.startsWith("http") }
                .mapNotNull { post ->
                    val ext = post.url.lowercase()
                    val isImageOrGif = ext.endsWith(".jpg") || ext.endsWith(".jpeg") ||
                        ext.endsWith(".png") || ext.endsWith(".gif") || ext.endsWith(".webp")
                    if (!isImageOrGif) return@mapNotNull null

                    val id = "ma_" + post.postLink.substringAfterLast("/").ifBlank { post.url.hashCode().toString() }
                    val thumb = post.preview.lastOrNull()?.takeIf { it.startsWith("http") } ?: post.url
                    val cleanTitle = org.jsoup.parser.Parser.unescapeEntities(post.title, false).trim()
                    MemeItem(
                        id = id,
                        title = cleanTitle.ifBlank { "r/${post.subreddit}" },
                        thumbUrl = if (ext.endsWith(".gif")) post.url else thumb,
                        mediaUrl = post.url,
                        source = "r/${post.subreddit}",
                        isAnimated = ext.endsWith(".gif"),
                        ups = post.ups
                    )
                }
        }

    private suspend fun fetchTenor(query: String, stickers: Boolean): List<MemeItem> =
        withContext(Dispatchers.IO) {
            val suffix = if (stickers) "-stickers" else "-gifs"
            val slug = URLEncoder.encode(query.trim().replace(Regex("\\s+"), "-"), "UTF-8")
            val url = "https://tenor.com/search/${slug}$suffix"
            val html = executeGet(url)
            val doc = Jsoup.parse(html, "https://tenor.com")

            val items = ArrayList<MemeItem>(40)
            val seen = HashSet<String>(40)

            doc.select("img[src*=media.tenor.com], img[src*=media1.tenor.com]").forEach { img ->
                val src = img.attr("src").trim()
                if (!src.startsWith("http")) return@forEach
                val id = "tn_" + src.substringAfter("tenor.com/").substringBefore("/")
                    .ifBlank { src.hashCode().toString() }
                if (!seen.add(id)) return@forEach

                val alt = img.attr("alt")
                    .replace(" GIF", "", ignoreCase = true)
                    .replace(" Sticker", "", ignoreCase = true)
                    .trim()
                    .ifBlank { query.replaceFirstChar { it.uppercase() } }

                items.add(
                    MemeItem(
                        id = id,
                        title = alt,
                        thumbUrl = src,
                        mediaUrl = src,
                        source = if (stickers) "Sticker" else "GIF",
                        isAnimated = true
                    )
                )
            }
            items
        }

    private suspend fun fetchImgflipTemplates(): List<MemeItem> = withContext(Dispatchers.IO) {
        val body = executeGet("https://api.imgflip.com/get_memes")
        val parsed = NetworkModule.json.decodeFromString<ImgflipResponse>(body)
        parsed.data?.memes.orEmpty().map { m ->
            MemeItem(
                id = "if_${m.id}",
                title = m.name,
                thumbUrl = m.url,
                mediaUrl = m.url,
                source = "Template",
                isAnimated = false
            )
        }
    }

    private fun executeGet(url: String): String {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", UA)
            .header("Accept", "application/json,text/html;q=0.9,*/*;q=0.8")
            .build()
        NetworkModule.okHttpClient.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) throw IOException("HTTP ${resp.code} from $url")
            return resp.body?.string() ?: throw IOException("Empty response from $url")
        }
    }

    private fun mergeUnique(a: List<MemeItem>, b: List<MemeItem>): List<MemeItem> {
        val out = ArrayList<MemeItem>(a.size + b.size)
        val seen = HashSet<String>()
        var i = 0
        var j = 0
        while (i < a.size || j < b.size) {
            if (i < a.size) {
                val item = a[i++]
                if (seen.add(item.id)) out.add(item)
            }
            if (j < b.size) {
                val item = b[j++]
                if (seen.add(item.id)) out.add(item)
            }
        }
        return out
    }
}
