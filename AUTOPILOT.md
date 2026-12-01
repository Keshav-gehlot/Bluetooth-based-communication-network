# AUTOPILOT — MeshChat
## Queue
- [x] 1. Mesh routing hardening: reject replayed packets by timestamp (not only by remembered ID), bound the dedup cache, stop forwarding packets that would exceed the hop limit; fix the test FakeTransport (missing peersFlow); add tests for duplicates, replay, hop limits, a route loop and a partition/reconnect; add CI for core JVM tests.
- [ ] 2. Make the core JVM tests green in CI (fix anything the first CI run reports) and add a CI badge to the README.
- [ ] 3. Rate-limit/IDS tests on a multi-node network: per-sender quarantine must not block forwarding of other senders' packets.
- [ ] 4. Targeted (DM) packets: stop emitting packets addressed to another node to this node's receivedPackets; forward them only. Tests.
- [ ] 5. Wi-Fi hub direction, step 1: a NetworkSelector abstraction in domain (list nearby networks, choose one, persisted preference) with a fake implementation and tests; no Android code yet.
- [ ] 6. Wi-Fi hub direction, step 2: Android implementation of NetworkSelector (WifiManager / WifiNetworkSpecifier) behind the abstraction; settings screen to see and choose networks.
- [ ] 7. Link all devices through the chosen Wi-Fi hub with Nearby Bluetooth as fallback (DualTransportManager), with reconnection tests on fakes.
- [ ] 8. Reconnection tests: a peer drops and returns; queued messages are delivered once, in order.
- [ ] 9. BLOCKED: needs Keshav – multi-phone field test of the Wi-Fi hub and fallback (needs physical devices) — validates tasks 6–8.
## Run log
- 2026-12-02 (IST) · app · Mesh routing hardening + tests + CI (task 1). Could not run Gradle here (Android SDK and Gradle distribution unreachable from the build environment), so pushed to a branch and let CI verify · autopilot/2026-12-02 · tests: not run locally (CI pending) · skills: engineering:testing-strategy · next: task 2 · blockers: none new
