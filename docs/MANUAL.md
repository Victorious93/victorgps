# VictorGPS manual

> Lawful personal and testing use only. Don't use VictorGPS to defraud, cheat, or deceive any app,
> service, employer, or person, to falsify check-ins, deliveries, attendance, or location-based payments,
> or to interfere with emergency services.

## 1. First launch

1. **Disclaimer.** Read it, tick the box, and tap **Accept**. **Exit** closes the app. It's shown once.
2. **Setup.**
   - Enable Developer options: *Settings > About phone >* tap **Build number** 7 times.
   - Tap **Open Developer settings**, find **Select mock location app**, and choose **VictorGPS**.
   - Tap **Grant location & notification permission**. Location is required on Android 14+ to run the
     location foreground service. The notification permission shows the ongoing "Stop" notification.
   - Return to the app. The status line turns to "✓ VictorGPS is the selected mock location app". Tap **Continue**.

You can reopen setup from **Help > Show setup again**.

## 2. Setting a location

On the **Map** tab:
- **Tap the map** to drop the pin, or
- type **Latitude** / **Longitude** (−90…90, −180…180; a comma decimal like `48,85` is accepted), or
- type `lat, lng` into **Search** (for example `40.7128, -74.0060`, `40.7128 -74.0060` or `(40.7128,-74.0060)`) and tap **Go**.

Tap **Start mocking**. A notification "VictorGPS mock location active" appears and the fix is re-sent
about once a second to the `gps` and `network` test providers, and to the fused provider if Google Play services is present.

While a mock runs, a red banner at the top of the app says "Mock location ON for all apps", with the
coordinates and, if a timer is set, the minutes left.

**Stop** from the notification action or the **Stop** button in that banner. Stopping removes the
test providers and turns fused mock mode off, so real location comes back.

**Auto-stop.** Tap **Auto-stop** on the Map tab to cycle Off, 15, 30 and 60 minutes. The choice is kept and
applies to mocks you start afterwards (a running mock keeps the timer it started with). When the time is up the
mock stops by itself, exactly as if you had tapped Stop, and the notification shows the stop time while it runs.

## 3. Profiles

- **Save profile** on the Map tab stores the current point with a name, accuracy (meters), and an optional
  **target app package** (for example `com.example.app`). Names are unique, case-insensitive.
- On the **Profiles** tab, **Use** starts mocking that profile. **Use + open app** also launches the tagged app.
  Tap a card to edit it. **Delete** removes it.
- **Export** saves every profile to a JSON file wherever you pick in the system file picker (for example
  Downloads or a cloud folder you choose). **Import** reads such a file back, on this phone or another one.
  Imported profiles are added; one whose name is already used is skipped, not overwritten, and one with bad
  values is counted as invalid. A message says how many of each there were. Nothing is uploaded by the app.
- **Route** (needs two saved profiles) moves the mock between profiles, for testing apps that track movement.
  Tap the profiles in the order to visit them (up to 20), set a speed between 1 and 200 km/h, and tap
  **Start route**. The dialog shows the distance and roughly how long it takes. The mock travels in straight
  lines from point to point, reporting speed and heading, then stays on the last point until you tap Stop or
  the auto-stop timer ends it. The banner shows which point it is heading to. Like any mock, a route applies to
  every app.

### About "per-app" profiles

Android's mock location without root is **system-wide**: there is exactly one mock location app, and every
app sees its location. The target-app tag is only a label and launch shortcut. It does **not** limit the fake
location to that app. While mocking, *all* apps, including navigation and emergency features, see the fake location.

## 4. Troubleshooting

| Symptom | Fix |
|---|---|
| "Select VictorGPS as the mock location app" | Developer options > Select mock location app > VictorGPS |
| "Grant location permission first" | Grant location in app settings (Android 14+ requirement) |
| Some apps still show the real location | They may read the fused provider without Play services mock mode, cache old fixes, or reject mock locations. Try toggling Wi-Fi/location or restarting the app. |
| Map tiles blank | Needs internet for OpenStreetMap tiles. Coordinates can still be typed. |
| An app refuses to work | Many apps detect mock locations on purpose. That's expected. Don't try to circumvent it. |

## 5. Privacy

Profiles stay in a local Room database and are excluded from backup. The only network traffic is
map tile downloads from OpenStreetMap's tile servers.
