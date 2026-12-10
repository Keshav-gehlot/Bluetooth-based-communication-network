package com.meshchat.core

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Updated to the current presence model: peers are keyed by lower-cased username, with BT and WiFi node IDs. */
@OptIn(ExperimentalCoroutinesApi::class)
class PresenceManagerTest {

    private lateinit var presenceManager: PresenceManager

    @BeforeTest
    fun setup() {
        presenceManager = PresenceManager()
    }

    private fun presencePacket(
        username: String,
        timestamp: Long,
        type: PacketType = PacketType.PRESENCE,
        hopCount: Int = 0,
        avatarSeed: String = "seed-$username",
    ): Packet {
        val payload = PresencePayload(
            username = username,
            btNodeId = "bt-peer123",
            wifiNodeId = "wifi-peer123",
            avatarSeed = avatarSeed,
            activeTransport = TransportMode.values().first(),
            timestamp = timestamp,
            usernameClaimed = true,
        )
        return Packet(
            id = "packet-$timestamp-$type",
            type = type,
            senderId = "bt-peer123",
            payload = Json.encodeToString(payload).toByteArray(Charsets.UTF_8),
            timestamp = timestamp,
            hopCount = hopCount,
        )
    }

    @Test
    fun testHandlePresencePacketSuccess() = runTest {
        presenceManager.handlePresencePacket(presencePacket("Test User", 1000L, hopCount = 1, avatarSeed = "seed123"))

        val peer = presenceManager.getPeerByUsername("test user")
        assertTrue(peer != null)
        assertEquals("Test User", peer.username)
        assertEquals("seed123", peer.avatarSeed)
        assertEquals(1000L, peer.lastSeen)
        assertTrue(peer.isOnline)
        assertEquals(2, peer.hopDistance) // hopCount + 1
        assertEquals(peer, presenceManager.getPeerByBtId("bt-peer123"))
        assertEquals(peer, presenceManager.getPeerByWifiId("wifi-peer123"))
    }

    @Test
    fun testHandlePresencePacketIgnoresNonPresenceType() = runTest {
        presenceManager.handlePresencePacket(presencePacket("Test User", 1000L, type = PacketType.CHAT))
        assertNull(presenceManager.getPeerByUsername("test user"))
    }

    @Test
    fun testHandlePresencePacketIgnoresOlderTimestamp() = runTest {
        presenceManager.handlePresencePacket(presencePacket("Test User", 2000L, avatarSeed = "seedNew"))
        presenceManager.handlePresencePacket(presencePacket("Test User", 1000L, avatarSeed = "seedOld")) // arrives late

        val peer = presenceManager.getPeerByUsername("test user")
        assertTrue(peer != null)
        assertEquals("seedNew", peer.avatarSeed)
        assertEquals(2000L, peer.lastSeen)
    }

    @Test
    fun testSetPeerOffline() = runTest {
        presenceManager.handlePresencePacket(presencePacket("Test User", 1000L))
        assertTrue(presenceManager.getPeerByUsername("test user")?.isOnline == true)

        presenceManager.setPeerOffline("bt-peer123")
        assertFalse(presenceManager.getPeerByUsername("test user")?.isOnline == true)
    }
}
