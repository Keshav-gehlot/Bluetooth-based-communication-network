package com.meshchat.core

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.Clock
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Multi-node tests on an in-memory network: route loops, hop limits, replay and partitions.
 * Each node's sendPacket is delivered to its current neighbours.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MeshTopologyTest {

    private class Net {
        val transports = mutableMapOf<String, LinkedTransport>()
        val links = mutableMapOf<String, MutableSet<String>>()
        fun link(a: String, b: String) { links.getOrPut(a) { mutableSetOf() }.add(b); links.getOrPut(b) { mutableSetOf() }.add(a) }
        fun unlink(a: String, b: String) { links[a]?.remove(b); links[b]?.remove(a) }
        inner class LinkedTransport(private val id: String) : TransportAdapter {
            val inbox = FakeTransport()
            var sent = 0
            override val peersFlow: StateFlow<Set<String>> = MutableStateFlow(emptySet())
            override val incomingPackets: Flow<Packet> = inbox.incomingPackets
            override suspend fun sendPacket(packet: Packet) {
                sent++
                links[id].orEmpty().forEach { transports.getValue(it).inbox.simulateIncoming(packet) }
            }
            override fun start(localNodeId: String) {}
            override fun stop() = inbox.stop()
        }
    }

    // Rate limiting is per sender and not under test here.
    private val cfg = NodeConfig(maxHops = 3, idsEnabled = false)

    private fun TestScope.build(ids: List<String>, net: Net, scope: CoroutineScope): Map<String, Pair<MeshNode, MutableList<Packet>>> =
        ids.associateWith { id ->
            val t = net.LinkedTransport(id).also { net.transports[id] = it }
            val node = MeshNode(id, cfg, t)
            node.start(scope)
            val got = mutableListOf<Packet>()
            scope.launch { node.receivedPackets.toList(got) }
            node to got
        }

    private fun pkt(id: String, from: String, ts: Long = Clock.System.now().toEpochMilliseconds()) =
        Packet(id, PacketType.BROADCAST, from, null, ByteArray(0), ts, 0)

    @Test
    fun routeLoopDeliversOnceAndTerminates() = runTest {
        val scope = CoroutineScope(coroutineContext + Job())
        val net = Net().apply { link("A", "B"); link("B", "C"); link("C", "A") } // ring = loop
        val nodes = build(listOf("A", "B", "C"), net, scope)
        advanceUntilIdle()

        nodes.getValue("A").first.sendPacket(pkt("loop-1", "A"))
        advanceUntilIdle()

        assertEquals(0, nodes.getValue("A").second.size, "origin must not process its own echo")
        assertEquals(1, nodes.getValue("B").second.size)
        assertEquals(1, nodes.getValue("C").second.size)
        val totalSends = net.transports.values.sumOf { it.sent }
        assertTrue(totalSends <= 3, "flooding must stop: origin + one forward per other node, got $totalSends")
        scope.cancel()
    }

    @Test
    fun lineNetworkRespectsHopLimit() = runTest {
        val scope = CoroutineScope(coroutineContext + Job())
        val ids = listOf("N0", "N1", "N2", "N3", "N4")
        val net = Net().apply { ids.zipWithNext().forEach { (a, b) -> link(a, b) } }
        val nodes = build(ids, net, scope)
        advanceUntilIdle()

        nodes.getValue("N0").first.sendPacket(pkt("line-1", "N0"))
        advanceUntilIdle()

        // maxHops = 3: N1 receives hop 0, N2 hop 1, N3 hop 2; N3 does not forward (hop 3 would be dropped).
        assertEquals(listOf(1, 1, 1, 0), listOf("N1", "N2", "N3", "N4").map { nodes.getValue(it).second.size })
        assertEquals(0, net.transports.getValue("N3").sent, "last node in range must not forward a packet nobody can accept")
        scope.cancel()
    }

    @Test
    fun replayedOldPacketIsDroppedEvenWithNewId() = runTest {
        val scope = CoroutineScope(coroutineContext + Job())
        val net = Net().apply { link("A", "B") }
        val nodes = build(listOf("A", "B"), net, scope)
        advanceUntilIdle()

        val old = Clock.System.now().toEpochMilliseconds() - cfg.replayWindowMs - cfg.maxClockSkewMs - 1
        net.transports.getValue("B").inbox.simulateIncoming(pkt("never-seen", "A", ts = old))
        advanceUntilIdle()

        assertEquals(0, nodes.getValue("B").second.size)
        scope.cancel()
    }

    @Test
    fun partitionBlocksDeliveryAndReconnectRestoresIt() = runTest {
        val scope = CoroutineScope(coroutineContext + Job())
        val net = Net().apply { link("A", "B"); link("C", "D") } // two islands
        val nodes = build(listOf("A", "B", "C", "D"), net, scope)
        advanceUntilIdle()

        nodes.getValue("A").first.sendPacket(pkt("split-1", "A"))
        advanceUntilIdle()
        assertEquals(1, nodes.getValue("B").second.size)
        assertEquals(0, nodes.getValue("C").second.size + nodes.getValue("D").second.size, "nothing crosses the partition")

        net.link("B", "C") // heal
        nodes.getValue("A").first.sendPacket(pkt("heal-1", "A"))
        advanceUntilIdle()
        assertEquals(listOf("heal-1"), nodes.getValue("C").second.map { it.id })
        assertEquals(listOf("heal-1"), nodes.getValue("D").second.map { it.id })

        net.unlink("B", "C")
        scope.cancel()
    }
}
