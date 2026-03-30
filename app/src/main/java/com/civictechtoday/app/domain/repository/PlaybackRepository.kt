package com.civictechtoday.app.domain.repository

import com.civictechtoday.app.domain.model.PlaybackProgress
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for tracking playback progress.
 */
interface PlaybackRepository {

    /** Get playback progress for a specific content item. */
    suspend fun getProgress(contentId: String): PlaybackProgress?

    /** Save/update playback progress. */
    suspend fun saveProgress(progress: PlaybackProgress)

    /** Get all items in progress (started but not completed). */
    fun getInProgress(): Flow<List<PlaybackProgress>>

    /** Get recently completed items. */
    fun getCompleted(limit: Int = 50): Flow<List<PlaybackProgress>>

    /** Mark an item as completed. */
    suspend fun markCompleted(contentId: String)

    /** Clear progress for a specific item. */
    suspend fun clearProgress(contentId: String)
}
