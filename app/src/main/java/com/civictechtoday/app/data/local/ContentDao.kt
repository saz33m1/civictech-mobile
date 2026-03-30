package com.civictechtoday.app.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ContentDao {

    // --- Content Items ---

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContentItems(items: List<ContentItemEntity>)

    @Query("SELECT * FROM content_items ORDER BY publishedAt DESC LIMIT :limit")
    fun getRecentContent(limit: Int): Flow<List<ContentItemEntity>>

    @Query("SELECT * FROM content_items WHERE type = :type ORDER BY publishedAt DESC LIMIT :limit")
    fun getRecentContentByType(type: String, limit: Int): Flow<List<ContentItemEntity>>

    @Query("SELECT * FROM content_items WHERE topics LIKE '%' || :topic || '%' ORDER BY publishedAt DESC LIMIT :limit")
    fun getContentByTopic(topic: String, limit: Int): Flow<List<ContentItemEntity>>

    @Query("SELECT * FROM content_items WHERE sourceId = :sourceId ORDER BY publishedAt DESC")
    fun getContentBySource(sourceId: String): Flow<List<ContentItemEntity>>

    @Query("SELECT * FROM content_items WHERE id = :id")
    suspend fun getContentItem(id: String): ContentItemEntity?

    @Query("SELECT * FROM content_items WHERE title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' ORDER BY relevanceScore DESC")
    fun searchContent(query: String): Flow<List<ContentItemEntity>>

    @Query("UPDATE content_items SET isFavorite = 1 WHERE id = :contentId")
    suspend fun addToFavorites(contentId: String)

    @Query("UPDATE content_items SET isFavorite = 0 WHERE id = :contentId")
    suspend fun removeFromFavorites(contentId: String)

    @Query("SELECT * FROM content_items WHERE isFavorite = 1 ORDER BY publishedAt DESC")
    fun getFavorites(): Flow<List<ContentItemEntity>>

    @Query("DELETE FROM content_items WHERE cachedAt < :before")
    suspend fun deleteOldContent(before: Long)

    // --- Playlists ---

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: PlaylistEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylistItems(items: List<PlaylistItemEntity>)

    @Query("SELECT * FROM playlists WHERE isPublished = 1 ORDER BY weekOf DESC LIMIT 1")
    fun getLatestPlaylist(): Flow<PlaylistEntity?>

    @Query("SELECT * FROM playlists WHERE isPublished = 1 ORDER BY weekOf DESC")
    fun getAllPlaylists(): Flow<List<PlaylistEntity>>

    @Transaction
    @Query("""
        SELECT ci.* FROM content_items ci 
        INNER JOIN playlist_items pi ON ci.id = pi.contentId 
        WHERE pi.playlistId = :playlistId 
        ORDER BY pi.position ASC
    """)
    fun getPlaylistContentItems(playlistId: String): Flow<List<ContentItemEntity>>

    // --- Sources ---

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSources(sources: List<ContentSourceEntity>)

    @Query("SELECT * FROM content_sources WHERE isActive = 1 ORDER BY name ASC")
    fun getSources(): Flow<List<ContentSourceEntity>>

    // --- Playback Progress ---

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProgress(progress: PlaybackProgressEntity)

    @Query("SELECT * FROM playback_progress WHERE contentId = :contentId")
    suspend fun getProgress(contentId: String): PlaybackProgressEntity?

    @Query("SELECT * FROM playback_progress WHERE completedAt IS NULL ORDER BY lastPlayedAt DESC")
    fun getInProgress(): Flow<List<PlaybackProgressEntity>>

    @Query("SELECT * FROM playback_progress WHERE completedAt IS NOT NULL ORDER BY completedAt DESC LIMIT :limit")
    fun getCompleted(limit: Int): Flow<List<PlaybackProgressEntity>>

    @Query("UPDATE playback_progress SET completedAt = :now WHERE contentId = :contentId")
    suspend fun markCompleted(contentId: String, now: Long = System.currentTimeMillis())

    @Query("DELETE FROM playback_progress WHERE contentId = :contentId")
    suspend fun clearProgress(contentId: String)
}
