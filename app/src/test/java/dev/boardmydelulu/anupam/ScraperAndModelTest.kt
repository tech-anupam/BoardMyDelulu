package dev.boardmydelulu.anupam

import dev.boardmydelulu.anupam.data.model.MemeCategory
import dev.boardmydelulu.anupam.data.model.WallhavenSearchResponse
import dev.boardmydelulu.anupam.data.network.NetworkModule
import dev.boardmydelulu.anupam.data.scraper.LocalScraper
import dev.boardmydelulu.anupam.data.scraper.MemeStickerScraper
import dev.boardmydelulu.anupam.data.scraper.WallhavenScraper
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScraperAndModelTest {

    @Test
    fun wallhavenMappingProducesPortraitWallpaper() {
        val sampleJson = """
            {
              "data": [
                {
                  "id": "9oer21",
                  "url": "https://wallhaven.cc/w/9oer21",
                  "short_url": "https://whvn.cc/9oer21",
                  "category": "anime",
                  "dimension_x": 3956,
                  "dimension_y": 7016,
                  "resolution": "3956x7016",
                  "file_size": 14312616,
                  "colors": ["#000000", "#663300"],
                  "path": "https://w.wallhaven.cc/full/9o/wallhaven-9oer21.jpg",
                  "thumbs": {
                    "large": "https://th.wallhaven.cc/lg/9o/9oer21.jpg",
                    "original": "https://th.wallhaven.cc/orig/9o/9oer21.jpg",
                    "small": "https://th.wallhaven.cc/small/9o/9oer21.jpg"
                  }
                }
              ]
            }
        """.trimIndent()

        val response = NetworkModule.json.decodeFromString<WallhavenSearchResponse>(sampleJson)
        assertEquals(1, response.data.size)
        val wp = response.data.first().toWallpaper()
        assertEquals("9oer21", wp.id)
        assertEquals("3956x7016", wp.resolution)
        assertEquals("https://th.wallhaven.cc/orig/9o/9oer21.jpg", wp.thumbUrl)
        assertEquals("https://w.wallhaven.cc/full/9o/wallhaven-9oer21.jpg", wp.fullUrl)
        assertEquals(2, wp.colors.size)
    }

    @Test
    fun liveLocalScraperFetchesTrendingAndDetail() = runBlocking {
        val trending = LocalScraper.getTrending("in", 1)
        assertTrue("Expected trending sounds from MyInstants", trending.isNotEmpty())
        val first = trending.first()
        assertTrue(first.title.isNotBlank())
        assertTrue(first.mp3.startsWith("https://"))
        assertNotNull(first.id)

        val detail = LocalScraper.getDetail(first.id)
        assertTrue(detail.title.isNotBlank())
        assertTrue(detail.mp3.startsWith("https://"))
    }

    @Test
    fun tokenlessMemeAndStickerScraperWorks() = runBlocking {
        val indianMemes = MemeStickerScraper.fetchCategory(MemeCategory.INDIAN_MEMES, 1)
        assertTrue("Expected Indian memes from tokenless API", indianMemes.isNotEmpty())

        val indianStickers = MemeStickerScraper.fetchCategory(MemeCategory.INDIAN_STICKERS, 1)
        assertTrue("Expected Indian stickers from Tenor", indianStickers.isNotEmpty())
        assertTrue(indianStickers.first().thumbUrl.startsWith("https://"))
    }

    @Test
    fun specificWallpaperSearchAndPaginationWork() = runBlocking {
        val page1 = WallhavenScraper.search("spiderman", 1)
        assertTrue("Expected spiderman wallpapers on page 1", page1.isNotEmpty())
        val page2 = WallhavenScraper.search("spiderman", 2)
        assertTrue("Expected spiderman wallpapers on page 2", page2.isNotEmpty())
    }
}
