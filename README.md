<p align="center">
  <img src="preview/logo.png" width="112" height="112" alt="BoardMyDelulu Logo" />
</p>

<h1 align="center">BoardMyDelulu</h1>

<p align="center">
  <strong>Instant Soundboards, Direct Call Ringtones &amp; Notification Tones, Worldwide/Indian Memes, GIFs, Stickers, and HD Wallpapers &mdash; with zero ads and zero login walls.</strong>
</p>

<p align="center">
  <img src="docs/assets/hero-banner.svg" alt="BoardMyDelulu v2.0 Studio Overview" width="100%" />
</p>

<p align="center">
  <a href="https://github.com/tech-anupam/BoardMyDelulu/releases"><img src="https://img.shields.io/badge/Android-v2.0.0%20APK-10B981?style=for-the-badge&logo=android&logoColor=white" alt="Download Android APK" /></a>
  <a href="https://github.com/tech-anupam/BoardMyDelulu-PC/releases/tag/v1.0.0"><img src="https://img.shields.io/badge/Windows%20PC-v1.0.0-5B47E8?style=for-the-badge&logo=windows&logoColor=white" alt="Download PC Version" /></a>
  <a href="#support-app-creator"><img src="https://img.shields.io/badge/Support-App%20Creator-E63973?style=for-the-badge&logo=heart&logoColor=white" alt="Support App Creator" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-F59E0B?style=for-the-badge" alt="MIT License" /></a>
  <a href="https://anupambuilds.store/about"><img src="https://img.shields.io/badge/By-%40tech.anupam-11131A?style=for-the-badge&logo=github&logoColor=white" alt="Made By Anupam Jha" /></a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-2.4.0-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin 2.4.0" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-BOM%202025.12.00-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Android%20API-26%20--%2036-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android API 26-36" />
  <img src="https://img.shields.io/badge/Gradle-9.3.1-02303A?style=flat-square&logo=gradle&logoColor=white" alt="Gradle 9.3.1" />
  <img src="https://img.shields.io/badge/Room%20%2B%20Coil%203-Offline%20Cache-008FA3?style=flat-square" alt="Offline Caching" />
  <img src="https://img.shields.io/badge/Ads%20%26%20Sign--In-None-10B981?style=flat-square" alt="Zero Ads and Zero Login" />
</p>

---

<p align="center">
  <img src="docs/assets/feature-pillars.svg" alt="Audio and Tones, Memes and GIFs, Wallpapers, Stickers and Vault" width="100%" />
</p>

## Why BoardMyDelulu?

BoardMyDelulu opens directly into your media studio in **less than a second** &mdash; no accounts, no pop-up ads, and no idle battery drain. Built in a clean **White Studio** design (with Dark &amp; System Auto themes plus Material You support), it combines a fast viral soundboard with ringtone assignment, memes, GIFs, animated stickers, and HD/4K mobile wallpapers in a single lightweight APK.

---

## Feature Tour (Product Demo)

| Studio Tab / Surface | What You Can Do | Key Interactions |
| --- | --- | --- |
| **Audio Pads** | Stream viral Indian &amp; global sound effects from MyInstants with region switching, shuffle, and search/category filters (`Trending`, `Recent`, `Best All-Time`, `Memes`, `Viral`, `Anime`, `Games`, `SFX`, `TikTok`) | **Tap** 2-column pad to play/stop; **Hold** pad for Call Ringtone, Notification Sound, Share MP3, Share Link, Copy Link, Offline Save, Favorites, or Details |
| **Background Audio &amp; Stop** | Keep audio playing while minimized or screen-locked using `SoundPlaybackService` | Persistent floating **Now Playing** bar with an instant red **Stop** button across screens |
| **Memes &amp; GIFs** | Browse Worldwide (`r/memes`, `r/dankmemes`, `r/wholesomememes`) &amp; Indian memes (`r/IndianMeyMeys`, `r/indiameme`, `r/IndianDankMemes`, `r/bollywoodmemes`), Tenor GIFs, and Imgflip templates without API keys | Tap to swipe fullscreen, **Copy** image/URI directly to clipboard, **Share**, or **Save** |
| **Wallpapers** | Explore categorized Wallhaven &amp; WallpapersCraft feeds with automatic lazy pagination and open keyword search (`spiderman`, `anime`, `amoled`, etc.) | Natural-aspect 2-column grid (zero black edges); tap for edge-to-edge `VerticalPager`, top-right **Clean / Lock / Home** mockup dropdown, and **Set as Wallpaper** (`Home`, `Lock`, `Home &amp; Lock`) |
| **Stickers** | Animated WebP packs (`Indian`, `Meme`, `Anime`, etc.) via Tenor SSR with Coil `AnimatedImageDecoder` | One-tap copy sticker URI to clipboard or share directly in chat apps |
| **Saved Vault &amp; Settings** | Top-right **Saved Vault** (`Sounds`, `Walls`, `Offline MP3s`) and **Settings** (White/Dark/Auto theme, Material You, Ultra-Low Battery Mode, cache cleanup, region selector) | Offline playback and direct ringtone/notification actions on saved downloads too |

---

## Quick Start for Users

### Android App (`v2.0.0`, Android 8.0+ / API 26+)

1. Download the latest `.apk` from **[GitHub Releases](https://github.com/tech-anupam/BoardMyDelulu/releases)**.
2. Open the APK on your Android phone and allow installation if prompted.
3. Launch **BoardMyDelulu** &mdash; start playing sounds, setting ringtones, copying memes/stickers, or applying wallpapers immediately with no sign-up required.

> **Permissions note:** `POST_NOTIFICATIONS` is asked once (on Android 13+) for download &amp; background playback controls. Setting a Call Ringtone or Notification Sound directly prompts once for Android's **Modify system settings** (`WRITE_SETTINGS`) and applies the tone automatically as soon as you return.

### Windows Desktop Companion (`BoardMyDelulu PC`)

Looking for a desktop PC soundboard with global hotkeys, virtual audio routing, and background deck shuffle?

- **Repository**: **[BoardMyDelulu-PC](https://github.com/tech-anupam/BoardMyDelulu-PC)**
- **Windows Installer (.msi)**: [BoardMyDelulu-1.0.0.msi](https://github.com/tech-anupam/BoardMyDelulu-PC/releases/download/v1.0.0/BoardMyDelulu-1.0.0.msi)
- **Portable ZIP**: [BoardMyDelulu-1.0.0-Portable.zip](https://github.com/tech-anupam/BoardMyDelulu-PC/releases/download/v1.0.0/BoardMyDelulu-1.0.0-Portable.zip)

---

## Architecture &amp; Developer Guide

### System Data Flow

```mermaid
flowchart LR
    UI["Jetpack Compose UI (2x2 Audio / Memes / Wallpapers / Stickers)"] --> VM["BoardViewModel (StateFlow)"]
    VM --> Cache["FeedCache + OkHttp 25MB Disk Cache + Coil 3 Memory/Disk"]
    VM --> Repos["Repositories (Sound / Wallpaper / Meme / Favorite)"]
    Repos --> Scrapers["LocalScraper, WallhavenScraper, WallpapersCraftScraper, MemeStickerScraper"]
    Repos --> DB["Room Database v2 + DataStore Preferences"]
    UI --> Services["SoundPlayer + SoundPlaybackService + RingtoneUtil + WallpaperApplyUtil + MemeShareUtil"]
```

### Tech Stack

| Layer | Technology | Version / Spec |
| --- | --- | --- |
| **Language &amp; Build** | Kotlin, Android Gradle Plugin, Gradle Wrapper, KSP | Kotlin `2.4.0`, AGP `9.1.0`, Gradle `9.3.1`, KSP `2.3.11` |
| **UI &amp; Navigation** | Jetpack Compose Material 3, Navigation Compose, SplashScreen | Compose BOM `2025.12.00`, Navigation `2.8.5`, `PermanentMarker` display font |
| **Android SDKs** | Compile / Target / Minimum SDK | `minSdk 26`, `compileSdk 36`, `targetSdk 36` |
| **Networking &amp; Parsing** | OkHttp, Retrofit, Kotlinx Serialization, Jsoup | OkHttp `4.12.0`, Retrofit `2.11.0`, Jsoup `1.18.3` |
| **Media &amp; Images** | Coil 3 (`coil-compose`, `coil-network-okhttp`, `coil-gif`), MediaPlayer, WallpaperManager, RingtoneManager | Coil `3.1.0` |
| **Persistence** | Room SQLite (`favorites`, `favorite_wallpapers`), DataStore Preferences | Room `2.8.4`, DataStore `1.1.2` |
| **Companion Backend (`boardmydelulu-api/`)** | Express, Cheerio, CORS, TypeScript | Express `5.1.0`, Cheerio `1.0.0`, TypeScript `5.8` |

### Project Structure

```text
BoardMyDelulu/
|-- app/
|   |-- build.gradle.kts
|   |-- schemas/                        # Room DB schemas (v1 & v2)
|   `-- src/
|       |-- main/java/dev/boardmydelulu/anupam/
|       |   |-- data/                   # cache, models, repositories, Room DB, scrapers
|       |   |-- navigation/             # floating pilled navbar, routes, overlay hosting
|       |   |-- ui/                     # ViewModel, themes, screens, reusable search/header bars
|       |   `-- util/                   # SoundPlayer, SoundPlaybackService, RingtoneUtil, WallpaperApplyUtil, MemeShareUtil
|       `-- test/java/dev/boardmydelulu/anupam/
|           `-- ScraperAndModelTest.kt
|-- boardmydelulu-api/                  # Standalone TypeScript/Express sound scraper API
|-- docs/assets/                        # SVG banner & product showcase graphics
`-- preview/                            # App branding icon
```

### Build &amp; Run Locally

#### 1. Android App

Requirements: **JDK 21** (`JAVA_HOME`) and **Android SDK 36** (`local.properties` pointing to your SDK root, e.g. `sdk.dir=C\:\\Android-SDK`).

```bash
# Run unit tests (models + live scraper checks)
./gradlew :app:testDebugUnitTest

# Build Debug APK / Install onto connected device
./gradlew :app:assembleDebug
./gradlew :app:installDebug

# Build minified R8 Release APK
./gradlew :app:assembleRelease
```

#### 2. Companion API (`boardmydelulu-api/`, optional)

The Android app connects directly via `LocalScraper` and open feeds by default, so no backend deployment is required. To run the standalone REST server locally:

```bash
cd boardmydelulu-api
npm install
npm run typecheck
npm run dev
```

---

## Support App Creator

**BoardMyDelulu** is crafted independently by **Anupam Jha (`@tech.anupam`)**.

- **UPI Support**: `anupambuilds@fam`
- **Website**: [anupambuilds.store/about](https://anupambuilds.store/about)
- **Instagram**: [@tech.anupam](https://instagram.com/tech.anupam)
- **GitHub**: [@tech-anupam](https://github.com/tech-anupam)
- **Email**: [killerboy99126@gmail.com](mailto:killerboy99126@gmail.com)

---

## License

Released under the **[MIT License](LICENSE)** &copy; 2026 Anupam Jha.
