# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

CivicTechToday is a niche audio content aggregator for civic tech professionals. It curates podcasts, TTS-narrated articles, and YouTube videos into a weekly "audio briefing." The repo contains both the Android app (Kotlin/Compose) and the backend API (Python/FastAPI).

## Build & Run Commands

### Android App
```bash
./gradlew assembleCivictechDebug          # Build debug APK (civictech flavor)
./gradlew assembleCivictechRelease        # Build release APK (minified + shrunk)
./gradlew installCivictechDebug           # Build and install on connected device/emulator
./gradlew kspCivictechDebugKotlin         # Run KSP (Room/Hilt code generation) only
```

The app has a single product flavor dimension (`niche`) with one flavor: `civictech`. Build variants are `civictechDebug` and `civictechRelease`. The flavor injects `BuildConfig.NICHE_ID = "civictech"` and appends `.civictech` to the application ID in debug.

### Backend
```bash
cd backend
pip install -r requirements.txt
uvicorn main:app --reload --host 0.0.0.0 --port 8000

# Content ingestion scripts (run manually)
python scripts/ingest_rss.py
python scripts/ingest_youtube.py
python scripts/generate_tts.py            # Currently mocked
```

The Android app's Retrofit base URL points to `http://10.0.2.2:8000/` (Android emulator localhost alias). The single API endpoint is `GET /api/v1/{flavor}/feed?limit=50`.

### Tests
No test suite exists yet. The test runner is configured (`androidx.test.runner.AndroidJUnitRunner`) but no test directories or test files have been created.

## Architecture

### Android App — MVVM + Clean Architecture (3 layers)

```
Presentation (Compose UI + ViewModels)
    ↓ calls
Domain (Use Cases, Repository interfaces, Domain models)
    ↓ implemented by
Data (Room DB, Retrofit API client, Repository implementations)
```

- **Single Activity** (`MainActivity`) hosts all Compose navigation
- **Navigation**: Bottom bar with 4 tabs (Home, Browse, Queue, Settings) + modal screens for AudioPlayer and VideoPlayer
- **DI**: Hilt with `AppModule` (DB, API, HTTP client) and `MediaModule` (ExoPlayer)
- **State**: ViewModels expose `StateFlow`; Compose observes via `collectAsStateWithLifecycle`

### Media Playback — Two-Player System

| Content | Player | Background | Queue |
|---------|--------|------------|-------|
| Podcasts + TTS articles | ExoPlayer (Media3) via `PlaybackService` | Yes (foreground service + MediaSession) | Unified audio queue |
| YouTube videos | WebView IFrame Player in `VideoPlayerScreen` | Only with YouTube Premium | Separate, not in queue |

`PlaybackController` is a Hilt singleton that bridges the UI layer and `PlaybackService`. It manages `MediaController` connection, playback state (`StateFlow<PlaybackState>`), and progress tracking.

### Backend — FastAPI + SQLAlchemy

Minimal MVP: single endpoint, SQLite database, manual ingestion scripts. The Pydantic schema (`ContentItemResponse`) serializes `published_at` as epoch milliseconds to match Kotlin's `Long` type. The `flavor` field filters content by niche.

### White-Label / Product Flavors

The app is designed for multiple niches via Gradle product flavors. Each flavor overrides:
- `res/values/colors.xml` — brand palette
- `res/values/strings.xml` — app name and tagline
- `assets/config.yaml` — backend niche identifier (planned)

The `civictech` flavor uses USWDS colors: Blue 60v (`#005ea2`) primary, Red 60v (`#d83933`) secondary, Ink (`#1b1b1b`) tertiary.

## Key Conventions

- **Package**: `com.civictechtoday.app`
- **Min SDK**: 26 (Android 8.0), **Target/Compile SDK**: 35
- **Java/Kotlin target**: JVM 17
- **Serialization**: `kotlinx.serialization` (not Gson/Moshi) — domain models use `@Serializable`
- **Entity mapping**: Explicit mapper functions in `EntityMapper.kt` convert between Room entities and domain models (no auto-mapping library)
- **Offline-first**: Repositories fetch from API, store in Room, then observe local DB via `Flow`
- **Compose theme**: Custom `CivicTechTodayTheme` wrapping Material3, with color tokens mapped from Android XML resources for flavor overriding

## Room Database

`CivicTechTodayDatabase` (version 1) with entities: `ContentItemEntity`, `PlaylistEntity`, `PlaylistItemEntity`, `ContentSourceEntity`, `PlaybackProgressEntity`. Single DAO (`ContentDao`) with Flow-based queries. Currently uses destructive fallback migration.

## Documentation

- `docs/implementation_plan.md` — Full product spec, architecture diagrams, data model, phased rollout plan
- `docs/ui_mockups.md` — USWDS mockup gallery for all 6 screens (images in `docs/mockups/`)
