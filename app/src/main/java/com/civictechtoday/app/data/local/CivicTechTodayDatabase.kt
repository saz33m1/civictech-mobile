package com.civictechtoday.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        ContentItemEntity::class,
        PlaylistEntity::class,
        PlaylistItemEntity::class,
        ContentSourceEntity::class,
        PlaybackProgressEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class CivicTechTodayDatabase : RoomDatabase() {
    abstract fun contentDao(): ContentDao

    companion object {
        const val DATABASE_NAME = "CivicTechToday.db"
    }
}
