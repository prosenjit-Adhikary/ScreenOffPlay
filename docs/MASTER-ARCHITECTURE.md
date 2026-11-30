# SofP master architecture

## 1. Product purpose

SofP is an Android utility that requests the system Lock Screen action and temporarily requests CPU uptime using a bounded partial wake lock. It is not a display power controller, media player, media-session broker, battery-optimization exemption, or background-playback bypass.

This document describes the v1.3.0 implementation in Draft PR #3. It is not a promise about future features.

## 2. Main components

| Component | Responsibility | Important boundary |
|---|---|---|
| `MainActivity` | Explains opt-in, checks whether the service is enabled, opens Android Accessibility Settings after user action, and requests screen lock when available. | Does not enable Accessibility automatically. |
| `ScreenLockAccessibilityService` | Exposes the Android global Lock Screen action and manages the temporary CPU wake lock. | Does not inspect screen content or process Accessibility events. |
| `AccessibilitySettingsMatcher` | Matches the configured service component against Android's enabled-service setting. | Status detection is not proof that the service is currently connected. |
| `BlackoutTileService` | Quick Settings entry point; requests lock when service is enabled, otherwise opens the app. | It is not the removed v1.2 black overlay. |
| Android manifest and Accessibility XML | Declare WAKE_LOCK, system-bound services, and the service's restricted configuration. | User still controls Accessibility opt-in in Settings. |

## 3. User-triggered flow

1. Install: no runtime permission dialog and no special access is enabled by the app.
2. First launch: show the explanation and opt-in button.
3. User taps opt-in: launch Android Accessibility Settings; user manually enables SofP.
4. Return to app: re-check the enabled-service setting.
5. User requests screen lock from the app or Quick Settings tile.
6. Service must be connected and Android API must be 28 or newer.
7. Service acquires a `PARTIAL_WAKE_LOCK` with a two-hour maximum timeout, registers for screen-on notification, and calls `GLOBAL_ACTION_LOCK_SCREEN`.
8. If lock request fails or an exception occurs, release the wake lock.
9. Release the wake lock on screen-on, service interruption, unbind, destruction, or timeout.

## 4. Permission and service model

- `WAKE_LOCK` is the only ordinary permission declared in the v1.3.0 manifest. It is a normal install-time permission, not a runtime prompt.
- `BIND_ACCESSIBILITY_SERVICE` protects system binding to the service.
- The Accessibility XML omits `accessibilityEventTypes`, leaving the platform default of zero events, and sets `canRetrieveWindowContent=false`.
- The service's event callback is intentionally empty.
- No Device Admin receiver, overlay permission, or overlay implementation remains in the v1.3.0 PR head.

## 5. Runtime and platform boundaries

- App installation minimum is API 26 (Android 8.0).
- The Lock Screen global action is guarded for API 28+ (Android 9).
- A partial wake lock requests CPU uptime only; it does not guarantee execution against every OEM policy or guarantee media playback.
- Android and the media app remain authoritative for background audio behavior.
- Some third-party payment or banking apps may independently warn about enabled Accessibility services. SofP cannot suppress or control those decisions.

## 6. Explicit non-goals

- Physical AMOLED/OLED panel power-off.
- Guaranteed YouTube or other app background playback.
- Bypassing Android battery, Doze, OEM power, or app restrictions.
- Reading text, windows, node trees, notifications, or other app content.
- Click automation, app monitoring, payment-app blocking/interception/hiding, or security-policy bypass.
- Device Admin policies or SYSTEM_ALERT_WINDOW overlays.

## 7. Source of truth and maintenance

The Android manifest, Accessibility XML, Java implementation, Gradle configuration, and exact-head CI are authoritative for implementation claims. Update this document in the same change as any architecture change. If code and documentation disagree, inspect the code and tests first, correct the documentation, and add regression tests where appropriate.
