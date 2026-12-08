# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Users

Meme audio enthusiasts, Discord/WhatsApp voice-chat users, content creators, and Android personalization fans looking for instant-play viral soundboards, direct ringtone/notification assignment, memes/GIFs/stickers, and crisp HD/4K wallpapers without ads or battery drain.

## Product Purpose

Deliver instant-response viral Indian and global meme sound pads (with background audio playback and one-tap Call Ringtone / Notification assignment) alongside tokenless memes/GIFs/stickers and a natural-aspect 2-column mobile wallpaper feed with edge-to-edge swipe preview and Android Home/Lock screen apply.

## Positioning

BoardMyDelulu pairs a crisp, uncluttered **White Studio** soundboard (direct MyInstants scraping + local disk audio caching + foreground background playback + MediaStore ringtone export) with natural-aspect 2-column wallpapers, a vertical swipe-up/down full-fit preview, and global/Indian meme & sticker discovery — zero ads, zero login walls, zero idle battery drain.

## Operating Context

- Quick-fire audio playback during calls, gaming, and background listening via foreground media service with persistent floating Stop bar
- Unified compact search + filter dropdown (`Trending`, `Recent`, `Best All-Time`, `Memes`, `Viral`, `Anime`, `Games`, `SFX`, `TikTok`) and country switcher across MyInstants regions
- Hold (long press) any 2-column sound card to **Set as Call Ringtone**, **Set as Notification Sound**, share MP3/link, copy link, save offline MP3, favorite, or view details
- Tokenless Worldwide & Indian memes/GIFs (`meme-api.com`, Tenor SSR, Imgflip) and animated Instagram-style Sticker tab with direct clipboard URI copy & share
- Natural-aspect 2-column wallpaper feed (Wallhaven + WallpapersCraft) with zero black edges, edge-to-edge swipe preview, top-right Clean/Lock/Home mockup dropdown, and single **Set as Wallpaper** menu (`Home`, `Lock`, `Home & Lock`)
- Saved Vault (favorite sounds, wallpapers, offline MP3s) & minimal Settings

## Capabilities and Constraints

- Native Android app (`minSdk = 26`, `compileSdk = 36`, `targetSdk = 36`, `versionName = 2.0.0`) using Kotlin 2.4.0, Jetpack Compose BOM `2025.12.00`, Material 3, Room 2.8.4, DataStore Preferences 1.1.2, OkHttp 4.12.0, Jsoup 1.18.3, and Coil 3.1.0 (`coil-network-okhttp`, `coil-gif`)
- Companion TypeScript + Express 5 REST proxy/scraper under `boardmydelulu-api/`
- Strict battery discipline: zero idle infinite animations, zero polling loops, lifecycle-aware collection, auto-stopping background playback service

## Brand Commitments

- Name: `BoardMyDelulu`
- App Creator: **Anupam Jha** (`@tech.anupam`, `anupambuilds.store`, GitHub `tech-anupam`, email `killerboy99126@gmail.com`, UPI `anupambuilds@fam`)
- Display accent face: `PermanentMarker` (`res/font/permanent_marker.ttf`) paired with Material 3 typography
- Crisp White Studio primary aesthetic (`#FFFFFF` ground, `#F5F6FA` subtle surfaces, `#11131A` ink) with optional Dark & Material You modes
