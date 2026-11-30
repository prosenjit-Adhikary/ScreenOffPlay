# SofP feature specification

## 1. Scope

This specification covers the v1.3.0 implementation in Draft PR #3: explicit user opt-in to an Accessibility service, Android's global Lock Screen action, and a bounded CPU partial wake lock.

## 2. User stories

- As a user, I can install SofP without an unexpected permission dialog or automatic special-access activation.
- As a user, I can read why Accessibility is needed before Android Settings is opened.
- As a user, I must manually enable or disable SofP in Android Accessibility Settings.
- As a user on Android 9+, I can request the system Lock Screen action from the app or Quick Settings when the service is enabled and connected.
- As a user, I can expect the app to release its CPU wake lock on screen-on, service lifecycle termination/interruption, or the maximum timeout.

## 3. Functional requirements

### FR-01: First-run consent

The app must explain the Accessibility purpose and wait for an explicit user tap before opening Android Accessibility Settings. It must not enable the service itself.

### FR-02: Service status

The app checks Android's global Accessibility-enabled setting and the enabled service component list. The app must not equate a matching enabled setting with a guaranteed active service connection; failed/disconnected service states must be handled.

### FR-03: Lock action

The service may invoke only Android's `GLOBAL_ACTION_LOCK_SCREEN` for this feature. The action is supported only on API 28+. On older versions, the app must show that Android 9 or newer is required and not attempt the action.

### FR-04: CPU wake lock

Before the lock action, acquire a `PARTIAL_WAKE_LOCK` with a maximum two-hour timeout. If acquisition, receiver registration, or the lock action fails, release resources safely. The wake lock is not an audio playback guarantee.

### FR-05: Release paths

Release the wake lock on screen-on, `onInterrupt`, `onUnbind`, `onDestroy`, lock-action failure, runtime exception, and timeout. Receiver registration/unregistration must remain lifecycle-safe and repeatable.

### FR-06: Quick Settings

The Quick Settings tile requests the lock action only when the Accessibility service is enabled and connected. If unavailable or unsuccessful, it opens the main app so the user can review status and opt in or retry.

### FR-07: Privacy

The service subscribes to no Accessibility events and cannot retrieve window content. No text, window, node, or package monitoring is part of the feature.

## 4. Non-functional requirements

- Keep permission scope minimal and explain every special capability.
- Never silently enable Accessibility or Device Admin.
- Avoid indefinite wake locks; retain the hard timeout.
- Fail safely: a failed lock request must not leave a held wake lock.
- Keep app and Quick Settings labels consistent.
- Do not claim OEM-wide compatibility without device evidence.

## 5. Acceptance criteria

| ID | Acceptance condition | Evidence |
|---|---|---|
| AC-01 | Install shows no runtime permission dialog and does not enable Accessibility. | Physical clean-install test. |
| AC-02 | Settings opens only after explicit user tap. | UI/device test. |
| AC-03 | API 26–27 does not attempt unsupported lock action. | Unit/instrumentation or device test. |
| AC-04 | API 28+ invokes global Lock Screen action when service is connected. | Physical-device test. |
| AC-05 | XML declares zero Accessibility event subscriptions and disables window-content retrieval. | Manifest/XML source audit. |
| AC-06 | Wake lock is bounded to two hours and all release paths work. | Code tests plus physical-device/log evidence. |
| AC-07 | Tile fallback opens the app when service is unavailable. | Physical-device test. |
| AC-08 | Payment apps are not blocked or automated by SofP. | Source audit and device compatibility observation. |
| AC-09 | Media playback is documented as app/OS controlled, not guaranteed. | Documentation and behavior tests. |

## 6. Out of scope

Physical panel power-off, guaranteed background playback, bypassing media-app restrictions, battery optimization exemptions, app-specific payment compatibility guarantees, and unrestricted CPU execution are not v1.3.0 features.
