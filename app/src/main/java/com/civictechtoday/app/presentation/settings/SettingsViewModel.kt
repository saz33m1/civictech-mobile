package com.civictechtoday.app.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.civictechtoday.app.data.repository.UserPreferences
import com.civictechtoday.app.data.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesRepository.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    fun setAutoPlayNext(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setAutoPlayNext(enabled) }
    }

    fun setDownloadWifiOnly(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setDownloadWifiOnly(enabled) }
    }

    fun setWeeklyBriefingNotification(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setWeeklyBriefingNotification(enabled) }
    }
}
