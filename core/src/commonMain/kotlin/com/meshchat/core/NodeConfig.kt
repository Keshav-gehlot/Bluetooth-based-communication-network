package com.meshchat.core

data class NodeConfig(
    val maxHops: Int = 3,
    val replayWindowMs: Long = 300_000, // 5 minutes
    val maxPacketsPerSecond: Int = 10,
    val idsEnabled: Boolean = true,
    /** Tolerated difference between peers' clocks when checking packet timestamps. */
    val maxClockSkewMs: Long = 120_000, // 2 minutes
    /** Upper bound on remembered packet IDs; oldest entries are evicted first. */
    val maxDedupEntries: Int = 512
)
