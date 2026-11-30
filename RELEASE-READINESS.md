# Public Release Readiness and Compatibility — Screen Off Play (SofP v1.3.0)

## Project status

Screen Off Play v1.3.0 (`versionCode 4`) delivers two clearly separated operating modes with **zero external runtime dependencies** (`0 KB` third-party runtime overhead):

1. **Mode 1: Dark Screen (`DarkScreenActivity`, API 26+)**: Non-exported fullscreen pure-black (`#000000`) Activity at minimum window brightness (`0.0f`) with `FLAG_KEEP_SCREEN_ON`, immersive system bars, and double-tap (`<= 400 ms`) or Back-press exit. Requires no overlay or Accessibility permissions.
2. **Mode 2: Native Screen Off / Lock (`ScreenOffAccessibilityService` + `WakeLockCoordinator`, API 28+)**: Explicit user-enabled `AccessibilityService` (`GLOBAL_ACTION_LOCK_SCREEN`) paired with a bounded 2-hour `PowerManager.PARTIAL_WAKE_LOCK`.

The v1.2.0 `SYSTEM_ALERT_WINDOW` display overlay (`OverlayController.java`) has been completely removed.

This project is not certified as compatible with every Android device until real-device and payment-application tests are executed and recorded. Device makers customize Accessibility binding, Quick Settings, power management, and lock-screen behavior.

## Current declared Android range

- App version: `1.3.0` (`versionCode 4`)
- Minimum Android version: Android 8.0 (`minSdk 26`) — installs cleanly, supports Mode 1 Dark Screen on API 26+, and presents an explicit API 28+ compatibility notice disabling Mode 2 on Android 8.0–8.1
- Mode 2 Native Screen Lock requirement: Android 9 (`API 28+`)
- Compile SDK: Android 14 (`API 34`)
- Target SDK: Android 14 (`API 34`)
- Java bytecode target: `17` (built with AGP `9.1.1` and Gradle `9.3.1`)
- External runtime dependencies: **none** (`0 KB` runtime library overhead; `junit:4.13.2` and `org.robolectric:4.12.2` are `testImplementation` only)

## v1.3.0 implementation and verification status

- [x] Remove `SYSTEM_ALERT_WINDOW` overlay (`OverlayController.java`) completely.
- [x] Implement **Mode 1 (`DarkScreenActivity`)**: Non-exported `#000000` fullscreen Activity with `FLAG_KEEP_SCREEN_ON`, `screenBrightness = 0.0f`, cutout support, double-tap (`<= 400 ms`) / Back exit, no overlay permission, and no `PARTIAL_WAKE_LOCK`.
- [x] Implement **Mode 2 (`ScreenOffAccessibilityService` + `WakeLockCoordinator`)**: Privacy-minimal `AccessibilityService` (`GLOBAL_ACTION_LOCK_SCREEN` on API 28+) with 2-hour (`7,200,000 ms`) hard cap on `PARTIAL_WAKE_LOCK`, `setReferenceCounted(false)`, dynamic `ACTION_SCREEN_ON` receiver (`RECEIVER_NOT_EXPORTED` on API 33+), and idempotent release on screen-on, lock failure/exception, manual release, and service `onInterrupt` / `onUnbind` / `onDestroy`.
- [x] Implement **Selectable Quick Settings Tile (`BlackoutTileService` + `TileModePreferences`)**: User-selectable default mode (`DARK_SCREEN` vs `NATIVE_LOCK`), `STATE_UNAVAILABLE` on API < 28 in `NATIVE_LOCK` mode, `STATE_ACTIVE` while wake lock is held, `STATE_INACTIVE` otherwise, and `PendingIntent` (`FLAG_IMMUTABLE`) on API 34+.
- [x] Upgrade `MainActivity` with polished Day/Night zero-dependency native Views (`values/` + `values-night/`), edge-to-edge cutout insets, `48dp+` touch targets, TalkBack labels, separate Mode 1 and Mode 2 cards, Quick Settings tile mode selector, and payment-safety disclosure.
- [x] **Local automated verification (PASS)**:
  - `gradle test`: **29 / 29** JUnit + Robolectric unit tests passed across **8** test suites (`0` failures, `0` skipped, `0` errors).
  - `gradle lint`: Passed (`0` errors, `7` informational/non-fatal warnings).
  - `gradle assembleDebug`: Passed (`app/build/outputs/apk/debug/app-debug.apk`, `896,781` bytes, SHA-256 `714be8982457f6efe06e35a342a89867e62efe8b719d97d694ffbb72a31f1778`).
  - `gradle assembleRelease`: Passed (`app/build/outputs/apk/release/app-release-unsigned.apk`, `41,246` bytes, SHA-256 `51a47c2a68213cdd434c8ddecac6045abf039f9a5b511b7ccfb22270a4a1e423`, R8 + resource shrinking enabled).
- [ ] **GitHub push & GitHub Actions CI run on final commit SHA (BLOCKED — sandbox limitation)**: Workspace is an imported snapshot without `.git` history or GitHub write credentials; push changes to `prosenjit-Adhikary/ScreenOffPlay` and verify `.github/workflows/build.yml`.
- [ ] **Physical-device & payment-app testing (NOT TESTED)**: Execute all scenarios (Mode 1, Mode 2, Quick Settings tile switching, Google Pay, PhonePe, Paytm, BHIM UPI, banking apps) in [docs/DEVICE-TEST-MATRIX.md](docs/DEVICE-TEST-MATRIX.md) on real hardware.
- [ ] **Production release signing & tag publication (BLOCKED — owner secrets required)**: Configure the four repository Actions secrets and push tag `v1.3.0` (or dispatch `.github/workflows/release.yml`) after device tests pass.

## Release signing

Public users must receive an APK signed with the maintainer's long-term release keystore configured in `.github/workflows/release.yml`:

- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_STORE_PASSWORD`
- `ANDROID_KEY_ALIAS`
- `ANDROID_KEY_PASSWORD`

Never commit keystores or passwords into source control, workflow logs, or documentation. Unsigned APKs (`app-release-unsigned.apk`) are for build validation only.

## Permissions, payment-app safety, and privacy

- Declared: `android.permission.WAKE_LOCK`
- Service protections: `BIND_ACCESSIBILITY_SERVICE` (`ScreenOffAccessibilityService`), `BIND_QUICK_SETTINGS_TILE` (`BlackoutTileService`)
- Explicitly absent: `SYSTEM_ALERT_WINDOW`, `INTERNET`, `BIND_DEVICE_ADMIN`, `QUERY_ALL_PACKAGES`, storage permissions
- Accessibility config: `canRetrieveWindowContent="false"`, zero `accessibilityEventTypes`, zero `packageNames`, `canPerformGestures="false"` (default), `android:allowBackup="false"`, `data_extraction_rules.xml` excluding all domains.
- Payment & sensitive apps: Statically verified (`ManifestAndPrivacyPolicyTest` + source/manifest inspection) not to draw overlays, inspect windows, intercept touches, or automate Google Pay, PhonePe, Paytm, BHIM UPI, banking apps, emergency calls, or biometric prompts. Physical-device confirmation remains `NOT TESTED` pending owner testing.

## Functional limitations

- **Mode 1 (Dark Screen)** dims only Screen Off Play's own fullscreen Activity window to `#000000` at minimum brightness while keeping the screen powered; it does not physically turn off the panel and does not draw over other apps.
- **Mode 2 (Native Screen Lock)** requires Android 9 (`API 28`)+ to perform `GLOBAL_ACTION_LOCK_SCREEN`.
- `PARTIAL_WAKE_LOCK` in Mode 2 is bounded to 2 hours max and does not force background playback in media apps that pause when the screen locks.
- OEM power managers and Android 13+ sideload "Restricted Settings" may require user opt-in adjustments on specific devices.
