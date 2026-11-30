# Feature Specification — Screen Off Play (SofP v1.3.0)

## 1. Operating Modes

Screen Off Play provides two clearly separated, independently verified modes:

### 1.1 Mode 1: Dark Screen (`DarkScreenActivity`)
- **Purpose**: Provides a genuine pure-black (`#000000`) screen experience at minimum window brightness (`0.0f`) while holding `FLAG_KEEP_SCREEN_ON` on the Activity window.
- **Brightness & Window Lifecycle**:
  - Captures the previous window `screenBrightness` on first creation and preserves it across configuration changes and process recreation via `onSaveInstanceState`.
  - Clears `FLAG_KEEP_SCREEN_ON` and restores prior `screenBrightness` immediately on `onPause()`, `onStop()`, `finish()`, and `onDestroy()`, and re-applies dark-screen settings in `onResume()` and `onNewIntent()`.
- **Single-Instance Activation**:
  - Declared `android:launchMode="singleTask"` and launched with `CLEAR_TOP | SINGLE_TOP` so repeated launches from the main screen or Quick Settings never stack duplicate instances.
- **Safety & Non-Interference**:
  - Uses a standard non-exported in-app Activity (`android:exported="false"`); **does not** request or use `SYSTEM_ALERT_WINDOW`.
  - Never draws over, blocks touch input for, or intercepts other apps (including payment apps, emergency dialer, or biometric prompts).
  - Never acquires a `PARTIAL_WAKE_LOCK` and never activates the Accessibility Service.
- **Exit Mechanisms**:
  - `GestureDetector.onDoubleTap` exits immediately while `getScaledDoubleTapSlop()` prevents distant accidental taps from exiting.
  - `GestureDetector.onSingleTapConfirmed` briefly reveals `"Double-tap or press Back to exit"` without conflicting with double-tap.
  - System Back key/gesture (plus `OnBackInvokedCallback` on Android 13+ / API 33+) exits immediately and restores window state.
  - TalkBack / Accessibility `performClick()` exits cleanly for screen-reader users.
  - Switching apps or pressing the power button hands control cleanly back to Android while restoring brightness in `onPause()`.
- **Explicit Limitation**: Mode 1 dims the in-app window to pure black with the display panel still powered; it does **not** physically turn off the hardware panel and does **not** render over other apps.

### 1.2 Mode 2: Native Screen Off / Lock (`ScreenOffAccessibilityService` + `WakeLockCoordinator`)
- **Purpose**: Locks and turns off the device display natively using `AccessibilityService.performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)` on Android 9 (API 28+) while holding a bounded `PARTIAL_WAKE_LOCK` (max 2 hours).
- **Explicit Opt-In & Service Detection**:
  - Requires explicit user activation in `Settings.ACTION_ACCESSIBILITY_SETTINGS`.
  - `CompatibilityHelper` checks both `ACCESSIBILITY_ENABLED == 1` and exact `ComponentName` matching in `ENABLED_ACCESSIBILITY_SERVICES`.
  - Distinguishes **Setup Required**, **Reconnect Needed**, **Ready**, **Wake Lock Active**, and **Unsupported OS**.
- **Bounded Wake Lock & Lifecycle Cleanup**:
  - `PARTIAL_WAKE_LOCK` (`setReferenceCounted(false)`) is strictly capped at `7,200,000 ms` (2 hours) and verified held after acquisition.
  - Automatically released on `Intent.ACTION_SCREEN_ON`, manual tap of **Release Wake Lock**, failed/throwing `performGlobalAction`, `onInterrupt()`, `onUnbind()`, `onDestroy()`, or 2-hour timeout.
  - Lock requests are serialized via `LOCK_GUARD` to prevent duplicate or racy executions.
- **API 26–27 Handling**:
  - App remains installable on Android 8.0–8.1 (`minSdk 26`).
  - Displays a prominent compatibility banner explaining API 28+ is required for Mode 2, disables Mode 2 triggers, and leaves Mode 1 (Dark Screen) fully operational.

### 1.3 Selectable Quick Settings Tile (`BlackoutTileService`)
- Users choose the Quick Settings tile's default action in `MainActivity` via `TileModePreferences`:
  - **Mode 1: Dark Screen** → Tile tap opens `DarkScreenActivity` (works on API 26+ without Accessibility) and reflects active Dark Screen state.
  - **Mode 2: Screen Lock** → Tile tap triggers Mode 2 lock on API 28+ when connected, or opens `MainActivity` if setup is incomplete/unsupported.
- Enforces a `750 ms` rapid-tap cooldown to prevent duplicate execution on accidental double-taps on the tile.
- Defaults to `NATIVE_LOCK` on API 28+ and `DARK_SCREEN` on API 26–27, persisting across app restarts and device reboots.
