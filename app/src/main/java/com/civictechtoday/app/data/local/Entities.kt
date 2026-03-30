package com.civictechtoday.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "content_items")
data class ContentItemEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val sourceId: String,
    val sourceName: String,
    val type: String, // "podcast", "article", "briefing", "talk"
    val audioUrl: String?,
    val videoId: String?,
    val originalUrl: String?,
    val imageUrl: String?,
    val durationSeconds: Int?,
    val publishedAt: Long,
    val summary: String?,
    val topics: String, // Comma-separated
    val relevanceScore: Float,
    val isFavorite: Boolean = false,
    val cachedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String?,
    val imageUrl: String?,
    val weekOf: Long?,
    val totalDurationSeconds: Int,
    val isPublished: Boolean,
    val cachedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "playlist_items",
    primaryKeys = ["playlistId", "contentId"]
)
data class PlaylistItemEntity(
    val playlistId: String,
    val contentId: String,
    val position: Int,
)

@Entity(tableName = "content_sources")
data class ContentSourceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String?,
    val type: String,
    val rssUrl: String?,
    val websiteUrl: String?,
    val imageUrl: String?,
    val priority: String,
    val isActive: Boolean,
)

@Entity(tableName = "playback_progress")
data class PlaybackProgressEntity(
    @PrimaryKey val contentId: String,
    val positionMs: Long,
    val durationMs: Long,
    val completedAt: Long?,
    val lastPlayedAt: Long,
)
