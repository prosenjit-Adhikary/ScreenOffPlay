# SofP (Screen Off Play)

SofP is a small Android utility that requests Android's **Lock Screen** global action and temporarily holds a **partial CPU wake lock**. The goal is to let the device screen lock while the CPU remains eligible to run for a bounded period. It does not power off the display hardware and cannot guarantee background audio playback.

> **Status:** v1.3.0 implementation is in the open Draft PR #3. Automated exact-head CI run [#104](https://github.com/prosenjit-Adhikary/ScreenOffPlay/actions/runs/46103789051) passed. Physical-device, payment-app, Play Protect, and production-signing checks are still outstanding. Do not treat this as a device-certified stable release.

## What the app does

1. The user explicitly chooses to enable SofP's Accessibility service from Android Settings.
2. After the service is enabled and connected, the app or Quick Settings tile can request Android's global **Lock Screen** action.
3. Before requesting the lock action, SofP acquires a `PARTIAL_WAKE_LOCK` with a maximum two-hour timeout.
4. SofP releases the wake lock when the screen turns on, when the service is interrupted/unbound/destroyed, or when the safety timeout expires.

The wake lock requests CPU uptime; Android and the device manufacturer still control power management. A wake lock is not a media-session API and does not force any media app to keep playing.

## First run and permissions

- Installing the app does not show a permission dialog or enable special access.
- The first-run screen explains the Accessibility use. Android Accessibility Settings opens only after the user taps **Enable SofP Accessibility**.
- The user must manually find SofP and enable or disable the service.
- `android.permission.WAKE_LOCK` is the only ordinary permission declared. It is a normal permission granted by Android at installation; it has no runtime permission prompt.
- `BIND_ACCESSIBILITY_SERVICE` protects the service binding; it is not an ordinary user-granted runtime permission.
- The service XML does not declare an Accessibility event subscription (the platform default is zero events) and sets `canRetrieveWindowContent=false`.

## Privacy and security boundaries

SofP uses Accessibility only to call Android's `GLOBAL_ACTION_LOCK_SCREEN`. It does not read screen text, inspect windows or node trees, click controls, monitor package launches, or automate other apps. It contains no payment/banking app blocklist, interception, hiding, or security-bypass logic.

Some payment or banking apps may independently warn about any enabled Accessibility service. SofP cannot control another app's security policy. Users can disable the service in Android Settings.

See:
- [Master architecture](docs/MASTER-ARCHITECTURE.md)
- [Feature specification](docs/FEATURE-SPECIFICATION.md)
- [Android compatibility](docs/ANDROID-COMPATIBILITY.md)
- [Permissions, privacy and security](docs/SECURITY-PRIVACY.md)
- [Physical-device test matrix](docs/DEVICE-TEST-MATRIX.md)
- [Development roadmap](docs/DEVELOPMENT-ROADMAP.md)
- [AI development handover](docs/AI-HANDOVER.md)
- [Release readiness](RELEASE-READINESS.md)

## Android support declarations

- Minimum installable version: Android 8.0 (API 26), as declared by `minSdk`.
- The screen-lock global action is guarded for Android 9 (API 28) and newer.
- Compile SDK / target SDK: 34.
- Java: 17.
- App version in this PR: 1.3.0 (versionCode 4).
- No external runtime libraries are declared in the app module.

These declarations are not device certification. See the compatibility document and test matrix; currently no physical-device results are recorded as verified.

## Build and automated checks

Requirements: JDK 17, Android SDK Platform 34, Android Gradle Plugin 8.2.2, Gradle 8.2.

```sh
gradle lint test assembleDebug assembleRelease
```

The CI workflow also validates package metadata and APK properties. CI success proves only the checks actually run by that workflow; it does not prove OEM-specific runtime behavior, media playback, payment-app compatibility, Play Protect status, or a production release signature.

## Release

A public APK must be signed using the maintainer's long-term release key. Never commit the keystore or passwords. Configure the protected GitHub Actions signing secrets before creating a version tag. See [RELEASE-READINESS.md](RELEASE-READINESS.md).

## Product direction

The v1.2 AMOLED black overlay was an awake black-screen mode, not physical display power-off. The v1.3.0 PR replaces that overlay/Device Admin approach with user-enabled Accessibility screen locking and a bounded CPU wake lock. It does **not** implement true physical panel power-off, guaranteed background playback, or unrestricted power management. Future work must preserve these limitations in user-facing claims.
