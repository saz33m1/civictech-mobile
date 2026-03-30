package com.civictechtoday.app.media

import android.content.ComponentName
import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.civictechtoday.app.domain.model.ContentItem
import com.civictechtoday.app.domain.model.PlaybackState
import com.civictechtoday.app.domain.repository.PlaybackRepository
import com.civictechtoday.app.domain.model.PlaybackProgress
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages playback and synchronizes the frontend UI with the long-running [PlaybackService].
 */
@Singleton
class PlaybackController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val playbackRepository: PlaybackRepository
) {

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    // UI observes this state
    private val _playbackState = MutableStateFlow(PlaybackState())
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    // Track selected video item separately (video doesn't use Media3)
    private val _currentVideoItem = MutableStateFlow<ContentItem?>(null)
    val currentVideoItem: StateFlow<ContentItem?> = _currentVideoItem.asStateFlow()

    fun setVideoItem(item: ContentItem) {
        _currentVideoItem.value = item
    }

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null

    private var progressTrackerJob: Job? = null
    private var progressSaveJob: Job? = null

    // Flag to suppress progress-tracker updates while user is dragging the seek bar
    private var isSeeking = false

    companion object {
        val SPEED_OPTIONS = floatArrayOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
    }

    init {
        initializeController()
    }

    private fun initializeController() {
        val sessionToken = SessionToken(
            context,
            ComponentName(context, PlaybackService::class.java)
        )

        controllerFuture = MediaController.Builder(context, sessionToken).buildAsync()
        controllerFuture?.addListener(
            {
                try {
                    mediaController = controllerFuture?.get()
                    mediaController?.addListener(playerListener)
                    syncState()
                } catch (_: Exception) {
                    // Controller failed to connect — service may not be running yet
                }
            },
            MoreExecutors.directExecutor()
        )
    }

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _playbackState.update { it.copy(isPlaying = isPlaying) }
            if (isPlaying) startProgressTracking() else stopProgressTracking()
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            val isBuffering = playbackState == Player.STATE_BUFFERING
            _playbackState.update { it.copy(isBuffering = isBuffering) }

            // When media is ready, sync duration and confirm current item
            if (playbackState == Player.STATE_READY) {
                mediaController?.let { controller ->
                    _playbackState.update {
                        it.copy(durationMs = controller.duration.coerceAtLeast(0L))
                    }
                }
            }

            // When playback ends, mark as completed
            if (playbackState == Player.STATE_ENDED) {
                _playbackState.value.currentItem?.let { item ->
                    scope.launch {
                        playbackRepository.markCompleted(item.id)
                    }
                }
            }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            syncState()
        }

        override fun onPlaybackParametersChanged(playbackParameters: PlaybackParameters) {
            _playbackState.update { it.copy(playbackSpeed = playbackParameters.speed) }
        }
    }

    private fun startProgressTracking() {
        progressTrackerJob?.cancel()
        progressTrackerJob = scope.launch {
            while (true) {
                if (!isSeeking) {
                    mediaController?.let { controller ->
                        _playbackState.update {
                            it.copy(
                                positionMs = controller.currentPosition,
                                durationMs = controller.duration.coerceAtLeast(0L)
                            )
                        }
                    }
                }
                delay(250L) // Smooth progress bar updates
            }
        }

        // Save progress to DB periodically (every 10s)
        progressSaveJob?.cancel()
        progressSaveJob = scope.launch {
            while (true) {
                delay(10_000L)
                saveCurrentProgress()
            }
        }
    }

    private fun stopProgressTracking() {
        progressTrackerJob?.cancel()
        progressSaveJob?.cancel()
        // Save progress one final time when stopping
        scope.launch { saveCurrentProgress() }
    }

    private suspend fun saveCurrentProgress() {
        val state = _playbackState.value
        val item = state.currentItem ?: return
        if (state.positionMs <= 0 || state.durationMs <= 0) return

        playbackRepository.saveProgress(
            PlaybackProgress(
                contentId = item.id,
                positionMs = state.positionMs,
                durationMs = state.durationMs,
                lastPlayedAt = System.currentTimeMillis()
            )
        )
    }

    private fun syncState() {
        val controller = mediaController ?: return
        _playbackState.update {
            it.copy(
                isPlaying = controller.isPlaying,
                positionMs = controller.currentPosition,
                durationMs = controller.duration.coerceAtLeast(0L)
            )
        }
    }

    fun play(item: ContentItem) {
        val controller = mediaController ?: return

        // Guard: audio content must have an audioUrl
        if (item.isAudioContent && item.audioUrl.isNullOrBlank()) return

        if (item.id == playbackState.value.currentItem?.id) {
            controller.play()
            return
        }

        val metadata = MediaMetadata.Builder()
            .setTitle(item.title)
            .setArtist(item.sourceName)
            .apply {
                if (!item.imageUrl.isNullOrBlank()) {
                    setArtworkUri(android.net.Uri.parse(item.imageUrl))
                }
            }
            .build()

        val mediaItem = MediaItem.Builder()
            .setMediaId(item.id)
            .setUri(item.audioUrl)
            .setMediaMetadata(metadata)
            .build()

        controller.setMediaItem(mediaItem)
        controller.prepare()
        controller.play()

        // Set current item immediately for UI, but actual playback state
        // (isPlaying, duration) will be confirmed by listener callbacks
        _playbackState.update { it.copy(currentItem = item, positionMs = 0L) }

        // Resume from saved progress if available
        scope.launch {
            val progress = playbackRepository.getProgress(item.id)
            if (progress != null && !progress.isCompleted && progress.positionMs > 0) {
                controller.seekTo(progress.positionMs)
            }
        }
    }

    fun pause() {
        mediaController?.pause()
    }

    fun togglePlayPause() {
        mediaController?.let {
            if (it.isPlaying) it.pause() else it.play()
        }
    }

    /**
     * Called when user starts dragging the seek bar.
     * Suppresses progress-tracker overwrites so the thumb doesn't jump.
     */
    fun onSeekStart() {
        isSeeking = true
    }

    /**
     * Called when user finishes dragging the seek bar.
     * Commits the final position to ExoPlayer.
     */
    fun onSeekFinished(positionMs: Long) {
        mediaController?.seekTo(positionMs)
        _playbackState.update { it.copy(positionMs = positionMs) }
        isSeeking = false
    }

    /**
     * Immediate seek (for skip forward/backward buttons).
     */
    fun seekTo(positionMs: Long) {
        mediaController?.seekTo(positionMs)
        _playbackState.update { it.copy(positionMs = positionMs) }
    }

    /**
     * Cycle through available playback speeds.
     */
    fun cyclePlaybackSpeed() {
        val currentSpeed = _playbackState.value.playbackSpeed
        val currentIndex = SPEED_OPTIONS.indexOfFirst { it == currentSpeed }
        val nextIndex = if (currentIndex < 0 || currentIndex >= SPEED_OPTIONS.size - 1) {
            // Default back to 1.0x if not found or at end
            SPEED_OPTIONS.indexOfFirst { it == 1.0f }
        } else {
            currentIndex + 1
        }
        val newSpeed = SPEED_OPTIONS[nextIndex]
        mediaController?.setPlaybackParameters(PlaybackParameters(newSpeed))
        _playbackState.update { it.copy(playbackSpeed = newSpeed) }
    }

    fun release() {
        stopProgressTracking()
        mediaController?.removeListener(playerListener)
        controllerFuture?.let { MediaController.releaseFuture(it) }
        mediaController = null
        controllerFuture = null
    }
}
