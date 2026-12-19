# Roadmap — VictorGPS

The core is built: map and coordinate entry, system-wide mock through test providers and fused mock mode, a
foreground service with Stop, Room profiles with quick switching, disclaimer and onboarding. CI is green.

## G1 — Prove it on a phone

- [ ] Install the CI debug APK on a real device and run the MANUAL end to end, on Android 13 and 14+ if possible
      (Android 14 needs location permission before the location foreground service can start).
- [ ] Confirm Stop leaves no test provider behind (the real location returns in Maps).

## G2 — Safety and comfort

- [x] Optional auto-stop timer (Off, 15, 30 or 60 minutes) so a forgotten mock does not keep faking the
      location system-wide. (`domain/AutoStop`, Dec 17)
- [x] A clear banner while mocking is active, in addition to the notification. (Dec 17)
- [x] Address and place search through the phone's own `android.location.Geocoder` (no extra service or key;
      unavailable on phones without a geocoder, which keep coordinate search). (`domain/PlaceSearch`, Dec 19)

## G3 — Testing helpers

- [x] Simple routes: move between saved points at a set speed, for testing apps that track movement.
      (`domain/Route`, straight segments, holds the last point; Dec 17)
- [x] Import and export profiles as JSON. (`data/ProfileTransfer`, Dec 17)

## G4 — Release

- [ ] Release signing from the `VG_RELEASE_*` CI secrets, then a first GitHub Release (which pings fleet-fdroid).
      Needs the owner's say-so.

---
*Victorious Framework*
