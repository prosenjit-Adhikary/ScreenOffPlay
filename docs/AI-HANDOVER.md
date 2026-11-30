# AI & Developer Handover — Screen Off Play (SofP v1.3.0)

## 1. Current State Summary

Screen Off Play v1.3.0 (`versionCode 4`) removes the v1.2.0 `SYSTEM_ALERT_WINDOW` blackout overlay (`OverlayController.java`) and delivers two hardened, clearly separated operating modes with zero external runtime dependencies:
- **Mode 1 (`DarkScreenActivity`)**: Non-exported, `singleTask` fullscreen `#000000` in-app Activity (`API 26+`) with `FLAG_KEEP_SCREEN_ON`, `screenBrightness = 0.0f`, prior-brightness save/restore (`onSaveInstanceState`, `onPause`, `finish`, `onDestroy`), `GestureDetector` double-tap slop filtering, TalkBack `performClick()` exit, and API 33+ `OnBackInvokedCallback` + `onBackPressed()`.
- **Mode 2 (`ScreenOffAccessibilityService` + `WakeLockCoordinator`)**: Explicit opt-in `AccessibilityService` (`GLOBAL_ACTION_LOCK_SCREEN` on `API 28+`, `canRetrieveWindowContent="false"`, zero event subscriptions, `LOCK_GUARD` synchronization) paired with a bounded 2-hour `PARTIAL_WAKE_LOCK`.

## 2. Repository & Package Layout

- **Package**: `com.minimal.screenoff`
- **Build Configuration**:
  - Root `build.gradle`: AGP `9.1.1`
  - `gradle.properties`: `android.useAndroidX=true` (required by Robolectric test runner; app APK itself has `0 KB` external runtime dependencies)
  - `app/build.gradle`: `compileSdk 34`, `minSdk 26`, `targetSdk 34`, `versionCode 4`, `versionName "1.3.0"`, Java 17 bytecode, R8 + resource shrinking enabled on release, `testImplementation` limited to `junit:junit:4.13.2` and `org.robolectric:robolectric:4.12.2`.
- **Source Files (`app/src/main/java/com/minimal/screenoff/`)**:
  - `CompatibilityHelper.java`: `MIN_LOCK_API = 28`, exact `ComponentName` parsing of `Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES` + `ACCESSIBILITY_ENABLED == 1`.
  - `TileModePreferences.java`: `SharedPreferences` persistence for `TileMode.DARK_SCREEN` vs `TileMode.NATIVE_LOCK` (API-aware defaults: `NATIVE_LOCK` on API 28+, `DARK_SCREEN` on API 26–27).
  - `ScreenOffStateStore.java`: Thread-safe observable state snapshot (`StatusSnapshot`, `EventCode`, `darkScreenActive`, `wakeLockActive`) synchronizing `MainActivity`, `DarkScreenActivity`, and `BlackoutTileService`.
  - `WakeLockCoordinator.java`: Non-reference-counted `PARTIAL_WAKE_LOCK` clamped to `<= 7,200,000 ms` (2 hours), post-acquire `isHeld()` verification, dynamic `ACTION_SCREEN_ON` receiver (`RECEIVER_NOT_EXPORTED` on API 33+), idempotent `release(reason)`.
  - `ScreenOffAccessibilityService.java`: Privacy-minimal `AccessibilityService` (`onAccessibilityEvent` no-op, `canRetrieveWindowContent="false"`, `LOCK_GUARD` synchronized triggers, rollback on `performGlobalAction` failure/exception, cleanup on `onInterrupt` / `onUnbind` / `onDestroy`).
  - `DarkScreenActivity.java`: Mode 1 non-exported, `singleTask` fullscreen `#000000` Activity with brightness & `FLAG_KEEP_SCREEN_ON` save/restore lifecycle, `DarkScreenSurfaceView` + `GestureDetector` double-tap + TalkBack `performClick()` exit, cutout short edges, immersive bars, and Back handling.
  - `BlackoutTileService.java`: Quick Settings tile enforcing a `750 ms` rapid-tap cooldown, handling `onTileAdded()`, routing clicks cleanly with `CLEAR_TOP | SINGLE_TOP` (`PendingIntent` on API 34+), and reflecting active Mode 1 / Mode 2 / unavailable / setup states.
  - `MainActivity.java`: Responsive `600dp`-capped Day/Night zero-dependency View UI with separate Mode 1 card, Mode 2 status/action card, Quick Settings tile mode selector, API 26–27 banner, and payment/privacy cards.
- **Resources & Manifest**:
  - `AndroidManifest.xml`: `WAKE_LOCK` only (`SYSTEM_ALERT_WINDOW` removed), `allowBackup="false"`, `fullBackupContent="false"`, `DarkScreenActivity` (`exported="false"`, `singleTask`), and system-permission-protected services.
  - `res/xml/accessibility_service_config.xml`: No event types, no `packageNames`, `canRetrieveWindowContent="false"`.
  - `res/xml/data_extraction_rules.xml`: Excludes all cloud-backup and device-transfer domains.
  - `res/values/` & `res/values-night/`: Light and dark palettes (`colors.xml`, `styles.xml`), `strings.xml`, `ids.xml`.
  - `res/drawable/ic_tile_screen_off.xml` & `ic_launcher_monochrome.xml`.
- **Test Suite (`app/src/test/java/com/minimal/screenoff/` — 35 tests across 8 suites)**:
  - `BlackoutTileServiceTest` (7)
  - `CompatibilityHelperTest` (3)
  - `DarkScreenActivityTest` (6)
  - `MainActivityTest` (5)
  - `ManifestAndPrivacyPolicyTest` (3)
  - `ScreenOffAccessibilityServiceTest` (5)
  - `TileModePreferencesTest` (2)
  - `WakeLockCoordinatorTest` (4)
  - Note: `BlackoutTileServiceTest` intentionally omits `ServiceController.destroy()` because Robolectric 4.12.2 `ShadowTileService` does not extend `ShadowService` (`ClassCastException` inside `Service.onDestroy()`).

## 3. GitHub & CI Workflows

- `.github/workflows/build.yml` & `.github/workflows/release.yml` are updated for JDK 21 + Gradle 9.3.1 + Android SDK 34.
- Note on AI Studio Sandbox: This workspace originated as an imported snapshot without `.git` history or GitHub write tokens. Export/commit/push to `https://github.com/prosenjit-Adhikary/ScreenOffPlay`, run CI on GitHub Actions, execute all 16 physical-device & payment-app scenarios in `docs/DEVICE-TEST-MATRIX.md`, and configure GitHub release secrets (`ANDROID_KEYSTORE_BASE64`, `ANDROID_STORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`) before tagging `v1.3.0`.
