package com.meshchat.core

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.Clock

/**
 * Remembers recently seen packet IDs so duplicates and replays are dropped.
 *
 * - IDs are kept for [replayWindowMs]; older ones are pruned.
 * - At most [maxEntries] IDs are kept; the oldest are evicted first, so memory stays bounded.
 * - [isStale] rejects packets whose timestamp falls outside the replay window (allowing
 *   [maxClockSkewMs] of clock difference between peers). Without it, a captured packet could be
 *   replayed successfully once its ID had aged out of the cache.
 */
class DeduplicationCache(
    private val replayWindowMs: Long,
    private val maxEntries: Int = 512,
    private val maxClockSkewMs: Long = 120_000,
    private val now: () -> Long = { Clock.System.now().toEpochMilliseconds() }
) {
    private val mutex = Mutex()
    private val seenPackets = LinkedHashMap<String, Long>()
    private var callCount = 0

    suspend fun isDuplicateOrReplay(packetId: String): Boolean = mutex.withLock {
        if (++callCount % 50 == 0) {
            pruneExpired()
        }
        return@withLock if (seenPackets.containsKey(packetId)) {
            true
        } else {
            seenPackets[packetId] = now()
            evictOverflow()
            false
        }
    }

    /** True if [timestamp] is too old to be outside the replay window, or too far in the future. */
    fun isStale(timestamp: Long): Boolean {
        val t = now()
        return timestamp < t - replayWindowMs - maxClockSkewMs || timestamp > t + maxClockSkewMs
    }

    suspend fun size(): Int = mutex.withLock { seenPackets.size }

    suspend fun clear() = mutex.withLock {
        seenPackets.clear()
    }

    private fun pruneExpired() {
        val threshold = now() - replayWindowMs
        val iterator = seenPackets.iterator()
        while (iterator.hasNext()) {
            if (iterator.next().value < threshold) iterator.remove()
        }
    }

    private fun evictOverflow() {
        // LinkedHashMap keeps insertion order, so the first key is the oldest.
        while (seenPackets.size > maxEntries) {
            val oldest = seenPackets.keys.first()
            seenPackets.remove(oldest)
        }
    }
}
