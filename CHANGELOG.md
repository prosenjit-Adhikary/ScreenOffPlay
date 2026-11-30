# Changelog

## 1.3.0 — implementation in Draft PR #3

- Replace the previous Device Admin/overlay approach with a user-enabled Accessibility service that requests Android's global Lock Screen action.
- Do not declare an Accessibility event subscription; the platform default is zero events. Set `canRetrieveWindowContent=false`.
- Open Android Accessibility Settings only after the user explicitly taps the first-run opt-in button; never enable the service automatically.
- Declare `WAKE_LOCK` as the only ordinary permission. Android grants this normal permission at install without a runtime prompt.
- Acquire a maximum two-hour `PARTIAL_WAKE_LOCK` for the explicit lock action; release on screen-on, service interruption/unbind/destroy, or timeout.
- Remove Device Admin, overlay mode, and `SYSTEM_ALERT_WINDOW`.
- Keep payment/banking apps launchable; add no blocking, interception, hiding, inspection, automation, or payment-specific logic.
- Set app and Quick Settings tile labels to SofP; version 1.3.0 (versionCode 4).
- Exact-head Android Build CI run #104 passed on commit `953f94dc3e3c779116d1472e14098a3237db8339`. This is automated CI evidence only; physical-device verification and release gates remain open.

## 1.2.0

- Keep the AMOLED blackout overlay visible with `FLAG_KEEP_SCREEN_ON`.
- Preserve double-tap restoration and clarify that the display panel is not physically powered off.
- Increment version to 1.2.0 (versionCode 3).

## 1.1.0

- Add custom launcher identity, adaptive icon, and monochrome tile icon.
- Increment version to 1.1.0 (versionCode 2).
