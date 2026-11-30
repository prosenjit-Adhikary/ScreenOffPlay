# Changelog

## 1.3.0

- **Mode 1 (Dark Screen)**: Add dedicated non-exported `DarkScreenActivity` providing a pure `#000000` immersive screen at minimum window brightness with `FLAG_KEEP_SCREEN_ON`, zero `SYSTEM_ALERT_WINDOW` permission, and immediate double-tap (`<= 400 ms`) or Back exit across API 26+.
- **Mode 2 (Native Screen Off / Lock)**: Replace the v1.2.0 overlay controller with privacy-minimal `ScreenOffAccessibilityService` (`GLOBAL_ACTION_LOCK_SCREEN` on API 28+) and `WakeLockCoordinator` enforcing a 2-hour max `PARTIAL_WAKE_LOCK` with automatic `ACTION_SCREEN_ON`, failure rollback, manual release, and service-lifecycle cleanup.
- **Selectable Quick Settings Tile (`TileModePreferences` & `BlackoutTileService`)**: Allow users to choose Mode 1 or Mode 2 as the Quick Settings tile default action, with `PendingIntent` launches on API 34+ and API 26–27 guardrails.
- **Payment App & Privacy Hardening**: Remove `SYSTEM_ALERT_WINDOW`, declare only `WAKE_LOCK`, enforce `canRetrieveWindowContent="false"` and zero event subscriptions, disable backups (`allowBackup="false"` + `data_extraction_rules.xml`), and keep `DarkScreenActivity` non-exported.
- **UI Polish**: Upgrade `MainActivity` to Day/Night zero-dependency native Views (`values/` + `values-night/`) with distinct Mode 1, Mode 2, and Tile Selector cards, `48dp+` touch targets, TalkBack labels, and error recovery banners.
- **Testing & Toolchain**: Add comprehensive JUnit + Robolectric regression tests, upgrade AGP to 9.1.1 / Gradle 9.3.1 (JDK 21 in CI), and bump version to `1.3.0` (`versionCode 4`).

## 1.2.0

- Keep the AMOLED blackout overlay visible with `FLAG_KEEP_SCREEN_ON`.
- Prevent the normal screen timeout from automatically locking the phone while blackout mode is active.
- Keep the black overlay at minimum window brightness and preserve double-tap restoration.
- Update the in-app instructions and documentation to clarify that this mode does not physically power off the display.
- Clarify that YouTube and other media-app playback restrictions remain controlled by Android and the media app.
- Increment the Android version to 1.2.0 (version code 3).

## 1.1.0

- Add a custom ScreenOffPlay launcher identity with an adaptive icon.
- Add a monochrome launcher layer for supported themed-icon launchers.
- Use the app's own icon for its Quick Settings tile.
- Increment the Android version to 1.1.0 (version code 2).
