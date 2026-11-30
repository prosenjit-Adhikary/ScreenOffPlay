# Master Architecture — Screen Off Play (SofP v1.3.0)

## 1. Design Goals

Screen Off Play is a privacy-first Android utility built with **zero external runtime dependencies** (`0 KB` third-party runtime library overhead). Its v1.3.0 architecture provides **two cleanly separated operating modes**:

1. **Mode 1 — Dark Screen (`DarkScreenActivity`)**: A dedicated pure-black (`#000000`) immersive in-app Activity with `FLAG_KEEP_SCREEN_ON` and minimum window brightness (`0.0f`), requiring zero overlay or Accessibility permissions.
2. **Mode 2 — Native Screen Off / Lock (`ScreenOffAccessibilityService` + `WakeLockCoordinator`)**: Android's explicit user-enabled Accessibility Lock Screen action (`GLOBAL_ACTION_LOCK_SCREEN`, API 28+) paired with a bounded `PowerManager.PARTIAL_WAKE_LOCK` (maximum 2 hours).

## 2. Component Architecture

```text
┌──────────────────────────────────────────────────────────────────────┐
│                         User Entry Points                            │
├──────────────────────────────────┬───────────────────────────────────┤
│          MainActivity            │       BlackoutTileService         │
│  - Quick Settings tile selector  │  - Reads TileModePreferences      │
│  - Mode 1: Start Dark Screen     │  - Mode 1 -> DarkScreenActivity   │
│  - Mode 2: Accessibility & Lock  │  - Mode 2 -> Accessibility Lock   │
│  - Payment & Privacy guarantees  │    or MainActivity onboarding     │
└───────────────┬──────────────────┴─────────────────┬─────────────────┘
                │                                    │
       ┌────────┴────────┐                  ┌────────┴────────┐
       ▼                 └─────────┐        │                 ▼
┌──────────────────────────┐       ▼        ▼      ┌──────────────────────────┐
│   MODE 1: DARK SCREEN    │  ┌─────────────────┐  │  MODE 2: NATIVE LOCK     │
│   DarkScreenActivity     │  │ TileModePrefs   │  │ ScreenOffAccessibility   │
│ - Pure #000000 immersive │  │ (SharedPrefs)   │  │ Service + WakeLockCoord. │
│ - FLAG_KEEP_SCREEN_ON    │  └─────────────────┘  │ - API 28+ global lock    │
│ - Brightness 0.0f        │                       │ - <= 2h PARTIAL_WAKE_LOCK│
│ - Double-tap / Back exit │                       │ - Screen-on & lifecycle  │
│ - Zero overlay/wakelock  │                       │   auto-release           │
└──────────────────────────┘                       └──────────────────────────┘
```

## 3. Core Modules

- **`DarkScreenActivity` (Mode 1)**: Non-exported (`android:exported="false"`) immersive Activity with `Color.BLACK` root background, `FLAG_KEEP_SCREEN_ON`, `screenBrightness = 0.0f`, `LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES` (API 28+), and hidden system bars (`WindowInsetsController` on API 30+, legacy flags on API 26–29). Exits immediately on double-tap (`<= 400 ms`) or Back navigation. Never uses `SYSTEM_ALERT_WINDOW` or `PARTIAL_WAKE_LOCK`.
- **`TileModePreferences`**: Stores user preference (`DARK_SCREEN` vs `NATIVE_LOCK`) in private `SharedPreferences`, defaulting to `NATIVE_LOCK` on API 28+ and `DARK_SCREEN` on API 26–27.
- **`CompatibilityHelper`**: Enforces the Android 9 (`API 28`) threshold for Mode 2 and verifies Accessibility opt-in via `ACCESSIBILITY_ENABLED == 1` + exact `ComponentName` match in `ENABLED_ACCESSIBILITY_SERVICES`.
- **`WakeLockCoordinator` (Mode 2 only)**: Manages a single non-reference-counted `PowerManager.PARTIAL_WAKE_LOCK` clamped to `<= 7,200,000 ms` (2 hours), registers a `RECEIVER_NOT_EXPORTED` `ACTION_SCREEN_ON` receiver, and releases both idempotently on screen-on, failure, or service teardown.
- **`ScreenOffAccessibilityService` (Mode 2 only)**: Protected by `BIND_ACCESSIBILITY_SERVICE` with `canRetrieveWindowContent="false"` and zero event subscriptions. Performs `GLOBAL_ACTION_LOCK_SCREEN` only on request and rolls back the wake lock immediately on failure or stop.
- **`ScreenOffStateStore`**: Thread-safe observable state store synchronizing `MainActivity` and `BlackoutTileService`.
- **`BlackoutTileService`**: Routes Quick Settings tile taps to Mode 1 or Mode 2 based on `TileModePreferences`.
- **`MainActivity`**: Zero-dependency Day/Night UI (`values/` + `values-night/`) with distinct cards for Mode 1, Mode 2, Quick Settings tile default mode selection, and payment-app/privacy disclosures.
