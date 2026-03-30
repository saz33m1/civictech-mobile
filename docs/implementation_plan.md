# CivicTechToday — Niche Audio Content Aggregator

> A mobile app that curates 3–6 hours/week of high-value audio content for professionals in a configurable niche. Initial niche: **Civic Tech & Government IT Modernization** (US).

---

## 1. Product Vision & Concept

**The problem:** Busy professionals (government employees, contractors, civic technologists) commute, drive, walk, and do chores. They want to stay current in their niche but don't have time to hunt across podcasts, YouTube, newsletters, and blogs.

**The solution:** A single "audio newspaper" app that delivers a curated weekly playlist of:

| Content Pillar | Source | Delivery |
|---|---|---|
| **Podcast Episodes** | RSS feeds from niche podcasts | Stream via ExoPlayer, background playback |
| **YouTube Videos** | Curated talks, panels, interviews | Embedded YouTube player in-app + "Open in YouTube" option |
| **Articles & Blog Posts** | RSS feeds, newsletters, web scraping | Pre-generated narration via Google Cloud TTS |

---

## 2. Decisions (Resolved)

| Question | Decision |
|---|---|
| **App name** | **CivicTechToday** |
| **YouTube strategy** | Embedded IFrame player in-app + "Open in YouTube" button. Premium users get background/ad-free natively. |
| **Android Auto** | **Deferred to post-launch** (Phase 5). Not in v1 scope. |
| **Platform scope** | Android-first, clean architecture for future iOS (KMP) migration |
| **Curation model** | Hybrid — automated for podcasts, human review queue for TTS articles |
| **TTS engine** | Google Cloud TTS (Neural2) |
| **Monetization** | Free for now, freemium later |
| **Content licensing** | Public RSS feeds + public domain government content to start |
| **Package name** | `com.civictechtoday.app` (will serve as the base package name) |
| **Niche Distribution** | Separate apps per niche using Android Product Flavors. Initially distributed as a sideloaded APK. |

---

## 3. System Architecture

```mermaid
graph TB
    subgraph "Client Layer (Standalone APK)"
        MA["Android App<br/>Jetpack Compose + Material 3"]
        EP["ExoPlayer<br/>Podcasts & TTS Audio"]
        YTP["YouTube IFrame Player<br/>Video Content"]
    end

    subgraph "Backend Layer"
        API["REST API<br/>FastAPI (Python)"]
        CUR["Content Curation<br/>Pipeline"]
        TTS["TTS Processing<br/>Google Cloud TTS Neural2"]
        SCH["Scheduler<br/>Celery + Redis"]
    end

    subgraph "Data Layer"
        DB[("PostgreSQL")]
        CACHE[("Redis Cache")]
        CDN["Cloud Storage + CDN<br/>TTS Audio Files"]
    end

    subgraph "External Sources"
        RSS["RSS Feeds<br/>Podcasts & Blogs"]
        NL["Newsletters<br/>Web Scraping"]
        YT["YouTube Data API v3<br/>Metadata & Thumbnails"]
    end

    MA <--> API
    EP --- MA
    YTP --- MA
    API <--> DB
    API <--> CACHE
    SCH --> CUR
    CUR --> RSS
    CUR --> NL
    CUR --> YT
    CUR --> DB
    CUR --> TTS
    TTS --> CDN
    MA --> CDN
```

### Playback Architecture (Two Players)

The app uses **two separate playback mechanisms** based on content type:

| Content Type | Player | Background Play | Queue Support |
|---|---|---|---|
| Podcasts | ExoPlayer (Media3) | ✅ Yes (foreground service) | ✅ In unified queue |
| TTS Articles | ExoPlayer (Media3) | ✅ Yes (foreground service) | ✅ In unified queue |
| YouTube Videos | YouTube IFrame Player (WebView) | ✅ If user has YouTube Premium | ❌ Separate player |

Podcast and TTS content share a **unified playback queue** with continuous playback. YouTube content plays in a separate embedded player and is not part of that queue.

---

## 4. Niche Theming & Distribution (White-Label Approach)

The app architecture must easily support spinning up entirely new apps for different niches (e.g., "EdTechToday", "ClimateToday"). We will use **Android Product Flavors** to achieve this at compile time.

### Flavor Structure
The codebase will have a shared `main` source set containing 99% of the logic, and specific flavor directories containing niche-specific configurations:

```
app/src/
├── main/                       # Shared code (UI, networking, database, logic)
├── civictech/                  # FLAVOR: CivicTechToday
│   ├── res/values/colors.xml   # Civic tech brand colors (blues/teals)
│   ├── res/values/strings.xml  # App name ("CivicTechToday")
│   ├── res/mipmap/             # CivicTech app icon
│   └── assets/config.yaml      # Backend configuration identifier
└── edtech/                     # FLAVOR: (Future Niche)
    ├── res/values/colors.xml   # EdTech brand colors
    ...
```

### Theming Implementation
- We will define generic color tokens in Compose (e.g., `BrandPrimary`, `BrandSecondary`).
- These Compose tokens will be mapped to Android XML resource colors (e.g., `@color/brand_primary`).
- When the `civictech` flavor is compiled, the build system automatically includes `civictech/res/values/colors.xml`, injecting that specific brand identity into the shared Compose theme.

### Initial Distribution
For v1, we will compile the `civictechRelease` variant. This outputs a standard Android `.apk` file that you can directly install (sideload) onto your personal device without needing to go through the Google Play Store immediately.

---

## 5. Technology Stack

### 5.1 Mobile App (Android)

| Component | Technology | Rationale |
|---|---|---|
| **Language** | Kotlin | Industry standard for Android |
| **UI Framework** | Jetpack Compose | Modern declarative UI, Material 3 |
| **Media Playback** | Jetpack Media3 + ExoPlayer | Podcasts & TTS audio; background playback, notification controls |
| **YouTube Playback** | YouTube IFrame Player API (WebView) | Embedded video playback, ToS-compliant |
| **Networking** | Retrofit + OkHttp | API communication |
| **Serialization** | Kotlinx Serialization | Type-safe JSON parsing |
| **Local DB** | Room | Offline caching of playlists & metadata |
| **DI** | Hilt (Dagger) | Dependency injection |
| **Image Loading** | Coil | Compose-native image loading |
| **Background Sync** | WorkManager | Periodic content refresh |
| **Architecture** | MVVM + Clean Architecture (3 layers) | Testable, maintainable, KMP-migration-ready |
| **Build Variants** | Gradle Product Flavors | White-label app generation |

### 5.2 Backend

| Component | Technology | Rationale |
|---|---|---|
| **API Server** | Python + FastAPI | Rapid development, async, great ecosystem |
| **Task Queue** | Celery + Redis | Scheduled content ingestion & TTS jobs |
| **Database** | PostgreSQL | Structured content, full-text search via `pg_trgm` |
| **Cache** | Redis | Feed caching, rate limiting |
| **TTS Engine** | Google Cloud TTS (Neural2) | High-quality narration, ~$16/1M chars |
| **Storage** | Google Cloud Storage + CDN | Host TTS-generated audio files |
| **YouTube** | YouTube Data API v3 | Fetch video metadata, thumbnails, channel info |
| **NLP** | Gemini API | Relevance scoring, summarization, categorization |
| **Deployment** | Google Cloud Run | Serverless, auto-scaling |

### 5.3 Content Pipeline

| Component | Technology | Rationale |
|---|---|---|
| **RSS Parsing** | `feedparser` (Python) | Battle-tested RSS/Atom parsing |
| **Web Scraping** | `trafilatura` + `readability-lxml` | Clean article text extraction |
| **Deduplication** | URL hashing + content fingerprinting | Prevent duplicate content |
| **Audio Processing** | `pydub` + `ffmpeg` | Add intro/outro to TTS audio, normalize levels |

---

## 6. Detailed Component Design

### 6.1 Content Curation Pipeline

This is the **heart of the product** — curation quality is what differentiates CivicTechToday from a generic podcast player.

```
┌──────────────────────────────────────────────────────────────┐
│                     CONTENT PIPELINE                          │
│                                                               │
│  ┌──────────┐    ┌───────────┐    ┌───────────┐              │
│  │  INGEST  │───▶│  PROCESS  │───▶│  CURATE   │              │
│  └──────────┘    └───────────┘    └───────────┘              │
│       │                │                │                     │
│   • Poll RSS       • Parse XML      • Score relevance        │
│   • Scrape web     • Extract text   • Deduplicate            │
│   • YouTube API    • Normalize      • Auto-categorize (NLP)  │
│   • Newsletters    • Clean HTML     • Rank by value          │
│                    • Summarize      • Build weekly playlist   │
│                                                               │
│  ┌──────────┐    ┌───────────┐    ┌───────────┐              │
│  │ TTS GEN  │───▶│  REVIEW   │───▶│  PUBLISH  │              │
│  └──────────┘    └───────────┘    └───────────┘              │
│       │                │                │                     │
│   • Article text   • Human QA        • Push to API           │
│     → Cloud TTS    • Edit queue      • Notify users          │
│   • Add intro/     • Override rank   • Update playlists      │
│     outro          • Approve/reject  • Cache invalidation    │
│   • Upload to CDN                                             │
└──────────────────────────────────────────────────────────────┘
```

#### Curation Flow (Hybrid Model)

1. **Automated**: Podcast episodes from trusted sources → ingested and published automatically
2. **Automated**: YouTube videos from curated channels → ingested and published automatically
3. **Semi-automated**: Articles → ingested, scored, TTS-generated → placed in **review queue**
4. **Human review**: Curator reviews article queue via admin dashboard, approves/rejects/reorders
5. **Weekly playlist**: System auto-generates a draft "This Week's Briefing" → curator finalizes

#### Configurable Niche Backend

The backend will support multiple niches simultaneously, each defined by a YAML configuration file.

```yaml
# configs/civictech_config.yaml
niche:
  name: "Civic Tech & Gov IT Modernization"
  slug: "civictech"
  description: >
    Digital services delivery, IT modernization, and civic technology
    in US federal, state, and local government.

  audiences: [federal_employees, state_local_employees, contractors_consultants, academics, civic_tech_orgs]

  sources:
    podcasts:
      - name: "Civic Tech Chat"
        rss_url: "https://civictechchat.com/feed"
        priority: high
      # ...

    blogs_articles:
      - name: "Digital.gov"
        rss_url: "https://digital.gov/index.xml"
        priority: high
        tts: true
      # ...

    youtube_channels:
      - name: "Code for America"
        channel_id: "UC..."
        priority: high
      # ...

  keywords:
    high_weight: ["digital services", "IT modernization", "civic tech", "18F", "USDS", "Code for America", "DOGE"]
    medium_weight: ["open data", "transparency", "citizen experience", "e-government", "govtech"]

  weekly_targets:
    total_hours: 4
    podcast_pct: 45
    articles_pct: 35
    youtube_pct: 20
```

### 6.2 Mobile App Architecture

```mermaid
graph TB
    subgraph "Presentation Layer"
        UI["Jetpack Compose UI<br/>(Screens + Components)"]
        VM["ViewModels<br/>(State Management)"]
    end

    subgraph "Domain Layer"
        UC["Use Cases"]
        REPO_I["Repository Interfaces"]
        MOD["Domain Models"]
    end

    subgraph "Data Layer"
        REPO["Repository Implementations<br/>(Offline-First)"]
        REMOTE["Remote Data Source<br/>Retrofit API Client"]
        LOCAL["Local Data Source<br/>Room DB"]
    end

    subgraph "Media"
        PLAYER["ExoPlayer + Media3<br/>Podcasts & TTS"]
        YTPLAYER["YouTube IFrame Player<br/>Video Content"]
    end

    UI --> VM
    VM --> UC
    UC --> REPO_I
    REPO_I -.-> REPO
    REPO --> REMOTE
    REPO --> LOCAL
    VM --> PLAYER
    VM --> YTPLAYER
```

#### Key Screens

| Screen | Purpose | Key Features |
|---|---|---|
| **Home** | "This Week's Briefing" | Curated weekly playlist, one-tap play-all, greeting, content stats |
| **Browse** | Discover content | Filter by type (podcast/article/video), topic, source |
| **Player** | Now Playing (audio) | Full playback controls, speed (0.5x–3x), sleep timer, queue |
| **Video Player** | YouTube content | Embedded YouTube player, "Open in YouTube" button |
| **Queue** | Manage audio queue | Reorder, remove, save for later |
| **Settings** | Preferences | Playback speed default, notifications, downloads |

#### Media Controls

- **Notification media controls** for podcast/TTS background playback (via Media3 MediaSession)
- **Lock screen controls** (play/pause, skip, seek)
- **Bluetooth/headphone controls** support

### 6.3 TTS Article Processing

```
Article URL
  → Fetch HTML
  → Extract clean text (trafilatura)
  → Summarize if >3000 words (Gemini API)
  → Add intro: "From [source], published [date]. [title]."
  → Generate TTS audio (Google Cloud TTS Neural2)
  → Normalize audio levels (ffmpeg)
  → Upload to Cloud Storage CDN
  → Store metadata + audio URL in DB
  → Article appears as playable audio item in app
```

**Key design decisions:**
- **Pre-generate audio server-side** → consistent quality, battery-friendly, works in background
- **Google Cloud TTS Neural2** → natural-sounding narration
- **Estimated TTS cost**: ~$30–60/month for the article volume

### 6.4 YouTube Video Content

```
YouTube Channel/Playlist
  → Poll YouTube Data API v3 for new videos
  → Fetch metadata: title, description, thumbnail, duration, videoId
  → Score relevance (keyword matching + Gemini API)
  → Store video metadata in DB
  → App displays as a video content card
  → User taps → embedded YouTube IFrame player OR opens YouTube app
```

**Key design decisions:**
- **Fully ToS-compliant** — uses official YouTube IFrame Player API
- **No audio extraction** — plays the full video as YouTube intended
- YouTube Premium users naturally get background playback + ad-free
- Display as distinct content type in UI with clear video indicator

---

## 7. Data Model

```mermaid
erDiagram
    NICHE ||--o{ SOURCE : contains
    SOURCE ||--o{ CONTENT_ITEM : produces
    PLAYLIST ||--o{ PLAYLIST_ITEM : contains
    PLAYLIST_ITEM }o--|| CONTENT_ITEM : references

    NICHE {
        string id PK
        string name
        string slug
        text config_yaml
        boolean is_active
    }

    SOURCE {
        string id PK
        string niche_id FK
        string name
        string type "podcast | blog | youtube | newsletter"
        string rss_url
        string channel_id
        string priority "high | medium | low"
        timestamp last_polled
        boolean is_active
    }

    CONTENT_ITEM {
        string id PK
        string source_id FK
        string title
        text description
        string type "podcast | article | video | briefing"
        string audio_url "null for video type"
        string video_id "YouTube video ID, null for non-video"
        string original_url
        string image_url
        int duration_seconds
        timestamp published_at
        text summary
        jsonb topics
        float relevance_score
        string status "pending | approved | rejected | published"
        string tts_status "none | processing | ready | failed"
    }

    PLAYLIST {
        string id PK
        string name
        string niche_id FK
        date week_of
        int total_duration_sec
        boolean is_published
    }

    PLAYLIST_ITEM {
        string id PK
        string playlist_id FK
        string content_id FK
        int position
    }
```

---

## 8. Phased Rollout Plan

> **Status as of 2026-03-29:** Phase 1 structurally complete (all screens, Room DB, ExoPlayer service, Hilt DI, Retrofit, product flavors). However, video playback is broken, audio controls have multiple bugs, and several UI elements are wired to placeholder logic. The plan below replaces the original phases with a priority-ordered backlog based on actual issues found in the codebase.

### Phase 1 — Foundation ✅ (Structurally Complete)
- [x] Set up Android project (Kotlin, Compose, Media3, Hilt, Room) with **Product Flavors (`civictech`)**
- [x] Set up backend project (FastAPI, SQLite, ingestion scripts)
- [x] Implement RSS ingestion script for podcasts
- [x] Implement YouTube ingestion script (hardcoded test data)
- [x] Basic mobile UI: Home, Browse, Player, Video, Queue, Settings screens
- [x] ExoPlayer integration for podcast streaming + background playback
- [x] Embedded YouTube player screen (IFrame API) — **broken, see P0**
- [x] Offline-first repository pattern (Room ↔ API sync)
- [ ] Create sideloadable APK build process — **not tested end-to-end**

---

### P0 — Fix Broken Core Functionality

These are bugs preventing the app from working as a basic media player.

#### P0.1: Fix Video Player (YouTube IFrame not loading)
**Files:** `presentation/video/VideoPlayerScreen.kt`, `media/PlaybackController.kt`

**Root causes found:**
- `videoId` defaults to empty string when null (`val youtubeId = item.videoId ?: ""`), producing an invalid YouTube embed URL
- No error state shown to the user — blank screen on failure
- `WebViewClient` and `WebChromeClient` have no error handlers
- `fix_db.py` may have replaced valid video IDs with invalid ones
- Navigation relies on `PlaybackController.currentVideoItem` state being set before navigation — no argument passing

**Fix:**
- [ ] Add null/empty `videoId` validation with user-visible error state
- [ ] Add `onReceivedError` override to `WebViewClient` to surface load failures
- [ ] Verify test YouTube video IDs are publicly accessible (re-run `ingest_youtube.py`)
- [ ] Pass `contentId` as a navigation argument instead of relying on prior state

#### P0.2: Fix Audio Playback Bugs
**Files:** `media/PlaybackController.kt`, `media/PlaybackService.kt`, `MainActivity.kt`

**Bugs found:**

| Bug | Location | Issue |
|-----|----------|-------|
| **Crash on null audioUrl** | `PlaybackController.kt` `play()` | `item.audioUrl` passed to `.setUri()` without null check — NPE if content has no audio |
| **Operator precedence bug** | `PlaybackService.kt` `onTaskRemoved()` | `!player.playWhenReady || player?.mediaItemCount == 0` parsed as `(A && B) || C` — service stops during active playback |
| **Seek bar jumps** | `PlaybackController.kt` `seekTo()` | UI state updated immediately but ExoPlayer seeks async — causes snap-back during drag |
| **Listener never removed** | `PlaybackController.kt` `release()` | `playerListener` added but never removed before `MediaController.releaseFuture()` — memory leak + stale callbacks |
| **release() never called** | `MainActivity.kt` | No `onDestroy()` override — `PlaybackController.release()` is dead code |
| **State before ready** | `PlaybackController.kt` `play()` | `_playbackState` updated before `prepare()` completes — play/pause shows wrong state |
| **Jittery progress bar** | `PlaybackController.kt` `startProgressTracking()` | 1-second update interval causes visible jumps |

**Fix priority order:**
- [ ] Validate `audioUrl` before calling `setUri()` — guard with early return + error state
- [ ] Fix `onTaskRemoved()` operator precedence: wrap condition in explicit parentheses
- [ ] Add `onDestroy()` to `MainActivity` calling `playbackController.release()`
- [ ] Remove `playerListener` in `release()` before releasing the future
- [ ] Defer seek bar state update: use `isSeeking` flag, only update `positionMs` from listener callback
- [ ] Reduce progress tracking interval to 250-500ms
- [ ] Defer `_playbackState.currentItem` update to `onPlaybackStateChanged(STATE_READY)` callback

---

### P1 — Wire Existing But Disconnected Features

These features have data/domain layers built but aren't connected to UI or controller.

#### P1.1: Playback Speed Control
**Files:** `PlaybackController.kt`, `AudioPlayerScreen.kt`

`PlaybackState.playbackSpeed` exists. The "1x" button renders but does nothing.
- [ ] Add `setPlaybackSpeed(speed)` to `PlaybackController` via `mediaController?.setPlaybackParameters()`
- [ ] Cycle through `[0.5, 0.75, 1.0, 1.25, 1.5, 2.0]` on tap
- [ ] Display current speed on button

#### P1.2: Resume Playback (PlaybackProgress)
**Files:** `PlaybackController.kt`, `data/repository/PlaybackRepositoryImpl.kt`

`PlaybackProgressEntity`, `PlaybackRepository`, DAO methods all exist but are never called.
- [ ] Inject `PlaybackRepository` into `PlaybackController`
- [ ] Save progress every ~10s during playback
- [ ] On `play(item)`, check for existing progress and `seekTo()` if found
- [ ] Mark completed at >95% duration

#### P1.3: Settings Persistence (DataStore)
**Files:** `presentation/settings/SettingsScreen.kt`

DataStore Preferences dependency is in `build.gradle.kts`. All toggles use local `remember` state — reset on navigation.
- [ ] Create `UserPreferencesRepository` backed by DataStore
- [ ] Create `SettingsViewModel`
- [ ] Wire the 3 toggles (autoplay, download-wifi, weekly-briefing)

#### P1.4: Queue Management
**Files:** `PlaybackController.kt`, `presentation/queue/QueueScreen.kt`

`PlaybackState.queue` is always empty. Controller uses `setMediaItem()` (single) not `setMediaItems()`.
- [ ] Add `addToQueue()`, `removeFromQueue()`, `moveInQueue()`, `playAll()` to `PlaybackController`
- [ ] Switch from `setMediaItem` to `setMediaItems` for queue support
- [ ] Add "Add to Queue" action on content cards
- [ ] Add "Play All" button to HomeScreen
- [ ] Add swipe-to-dismiss and drag-to-reorder in `QueueScreen`

---

### P2 — UI Polish (Match Mockups)

#### P2.1: Content Card Thumbnails
**Files:** `presentation/home/HomeScreen.kt`

Cards show only type badge + title + source. `ContentItem.imageUrl` exists and is populated.
- [ ] Add `AsyncImage` (Coil) to `ContentCard` layout

#### P2.2: Video Player Metadata
**Files:** `presentation/video/VideoPlayerScreen.kt`

Mockup shows "2.4K views · 2 weeks ago" below source name. Currently missing.
- [ ] Add view count and relative timestamp display
- [ ] Requires adding `viewCount` field to content model or computing from existing data

#### P2.3: Audio Player Title Centering
**Files:** `presentation/player/AudioPlayerScreen.kt`

Mockup shows centered title/source. Code uses `Alignment.Start`.
- [ ] Center-align title and source text below artwork

#### P2.4: Skip Icon Mismatch
**Files:** `presentation/player/AudioPlayerScreen.kt`

Icons show `Replay10`/`Forward10` but seek logic uses 15000ms (matching mockup's 15s buttons).
- [ ] Either change seek to 10s to match icons, or use custom "15" text overlay to match mockup

#### P2.5: Sleep Timer
**Files:** `presentation/player/AudioPlayerScreen.kt`

Button exists, does nothing.
- [ ] Implement coroutine countdown → `playbackController.pause()`
- [ ] Offer presets: 15min, 30min, 45min, 1hr, end of current

#### P2.6: Browse Search
**Files:** `presentation/browse/BrowseScreen.kt`, `BrowseViewModel.kt`

Search icon is placeholder. `ContentDao.searchContent()` and `ContentRepository.searchContent()` are fully implemented.
- [ ] Add Material3 `SearchBar`, debounce 300ms
- [ ] Switch from `getRecentContent` to `searchContent` Flow when query is non-empty

---

### P3 — Backend Expansion (Unblocks Phase 2 Content)

#### P3.1: Align Backend Model Fields
**Files:** `backend/app/models.py`, `backend/app/schemas.py`

Python `ContentItem` is missing: `original_url`, `duration_seconds`, `summary`, `topics`, `relevance_score`, `source_id`.
- [ ] Add missing columns, update Pydantic serializer

#### P3.2: Add Real RSS Feeds + Automate Ingestion
**Files:** `backend/scripts/ingest_rss.py`

Only 2 feeds exist. No automation.
- [ ] Expand to 8-10 civic tech podcast feeds
- [ ] Add startup + periodic ingestion (APScheduler or cron)

#### P3.3: Deploy Backend to Cloud
Move off `10.0.2.2:8000` (emulator-only). Deploy to Railway/Fly.io/Render.
- [ ] Deploy with PostgreSQL
- [ ] Update `AppModule.kt` BASE_URL

#### P3.4: Article Ingestion Pipeline
- [ ] Create `ingest_articles.py` using `trafilatura`
- [ ] Add article RSS feeds (Digital.gov, GovTech, StateScoop, FCW)

#### P3.5: TTS Audio Generation
- [ ] Integrate Google Cloud TTS Neural2
- [ ] Upload to Cloud Storage, serve via CDN

---

### P4 — Growth (Post-Launch)
- [ ] Play Store submission
- [ ] **Android Auto support**
- [ ] Additional niches (new product flavors + YAML configs)
- [ ] iOS version (Kotlin Multiplatform migration)
- [ ] Relevance scoring (Gemini API)
- [ ] Auto-generated weekly playlists
- [ ] Admin dashboard for human review
- [ ] Push notifications
- [ ] Offline download support

---

## 9. Verification Plan

### Per-Fix Verification
- **P0.1 (Video):** Tap a video card → YouTube iframe loads and plays. Tap with missing videoId → error message shown.
- **P0.2 (Audio):** Play a podcast → controls respond, seek bar drags smoothly, swipe app away → audio continues. Play content with null audioUrl → no crash.
- **P1.1 (Speed):** Tap speed button → cycles through values, playback speed audibly changes.
- **P1.2 (Resume):** Play 50% of episode, navigate away, return → resumes from position.
- **P1.4 (Queue):** Add 3 items to queue → plays continuously. Reorder → respects new order.

### End-to-End
- Sideload APK onto physical Android device
- Verify brand colors from `civictech` flavor render correctly
- Test notification controls, lock screen, Bluetooth headphone buttons
- Test background playback survives app swipe-away
