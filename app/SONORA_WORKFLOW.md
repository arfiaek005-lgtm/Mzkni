# SONORA PROJECT WORKFLOW & ARCHITECTURE

## 1. Project Overview & Architecture
SONORA is a production-grade Android music player and intelligent audio enhancement engine built with Kotlin and Jetpack Compose, adhering to Material Design 3 and a "Luxury Glass" design system.

### Architecture (MVVM + Repository + Media3 Service)
- **Presentation**: Jetpack Compose UI with Navigation Compose, adaptive layouts, light (Pearl) & dark (Obsidian) glass themes.
- **Player & Service**: AndroidX Media3 ExoPlayer + `MediaSessionService` supporting foreground playback, lockscreen controls, media buttons, and persistent queue/state.
- **Audio Engine**: Android `LoudnessEnhancer`, `Equalizer`, and audio session management for precise audio processing (Bass, Midrange, Treble, profiles like Balanced, Deep Bass, Crystal Clear).
- **Data & Storage**: Room database for local playlists, favorites, and playback history; DataStore for user preferences (theme, audio profiles, boost levels).
- **Permissions**: Granular runtime permission handling for audio file reading (`READ_MEDIA_AUDIO` / `READ_EXTERNAL_STORAGE`).

## 2. Navigation Structure
- **Home**: Greeting, Recently Played, Favorites, Quick Playlists, Mini-player.
- **Library**: Search, All Songs, Albums, Artists, Playlists, Favorites with sorting and filtering.
- **Player**: Full-screen immersive Now Playing view with large artwork, playback controls, queue management, lyrics/info drawer.
- **Sound**: Sonora Boost (Loudness Enhancer), Equalizer presets, band adjustments, device output routing (Wired/Bluetooth).
- **Settings**: Theme selection, audio compatibility info, library refresh, privacy & version info.

## 3. Development Milestones & Checklist
- [x] Project architecture and documentation setup (`SONORA_WORKFLOW.md`)
- [x] GitHub Actions workflow configuration (`.github/workflows/android-build.yml`)
- [x] Unique application ID (`com.aistudio.sonora.mxkpqz`) and metadata sync
- [x] Dependencies setup (Media3, Coil, Navigation, DataStore, Room)
- [x] Luxury Glass design system & theme implementation (Pearl & Obsidian)
- [x] Local music library scanner & Room data layer
- [x] Media3 ExoPlayer & MediaSessionService for background playback
- [x] Audio Enhancement Engine (LoudnessEnhancer & Equalizer)
- [x] Main screens implementation (Home, Library, Player, Sound, Settings)
- [x] Compilation & verification check

## 4. Build & Verification Commands
- Compile project: `./gradlew assembleDebug`
- Run unit & Robolectric tests: `./gradlew :app:testDebugUnitTest`
