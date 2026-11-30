# Permissions, privacy, and security

## Manifest permission audit — v1.3.0 PR head

The inspected manifest declares:
- `android.permission.WAKE_LOCK`: normal permission required for `PARTIAL_WAKE_LOCK`; Android grants it automatically at install and does not show a runtime permission dialog.
- `android.permission.BIND_ACCESSIBILITY_SERVICE` on the Accessibility service: protects the service so Android can bind to it. This is not an ordinary user-granted runtime permission.
- `android.permission.BIND_QUICK_SETTINGS_TILE` on the tile service: protects system binding to the Quick Settings tile.

No Device Admin receiver, `SYSTEM_ALERT_WINDOW`, Internet, storage, contacts, SMS, audio-recording, or dangerous runtime permission is declared in the inspected v1.3.0 manifest.

Re-audit the merged manifest and runtime behavior on every release. This statement is tied to the inspected PR source and must not be copied forward without checking.

## Accessibility service limits

The service configuration:
- Omits `android:accessibilityEventTypes`; the platform default is zero events.
- Sets `android:canRetrieveWindowContent="false"`.
- Uses Accessibility only for Android's `GLOBAL_ACTION_LOCK_SCREEN`.

The implementation's event callback is empty. It does not read screen text, inspect windows or node trees, click UI controls, monitor package launches, or automate other apps.

## User control

- Installation does not enable Accessibility.
- The first-run opt-in button opens Android Accessibility Settings only after the user taps it.
- The user must manually enable and can manually disable the service in Settings.
- The app must never attempt to grant itself special access or hide the service's purpose.

## Wake-lock safety

The app uses `PARTIAL_WAKE_LOCK` with a maximum two-hour timeout. It attempts to release the lock on screen-on, service interruption, unbind, destruction, lock-action failure, and runtime exceptions. A timeout is the final safety bound, not a guarantee of two hours of CPU execution. Future changes must preserve bounded acquisition and cleanup.

## Payment and banking applications

SofP has no payment-app package list, blocking, interception, hiding, screen inspection, click automation, or payment-specific behavior. Nevertheless, another app may warn about any enabled Accessibility service, independent of this service's event/content restrictions. SofP cannot promise that third-party apps will never warn or restrict access. Users can disable SofP Accessibility in Android Settings.

Never advise users to disable Play Protect, bypass an app's security warning, or weaken device security to use SofP.

## Data handling

The inspected implementation does not request network, storage, contacts, SMS, or audio-recording permissions. Do not make broader claims about data collection without auditing all code, dependencies, build configuration, and release artifacts.

## Security review checklist

- [ ] Review the complete manifest and merged manifest for every release.
- [ ] Review service XML and Java code for event subscriptions, content retrieval, and new Accessibility APIs.
- [ ] Review all new permissions and dependencies with a documented justification.
- [ ] Verify wake-lock timeout and all release/error paths.
- [ ] Verify no secrets, signing keys, or credentials are committed.
- [ ] Record Play Protect result for the exact signed APK hash.
- [ ] Re-check payment/banking app behavior on real devices without bypassing their warnings.
