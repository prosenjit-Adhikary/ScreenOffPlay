# Screen Off Play

A privacy-minimal Android utility with **two clearly separated operating modes** and **zero external runtime dependencies** (`0 KB` third-party runtime overhead).

## Operating Modes

### Mode 1: Dark Screen (`API 26+`)
- Launches a dedicated pure-black (`#000000`) immersive screen (`DarkScreenActivity`) inside Screen Off Play at minimum window brightness (`0.0f`) with `FLAG_KEEP_SCREEN_ON`.
- **Zero overlay or Accessibility permission required**: Never uses `SYSTEM_ALERT_WINDOW` and never draws over other apps.
- **Immediate exit**: Double-tap anywhere or press Back to exit and restore normal brightness.
- **Limitation**: Keeps the display panel powered inside this app; it does **not** physically turn off the hardware panel.

### Mode 2: Native Screen Off / Lock (`API 28+`)
- Invokes Android's standard `AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN` on Android 9 (`API 28`)+ when explicitly enabled by the user.
- Acquires a bounded `PowerManager.PARTIAL_WAKE_LOCK` capped strictly at **2 hours**, automatically released on `ACTION_SCREEN_ON`, lock failure, manual release, or service `onInterrupt` / `onUnbind` / `onDestroy`.
- On Android 8.0–8.1 (`API 26–27`), Mode 2 is gracefully disabled with an explicit compatibility notice while Mode 1 remains available.

### Quick Settings Tile (`Screen Off`)
- Choose inside the app whether tapping the **Screen Off** Quick Settings tile triggers **Mode 1: Dark Screen** or **Mode 2: Screen Lock**.

## Payment App Compatibility & Privacy

Screen Off Play **never** blocks, overlays, reads, or interferes with **Google Pay**, **PhonePe**, **Paytm**, **BHIM UPI**, banking apps, emergency calls, or biometric/PIN prompts:
- **No `SYSTEM_ALERT_WINDOW`** (removed completely).
- **Zero screen inspection**: `canRetrieveWindowContent="false"`, zero `accessibilityEventTypes`, empty `onAccessibilityEvent`, no `packageNames`, and no gesture automation.
- **No `INTERNET` permission** and `android:allowBackup="false"` with explicit `data_extraction_rules.xml`.

## Build & Verify

Requirements: JDK 17+ (CI uses JDK 21), Android SDK Platform 34 (`compileSdk 34`, `minSdk 26`, `targetSdk 34`), AGP 9.1.1, Gradle 9.3.1.

- Run Android Lint: `gradle lint`
- Run unit & Robolectric tests: `gradle test` (or `gradle :app:testDebugUnitTest`)
- Build debug APK: `gradle assembleDebug` → `app/build/outputs/apk/debug/app-debug.apk`
- Build unsigned release APK: `gradle assembleRelease` → `app/build/outputs/apk/release/app-release-unsigned.apk`

## Documentation

- [Release Readiness & Status](RELEASE-READINESS.md)
- [Master Architecture](docs/MASTER-ARCHITECTURE.md)
- [Feature Specification](docs/FEATURE-SPECIFICATION.md)
- [Android Compatibility](docs/ANDROID-COMPATIBILITY.md)
- [Security & Privacy Audit](docs/SECURITY-PRIVACY.md)
- [User Guide, Build & FAQ](docs/USER-GUIDE-AND-FAQ.md)
- [Device & Payment App Test Matrix](docs/DEVICE-TEST-MATRIX.md)
- [Development Roadmap](docs/DEVELOPMENT-ROADMAP.md)
- [AI Handover](docs/AI-HANDOVER.md)
- [Final Completion Report](docs/FINAL-COMPLETION-REPORT.md)

Distributed under the [MIT License](LICENSE).
