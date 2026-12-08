# Design System — BoardMyDelulu

## Visual Direction: Crisp White Studio

BoardMyDelulu uses a clean **White Studio** primary aesthetic (`#FFFFFF` canvas, subtle `#F5F6FA` surfaces, crisp `#11131A` obsidian ink, `#E7E9F2` 1dp borders, `#5B47E8` refined violet accent) with optional Dark & System Auto themes in Settings.

### Color Roles

- **White Studio (Default)**:
  - Canvas (`#FFFFFF`), Card Surface (`#FFFFFF`), Subtle Containers (`#F5F6FA`), Hairline Outline (`#E7E9F2`), Primary Ink (`#11131A`), Muted Ink (`#63697D`)
  - Primary Accent (`#5B47E8`), Secondary (`#E63973`), Tertiary (`#008FA3`)
- **Dark Mode (Optional)**:
  - Slate Obsidian (`#0E1016`), Surface (`#151821`), Elevated (`#1D222E`), Outline (`#2B3142`)

### Core Surfaces & Motion

- **Starting Intro**: Clean white stage using the `brand_logo` emblem (`drawable-nodpi/brand_logo.jpg`) with crisp spring scale, wordmark reveal, and `Made By @tech.anupam`.
- **Sound Pad Cards**: 2-column hardware-style pad tiles (`GridCells.Fixed(2)`) with zero inline action buttons — tap to play/stop, **hold (long press)** to Set as Call Ringtone, Set as Notification Sound, share MP3/link, save offline, favorite, or inspect details.
- **Navigation Shell**: Floating Instagram-style icon-only pilled bottom bar (`Audio`, `Memes`, `Walls`, `Stickers` with custom peeling smiley sticker vector icon) that auto-hides on upward scroll drag, plus top-right circled **Saved Vault** and **Settings** actions.
- **Wallpapers**: 2-column staggered natural-aspect grid (`LazyVerticalStaggeredGrid`) preventing cropped thumbnails or black pillarbox edges, paired with edge-to-edge full-screen `VerticalPager` preview (`Clean / Lock / Home` top-right dropdown and a single **Set as Wallpaper** target menu).
- **Background Playback**: Lightweight foreground `SoundPlaybackService` (`mediaPlayback`) paired with a persistent floating **Now Playing** mini bar and immediate **Stop** button, automatically tearing down on completion for zero idle battery drain.
