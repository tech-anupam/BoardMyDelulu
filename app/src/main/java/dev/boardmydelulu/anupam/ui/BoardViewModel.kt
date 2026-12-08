package dev.boardmydelulu.anupam.ui

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.boardmydelulu.anupam.data.BoardDatabase
import dev.boardmydelulu.anupam.data.model.AppPreferences
import dev.boardmydelulu.anupam.data.model.MemeCategory
import dev.boardmydelulu.anupam.data.model.MemeItem
import dev.boardmydelulu.anupam.data.model.Sound
import dev.boardmydelulu.anupam.data.model.SoundDetail
import dev.boardmydelulu.anupam.data.model.Wallpaper
import dev.boardmydelulu.anupam.data.preferences.UserPreferencesRepository
import dev.boardmydelulu.anupam.data.repository.FavoriteRepository
import dev.boardmydelulu.anupam.data.repository.MemeRepository
import dev.boardmydelulu.anupam.data.repository.SoundRepository
import dev.boardmydelulu.anupam.data.repository.WallpaperRepository
import dev.boardmydelulu.anupam.data.scraper.MemeStickerScraper
import dev.boardmydelulu.anupam.data.scraper.WallpaperCategory
import dev.boardmydelulu.anupam.util.SoundPlayer
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
enum class HomeCategory(val label: String, val slug: String? = null) {
    TRENDING("Trending"),
    RECENT("Recent"),
    BEST("Best All-Time"),
    MEMES("Memes", "memes"),
    VIRAL("Viral", "viral"),
    ANIME("Anime", "anime & manga"),
    GAMES("Games", "games"),
    SFX("SFX", "sound effects"),
    TIKTOK("TikTok", "tiktok trends")
}

@Immutable
enum class StickerCategory(val label: String, val query: String) {
    INDIAN("Indian", "indian meme"),
    REACTION("Reactions", "meme reaction"),
    BOLLYWOOD("Bollywood", "bollywood meme"),
    CRICKET("Cricket", "cricket meme"),
    ANIME("Anime", "anime meme"),
    CATS("Cats & Pets", "cat meme")
}

@Stable
data class Region(val code: String, val name: String, val flag: String)

val regions = listOf(
    Region("global", "Global / All", "🌐"),
    Region("in", "India", "🇮🇳"),
    Region("us", "United States", "🇺🇸"),
    Region("gb", "United Kingdom", "🇬🇧"),
    Region("br", "Brazil", "🇧🇷"),
    Region("de", "Germany", "🇩🇪"),
    Region("fr", "France", "🇫🇷"),
    Region("id", "Indonesia", "🇮🇩"),
    Region("mx", "Mexico", "🇲🇽"),
    Region("es", "Spain", "🇪🇸"),
    Region("it", "Italy", "🇮🇹"),
    Region("jp", "Japan", "🇯🇵"),
    Region("kr", "South Korea", "🇰🇷"),
    Region("au", "Australia", "🇦🇺"),
    Region("ca", "Canada", "🇨🇦"),
    Region("ru", "Russia", "🇷🇺"),
    Region("tr", "Turkey", "🇹🇷"),
    Region("ph", "Philippines", "🇵🇭"),
    Region("th", "Thailand", "🇹🇭"),
    Region("vn", "Vietnam", "🇻🇳"),
    Region("pk", "Pakistan", "🇵🇰"),
    Region("bd", "Bangladesh", "🇧🇩"),
    Region("sa", "Saudi Arabia", "🇸🇦"),
    Region("ae", "United Arab Emirates", "🇦🇪"),
    Region("ar", "Argentina", "🇦🇷"),
    Region("co", "Colombia", "🇨🇴"),
    Region("cl", "Chile", "🇨🇱"),
    Region("pl", "Poland", "🇵🇱"),
    Region("nl", "Netherlands", "🇳🇱"),
    Region("se", "Sweden", "🇸🇪"),
    Region("pt", "Portugal", "🇵🇹"),
    Region("eg", "Egypt", "🇪🇬"),
    Region("za", "South Africa", "🇿🇦"),
    Region("ng", "Nigeria", "🇳🇬"),
    Region("my", "Malaysia", "🇲🇾"),
    Region("sg", "Singapore", "🇸🇬"),
    Region("nz", "New Zealand", "🇳🇿")
)

@Immutable
data class WallpaperPreviewSession(
    val items: List<Wallpaper>,
    val initialIndex: Int
)

@Immutable
data class MemePreviewSession(
    val items: List<MemeItem>,
    val initialIndex: Int,
    val fromStickers: Boolean = false
)

@Immutable
data class BoardUiState(
    val isReady: Boolean = false,
    val isRefreshingHome: Boolean = false,
    val homeError: String? = null,
    val homeCategory: HomeCategory = HomeCategory.TRENDING,
    val homeSearchQuery: String = "",
    val selectedRegion: Region = regions[0],
    val homeSounds: List<Sound> = emptyList(),
    val isHomeLoading: Boolean = false,
    val isLoadingMoreHome: Boolean = false,
    val homePage: Int = 1,
    val hasMoreHome: Boolean = true,
    val categoryCache: Map<HomeCategory, List<Sound>> = emptyMap(),

    val favorites: List<Sound> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val favoriteWallpapers: List<Wallpaper> = emptyList(),
    val favoriteWallpaperIds: Set<String> = emptySet(),

    val detail: SoundDetail? = null,
    val isDetailLoading: Boolean = false,
    val detailError: String? = null,

    val wallpaperCategory: WallpaperCategory = WallpaperCategory.TRENDING,
    val wallpapers: List<Wallpaper> = emptyList(),
    val wallpaperCache: Map<WallpaperCategory, List<Wallpaper>> = emptyMap(),
    val wallpaperQuery: String = "",
    val isWallpapersLoading: Boolean = false,
    val isLoadingMoreWallpapers: Boolean = false,
    val hasMoreWallpapers: Boolean = true,
    val wallpaperError: String? = null,
    val wallpaperPage: Int = 1,
    val previewSession: WallpaperPreviewSession? = null,

    val memeCategory: MemeCategory = MemeCategory.WORLDWIDE,
    val memes: List<MemeItem> = emptyList(),
    val memeCache: Map<MemeCategory, List<MemeItem>> = emptyMap(),
    val memeQuery: String = "",
    val isMemesLoading: Boolean = false,
    val isLoadingMoreMemes: Boolean = false,
    val hasMoreMemes: Boolean = true,
    val memeError: String? = null,
    val memePage: Int = 1,

    val stickerCategory: StickerCategory = StickerCategory.INDIAN,
    val stickers: List<MemeItem> = emptyList(),
    val stickerCache: Map<StickerCategory, List<MemeItem>> = emptyMap(),
    val stickerQuery: String = "",
    val isStickersLoading: Boolean = false,
    val isLoadingMoreStickers: Boolean = false,
    val hasMoreStickers: Boolean = true,
    val stickerError: String? = null,
    val stickerPage: Int = 1,

    val memePreviewSession: MemePreviewSession? = null,
    val appPreferences: AppPreferences = AppPreferences()
)

class BoardViewModel(application: Application) : AndroidViewModel(application) {
    private val soundRepo = SoundRepository(application)
    private val wallpaperRepo = WallpaperRepository(application)
    private val memeRepo = MemeRepository(application)
    private val favoriteRepo = FavoriteRepository(BoardDatabase.getInstance(application))
    private val prefsRepo = UserPreferencesRepository(application)

    private var homeSearchJob: Job? = null
    private var wallpaperSearchJob: Job? = null
    private var memeSearchJob: Job? = null
    private var stickerSearchJob: Job? = null

    private val _uiState = MutableStateFlow(BoardUiState())
    val uiState: StateFlow<BoardUiState> = _uiState

    init {
        viewModelScope.launch {
            prefsRepo.appPreferences.collectLatest { prefs ->
                SoundPlayer.backgroundPlaybackEnabled = prefs.backgroundPlayback
                val region = regions.find { it.code == prefs.regionCode } ?: regions[0]
                _uiState.update { it.copy(appPreferences = prefs, selectedRegion = region) }
            }
        }
        viewModelScope.launch {
            favoriteRepo.allFavorites.collectLatest { favs ->
                _uiState.update { it.copy(favorites = favs) }
            }
        }
        viewModelScope.launch {
            favoriteRepo.favoriteIds.collectLatest { ids ->
                _uiState.update { it.copy(favoriteIds = ids.toSet()) }
            }
        }
        viewModelScope.launch {
            favoriteRepo.allFavoriteWallpapers.collectLatest { walls ->
                _uiState.update { it.copy(favoriteWallpapers = walls) }
            }
        }
        viewModelScope.launch {
            favoriteRepo.favoriteWallpaperIds.collectLatest { ids ->
                _uiState.update { it.copy(favoriteWallpaperIds = ids.toSet()) }
            }
        }

        bootstrapData()
    }

    private fun bootstrapData() {
        viewModelScope.launch {
            val savedPrefs = prefsRepo.appPreferences.first()
            SoundPlayer.backgroundPlaybackEnabled = savedPrefs.backgroundPlayback
            val savedRegion = regions.find { it.code == savedPrefs.regionCode } ?: regions[0]

            val cachedTrending = soundRepo.getCachedTrending(savedRegion.code)
            val cachedRecent = soundRepo.getCachedRecent()
            val cachedWalls = wallpaperRepo.getCachedCategory(WallpaperCategory.TRENDING)
            val cachedMemes = memeRepo.getCachedCategory(MemeCategory.WORLDWIDE)
            val cachedStickers = memeRepo.getCachedCategory(MemeCategory.INDIAN_STICKERS)

            val initialCache = buildMap {
                if (cachedTrending.isNotEmpty()) put(HomeCategory.TRENDING, cachedTrending)
                if (cachedRecent.isNotEmpty()) put(HomeCategory.RECENT, cachedRecent)
            }
            val initialWallCache = buildMap {
                if (cachedWalls.isNotEmpty()) put(WallpaperCategory.TRENDING, cachedWalls)
            }
            val initialMemeCache = buildMap {
                if (cachedMemes.isNotEmpty()) put(MemeCategory.WORLDWIDE, cachedMemes)
            }
            val initialStickerCache = buildMap {
                if (cachedStickers.isNotEmpty()) put(StickerCategory.INDIAN, cachedStickers)
            }

            _uiState.update {
                it.copy(
                    isReady = true,
                    appPreferences = savedPrefs,
                    selectedRegion = savedRegion,
                    homeSounds = cachedTrending,
                    categoryCache = initialCache,
                    wallpapers = cachedWalls,
                    wallpaperCache = initialWallCache,
                    memes = cachedMemes,
                    memeCache = initialMemeCache,
                    stickers = cachedStickers,
                    stickerCache = initialStickerCache,
                    isHomeLoading = cachedTrending.isEmpty()
                )
            }

            refreshInitialFeeds(savedRegion.code)
        }
    }

    private suspend fun refreshInitialFeeds(regionCode: String) {
        val trendingDeferred = viewModelScope.async { soundRepo.getTrending(regionCode, 1) }
        val recentDeferred = viewModelScope.async { soundRepo.getRecent(1) }
        val wallDeferred = viewModelScope.async { wallpaperRepo.fetchCategory(WallpaperCategory.TRENDING, 1) }
        val memeDeferred = viewModelScope.async { memeRepo.fetchCategory(MemeCategory.WORLDWIDE, 1) }
        val stickerDeferred = viewModelScope.async { memeRepo.fetchCategory(MemeCategory.INDIAN_STICKERS, 1) }

        val trendingRes = trendingDeferred.await()
        val recentRes = recentDeferred.await()
        val wallRes = wallDeferred.await()
        val memeRes = memeDeferred.await()
        val stickerRes = stickerDeferred.await()

        _uiState.update { current ->
            val updatedCache = current.categoryCache.toMutableMap()
            trendingRes.getOrNull()?.takeIf { it.isNotEmpty() }?.let { updatedCache[HomeCategory.TRENDING] = it }
            recentRes.getOrNull()?.takeIf { it.isNotEmpty() }?.let { updatedCache[HomeCategory.RECENT] = it }
            val newHomeSounds = if (current.homeCategory == HomeCategory.TRENDING && current.homeSearchQuery.isBlank()) {
                trendingRes.getOrNull()?.takeIf { it.isNotEmpty() } ?: current.homeSounds
            } else current.homeSounds

            val updatedWallCache = current.wallpaperCache.toMutableMap()
            wallRes.getOrNull()?.takeIf { it.isNotEmpty() }?.let { updatedWallCache[WallpaperCategory.TRENDING] = it }
            val newWalls = if (current.wallpaperCategory == WallpaperCategory.TRENDING && current.wallpaperQuery.isBlank()) {
                wallRes.getOrNull()?.takeIf { it.isNotEmpty() } ?: current.wallpapers
            } else current.wallpapers

            val updatedMemeCache = current.memeCache.toMutableMap()
            memeRes.getOrNull()?.takeIf { it.isNotEmpty() }?.let { updatedMemeCache[MemeCategory.WORLDWIDE] = it }
            val newMemes = if (current.memeCategory == MemeCategory.WORLDWIDE && current.memeQuery.isBlank()) {
                memeRes.getOrNull()?.takeIf { it.isNotEmpty() } ?: current.memes
            } else current.memes

            val updatedStickerCache = current.stickerCache.toMutableMap()
            stickerRes.getOrNull()?.takeIf { it.isNotEmpty() }?.let { updatedStickerCache[StickerCategory.INDIAN] = it }
            val newStickers = if (current.stickerCategory == StickerCategory.INDIAN && current.stickerQuery.isBlank()) {
                stickerRes.getOrNull()?.takeIf { it.isNotEmpty() } ?: current.stickers
            } else current.stickers

            current.copy(
                categoryCache = updatedCache,
                homeSounds = newHomeSounds,
                isHomeLoading = false,
                isRefreshingHome = false,
                homeError = if (newHomeSounds.isEmpty() && trendingRes.isFailure) "Internet required to load sounds" else null,
                wallpaperCache = updatedWallCache,
                wallpapers = newWalls,
                wallpaperError = if (newWalls.isEmpty() && wallRes.isFailure) "Internet required to load wallpapers" else null,
                memeCache = updatedMemeCache,
                memes = newMemes,
                memeError = if (newMemes.isEmpty() && memeRes.isFailure) "Internet required to load memes" else null,
                stickerCache = updatedStickerCache,
                stickers = newStickers,
                stickerError = if (newStickers.isEmpty() && stickerRes.isFailure) "Internet required to load stickers" else null
            )
        }
    }

    // --- SOUNDS ---

    fun updateHomeSearch(query: String) {
        _uiState.update { it.copy(homeSearchQuery = query, homePage = 1, homeError = null) }
        homeSearchJob?.cancel()
        if (query.isBlank()) {
            switchCategory(_uiState.value.homeCategory)
            return
        }
        homeSearchJob = viewModelScope.launch {
            delay(300)
            _uiState.update { it.copy(isHomeLoading = true, homeError = null) }
            val result = soundRepo.search(query, 1)
            val sounds = result.getOrDefault(emptyList())
            _uiState.update {
                it.copy(
                    homeSounds = sounds,
                    isHomeLoading = false,
                    homePage = 1,
                    hasMoreHome = sounds.isNotEmpty(),
                    homeError = if (sounds.isEmpty()) result.exceptionOrNull()?.message ?: "No sounds found" else null
                )
            }
        }
    }

    fun refreshHome() {
        val current = _uiState.value
        if (current.homeSearchQuery.isNotBlank()) {
            updateHomeSearch(current.homeSearchQuery)
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshingHome = true, homeError = null, homePage = 1) }
            val cat = _uiState.value.homeCategory
            val region = _uiState.value.selectedRegion.code
            val res = fetchSoundCategory(cat, region, 1, forceNetwork = true)
            _uiState.update { latest ->
                val list = res.getOrNull()
                val updatedCache = latest.categoryCache.toMutableMap()
                if (!list.isNullOrEmpty()) updatedCache[cat] = list
                latest.copy(
                    homeSounds = list ?: latest.homeSounds,
                    categoryCache = updatedCache,
                    isRefreshingHome = false,
                    isHomeLoading = false,
                    homePage = 1,
                    hasMoreHome = !list.isNullOrEmpty(),
                    homeError = if (list.isNullOrEmpty() && res.isFailure) "Refresh failed. Tap retry." else null
                )
            }
        }
    }

    fun shuffleVisibleSounds() {
        _uiState.update { current ->
            if (current.homeSounds.size > 1) current.copy(homeSounds = current.homeSounds.shuffled()) else current
        }
    }

    fun changeRegion(region: Region) {
        if (_uiState.value.selectedRegion.code == region.code) return
        viewModelScope.launch { prefsRepo.setRegionCode(region.code) }
        _uiState.update { current ->
            val cleanedCache = current.categoryCache.toMutableMap().apply {
                remove(HomeCategory.TRENDING)
                remove(HomeCategory.BEST)
            }
            current.copy(
                selectedRegion = region,
                categoryCache = cleanedCache,
                homeSearchQuery = "",
                homeSounds = if (current.homeCategory == HomeCategory.TRENDING || current.homeCategory == HomeCategory.BEST) emptyList() else current.homeSounds,
                homePage = 1,
                hasMoreHome = true
            )
        }
        switchCategory(_uiState.value.homeCategory)
    }

    fun switchCategory(category: HomeCategory) {
        homeSearchJob?.cancel()
        val cached = _uiState.value.categoryCache[category]
        if (!cached.isNullOrEmpty()) {
            _uiState.update {
                it.copy(
                    homeCategory = category,
                    homeSearchQuery = "",
                    homeSounds = cached,
                    isHomeLoading = false,
                    homeError = null,
                    homePage = 1,
                    hasMoreHome = true
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                homeCategory = category,
                homeSearchQuery = "",
                homeSounds = emptyList(),
                isHomeLoading = true,
                homeError = null,
                homePage = 1,
                hasMoreHome = true
            )
        }

        viewModelScope.launch {
            val region = _uiState.value.selectedRegion.code
            val result = fetchSoundCategory(category, region, 1)
            val sounds = result.getOrDefault(emptyList())
            _uiState.update { current ->
                val updatedCache = current.categoryCache.toMutableMap()
                if (sounds.isNotEmpty()) updatedCache[category] = sounds
                if (current.homeCategory == category && current.homeSearchQuery.isBlank()) {
                    current.copy(
                        categoryCache = updatedCache,
                        homeSounds = sounds,
                        isHomeLoading = false,
                        homeError = if (sounds.isEmpty() && result.isFailure) "Unable to load ${category.label}" else null
                    )
                } else {
                    current.copy(categoryCache = updatedCache)
                }
            }
        }
    }

    fun loadNextHomePage() {
        val current = _uiState.value
        if (current.isHomeLoading || current.isLoadingMoreHome || !current.hasMoreHome) return
        val nextPage = current.homePage + 1
        val region = current.selectedRegion.code
        val cat = current.homeCategory
        val query = current.homeSearchQuery

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMoreHome = true) }
            val result = if (query.isNotBlank()) soundRepo.search(query, nextPage)
            else fetchSoundCategory(cat, region, nextPage)
            val newSounds = result.getOrDefault(emptyList())
            _uiState.update { latest ->
                if (latest.homeCategory != cat || latest.homeSearchQuery != query) {
                    return@update latest.copy(isLoadingMoreHome = false)
                }
                val existingIds = latest.homeSounds.mapTo(HashSet()) { it.id }
                val deduped = newSounds.filter { existingIds.add(it.id) }
                if (deduped.isNotEmpty()) {
                    val combined = latest.homeSounds + deduped
                    val updatedCache = latest.categoryCache.toMutableMap().apply {
                        if (query.isBlank()) put(cat, combined)
                    }
                    latest.copy(
                        categoryCache = updatedCache,
                        homeSounds = combined,
                        homePage = nextPage,
                        isLoadingMoreHome = false,
                        hasMoreHome = true
                    )
                } else {
                    latest.copy(isLoadingMoreHome = false, hasMoreHome = false)
                }
            }
        }
    }

    private suspend fun fetchSoundCategory(
        category: HomeCategory,
        region: String,
        page: Int,
        forceNetwork: Boolean = false
    ): Result<List<Sound>> {
        return when (category) {
            HomeCategory.TRENDING -> soundRepo.getTrending(region, page, forceNetwork)
            HomeCategory.RECENT -> soundRepo.getRecent(page, forceNetwork)
            HomeCategory.BEST -> soundRepo.getBest(region, page, forceNetwork)
            else -> soundRepo.getByCategory(category.slug ?: category.label.lowercase(), page)
        }
    }

    fun loadDetail(soundId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isDetailLoading = true, detail = null, detailError = null) }
            val result = soundRepo.getDetail(soundId)
            _uiState.update {
                it.copy(
                    detail = result.getOrNull(),
                    isDetailLoading = false,
                    detailError = result.exceptionOrNull()?.message
                )
            }
        }
    }

    fun searchSoundsFromTag(tag: String) {
        updateHomeSearch(tag)
    }

    fun toggleFavorite(sound: Sound) {
        viewModelScope.launch {
            val isFav = _uiState.value.favoriteIds.contains(sound.id)
            favoriteRepo.toggleFavorite(sound, isFav)
        }
    }

    fun toggleFavoriteWallpaper(wallpaper: Wallpaper) {
        viewModelScope.launch {
            val isFav = _uiState.value.favoriteWallpaperIds.contains(wallpaper.id)
            favoriteRepo.toggleWallpaperFavorite(wallpaper, isFav)
        }
    }

    // --- WALLPAPERS ---

    fun switchWallpaperCategory(category: WallpaperCategory, forceRefresh: Boolean = false) {
        wallpaperSearchJob?.cancel()
        val cached = if (!forceRefresh) _uiState.value.wallpaperCache[category] else null
        if (!cached.isNullOrEmpty()) {
            _uiState.update {
                it.copy(
                    wallpaperCategory = category,
                    wallpaperQuery = "",
                    wallpapers = cached,
                    isWallpapersLoading = false,
                    wallpaperError = null,
                    wallpaperPage = 1,
                    hasMoreWallpapers = true
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                wallpaperCategory = category,
                wallpaperQuery = "",
                wallpapers = if (forceRefresh) it.wallpapers else emptyList(),
                isWallpapersLoading = true,
                wallpaperError = null,
                wallpaperPage = 1,
                hasMoreWallpapers = true
            )
        }

        viewModelScope.launch {
            if (!forceRefresh) {
                val localCached = wallpaperRepo.getCachedCategory(category)
                if (localCached.isNotEmpty()) {
                    _uiState.update { current ->
                        if (current.wallpaperCategory == category && current.wallpaperQuery.isBlank()) {
                            current.copy(wallpapers = localCached, isWallpapersLoading = false)
                        } else current
                    }
                }
            }
            val res = wallpaperRepo.fetchCategory(category, 1, forceNetwork = forceRefresh)
            val items = res.getOrDefault(emptyList())
            _uiState.update { current ->
                val cache = current.wallpaperCache.toMutableMap()
                if (items.isNotEmpty()) cache[category] = items
                if (current.wallpaperCategory == category && current.wallpaperQuery.isBlank()) {
                    current.copy(
                        wallpaperCache = cache,
                        wallpapers = items.ifEmpty { current.wallpapers },
                        isWallpapersLoading = false,
                        hasMoreWallpapers = items.isNotEmpty() || current.wallpapers.isNotEmpty(),
                        wallpaperError = if (items.isEmpty() && current.wallpapers.isEmpty()) "Could not load ${category.label} wallpapers" else null
                    )
                } else {
                    current.copy(wallpaperCache = cache)
                }
            }
        }
    }

    fun updateWallpaperSearch(query: String) {
        _uiState.update { it.copy(wallpaperQuery = query, wallpaperPage = 1, wallpaperError = null, hasMoreWallpapers = true) }
        wallpaperSearchJob?.cancel()
        if (query.isBlank()) {
            switchWallpaperCategory(_uiState.value.wallpaperCategory)
            return
        }
        wallpaperSearchJob = viewModelScope.launch {
            delay(320)
            _uiState.update { it.copy(isWallpapersLoading = true, wallpaperError = null) }
            val res = wallpaperRepo.search(query, 1)
            val items = res.getOrDefault(emptyList())
            _uiState.update {
                it.copy(
                    wallpapers = items,
                    isWallpapersLoading = false,
                    wallpaperPage = 1,
                    hasMoreWallpapers = items.isNotEmpty(),
                    wallpaperError = if (items.isEmpty()) res.exceptionOrNull()?.message ?: "No wallpapers found" else null
                )
            }
        }
    }

    fun loadMoreWallpapers() {
        val current = _uiState.value
        if (current.isWallpapersLoading || current.isLoadingMoreWallpapers || !current.hasMoreWallpapers) return
        val nextPage = current.wallpaperPage + 1
        val query = current.wallpaperQuery
        val cat = current.wallpaperCategory

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMoreWallpapers = true) }
            val res = if (query.isNotBlank()) wallpaperRepo.search(query, nextPage)
            else wallpaperRepo.fetchCategory(cat, nextPage, forceNetwork = true)
            val newItems = res.getOrDefault(emptyList())
            _uiState.update { latest ->
                if (latest.wallpaperCategory != cat || latest.wallpaperQuery != query) {
                    return@update latest.copy(isLoadingMoreWallpapers = false)
                }
                val seen = latest.wallpapers.mapTo(HashSet()) { it.id }
                val deduped = newItems.filter { seen.add(it.id) }
                if (deduped.isNotEmpty()) {
                    val combined = latest.wallpapers + deduped
                    val cache = latest.wallpaperCache.toMutableMap()
                    if (query.isBlank()) cache[cat] = combined
                    val updatedSession = latest.previewSession?.let { sess ->
                        if (sess.items.isNotEmpty() && latest.wallpapers.firstOrNull()?.id == sess.items.firstOrNull()?.id) {
                            sess.copy(items = combined)
                        } else sess
                    }
                    latest.copy(
                        wallpapers = combined,
                        wallpaperCache = cache,
                        wallpaperPage = nextPage,
                        isLoadingMoreWallpapers = false,
                        hasMoreWallpapers = true,
                        previewSession = updatedSession
                    )
                } else {
                    latest.copy(isLoadingMoreWallpapers = false, hasMoreWallpapers = false)
                }
            }
        }
    }

    fun openWallpaperPreview(items: List<Wallpaper>, index: Int) {
        if (items.isEmpty()) return
        _uiState.update {
            it.copy(previewSession = WallpaperPreviewSession(items, index.coerceIn(0, items.lastIndex)))
        }
    }

    fun closeWallpaperPreview() {
        _uiState.update { it.copy(previewSession = null) }
    }

    // --- MEMES & GIFS ---

    fun switchMemeCategory(category: MemeCategory, forceRefresh: Boolean = false) {
        memeSearchJob?.cancel()
        val cached = if (!forceRefresh) _uiState.value.memeCache[category] else null
        if (!cached.isNullOrEmpty()) {
            _uiState.update {
                it.copy(
                    memeCategory = category,
                    memeQuery = "",
                    memes = cached,
                    isMemesLoading = false,
                    memeError = null,
                    memePage = 1,
                    hasMoreMemes = true
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                memeCategory = category,
                memeQuery = "",
                memes = if (forceRefresh) it.memes else emptyList(),
                isMemesLoading = true,
                memeError = null,
                memePage = 1,
                hasMoreMemes = true
            )
        }

        viewModelScope.launch {
            if (!forceRefresh) {
                val localCached = memeRepo.getCachedCategory(category)
                if (localCached.isNotEmpty()) {
                    _uiState.update { current ->
                        if (current.memeCategory == category && current.memeQuery.isBlank()) {
                            current.copy(memes = localCached, isMemesLoading = false)
                        } else current
                    }
                }
            }
            val res = memeRepo.fetchCategory(category, 1, forceNetwork = forceRefresh)
            val items = res.getOrDefault(emptyList())
            _uiState.update { current ->
                val cache = current.memeCache.toMutableMap()
                if (items.isNotEmpty()) cache[category] = items
                if (current.memeCategory == category && current.memeQuery.isBlank()) {
                    current.copy(
                        memeCache = cache,
                        memes = items.ifEmpty { current.memes },
                        isMemesLoading = false,
                        hasMoreMemes = items.isNotEmpty() || current.memes.isNotEmpty(),
                        memeError = if (items.isEmpty() && current.memes.isEmpty()) "Could not load ${category.label}" else null
                    )
                } else current.copy(memeCache = cache)
            }
        }
    }

    fun updateMemeSearch(query: String) {
        _uiState.update { it.copy(memeQuery = query, memePage = 1, memeError = null, hasMoreMemes = true) }
        memeSearchJob?.cancel()
        if (query.isBlank()) {
            switchMemeCategory(_uiState.value.memeCategory)
            return
        }
        memeSearchJob = viewModelScope.launch {
            delay(320)
            _uiState.update { it.copy(isMemesLoading = true, memeError = null) }
            val res = memeRepo.search(query, 1)
            val items = res.getOrDefault(emptyList())
            _uiState.update {
                it.copy(
                    memes = items,
                    isMemesLoading = false,
                    memePage = 1,
                    hasMoreMemes = items.isNotEmpty(),
                    memeError = if (items.isEmpty()) res.exceptionOrNull()?.message ?: "No memes found" else null
                )
            }
        }
    }

    fun loadMoreMemes() {
        val current = _uiState.value
        if (current.isMemesLoading || current.isLoadingMoreMemes || !current.hasMoreMemes) return
        val nextPage = current.memePage + 1
        val query = current.memeQuery
        val cat = current.memeCategory

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMoreMemes = true) }
            val res = if (query.isNotBlank()) memeRepo.search(query, nextPage)
            else memeRepo.fetchCategory(cat, nextPage, forceNetwork = true)
            val newItems = res.getOrDefault(emptyList())
            _uiState.update { latest ->
                if (latest.memeCategory != cat || latest.memeQuery != query) {
                    return@update latest.copy(isLoadingMoreMemes = false)
                }
                val seen = latest.memes.mapTo(HashSet()) { it.id }
                val deduped = newItems.filter { seen.add(it.id) }
                if (deduped.isNotEmpty()) {
                    val combined = latest.memes + deduped
                    val cache = latest.memeCache.toMutableMap().apply { if (query.isBlank()) put(cat, combined) }
                    val updatedSession = latest.memePreviewSession?.let { sess ->
                        if (!sess.fromStickers) sess.copy(items = combined) else sess
                    }
                    latest.copy(
                        memes = combined,
                        memeCache = cache,
                        memePage = nextPage,
                        isLoadingMoreMemes = false,
                        hasMoreMemes = true,
                        memePreviewSession = updatedSession
                    )
                } else {
                    latest.copy(isLoadingMoreMemes = false, hasMoreMemes = false)
                }
            }
        }
    }

    // --- STICKERS ---

    fun switchStickerCategory(category: StickerCategory, forceRefresh: Boolean = false) {
        stickerSearchJob?.cancel()
        val cached = if (!forceRefresh) _uiState.value.stickerCache[category] else null
        if (!cached.isNullOrEmpty()) {
            _uiState.update {
                it.copy(
                    stickerCategory = category,
                    stickerQuery = "",
                    stickers = cached,
                    isStickersLoading = false,
                    stickerError = null,
                    stickerPage = 1,
                    hasMoreStickers = true
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                stickerCategory = category,
                stickerQuery = "",
                stickers = if (forceRefresh) it.stickers else emptyList(),
                isStickersLoading = true,
                stickerError = null,
                stickerPage = 1,
                hasMoreStickers = true
            )
        }

        viewModelScope.launch {
            val res = runCatching { MemeStickerScraper.search(category.query, 1) }
            val items = res.getOrDefault(emptyList())
            _uiState.update { current ->
                val cache = current.stickerCache.toMutableMap()
                if (items.isNotEmpty()) cache[category] = items
                if (current.stickerCategory == category && current.stickerQuery.isBlank()) {
                    current.copy(
                        stickerCache = cache,
                        stickers = items.ifEmpty { current.stickers },
                        isStickersLoading = false,
                        hasMoreStickers = items.isNotEmpty(),
                        stickerError = if (items.isEmpty() && current.stickers.isEmpty()) "Could not load ${category.label} stickers" else null
                    )
                } else current.copy(stickerCache = cache)
            }
        }
    }

    fun updateStickerSearch(query: String) {
        _uiState.update { it.copy(stickerQuery = query, stickerPage = 1, stickerError = null, hasMoreStickers = true) }
        stickerSearchJob?.cancel()
        if (query.isBlank()) {
            switchStickerCategory(_uiState.value.stickerCategory)
            return
        }
        stickerSearchJob = viewModelScope.launch {
            delay(320)
            _uiState.update { it.copy(isStickersLoading = true, stickerError = null) }
            val res = runCatching { MemeStickerScraper.search(query, 1) }
            val items = res.getOrDefault(emptyList())
            _uiState.update {
                it.copy(
                    stickers = items,
                    isStickersLoading = false,
                    stickerPage = 1,
                    hasMoreStickers = items.isNotEmpty(),
                    stickerError = if (items.isEmpty()) res.exceptionOrNull()?.message ?: "No stickers found" else null
                )
            }
        }
    }

    fun loadMoreStickers() {
        val current = _uiState.value
        if (current.isStickersLoading || current.isLoadingMoreStickers || !current.hasMoreStickers) return
        val nextPage = current.stickerPage + 1
        val query = current.stickerQuery
        val cat = current.stickerCategory

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMoreStickers = true) }
            val q = query.ifBlank { cat.query }
            val newItems = runCatching { MemeStickerScraper.search(q, nextPage) }.getOrDefault(emptyList())
            _uiState.update { latest ->
                if (latest.stickerCategory != cat || latest.stickerQuery != query) {
                    return@update latest.copy(isLoadingMoreStickers = false)
                }
                val seen = latest.stickers.mapTo(HashSet()) { it.id }
                val deduped = newItems.filter { seen.add(it.id) }
                if (deduped.isNotEmpty()) {
                    val combined = latest.stickers + deduped
                    val cache = latest.stickerCache.toMutableMap().apply { if (query.isBlank()) put(cat, combined) }
                    val updatedSession = latest.memePreviewSession?.let { sess ->
                        if (sess.fromStickers) sess.copy(items = combined) else sess
                    }
                    latest.copy(
                        stickers = combined,
                        stickerCache = cache,
                        stickerPage = nextPage,
                        isLoadingMoreStickers = false,
                        hasMoreStickers = true,
                        memePreviewSession = updatedSession
                    )
                } else {
                    latest.copy(isLoadingMoreStickers = false, hasMoreStickers = false)
                }
            }
        }
    }

    fun openMemePreview(items: List<MemeItem>, index: Int, fromStickers: Boolean) {
        if (items.isEmpty()) return
        _uiState.update {
            it.copy(
                memePreviewSession = MemePreviewSession(
                    items = items,
                    initialIndex = index.coerceIn(0, items.lastIndex),
                    fromStickers = fromStickers
                )
            )
        }
    }

    fun closeMemePreview() {
        _uiState.update { it.copy(memePreviewSession = null) }
    }

    // --- SETTINGS ---

    fun setThemeMode(mode: String) {
        viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDynamicColor(enabled) }
    }

    fun setBatterySaverMode(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setBatterySaverMode(enabled) }
    }

    fun setBackgroundPlayback(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setBackgroundPlayback(enabled)
            if (!enabled) SoundPlayer.stop()
        }
    }

    fun markNotifPermissionAsked() {
        viewModelScope.launch {
            prefsRepo.markNotifPermissionAsked()
        }
    }

    fun clearAllFavorites() {
        viewModelScope.launch {
            favoriteRepo.clearAll()
            favoriteRepo.clearAllWallpapers()
        }
    }
}
