# Android Compatibility & Payment App Safety — Screen Off Play (SofP v1.3.0)

## 1. Declared SDK Matrix

| Property | Value | Notes |
|---|---|---|
| `minSdk` | 26 (Android 8.0 Oreo) | Full Mode 1 (Dark Screen) support; Mode 2 displays API 28+ notice |
| `targetSdk` | 34 (Android 14) | Tested against Android 8.0–14 Robolectric behaviors with forward compatibility guards for Android 15–16 |
| `compileSdk` | 34 (Android 14) | Built with JDK 17 bytecode compatibility |

## 2. Mode Compatibility by Android Version (Android 8.0 through Android 16)

| Android Version | Mode 1: Dark Screen (`API 26+`) | Mode 2: Native Screen Off / Lock (`API 28+`) | Quick Settings Tile & Platform Notes |
|---|---|---|---|
| **Android 8.0 (API 26)** | Supported (`FLAG_KEEP_SCREEN_ON`, legacy immersive bars, `fullBackupContent="false"`) | Disabled with explicit API 28+ notice & `STATE_UNAVAILABLE` | Tile defaults to Mode 1 (`DarkScreenActivity`); `minSdk 26` supported |
| **Android 8.1 (API 27)** | Supported (verified via Robolectric `@Config(sdk = {27})`) | Disabled with explicit API 28+ notice | Tile defaults to Mode 1 (`DarkScreenActivity`) |
| **Android 9 (API 28)** | Supported (+ `LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES`) | Supported (`GLOBAL_ACTION_LOCK_SCREEN`) | Tile defaults to Mode 2 (`NATIVE_LOCK`) |
| **Android 10 (API 29)** | Supported | Supported (+ Quick Settings tile subtitles via `Tile.setSubtitle`) | Gesture navigation works alongside immersive bars |
| **Android 11 (API 30)** | Supported (`WindowInsetsController` immersive mode + cutout insets) | Supported | Legacy backup disabled (`fullBackupContent="false"`) |
| **Android 12 / 12L (API 31–32)** | Supported (`dataExtractionRules` + `fullBackupContent` disabled) | Supported | Restricted foreground-service rules respected (no foreground service used) |
| **Android 13 (API 33)** | Supported (`OnBackInvokedCallback` predictive back registered/unregistered) | Supported (`RECEIVER_NOT_EXPORTED` `ACTION_SCREEN_ON` receiver) | Sideloaded APKs require "Allow restricted settings" in App Info before toggling Accessibility |
| **Android 14 (API 34)** | Supported (`singleTask` + brightness save/restore verified via Robolectric `@Config(sdk = {34})`) | Supported (`PendingIntent` `FLAG_IMMUTABLE` tile launch, non-exported receiver) | Matches `compileSdk 34` / `targetSdk 34` |
| **Android 15 (API 35)** | Forward-compatible (`WindowInsets` + `OnBackInvokedCallback` already handled cleanly; physical hardware `NOT TESTED`) | Forward-compatible (uses explicit user Accessibility opt-in + `PendingIntent` tile API; physical hardware `NOT TESTED`) | Strict edge-to-edge and `PendingIntent` launch guards already respected |
| **Android 16 (API 36)** | Forward-compatible (standard `Activity` + non-exported manifest; physical hardware `NOT TESTED`) | Forward-compatible (standard `AccessibilityService` APIs; physical hardware `NOT TESTED`) | No deprecated overlay permissions or restricted background starts |

## 3. Payment & Banking Application Compatibility

Screen Off Play is architected to never conflict with **Google Pay**, **PhonePe**, **Paytm**, **BHIM UPI**, banking apps, emergency calls, or system authentication dialogs:

- **No `SYSTEM_ALERT_WINDOW`**: Cannot draw overlays over UPI PIN pads, payment confirmation sheets, or Play Protect / security dialogs.
- **No Accessibility Window/Event Access**: `canRetrieveWindowContent="false"`, zero `accessibilityEventTypes`, zero `packageNames`, and `onAccessibilityEvent` is an empty no-op.
- **No Gesture/Click Automation**: `canPerformGestures` is omitted; SofP cannot tap buttons or automate UI inside any app.
- **No Package Querying or Network Access**: `QUERY_ALL_PACKAGES` and `INTERNET` are not declared.
- **Immediate Background Yield**: `DarkScreenActivity.onPause()` immediately drops `FLAG_KEEP_SCREEN_ON` and restores prior brightness when switching to any payment app or system dialog.

> Note: Static code/manifest compliance is verified via automated tests; physical-device testing across Google Pay, PhonePe, Paytm, BHIM UPI, and banking apps remains `NOT TESTED` until executed by the owner.

## 4. Known Platform & OEM Limitations

1. **Mode 1 Display Power**: Keeps the display panel powered at minimum window brightness inside `DarkScreenActivity`; does not turn off the hardware panel or cover third-party video apps.
2. **Mode 2 Background Media Playback**: Holding a `PARTIAL_WAKE_LOCK` keeps the CPU awake up to 2 hours, but does not override media apps that pause playback when the screen locks.
3. **Android 13+ Sideload Restricted Settings**: Sideloaded APKs require enabling "Allow restricted settings" in App Info before Android allows toggling Accessibility for Mode 2 (Mode 1 works without it).
