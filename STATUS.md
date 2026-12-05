# Project status

Target: Android 8 (API 26) phone · ESP32 + 8-channel relay (1 fan + 7 lights) · BLE, no pairing.
Current builds:
- **Android app `1.0.0-beta.1`** (versionCode 2) — `releases/homecontroller-v1.0.0-beta.1-debug.apk`, package `com.homecontroller.app`.
- **Firmware `v2.2-rules`** — ESP32 NimBLE peripheral (`firmware/src/main.cpp`), OTA partition table.

Update this file as items move between sections.

## Completed

### Firmware (ESP32, NimBLE)
- [x] 8-channel relay control over BLE (`01 <ch> <00/01>`), CH0 = fan, CH1–7 = lights.
- [x] State notifications (`A4` on subscribe, `A5` on manual switch change).
- [x] NVS persistence: relay states and fan level saved on every change, restored at boot.
- [x] Physical SPST toggle switches per channel (pull-up, 40 ms debounce), last change wins.
- [x] Power-restore mode (`03`/`04`, `A6`): last state vs. all-off; switches still win at boot.
- [x] Atomberg-style fan speed cycling (`0A`/`0B`, `AE`/`AF`): 1 s OFF pulse, 2.5 s spacing,
      8 s warm-up from standstill; queued mid-cycle requests.
- [x] Off-timers (`05`, `A7` echo, fire → `A5`) and wall-clock sync (`06`).
- [x] Time rules (`0C`/`0D`/`10`, `B0` list; 8 rules, days bitmask) and clock query (`0E`, `B2`).
- [x] BLE OTA update (`07`/`08`/`09`, `A8`/`A9`/`AA`/`AB`/`AC`/`AD`) with CRC-32 verify.

### Android app (Kotlin + Jetpack Compose)
- [x] Auto-connect on launch, silent auto-reconnect (8 attempts, 2 s apart).
- [x] Fan dial card (1–5 + Boost) with haptics, busy ring, queued speed changes.
- [x] Light 1–7 tiles, Refresh, Disconnect; animated connection background, dark/light theme.
- [x] Settings: Power Restore mode, channel rename + icon catalog, time rules editor,
      clock sync, firmware update (in-app OTA picker).
- [x] Home-screen widget (`RelaysWidgetProvider`) backed by the process-wide `RelayHolder`
      / foreground `RelayService` single-GATT owner.
- [x] **Voice control via App Actions** — `res/xml/shortcuts.xml` custom intents
      (`CONTROL_DEVICE`, `SET_FAN_SPEED`) + two static shortcuts, parsed by `VoiceCommands`
      and queued in `RelayHolder` until BLE is ready. Handles "light 3"/"light three",
      "all lights", "fan", speeds 1–6 / boost / max.

### Release infrastructure
- [x] Versioning in `android/app/build.gradle.kts` (`versionCode` / `versionName`).
- [x] Versioned debug APKs archived and committed under `releases/` (`.gitignore` keeps
      `!releases/*.apk`).

## Pending / in progress

- [ ] **Verify voice control on a device** — confirm both `adb`-sideloaded shortcuts and
      Assistant routing work; note App Actions speech triggering requires the app to be
      registered in Play Console (Internal Testing draft). Custom intents are **en-US only**.
- [ ] Adaptive app icon / logo — replace `android/app/src/main/res/drawable/ic_launcher_foreground.xml`
      (432×432 px, symbol inside the center 264 px safe zone).
- [ ] Clean up stale `android/local.properties` `sdk.dir` (points at a non-existent SDK;
      build works via `ANDROID_HOME`).

## Backlog

### High value
- [ ] Multi-controller support — scan for several ESP32s (one per room), pick a device,
      remember per-device names + state.
- [ ] Scenes — one-tap presets ("Movie", "Good night") = set a group of relays.
- [ ] Relay usage history — on-times/event log stored in NVS, shown with a small chart.

### Nice to have
- [ ] Optional app PIN lock — keep BLE open (multi-phone) but protect the phone app.
- [ ] ESP-NOW sensor nodes — motion/temperature nodes trigger relays (lights on, fan auto).
- [ ] Web UI via ESP32 SoftAP — captive-portal HTML to control relays without the app.
- [ ] Diagnostic screen — RSSI, connection params, packet counters, last NVS writes.
- [ ] Localization — move user-facing strings to `res/values-*`.
- [ ] Co-installable diagnostics build type (`applicationIdSuffix`, e.g. `.diag`).

## History

- `1.0.0-beta.1` — versioning + tracked `releases/` APKs; voice control via App Actions.
- `2f0e94d` — power-restore mode (NVS, boot apply).
- Settings screen, animated theme, timers, channels — verified E2E against the live board.
- `v2.2-rules` — time rules + clock sync; OTA partition table.
