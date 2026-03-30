package com.civictechtoday.app.data.local

import com.civictechtoday.app.domain.model.*

/**
 * Maps between Room entities and domain models.
 */
object EntityMapper {

    fun ContentItemEntity.toDomain(): ContentItem = ContentItem(
        id = id,
        title = title,
        description = description,
        sourceId = sourceId,
        sourceName = sourceName,
        type = ContentType.valueOf(type.uppercase()),
        audioUrl = audioUrl,
        videoId = videoId,
        originalUrl = originalUrl,
        imageUrl = imageUrl,
        durationSeconds = durationSeconds,
        publishedAt = publishedAt,
        summary = summary,
        topics = topics.split(",").filter { it.isNotBlank() },
        relevanceScore = relevanceScore,
    )

    fun ContentItem.toEntity(isFavorite: Boolean = false): ContentItemEntity = ContentItemEntity(
        id = id,
        title = title,
        description = description,
        sourceId = sourceId,
        sourceName = sourceName,
        type = type.name.lowercase(),
        audioUrl = audioUrl,
        videoId = videoId,
        originalUrl = originalUrl,
        imageUrl = imageUrl,
        durationSeconds = durationSeconds,
        publishedAt = publishedAt,
        summary = summary,
        topics = topics.joinToString(","),
        relevanceScore = relevanceScore,
        isFavorite = isFavorite,
    )

    fun ContentSourceEntity.toDomain(): ContentSource = ContentSource(
        id = id,
        name = name,
        description = description,
        type = SourceType.valueOf(type.uppercase()),
        rssUrl = rssUrl,
        websiteUrl = websiteUrl,
        imageUrl = imageUrl,
        priority = SourcePriority.valueOf(priority.uppercase()),
        isActive = isActive,
    )

    fun ContentSource.toEntity(): ContentSourceEntity = ContentSourceEntity(
        id = id,
        name = name,
        description = description,
        type = type.name.lowercase(),
        rssUrl = rssUrl,
        websiteUrl = websiteUrl,
        imageUrl = imageUrl,
        priority = priority.name.lowercase(),
        isActive = isActive,
    )

    fun PlaylistEntity.toDomain(items: List<ContentItem> = emptyList()): Playlist = Playlist(
        id = id,
        name = name,
        description = description,
        imageUrl = imageUrl,
        weekOf = weekOf,
        items = items,
        totalDurationSeconds = totalDurationSeconds,
        isPublished = isPublished,
    )

    fun Playlist.toEntity(): PlaylistEntity = PlaylistEntity(
        id = id,
        name = name,
        description = description,
        imageUrl = imageUrl,
        weekOf = weekOf,
        totalDurationSeconds = totalDurationSeconds,
        isPublished = isPublished,
    )

    fun PlaybackProgressEntity.toDomain(): PlaybackProgress = PlaybackProgress(
        contentId = contentId,
        positionMs = positionMs,
        durationMs = durationMs,
        completedAt = completedAt,
        lastPlayedAt = lastPlayedAt,
    )

    fun PlaybackProgress.toEntity(): PlaybackProgressEntity = PlaybackProgressEntity(
        contentId = contentId,
        positionMs = positionMs,
        durationMs = durationMs,
        completedAt = completedAt,
        lastPlayedAt = lastPlayedAt,
    )
}
