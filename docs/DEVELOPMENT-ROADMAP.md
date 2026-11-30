# Development Roadmap — Screen Off Play

## v1.1.0 (Released)
- Custom adaptive launcher icon and monochrome themed-icon layer.
- Quick Settings tile branding.

## v1.2.0 (Completed — Superseded by v1.3.0)
- Full-screen `#000000` AMOLED blackout overlay (`SYSTEM_ALERT_WINDOW`) with `FLAG_KEEP_SCREEN_ON` and double-tap restore.

## v1.3.0 (Current — Hardened Dual-Mode Dark Screen + Native Accessibility Lock)
- Removed `SYSTEM_ALERT_WINDOW` overlay (`OverlayController.java`) completely to eliminate draw-over-apps risks around payment apps, biometric prompts, and system UI.
- **Mode 1 — Dark Screen (`DarkScreenActivity`)**: Implemented non-exported `singleTask` `#000000` Activity with `FLAG_KEEP_SCREEN_ON`, `screenBrightness = 0.0f`, automatic prior-brightness save/restore across `onPause` / `onDestroy` / configuration changes / process recreation, `GestureDetector` double-tap exit with movement-slop filtering, TalkBack single-click exit (`performClick()`), and Back navigation (`OnBackInvokedCallback` on API 33+ + `onBackPressed`) across API 26+.
- **Mode 2 — Native Screen Off / Lock (`ScreenOffAccessibilityService` + `WakeLockCoordinator`)**: Added privacy-minimal `AccessibilityService` (`GLOBAL_ACTION_LOCK_SCREEN` on API 28+, `canRetrieveWindowContent="false"`, zero event subscriptions, `LOCK_GUARD` synchronization) paired with a bounded 2-hour `PARTIAL_WAKE_LOCK` verified held and automatically released on `ACTION_SCREEN_ON`, failure/exception, manual release, or service stop.
- **Selectable Quick Settings Tile (`BlackoutTileService` + `TileModePreferences`)**: Added persisted Mode 1 vs Mode 2 tile selection, `750 ms` rapid-tap cooldown preventing duplicate triggers, active state sync, and API 34+ `PendingIntent` (`FLAG_IMMUTABLE`) launches.
- Kept `minSdk 26` with explicit API 26–27 compatibility handling (Mode 1 operational, Mode 2 safely disabled with clear UI notice).
- Upgraded `MainActivity` to Day/Night zero-dependency native Views (`values/` + `values-night/`) with distinct Mode 1, Mode 2, Quick Settings tile selector, and payment/privacy assurance cards.
- Built comprehensive JUnit + Robolectric regression test suite (**35 / 35** tests across **8** suites) and eliminated all actionable Android Lint code/manifest warnings (`0` errors).
- Bumped version to `1.3.0` (`versionCode 4`).

## Future / Post-v1.3.0 Verification & Enhancements
- Complete the 16-scenario physical-device & payment-app verification matrix (`docs/DEVICE-TEST-MATRIX.md`) across Pixel, Samsung One UI, Xiaomi HyperOS, and Android 8.x devices.
- Run GitHub Actions CI + release signing once exported to `prosenjit-Adhikary/ScreenOffPlay`.
- Evaluate optional configurable wake-lock timeout presets (e.g., 30 min / 1 hr / 2 hr max) in `SharedPreferences` if requested by users after v1.3.0 field validation.
