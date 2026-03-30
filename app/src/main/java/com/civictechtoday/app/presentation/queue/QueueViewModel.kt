package com.civictechtoday.app.presentation.queue

import androidx.lifecycle.ViewModel
import com.civictechtoday.app.media.PlaybackController
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class QueueViewModel @Inject constructor(
    val playbackController: PlaybackController
) : ViewModel() {
    // Expose state directly from PlaybackController for this simple view
    val playbackState = playbackController.playbackState
}
