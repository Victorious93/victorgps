# CLAUDE.md — VictorGPS

Notes for AI coding agents working in this repository. The README's **Layout** table is the code map,
[docs/MANUAL.md](docs/MANUAL.md) is the user guide, [keystore/README.md](keystore/README.md) covers signing and
[ROADMAP.md](ROADMAP.md) lists what to build next.

## What this app is

A transparent mock-location tool for testing Android apps. Package id `com.victorious.gps`, Kotlin, Jetpack Compose,
Hilt, Room, osmdroid (OpenStreetMap tiles), `minSdk 26`. The owner picks a point; a foreground service pushes it
about once a second through `LocationManager` test providers (`gps`, `network`) and, when Play services is present,
`FusedLocationProviderClient.setMockMode`.

## Hard rules

1. **Transparent, not stealthy.** Do not add anything that hides the mock from apps: no hooking
   `Location.isMock()`, no Play Integrity workarounds, no hiding the app from the "mock location app" setting, no
   root-based spoofing. The README promises the app "makes no attempt to hide itself"; keep that true.
2. **Lawful testing only.** Keep the first-launch disclaimer. Do not add features aimed at games, check-ins,
   delivery or ride apps, dating apps, or anything that deceives a service or a person.
3. **Mock location is system-wide.** Never describe profiles as per-app spoofing. Every app, including maps and
   emergency features, sees the active mock; UI text must keep saying so.
4. **Always stoppable.** The foreground notification keeps its Stop action, and `MockLocationController.stop()`
   must disable and remove every test provider and turn fused mock mode off.
5. Map tiles come from OpenStreetMap: keep the `VictorGPS/<version> (<package>)` user agent and the on-disk tile
   cache, as OSM's tile policy asks.
6. `keystore/victorgps-debug.jks` is a committed **debug-only** key. Release keys come only from the
   `VG_RELEASE_*` CI secrets and are never committed.
7. No releases, tags or deploys without the owner's say-so. Publishing a release triggers `fdroid-ping.yml`, which
   asks fleet-fdroid to rebuild its index.

## Build and test

```sh
./gradlew :app:lintDebug :app:testDebugUnitTest :app:assembleDebug   # JDK 17, Android SDK 34
```

CI (`.github/workflows/ci.yml`) runs exactly that and uploads the debug APK. Unit tests cover coordinate
validation and profile storage; put new logic in `domain/` or `data/` so it can be tested the same way.

---
*Victorious Framework*
