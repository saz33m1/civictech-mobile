package com.civictechtoday.app.domain.repository

import com.civictechtoday.app.domain.model.ContentItem
import com.civictechtoday.app.domain.model.ContentSource
import com.civictechtoday.app.domain.model.ContentType
import com.civictechtoday.app.domain.model.Playlist
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for content operations.
 * Follows Clean Architecture — domain layer defines the contract,
 * data layer provides the implementation.
 */
interface ContentRepository {

    /** Get the current week's curated briefing playlist. */
    fun getWeeklyBriefing(): Flow<Playlist?>

    /** Get all available playlists. */
    fun getPlaylists(): Flow<List<Playlist>>

    /** Get recent content items, optionally filtered by type. */
    fun getRecentContent(
        type: ContentType? = null,
        limit: Int = 20
    ): Flow<List<ContentItem>>

    /** Get content items by topic/category. */
    fun getContentByTopic(topic: String, limit: Int = 20): Flow<List<ContentItem>>

    /** Get a single content item by ID. */
    suspend fun getContentItem(id: String): ContentItem?

    /** Get all content sources. */
    fun getSources(): Flow<List<ContentSource>>

    /** Get content from a specific source. */
    fun getContentBySource(sourceId: String): Flow<List<ContentItem>>

    /** Search content by query string. */
    fun searchContent(query: String): Flow<List<ContentItem>>

    /** Save a content item to favorites. */
    suspend fun saveToFavorites(contentId: String)

    /** Remove a content item from favorites. */
    suspend fun removeFromFavorites(contentId: String)

    /** Get all favorited content items. */
    fun getFavorites(): Flow<List<ContentItem>>

    /** Refresh content from the backend. */
    suspend fun refreshContent()
}
