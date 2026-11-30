# User Guide, Build Instructions & FAQ — Screen Off Play (SofP v1.3.0)

## User Guide

### Mode 1: Dark Screen (Works on Android 8.0+ without Accessibility)
1. Open **Screen Off Play**.
2. Tap **Start Dark Screen** (or set **Quick Settings Tile Default Mode** to **Mode 1: Dark Screen** and tap the **Screen Off** Quick Settings tile).
3. The screen dims to pure black (`#000000`) at minimum window brightness while staying awake.
4. **Double-tap** anywhere or press **Back** (or single-click with TalkBack active) to exit immediately and restore your previous window brightness and timeout behavior. Switching apps or pressing Power also restores brightness immediately.

### Mode 2: Native Screen Off / Lock (Android 9+ / API 28+)
1. Open **Screen Off Play**, review the privacy and payment-safety disclosure, and tap **Open Accessibility Settings**.
2. Manually enable **Screen Off Play** under Accessibility Services.
   - *Android 13+ Sideload Note*: If Android disables the toggle under "Restricted Settings", open **Settings → Apps → Screen Off Play → ⋮ → Allow restricted settings**, then return to Accessibility Settings.
3. Add the **Screen Off** tile to Quick Settings and ensure the tile default mode is set to **Mode 2: Screen Lock**.
4. Start playback in your background-capable media app, then tap **Screen Off** in Quick Settings (or **Lock Screen Now** in the app). Quick Settings ignores accidental rapid double-taps within `750 ms`.
5. Wake the device anytime; the bounded 2-hour partial CPU wake lock releases automatically on screen-on.

## Upgrade & Installation Notes

- **Upgrading from v1.1.0 or v1.2.0**: v1.3.0 (`versionCode 4`) keeps the same `com.minimal.screenoff` application ID, automatically removes the deprecated `SYSTEM_ALERT_WINDOW` permission, and defaults the Quick Settings tile to Mode 2 on API 28+ or Mode 1 on API 26–27. Install the release-signed APK directly over prior versions signed with the same release key.
- **Debugging / Sideload Builds**: Never mix debug-signed APKs with production release-signed installs.

## Troubleshooting

- **Mode 2 disabled ("Android 9+ required")**: Your device runs Android 8.0 or 8.1 (API 26–27). Use **Mode 1: Dark Screen**, which works on API 26+.
- **"Reconnect Needed" in Mode 2**: Toggle **Screen Off Play** off and back on in Accessibility Settings if Android unbound the service.
- **Audio pauses in Mode 1 or Mode 2**: Screen Off Play does not bypass media-app background playback restrictions.
- **Payment or banking apps**: Screen Off Play has no overlay permission and zero screen-inspection access, so Google Pay, PhonePe, Paytm, BHIM UPI, and banking apps operate normally without interference.

## Build Instructions

- Prerequisites: JDK 17+ (CI uses JDK 21), Android SDK Platform 34 (`compileSdk 34`, `minSdk 26`, `targetSdk 34`), AGP 9.1.1, Gradle 9.3.1.
- Lint: `gradle lint`
- Unit & Robolectric tests: `gradle test` (or `gradle :app:testDebugUnitTest`)
- Debug APK: `gradle assembleDebug`
- Unsigned Release Validation APK: `gradle assembleRelease`
