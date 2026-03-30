package com.civictechtoday.app.data.repository

import com.civictechtoday.app.data.local.ContentDao
import com.civictechtoday.app.data.local.EntityMapper.toDomain
import com.civictechtoday.app.data.local.EntityMapper.toEntity
import com.civictechtoday.app.domain.model.PlaybackProgress
import com.civictechtoday.app.domain.repository.PlaybackRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlaybackRepositoryImpl @Inject constructor(
    private val dao: ContentDao,
) : PlaybackRepository {

    override suspend fun getProgress(contentId: String): PlaybackProgress? {
        return dao.getProgress(contentId)?.toDomain()
    }

    override suspend fun saveProgress(progress: PlaybackProgress) {
        dao.saveProgress(progress.toEntity())
    }

    override fun getInProgress(): Flow<List<PlaybackProgress>> {
        return dao.getInProgress().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getCompleted(limit: Int): Flow<List<PlaybackProgress>> {
        return dao.getCompleted(limit).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun markCompleted(contentId: String) {
        dao.markCompleted(contentId)
    }

    override suspend fun clearProgress(contentId: String) {
        dao.clearProgress(contentId)
    }
}
