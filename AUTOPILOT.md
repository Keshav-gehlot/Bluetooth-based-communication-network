# AUTOPILOT — MeshChat
## Queue
- [x] 1. Mesh routing hardening: reject replayed packets by timestamp (not only by remembered ID), bound the dedup cache, stop forwarding packets that would exceed the hop limit; fix the test FakeTransport (missing peersFlow); add tests for duplicates, replay, hop limits, a route loop and a partition/reconnect; add CI for core JVM tests.
- [ ] 2. Add a CI badge to the README and extend CI to a full `./gradlew assembleDebug lint` build so main can be gated on it (core JVM tests are already green: 21/21).
- [ ] 3. Rate-limit/IDS tests on a multi-node network: per-sender quarantine must not block forwarding of other senders' packets.
- [ ] 4. Targeted (DM) packets: stop emitting packets addressed to another node to this node's receivedPackets; forward them only. Tests.
- [ ] 5. Wi-Fi hub direction, step 1: a NetworkSelector abstraction in domain (list nearby networks, choose one, persisted preference) with a fake implementation and tests; no Android code yet.
- [ ] 6. Wi-Fi hub direction, step 2: Android implementation of NetworkSelector (WifiManager / WifiNetworkSpecifier) behind the abstraction; settings screen to see and choose networks.
- [ ] 7. Link all devices through the chosen Wi-Fi hub with Nearby Bluetooth as fallback (DualTransportManager), with reconnection tests on fakes.
- [ ] 8. Reconnection tests: a peer drops and returns; queued messages are delivered once, in order.
- [ ] 9. BLOCKED: needs Keshav – multi-phone field test of the Wi-Fi hub and fallback (needs physical devices) — validates tasks 6–8.
## Run log
- 2026-12-02 (IST) · app · Mesh routing hardening (timestamp replay check, bounded dedup cache, hop-aware forwarding) + 9 new tests (route loop, hop limit, replay, partition/reconnect, dedup bounds) + rewrote the stale PresenceManagerTest that blocked compilation + CI for :core:jvmTest with test-count summary. Gradle could not run in the build environment (Android SDK unreachable), so verified in GitHub Actions instead · autopilot/2026-12-02 (PR #2) · tests: pass (21/21 core JVM, CI) · skills: engineering:testing-strategy · next: task 2 · blockers: none new; full app build not yet in CI, so left as a PR instead of pushing to main
