# Security & Privacy Audit — Screen Off Play (SofP v1.3.0)

## 1. Privacy & Payment-Safety Model

- **Zero `SYSTEM_ALERT_WINDOW`**: Overlay permission was completely removed. Mode 1 (`DarkScreenActivity`) operates strictly inside its own non-exported foreground Activity (`android:exported="false"`, `launchMode="singleTask"`).
- **Explicit User Opt-In for Mode 2**: The Accessibility Service cannot be enabled programmatically; users must manually enable it in Android System Settings.
- **Zero Screen Content Inspection**:
  - `android:canRetrieveWindowContent="false"` in `accessibility_service_config.xml`.
  - No `android:accessibilityEventTypes` declared.
  - `onAccessibilityEvent(AccessibilityEvent)` is an intentional no-op.
- **Zero App/Package Monitoring or Automation**: No `android:packageNames`, no `QUERY_ALL_PACKAGES`, and no `canPerformGestures`.
- **Payment, Banking & Emergency App Non-Interference**:
  - Google Pay, PhonePe, Paytm, BHIM UPI, banking apps, emergency calls, and lock-screen authentication (`PIN`/biometric) are never obscured, intercepted, read, or automated.
- **No Device Admin or Root/Hidden APIs**: `BIND_DEVICE_ADMIN` and hidden/reflection APIs are not used.

## 2. Manifest, Dependency & Component Audit

| Component / Permission | Status | Security Justification |
|---|---|---|
| `android.permission.WAKE_LOCK` | Declared | Used strictly by Mode 2 `WakeLockCoordinator` (2-hour max `PARTIAL_WAKE_LOCK`) |
| `MainActivity` | `exported="true"` | Launcher entry point (`MAIN`/`LAUNCHER`) |
| `DarkScreenActivity` | `exported="false"`, `singleTask` | Mode 1 internal fullscreen Activity; cannot be launched externally by other apps or stacked repeatedly |
| `BlackoutTileService` | `BIND_QUICK_SETTINGS_TILE` | System-only Quick Settings binding with `750 ms` rapid-tap cooldown |
| `ScreenOffAccessibilityService` | `BIND_ACCESSIBILITY_SERVICE` | System-only Accessibility binding; synchronized `LOCK_GUARD` lock requests |
| `SYSTEM_ALERT_WINDOW` / `INTERNET` | **Absent** | Zero overlay and zero network capabilities |
| `allowBackup`, `fullBackupContent`, `dataExtractionRules` | `false` + exclude all | Blocks unencrypted ADB, Android 8–11 legacy backups, and Android 12+ cloud/D2D extraction |
| `ACTION_SCREEN_ON` receiver | `RECEIVER_NOT_EXPORTED` (API 33+) | Prevents third-party broadcast spoofing; verified zero receiver leaks on release/teardown |
| Runtime Libraries | `0 KB` external dependencies | Empty `implementation` dependency block; JUnit & Robolectric are `testImplementation` only |

## 3. Resource & Leak Prevention

- **Mode 1 (`DarkScreenActivity`)**: Saves prior `screenBrightness` across configuration changes and process recreation (`onSaveInstanceState`), clears `FLAG_KEEP_SCREEN_ON`, cancels hint animations, and restores brightness immediately in `onPause()`, `onStop()`, `finish()`, and `onDestroy()`.
- **Mode 2 (`WakeLockCoordinator`)**: Timeout clamped (`1 ms <= timeout <= 7,200,000 ms`), `setReferenceCounted(false)`, verifies `wakeLock.isHeld()`, fail-safe rollback on `performGlobalAction` failure/exception, and idempotent release on screen-on, manual release, `onInterrupt`, `onUnbind`, and `onDestroy`.
- **No Sensitive Logging or Committed Credentials**: Zero sensitive `Log` statements in app classes; release signing keys/passwords are injected strictly via environment variables in `.github/workflows/release.yml`.
