package com.civictechtoday.app.data.repository

import com.civictechtoday.app.data.local.ContentDao
import com.civictechtoday.app.data.local.EntityMapper.toDomain
import com.civictechtoday.app.data.local.EntityMapper.toEntity
import com.civictechtoday.app.data.remote.CivicTechTodayApi
import com.civictechtoday.app.domain.model.ContentItem
import com.civictechtoday.app.domain.model.ContentSource
import com.civictechtoday.app.domain.model.ContentType
import com.civictechtoday.app.domain.model.Playlist
import com.civictechtoday.app.domain.repository.ContentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Offline-first content repository.
 * Reads from local Room DB, refreshes from network API.
 */
@Singleton
class ContentRepositoryImpl @Inject constructor(
    private val api: CivicTechTodayApi,
    private val dao: ContentDao,
) : ContentRepository {

    override fun getWeeklyBriefing(): Flow<Playlist?> {
        return dao.getLatestPlaylist().map { entity ->
            entity?.let { playlist ->
                // Also fetch the playlist's content items
                val items = mutableListOf<ContentItem>()
                // For now, return playlist without items (items loaded separately)
                playlist.toDomain()
            }
        }
    }

    override fun getPlaylists(): Flow<List<Playlist>> {
        return dao.getAllPlaylists().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getRecentContent(type: ContentType?, limit: Int): Flow<List<ContentItem>> {
        return if (type != null) {
            dao.getRecentContentByType(type.name.lowercase(), limit)
        } else {
            dao.getRecentContent(limit)
        }.map { entities -> entities.map { it.toDomain() } }
    }

    override fun getContentByTopic(topic: String, limit: Int): Flow<List<ContentItem>> {
        return dao.getContentByTopic(topic, limit).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getContentItem(id: String): ContentItem? {
        return dao.getContentItem(id)?.toDomain()
    }

    override fun getSources(): Flow<List<ContentSource>> {
        return dao.getSources().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getContentBySource(sourceId: String): Flow<List<ContentItem>> {
        return dao.getContentBySource(sourceId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun searchContent(query: String): Flow<List<ContentItem>> {
        return dao.searchContent(query).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun saveToFavorites(contentId: String) {
        dao.addToFavorites(contentId)
    }

    override suspend fun removeFromFavorites(contentId: String) {
        dao.removeFromFavorites(contentId)
    }

    override fun getFavorites(): Flow<List<ContentItem>> {
        return dao.getFavorites().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun refreshContent() {
        try {
            // Fetch latest content from MVP API
            val items = api.getFeed(flavor = "civictech", limit = 50)
            dao.insertContentItems(items.map { it.toEntity() })
        } catch (e: Exception) {
            // Silently fail — offline-first, local data remains available
            // In production, log this to analytics
            e.printStackTrace()
        }
    }
}
