package com.civictechtoday.app.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Represents a single piece of content in the app.
 * Podcasts and articles play via ExoPlayer; videos play via embedded YouTube player.
 */
@Serializable
data class ContentItem(
    val id: String,
    val title: String,
    val description: String,
    val sourceId: String,
    val sourceName: String,
    val type: ContentType,
    val audioUrl: String? = null,  // Null for VIDEO type
    val videoId: String? = null,   // YouTube video ID, null for non-video types
    val originalUrl: String? = null,
    val imageUrl: String? = null,
    val durationSeconds: Int? = null,
    val publishedAt: Long, // epoch millis
    val summary: String? = null,
    val topics: List<String> = emptyList(),
    val relevanceScore: Float = 0f,
) {
    /** Whether this content plays in the audio queue (ExoPlayer) or the YouTube player. */
    val isAudioContent: Boolean get() = type != ContentType.VIDEO
}

@Serializable
enum class ContentType {
    @SerialName("podcast")
    PODCAST,

    @SerialName("article")
    ARTICLE, // TTS-generated audio from article text

    @SerialName("video")
    VIDEO, // YouTube video — plays in embedded player

    @SerialName("briefing")
    BRIEFING, // Curated weekly briefing
}
