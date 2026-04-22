package com.jellywave.domain.playback

import com.jellywave.domain.model.JellyWaveMediaItem
import com.jellywave.domain.model.QueueItem
import com.jellywave.domain.model.RepeatMode
import com.jellywave.domain.model.ShuffleMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import timber.log.Timber
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages the playback queue.
 *
 * Key design (mirrors Finamp's FinampShuffleOrder):
 * - "Play Next" (isInserted=true) items are injected immediately after the
 *   current position and remain there even when shuffle is toggled.
 * - Normal items are shuffled together but "inserted" items stay pinned.
 * - Toggling shuffle on re-shuffles all non-inserted items in-place.
 * - Toggling shuffle off restores original non-inserted order.
 */
@Singleton
class PlaybackQueue @Inject constructor() {

    private val queueIdCounter = AtomicLong(0)

    data class QueueState(
        val items: List<QueueItem> = emptyList(),
        val currentIndex: Int = 0,
        val shuffleMode: ShuffleMode = ShuffleMode.NONE,
        val repeatMode: RepeatMode = RepeatMode.NONE
    ) {
        val currentItem: QueueItem? get() = items.getOrNull(currentIndex)
        val hasNext: Boolean get() = currentIndex < items.size - 1 || repeatMode == RepeatMode.ALL
        val hasPrevious: Boolean get() = currentIndex > 0
    }

    private val _state = MutableStateFlow(QueueState())
    val state: StateFlow<QueueState> = _state.asStateFlow()

    // Store original un-shuffled order for restoring
    private var originalOrder: List<QueueItem> = emptyList()

    // ── Mutating operations ─────────────────────────────────────────────

    /** Replace the entire queue and start at [startIndex]. */
    fun setQueue(items: List<JellyWaveMediaItem>, startIndex: Int = 0) {
        val queueItems = items.mapIndexed { i, item ->
            QueueItem(mediaItem = item, queueId = queueIdCounter.incrementAndGet())
        }
        originalOrder = queueItems
        val finalItems = if (_state.value.shuffleMode == ShuffleMode.SHUFFLED) {
            shuffleAroundIndex(queueItems, startIndex)
        } else {
            queueItems
        }
        _state.update { it.copy(items = finalItems, currentIndex = if (_state.value.shuffleMode == ShuffleMode.SHUFFLED) 0 else startIndex) }
        Timber.d("Queue set: ${items.size} items, starting at $startIndex")
    }

    /** Add items to end of queue. */
    fun addToQueue(items: List<JellyWaveMediaItem>) {
        val newItems = items.map { QueueItem(it, queueIdCounter.incrementAndGet()) }
        _state.update { it.copy(items = it.items + newItems) }
        originalOrder = originalOrder + newItems
        Timber.d("Added ${items.size} items to queue")
    }

    /**
     * Insert items immediately after the current position (Play Next).
     * These are marked isInserted=true so they survive shuffle toggles.
     */
    fun insertNext(items: List<JellyWaveMediaItem>) {
        val insertItems = items.map {
            QueueItem(it, queueIdCounter.incrementAndGet(), isInserted = true)
        }
        _state.update { state ->
            val insertAt = state.currentIndex + 1
            val mutable = state.items.toMutableList()
            mutable.addAll(insertAt.coerceAtMost(mutable.size), insertItems)
            state.copy(items = mutable)
        }
        Timber.d("Inserted ${items.size} items at Play Next position")
    }

    fun moveToNext() {
        _state.update { state ->
            when {
                state.hasNext -> state.copy(currentIndex = state.currentIndex + 1)
                state.repeatMode == RepeatMode.ALL -> state.copy(currentIndex = 0)
                else -> state // at end, do nothing
            }
        }
    }

    fun moveToPrevious() {
        _state.update { state ->
            when {
                state.currentIndex > 0 -> state.copy(currentIndex = state.currentIndex - 1)
                state.repeatMode == RepeatMode.ALL -> state.copy(currentIndex = state.items.size - 1)
                else -> state
            }
        }
    }

    fun moveTo(index: Int) {
        _state.update { it.copy(currentIndex = index.coerceIn(0, it.items.size - 1)) }
    }

    fun removeAt(index: Int) {
        _state.update { state ->
            val mutable = state.items.toMutableList()
            if (index in mutable.indices) mutable.removeAt(index)
            val newIndex = when {
                index < state.currentIndex -> state.currentIndex - 1
                index == state.currentIndex -> state.currentIndex.coerceAtMost(mutable.size - 1)
                else -> state.currentIndex
            }
            state.copy(items = mutable, currentIndex = newIndex)
        }
    }

    fun clearQueue() {
        originalOrder = emptyList()
        _state.update { QueueState() }
    }

    // ── Shuffle ─────────────────────────────────────────────────────────

    fun toggleShuffle() {
        _state.update { state ->
            if (state.shuffleMode == ShuffleMode.NONE) {
                // Enable shuffle: re-order non-inserted items, keep inserted items pinned
                val shuffled = shuffleAroundIndex(state.items, state.currentIndex)
                state.copy(items = shuffled, shuffleMode = ShuffleMode.SHUFFLED, currentIndex = 0)
            } else {
                // Disable shuffle: restore original order
                val currentId = state.currentItem?.queueId
                val restored = originalOrder.filter { orig ->
                    state.items.any { it.queueId == orig.queueId }
                }
                val newIndex = restored.indexOfFirst { it.queueId == currentId }
                    .coerceAtLeast(0)
                state.copy(items = restored, shuffleMode = ShuffleMode.NONE, currentIndex = newIndex)
            }
        }
    }

    fun setRepeatMode(mode: RepeatMode) {
        _state.update { it.copy(repeatMode = mode) }
    }

    fun cycleRepeatMode() {
        _state.update { state ->
            val next = when (state.repeatMode) {
                RepeatMode.NONE -> RepeatMode.ALL
                RepeatMode.ALL -> RepeatMode.ONE
                RepeatMode.ONE -> RepeatMode.NONE
            }
            state.copy(repeatMode = next)
        }
    }

    // ── Helpers ─────────────────────────────────────────────────────────

    /**
     * Shuffle list while keeping:
     * 1. The item at [currentIndex] first.
     * 2. All items marked isInserted=true immediately after it.
     */
    private fun shuffleAroundIndex(items: List<QueueItem>, currentIndex: Int): List<QueueItem> {
        if (items.isEmpty()) return items
        val current = items.getOrNull(currentIndex) ?: return items.shuffled()
        val insertedAfterCurrent = items
            .drop(currentIndex + 1)
            .takeWhile { it.isInserted }
        val rest = items.toMutableList().apply {
            remove(current)
            insertedAfterCurrent.forEach { remove(it) }
        }.shuffled()
        return listOf(current) + insertedAfterCurrent + rest
    }
}
