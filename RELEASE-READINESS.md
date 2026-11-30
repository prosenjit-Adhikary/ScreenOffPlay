# Public release readiness

## Current status

SofP v1.3.0 is implemented in [Draft PR #3](https://github.com/prosenjit-Adhikary/ScreenOffPlay/pull/3). The implementation requests Android's global Lock Screen action through a user-enabled Accessibility service and acquires a temporary, bounded CPU `PARTIAL_WAKE_LOCK`.

- Exact-head Android Build workflow run [#104](https://github.com/prosenjit-Adhikary/ScreenOffPlay/actions/runs/46103789051) passed on commit `953f94dc3e3c779116d1472e14098a3237db8339`.
- Automated CI is not physical-device verification.
- Physical-device, UPI/banking-app, Play Protect, and maintainer-key release checks are not yet verified.
- PR #3 must remain Draft and must not be merged or published until the release gates below are independently completed.

## Platform and package

- App version: 1.3.0; versionCode 4.
- Minimum installable Android: 8.0 (API 26), from `minSdk`.
- Screen-lock global action: guarded for Android 9 (API 28)+.
- Compile SDK / target SDK: 34.
- Java: 17.
- App module declares no external runtime dependencies.

The minimum SDK is a package-install declaration, not proof that the app works on every device in that range.

## Implementation checklist

- [x] App and Quick Settings tile labels are SofP.
- [x] Remove Device Admin receiver and policy.
- [x] Add Accessibility service using Android's `GLOBAL_ACTION_LOCK_SCREEN`.
- [x] Do not declare an Accessibility event subscription; platform default is zero events.
- [x] Set `canRetrieveWindowContent=false`.
- [x] User opens Accessibility Settings only after tapping the explicit first-run opt-in button.
- [x] Do not enable special access automatically.
- [x] Use a maximum two-hour `PARTIAL_WAKE_LOCK`; release on screen-on, service interruption/unbind/destroy, or timeout.
- [x] Remove overlay mode and `SYSTEM_ALERT_WINDOW`.
- [x] Add no payment-app blocking, interception, hiding, inspection, automation, or security bypass.
- [x] Exact-head CI #104 passed for commit `953f94dc3e3c779116d1472e14098a3237db8339`.
- [ ] Review any later code/documentation commit with its own exact-head CI result before treating that new head as verified.
- [ ] Physical Android 9+ screen-lock and Accessibility enable/disable tests.
- [ ] Verify wake-lock release paths on physical devices.
- [ ] Test supported media apps and record their own playback policy separately.
- [ ] Test UPI/banking apps with the service enabled and disabled; record exact warnings and device/app versions.
- [ ] Resolve and record Play Protect's actual verdict. Never instruct users to disable Play Protect or bypass a warning.

## Permissions and privacy

Manifest declarations at the v1.3.0 PR head:
- `android.permission.WAKE_LOCK`: the only ordinary permission. It is a normal permission automatically granted by Android at installation and has no runtime dialog.
- `android.permission.BIND_ACCESSIBILITY_SERVICE`: protects system binding to the Accessibility service; it is not a normal app-requested runtime permission.
- The Accessibility service configuration omits `android:accessibilityEventTypes` (zero events by default) and sets `android:canRetrieveWindowContent="false"`.

The app does not declare Device Admin, overlay, Internet, storage, contacts, SMS, audio-recording, or dangerous runtime permissions in this implementation. Re-check the merged manifest and runtime behavior for every release; this statement is specific to the inspected v1.3.0 PR head.

## Functional limits

- A partial wake lock requests CPU uptime; it does not power the screen panel off.
- A two-hour timeout is a safety bound, not a promise that CPU execution or media playback will continue for the full period.
- Android, OEM power management, battery policies, and each media app control background playback. SofP cannot bypass media-app restrictions or guarantee uninterrupted audio.
- The lock-screen action requires Android 9 (API 28)+. Android 8.x may install the app but the action is disabled.
- Some payment/banking apps may warn about any enabled Accessibility service, even though SofP subscribes to no events and cannot retrieve window content. SofP cannot control another app's security policy.
- Quick Settings tile behavior and service lifecycle may vary by Android version and OEM.

## Physical-device release gates

- [ ] Clean install: confirm there is no permission dialog and no special access is enabled automatically.
- [ ] First run: confirm explanation is shown and Settings opens only after the user's explicit tap.
- [ ] Enable/disable: confirm the user can manually enable and disable SofP in Android Settings; confirm app status refreshes correctly.
- [ ] Android 9+: confirm the service binds and the global Lock Screen action succeeds.
- [ ] Android 8.x: confirm the UI clearly reports that Android 9+ is required and does not attempt the unsupported action.
- [ ] Quick Settings: test enabled, disabled, disconnected-service, and failed-lock-action paths.
- [ ] Wake lock: verify release on screen-on, interruption, unbind, destroy, and the two-hour timeout. Confirm no stale receiver or indefinite wake lock remains.
- [ ] Media: test each target media app separately; record foreground/background behavior without claiming that SofP overrides app policy.
- [ ] UPI/banking: test representative apps with SofP Accessibility off/on; record exact warnings, app versions, device model, and Android version.
- [ ] Stability: test rotation, process/service recreation, repeated lock/wake cycles, battery saver, Doze, and OEM power-management settings.
- [ ] Play Protect: record the actual verdict for the exact APK hash. Do not bypass warnings.
- [ ] Signing: sign with the maintainer's long-term key, verify signature and SHA-256, and preserve the signing key for future updates.
- [ ] Publish release notes, tested device matrix, known limitations, and source tag.

## Release signing

A public APK must be signed using the maintainer's long-term Android release key. Never commit the keystore, private key, or passwords. The release workflow requires the repository's protected Actions secrets:

- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_STORE_PASSWORD`
- `ANDROID_KEY_ALIAS`
- `ANDROID_KEY_PASSWORD`

Verify that the configured secrets correspond to the intended long-term key before publishing. Unsigned CI artifacts and ephemeral signing smoke tests are not public install packages and do not prove that the maintainer's production key is configured.

## Compatibility evidence template

For each physical test, record manufacturer/model, Android version/API, security patch, app version, tested commit, APK SHA-256, test date, test steps, expected result, actual result, logs/crashes, and pass/fail. Never infer support for an entire OEM or Android family from a single different device.

## Licensing

ScreenOffPlay is distributed under the MIT License; see [LICENSE](LICENSE).
