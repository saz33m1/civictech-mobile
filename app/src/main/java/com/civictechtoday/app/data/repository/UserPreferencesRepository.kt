package com.civictechtoday.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

data class UserPreferences(
    val autoPlayNext: Boolean = true,
    val downloadWifiOnly: Boolean = true,
    val weeklyBriefingNotification: Boolean = true
)

@Singleton
class UserPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private object Keys {
        val AUTO_PLAY_NEXT = booleanPreferencesKey("auto_play_next")
        val DOWNLOAD_WIFI_ONLY = booleanPreferencesKey("download_wifi_only")
        val WEEKLY_BRIEFING_NOTIFICATION = booleanPreferencesKey("weekly_briefing_notification")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            autoPlayNext = prefs[Keys.AUTO_PLAY_NEXT] ?: true,
            downloadWifiOnly = prefs[Keys.DOWNLOAD_WIFI_ONLY] ?: true,
            weeklyBriefingNotification = prefs[Keys.WEEKLY_BRIEFING_NOTIFICATION] ?: true
        )
    }

    suspend fun setAutoPlayNext(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_PLAY_NEXT] = enabled }
    }

    suspend fun setDownloadWifiOnly(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DOWNLOAD_WIFI_ONLY] = enabled }
    }

    suspend fun setWeeklyBriefingNotification(enabled: Boolean) {
        context.dataStore.edit { it[Keys.WEEKLY_BRIEFING_NOTIFICATION] = enabled }
    }
}
