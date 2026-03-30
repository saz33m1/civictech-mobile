package com.civictechtoday.app.domain.model

import kotlinx.serialization.Serializable

/**
 * A curated playlist of content items (e.g., "This Week's Briefing").
 */
@Serializable
data class Playlist(
    val id: String,
    val name: String,
    val description: String? = null,
    val imageUrl: String? = null,
    val weekOf: Long? = null, // epoch millis for the week start
    val items: List<ContentItem> = emptyList(),
    val totalDurationSeconds: Int = 0,
    val isPublished: Boolean = true,
)

/**
 * Represents a content source (podcast feed, blog, YouTube channel, news site).
 */
@Serializable
data class ContentSource(
    val id: String,
    val name: String,
    val description: String? = null,
    val type: SourceType,
    val rssUrl: String? = null,
    val channelId: String? = null, // YouTube channel ID
    val websiteUrl: String? = null,
    val imageUrl: String? = null,
    val priority: SourcePriority = SourcePriority.MEDIUM,
    val isActive: Boolean = true,
)

@Serializable
enum class SourceType {
    PODCAST,
    BLOG,
    NEWS_SITE,
    NEWSLETTER,
    GOVERNMENT,
    YOUTUBE,
}

@Serializable
enum class SourcePriority {
    HIGH,
    MEDIUM,
    LOW,
}

/**
 * User listening progress for a content item.
 */
data class PlaybackProgress(
    val contentId: String,
    val positionMs: Long,
    val durationMs: Long,
    val completedAt: Long? = null,
    val lastPlayedAt: Long,
) {
    val progressFraction: Float
        get() = if (durationMs > 0) (positionMs.toFloat() / durationMs) else 0f

    val isCompleted: Boolean
        get() = completedAt != null || progressFraction > 0.95f
}

/**
 * Application-wide playback state for the audio player (podcasts + TTS articles).
 * YouTube videos have their own separate player state.
 */
data class PlaybackState(
    val currentItem: ContentItem? = null,
    val queue: List<ContentItem> = emptyList(),
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val isBuffering: Boolean = false,
) {
    val hasContent: Boolean get() = currentItem != null
    val progressFraction: Float
        get() = if (durationMs > 0) (positionMs.toFloat() / durationMs) else 0f
}
