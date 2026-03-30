package com.civictechtoday.app.presentation.browse

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.civictechtoday.app.domain.model.ContentItem
import com.civictechtoday.app.domain.model.ContentType
import com.civictechtoday.app.domain.repository.ContentRepository
import com.civictechtoday.app.media.PlaybackController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BrowseViewModel @Inject constructor(
    private val contentRepository: ContentRepository,
    private val playbackController: PlaybackController
) : ViewModel() {

    private val _uiState = MutableStateFlow<BrowseUiState>(BrowseUiState.Loading)
    val uiState: StateFlow<BrowseUiState> = _uiState.asStateFlow()

    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isSearchActive = MutableStateFlow(false)
    val isSearchActive: StateFlow<Boolean> = _isSearchActive.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadContent()
    }

    fun onTabSelected(index: Int) {
        _selectedTab.value = index
        if (_searchQuery.value.isBlank()) {
            loadContent()
        } else {
            performSearch(_searchQuery.value)
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        if (query.isBlank()) {
            loadContent()
            return
        }
        searchJob = viewModelScope.launch {
            delay(300) // debounce
            performSearch(query)
        }
    }

    fun toggleSearch() {
        _isSearchActive.value = !_isSearchActive.value
        if (!_isSearchActive.value) {
            _searchQuery.value = ""
            loadContent()
        }
    }

    private fun performSearch(query: String) {
        _uiState.value = BrowseUiState.Loading
        viewModelScope.launch {
            contentRepository.searchContent(query).collect { items ->
                val filtered = applyTabFilter(items)
                _uiState.value = if (filtered.isEmpty()) BrowseUiState.Empty else BrowseUiState.Success(filtered)
            }
        }
    }

    private fun loadContent() {
        _uiState.value = BrowseUiState.Loading
        viewModelScope.launch {
            val typeFilter = when (_selectedTab.value) {
                1 -> ContentType.PODCAST
                2 -> ContentType.ARTICLE
                3 -> ContentType.VIDEO
                else -> null
            }

            contentRepository.getRecentContent(type = typeFilter, limit = 50).collect { items ->
                if (items.isEmpty()) {
                    _uiState.value = BrowseUiState.Empty
                } else {
                    _uiState.value = BrowseUiState.Success(items)
                }
            }
        }
    }

    private fun applyTabFilter(items: List<ContentItem>): List<ContentItem> {
        val typeFilter = when (_selectedTab.value) {
            1 -> ContentType.PODCAST
            2 -> ContentType.ARTICLE
            3 -> ContentType.VIDEO
            else -> null
        }
        return if (typeFilter != null) items.filter { it.type == typeFilter } else items
    }

    fun playContent(item: ContentItem, onNavigate: (ContentItem) -> Unit) {
        if (item.isAudioContent) {
            playbackController.play(item)
        } else {
            playbackController.setVideoItem(item)
        }
        onNavigate(item)
    }
}

sealed class BrowseUiState {
    object Loading : BrowseUiState()
    object Empty : BrowseUiState()
    data class Success(val items: List<ContentItem>) : BrowseUiState()
}
