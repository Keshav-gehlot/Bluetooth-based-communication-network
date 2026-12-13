package com.meshchat.core

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DeduplicationCacheBoundsTest {

    private var clock = 1_000_000_000L
    private fun cache(window: Long = 60_000, max: Int = 512, skew: Long = 10_000) =
        DeduplicationCache(window, max, skew) { clock }

    @Test
    fun sizeNeverExceedsMaxEntries() = runTest {
        val c = cache(max = 10)
        repeat(1_000) { c.isDuplicateOrReplay("p$it") }
        assertEquals(10, c.size())
    }

    @Test
    fun oldestIdsAreEvictedFirst() = runTest {
        val c = cache(max = 3)
        listOf("a", "b", "c", "d").forEach { c.isDuplicateOrReplay(it) }
        assertTrue(c.isDuplicateOrReplay("d"), "newest is still remembered")
        assertFalse(c.isDuplicateOrReplay("a"), "oldest was evicted, so it looks new again")
    }

    @Test
    fun timestampInsideWindowIsNotStale() {
        val c = cache(window = 60_000, skew = 10_000)
        assertFalse(c.isStale(clock))
        assertFalse(c.isStale(clock - 60_000))
        assertFalse(c.isStale(clock + 10_000))
    }

    @Test
    fun timestampOlderThanWindowPlusSkewIsStale() {
        val c = cache(window = 60_000, skew = 10_000)
        assertTrue(c.isStale(clock - 70_001))
    }

    @Test
    fun timestampTooFarInFutureIsStale() {
        val c = cache(window = 60_000, skew = 10_000)
        assertTrue(c.isStale(clock + 10_001))
    }
}
