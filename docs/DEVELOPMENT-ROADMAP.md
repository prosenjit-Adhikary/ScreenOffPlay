# Development Roadmap — Screen Off Play

## v1.1.0 (Released)
- Custom adaptive launcher icon and monochrome themed-icon layer.
- Quick Settings tile branding.

## v1.2.0 (Completed — Superseded by v1.3.0)
- Full-screen `#000000` AMOLED blackout overlay (`SYSTEM_ALERT_WINDOW`) with `FLAG_KEEP_SCREEN_ON` and double-tap restore.

## v1.3.0 (Current — Dual-Mode Dark Screen + Native Accessibility Lock)
- Removed `SYSTEM_ALERT_WINDOW` overlay (`OverlayController.java`) completely to eliminate draw-over-apps risks around payment apps, biometric prompts, and system UI.
- **Mode 1 — Dark Screen (`DarkScreenActivity`)**: Added a non-exported, fullscreen pure-black (`#000000`) Activity with `FLAG_KEEP_SCREEN_ON`, `screenBrightness = 0.0f`, immersive system bars, display-cutout support, and double-tap (`<= 400 ms`) or Back-press exit on Android 8.0+ (`API 26+`), without requiring overlay or Accessibility permissions.
- **Mode 2 — Native Screen Off / Lock (`ScreenOffAccessibilityService` + `WakeLockCoordinator`)**: Added privacy-minimal `AccessibilityService` (`GLOBAL_ACTION_LOCK_SCREEN` on API 28+, `canRetrieveWindowContent="false"`, zero event subscriptions) paired with a bounded 2-hour `PARTIAL_WAKE_LOCK` released automatically on `ACTION_SCREEN_ON`, failure/exception, manual release, or service stop.
- **Selectable Quick Settings Tile (`BlackoutTileService` + `TileModePreferences`)**: Allowed users to configure whether tapping the Quick Settings tile launches Mode 1 (Dark Screen) or Mode 2 (Native Screen Lock).
- Kept `minSdk 26` with explicit API 26–27 compatibility handling (Mode 1 operational, Mode 2 safely disabled with clear UI notice).
- Upgraded `MainActivity` to Day/Night zero-dependency native Views (`values/` + `values-night/`) with clearly separated Mode 1, Mode 2, Quick Settings tile, and payment/privacy assurance cards.
- Added 8 JUnit + Robolectric test suites (`29` tests total) covering compatibility, wake lock lifecycle, Accessibility lock rollback, Dark Screen exit behavior, tile mode routing, UI states, and manifest/payment-safety policy checks.
- Bumped version to `1.3.0` (`versionCode 4`).

## Future / Post-v1.3.0 Considerations
- Execute real-device OEM and payment-app non-interference verification across Pixel, Samsung One UI, Xiaomi HyperOS, and OnePlus OxygenOS (`docs/DEVICE-TEST-MATRIX.md`).
- Evaluate optional configurable wake-lock timeout presets (e.g., 30 min / 1 hr / 2 hr max) in `SharedPreferences` if requested by users after v1.3.0 field validation.
