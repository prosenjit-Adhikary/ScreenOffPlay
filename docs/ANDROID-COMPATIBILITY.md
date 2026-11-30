# Android compatibility

## Declared build range

| Item | Current declaration |
|---|---|
| Minimum SDK | 26 — Android 8.0 |
| Screen-lock action minimum | API 28 — Android 9 |
| Compile SDK | 34 |
| Target SDK | 34 |
| Java | 17 |
| App version in v1.3.0 PR | 1.3.0 / versionCode 4 |

The installable range and feature range are different: Android 8.x can install the package, but the screen-lock global action is disabled below API 28.

## API behavior

| Android API | Expected behavior from source | Verification state |
|---|---|---|
| 26–27 (Android 8.x) | App can install; screen-lock button is disabled and reports Android 9+ requirement. | Source guard inspected; physical tests outstanding. |
| 28–32 (Android 9–12L) | Lock action is available when Accessibility service is enabled and connected. Screen-on receiver uses the legacy registration overload. | Not yet device-verified. |
| 33 (Android 13) | Lock action available; receiver registration uses `RECEIVER_NOT_EXPORTED`. | Not yet device-verified. |
| 34 (Android 14) | Same API 33+ receiver registration path; target SDK 34. | Not yet device-verified. |

## OEM variability

Android manufacturers may customize Settings screens, Accessibility service lifecycle, Quick Settings behavior, background execution, Doze, battery saver, lock behavior, and power management. The app must not claim compatibility with an OEM or model until that exact device has been tested.

A partial wake lock requests CPU uptime but does not override all OEM policies. It does not guarantee that a media app continues playback after the screen locks.

## Compatibility reporting rules

For every tested device, record:
- Manufacturer and exact model.
- Android version and API level.
- Security patch level.
- SofP version, tested commit, APK SHA-256, and signing certificate fingerprint.
- Whether clean install, opt-in, service enable/disable, lock action, wake-lock release, Quick Settings fallback, and media behavior passed.
- UPI/banking app warnings, exact app/version, and whether the warning appears with Accessibility disabled.
- Crashes, ANRs, relevant logs, test date, and tester.

Do not extrapolate a pass from one model to an entire Android version, OEM, or device family. See [DEVICE-TEST-MATRIX.md](DEVICE-TEST-MATRIX.md).
