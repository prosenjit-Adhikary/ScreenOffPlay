# Public Release Readiness and Compatibility — Screen Off Play (SofP v1.3.0)

## Project status

> [!IMPORTANT]
> Screen Off Play v1.3.0 (`versionCode 4`) is **complete and locally verified** on all source, regression test, lint, security-audit, and APK compilation gates inside the build sandbox. However, **this release is NOT certified as production-ready** until the remaining external gates (`GitHub push + CI`, `16-point physical-device & UPI/payment-app testing`, and `maintainer release signing`) pass.

Screen Off Play v1.3.0 provides two clearly separated operating modes with **zero external runtime dependencies** (`0 KB` third-party runtime overhead):

1. **Mode 1: Dark Screen (`DarkScreenActivity`, API 26+)**: Non-exported, `singleTask` fullscreen pure-black (`#000000`) Activity at minimum window brightness (`0.0f`) with `FLAG_KEEP_SCREEN_ON`, automatic prior-brightness & wake-flag restoration (`onPause` / `onDestroy` / Back / process recreation), `GestureDetector` double-tap exit with movement-slop filtering, TalkBack single-click exit (`performClick()`), and Back navigation (`OnBackInvokedCallback` on API 33+).
2. **Mode 2: Native Screen Off / Lock (`ScreenOffAccessibilityService` + `WakeLockCoordinator`, API 28+)**: Explicit user-enabled `AccessibilityService` (`GLOBAL_ACTION_LOCK_SCREEN`, synchronized lock guard) paired with a bounded 2-hour `PowerManager.PARTIAL_WAKE_LOCK`.

The v1.2.0 `SYSTEM_ALERT_WINDOW` display overlay (`OverlayController.java`) has been completely removed.

## Current declared Android range

- App version: `1.3.0` (`versionCode 4`)
- Application ID: `com.minimal.screenoff`
- Minimum Android version: Android 8.0 (`minSdk 26`) — installs cleanly, supports Mode 1 Dark Screen on API 26+, and disables Mode 2 with an explicit API 28+ compatibility notice on Android 8.0–8.1
- Mode 2 Native Screen Lock requirement: Android 9 (`API 28+`)
- Compile SDK / Target SDK: Android 14 (`API 34`), with documented forward-compatibility guards for Android 15 (`API 35`) and Android 16 (`API 36`)
- Java bytecode target: `17` (built with AGP `9.1.1` and Gradle `9.3.1`)
- External runtime dependencies: **none** (`0 KB` runtime library overhead; `junit:4.13.2` and `org.robolectric:4.12.2` are `testImplementation` only)

## Release gate verification matrix

| Release Gate | Classification | Verified Details |
|---|---|---|
| Mode 1 Dark Screen hardening & brightness/lifecycle safety | `PASS` | Saves & restores `screenBrightness`, clears `FLAG_KEEP_SCREEN_ON` in `onPause`/`onDestroy`/`finish`, `singleTask`, `GestureDetector` slop + TalkBack `performClick()` + API 33+ `OnBackInvokedCallback` |
| Mode 2 Accessibility lock & bounded 2h `PARTIAL_WAKE_LOCK` | `PASS` | Explicit opt-in detection, `LOCK_GUARD` sync, `isHeld()` post-check, rollback on failure/exception, `RECEIVER_NOT_EXPORTED` `ACTION_SCREEN_ON` cleanup |
| Quick Settings tile debounce & persistence | `PASS` | `750 ms` rapid-tap cooldown, persisted `TileModePreferences`, `PendingIntent` (`FLAG_IMMUTABLE`) on API 34+, `STATE_UNAVAILABLE` on API 26–27 |
| Unit & Robolectric test suite (`gradle test`) | `PASS` | **35 / 35** tests passed across **8** suites (`0` failures, `0` skipped, `0` errors) |
| Android Lint (`gradle lint`) | `PASS` | **0** errors, **4** informational/SDK-version advisories (`OldTargetApi`, `GradleDependency`, `NewerVersionAvailable`, `ObsoleteSdkInt`); 0 code/manifest/accessibility warnings |
| Static security, manifest & payment-app non-interference audit | `PASS` | Only `WAKE_LOCK` declared; zero `SYSTEM_ALERT_WINDOW`, `INTERNET`, `BIND_DEVICE_ADMIN`, `QUERY_ALL_PACKAGES`; `canRetrieveWindowContent="false"`; `allowBackup="false"` & `fullBackupContent="false"` |
| Debug APK build (`gradle assembleDebug`) | `PASS` | `app/build/outputs/apk/debug/app-debug.apk` (`898,897` bytes, SHA-256 `2c0822b03fba2a71e7ed2bd067e4e4507ad7373a051dc2bd30bac596a0e8f6b3`, debug keystore verified) |
| Unsigned Release APK build (`gradle assembleRelease`) | `PASS` | `app/build/outputs/apk/release/app-release-unsigned.apk` (`42,602` bytes, SHA-256 `1bbfca1d0204ec878a6edfbc6be140d376ddfee15683b2e050962a050962a0...` -> `1bbfca1d0204ec878a6edfbc6be140d376ddfee15683b2e050962a0dd3c146f2`) |
| GitHub push & exact-head GitHub Actions CI run | `BLOCKED` | Sandbox is an imported snapshot without `.git` history or GitHub write credentials |
| Production release APK signature & `v1.3.0` tag publication | `BLOCKED` | Requires maintainer keystore secrets in GitHub Actions and owner approval |
| 16-point physical-device & UPI/banking app matrix | `NOT TESTED` | No physical Android devices or ADB emulator access in cloud sandbox (`docs/DEVICE-TEST-MATRIX.md`) |

## Release signing

Public users must receive an APK signed with the maintainer's long-term release keystore configured in `.github/workflows/release.yml`:

- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_STORE_PASSWORD`
- `ANDROID_KEY_ALIAS`
- `ANDROID_KEY_PASSWORD`

Never commit keystores or passwords into source control, workflow logs, or documentation. Unsigned APKs (`app-release-unsigned.apk`) are for build validation only.

## Functional limitations

- **Mode 1 (Dark Screen)** dims only Screen Off Play's own fullscreen Activity window to `#000000` at minimum brightness while keeping the screen powered; it does not physically turn off the panel and does not draw over other apps.
- **Mode 2 (Native Screen Lock)** requires Android 9 (`API 28`)+ to perform `GLOBAL_ACTION_LOCK_SCREEN`.
- `PARTIAL_WAKE_LOCK` in Mode 2 is bounded to 2 hours max and does not force background playback in media apps that pause when the screen locks.
- OEM power managers and Android 13+ sideload "Restricted Settings" may require user opt-in adjustments on specific devices.
