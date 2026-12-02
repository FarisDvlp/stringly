
package com.stringly.app.musicchord.autoscroll

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.time.Duration.Companion.milliseconds

data class AutoScrollState(
    val isScrolling: Boolean = false,
    val isPaused: Boolean = false,
    val speedMultiplier: Float = 1.0f,
    val currentScrollOffset: Float = 0f
)

class AutoScrollController(
    scope: CoroutineScope = CoroutineScope(
        Dispatchers.Main + SupervisorJob()
    ),
    private val basePixelsPerSecond: Float = 40.0f
) {

    // Dedicated child scope owned by this controller.
    private val controllerJob = SupervisorJob(
        scope.coroutineContext[Job]
    )

    private val controllerScope = CoroutineScope(
        scope.coroutineContext + controllerJob
    )

    private val _uiState = MutableStateFlow(AutoScrollState())
    val uiState: StateFlow<AutoScrollState> =
        _uiState.asStateFlow()

    private val _scrollDeltaFlow = MutableSharedFlow<Float>(
        extraBufferCapacity = 64
    )
    val scrollDeltaFlow: SharedFlow<Float> =
        _scrollDeltaFlow.asSharedFlow()

    private var scrollJob: Job? = null
    private var fractionalPixels = 0f

    companion object {
        private const val FRAME_INTERVAL_MS = 16L
        private const val MAX_FRAME_DELTA_SECONDS = 0.05
    }

    fun start() {
        if (
            _uiState.value.isScrolling &&
            !_uiState.value.isPaused
        ) return

        fractionalPixels = 0f

        _uiState.value = _uiState.value.copy(
            isScrolling = true,
            isPaused = false
        )

        launchScrollLoop()
    }

    fun pause() {
        if (
            !_uiState.value.isScrolling ||
            _uiState.value.isPaused
        ) return

        _uiState.value = _uiState.value.copy(
            isScrolling = false,
            isPaused = true
        )

        scrollJob?.cancel()
        scrollJob = null
    }

    fun resume() {
        if (!_uiState.value.isPaused) return

        _uiState.value = _uiState.value.copy(
            isScrolling = true,
            isPaused = false
        )

        launchScrollLoop()
    }

    fun stop() {
        scrollJob?.cancel()
        scrollJob = null

        fractionalPixels = 0f

        _uiState.value = _uiState.value.copy(
            isScrolling = false,
            isPaused = false
        )
    }

    fun setSpeed(multiplier: Float) {
        val validMultiplier = multiplier.coerceIn(
            0.5f,
            2.0f
        )

        _uiState.value = _uiState.value.copy(
            speedMultiplier = validMultiplier
        )
    }

    fun updateScrollOffset(offset: Float) {
        _uiState.value = _uiState.value.copy(
            currentScrollOffset = offset.coerceAtLeast(0f)
        )
    }

    private fun launchScrollLoop() {
        scrollJob?.cancel()

        scrollJob = controllerScope.launch {

            var previousFrameTime = System.nanoTime()

            while (
                isActive &&
                _uiState.value.isScrolling &&
                !_uiState.value.isPaused
            ) {

                delay(FRAME_INTERVAL_MS.milliseconds)

                val currentFrameTime = System.nanoTime()

                val elapsedSeconds = (
                        (currentFrameTime - previousFrameTime) /
                                1_000_000_000.0
                        ).coerceIn(
                        0.0,
                        MAX_FRAME_DELTA_SECONDS
                    )

                previousFrameTime = currentFrameTime

                val speed = _uiState.value.speedMultiplier

                fractionalPixels += (
                        basePixelsPerSecond *
                                speed *
                                elapsedSeconds.toFloat()
                        )

                val wholePixels = fractionalPixels.toInt()

                if (wholePixels > 0) {

                    fractionalPixels -= wholePixels

                    val deltaPixels = wholePixels.toFloat()

                    _uiState.value = _uiState.value.copy(
                        currentScrollOffset =
                            _uiState.value.currentScrollOffset +
                                    deltaPixels
                    )

                    _scrollDeltaFlow.emit(deltaPixels)
                }
            }
        }
    }

    fun release() {
        stop()
        controllerJob.cancel()
    }
}
