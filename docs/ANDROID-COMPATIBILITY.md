# Android Compatibility & Payment App Safety — Screen Off Play (SofP v1.3.0)

## 1. Declared SDK Matrix

| Property | Value | Notes |
|---|---|---|
| `minSdk` | 26 (Android 8.0 Oreo) | Full Mode 1 (Dark Screen) support; Mode 2 displays API 28+ notice |
| `targetSdk` | 34 (Android 14) | Compliant with API 33/34 `RECEIVER_NOT_EXPORTED` and API 34 `PendingIntent` tile launches |
| `compileSdk` | 34 (Android 14) | Built with JDK 17 bytecode compatibility |

## 2. Mode Compatibility by Android Version

| Android Version | Mode 1: Dark Screen | Mode 2: Native Screen Off / Lock | Quick Settings Tile Default |
|---|---|---|---|
| Android 8.0–8.1 (API 26–27) | Supported (`FLAG_KEEP_SCREEN_ON`, legacy immersive bars) | Disabled with explicit API 28+ notice | Defaults to Mode 1 (`DarkScreenActivity`) |
| Android 9 (API 28) | Supported (+ short-edges cutout mode) | Supported (`GLOBAL_ACTION_LOCK_SCREEN`) | Defaults to Mode 2 (`NATIVE_LOCK`) |
| Android 10–12L (API 29–32) | Supported | Supported (+ tile subtitles on API 29+) | Selectable Mode 1 or Mode 2 |
| Android 13 (API 33) | Supported | Supported (`RECEIVER_NOT_EXPORTED`) | Selectable Mode 1 or Mode 2 |
| Android 14+ (API 34+) | Supported (`WindowInsetsController` immersive mode) | Supported (`PendingIntent` tile launch) | Selectable Mode 1 or Mode 2 |

## 3. Payment & Banking Application Compatibility

Screen Off Play is architected to never conflict with **Google Pay**, **PhonePe**, **Paytm**, **BHIM UPI**, banking apps, emergency calls, or system authentication dialogs:

- **No `SYSTEM_ALERT_WINDOW`**: Cannot draw overlays over UPI PIN pads, payment confirmation sheets, or Play Protect / security dialogs.
- **No Accessibility Window/Event Access**: `canRetrieveWindowContent="false"`, zero `accessibilityEventTypes`, zero `packageNames`, and `onAccessibilityEvent` is an empty no-op.
- **No Gesture/Click Automation**: `canPerformGestures` is omitted; SofP cannot tap buttons or automate UI inside any app.
- **No Package Querying or Network Access**: `QUERY_ALL_PACKAGES` and `INTERNET` are not declared.

## 4. Known Platform & OEM Limitations

1. **Mode 1 Display Power**: Keeps the display panel powered at minimum window brightness inside `DarkScreenActivity`; does not turn off the hardware panel or cover third-party video apps.
2. **Mode 2 Background Media Playback**: Holding a `PARTIAL_WAKE_LOCK` keeps the CPU awake up to 2 hours, but does not override media apps that pause playback when the screen locks.
3. **Android 13+ Sideload Restricted Settings**: Sideloaded APKs require enabling "Allow restricted settings" in App Info before Android allows toggling Accessibility for Mode 2 (Mode 1 works without it).
