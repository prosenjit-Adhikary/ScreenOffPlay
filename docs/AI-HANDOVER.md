# AI development handover — SofP

This document is the starting brief for a future AI coding assistant, including Google AI Studio. It describes the repository state represented by the v1.3.0 Draft PR #3 and is not permission to merge or publish.

## 1. Read before changing code

Read these files first:
1. `README.md`
2. `docs/MASTER-ARCHITECTURE.md`
3. `docs/FEATURE-SPECIFICATION.md`
4. `docs/ANDROID-COMPATIBILITY.md`
5. `docs/SECURITY-PRIVACY.md`
6. `docs/DEVICE-TEST-MATRIX.md`
7. `docs/DEVELOPMENT-ROADMAP.md`
8. `RELEASE-READINESS.md`
9. `CHANGELOG.md`

Then inspect the current branch, open PRs, current source, tests, workflow files, and the latest Actions runs. Do not assume this handover's commit IDs remain current.

## 2. Baseline facts to preserve

- App ID: `com.minimal.screenoff`.
- Current v1.3.0 PR version: versionCode 4; compile/target SDK 34; minSdk 26; Java 17.
- Android global Lock Screen action is guarded for API 28+.
- User manually opts into the Accessibility service through Android Settings after tapping the first-run button.
- Accessibility XML omits eventTypes (zero events by default) and sets `canRetrieveWindowContent=false`.
- The service uses Accessibility only for `GLOBAL_ACTION_LOCK_SCREEN`.
- `WAKE_LOCK` is the only ordinary permission; the service and tile use Android-protected binding permissions.
- `PARTIAL_WAKE_LOCK` is bounded to two hours and must be released on all documented lifecycle/error paths.
- v1.3.0 removed Device Admin and the v1.2 overlay implementation.
- Payment/banking apps are not blocked, inspected, hidden, intercepted, or automated by SofP.
- Android/OEM and media-app policy still controls background playback. Never promise guaranteed audio playback.
- Physical display power-off is not implemented.

## 3. Current verification baseline

PR #3 exact-head Android Build run #104 passed on commit `953f94dc3e3c779116d1472e14098a3237db8339`:
https://github.com/prosenjit-Adhikary/ScreenOffPlay/actions/runs/46103789051

That result applies only to that commit. Documentation changes or later code commits create a new head and require checking the corresponding CI run. CI does not prove physical-device compatibility, Play Protect status, UPI/banking app behavior, or production signing.

## 4. Safe workflow for future AI work

1. Inspect repository state and open PRs before editing. Identify the exact base and head SHA.
2. Read source and tests for the subsystem being changed. Do not infer behavior from README or PR descriptions alone.
3. Avoid duplicate implementations and unrelated refactors.
4. Make one logically scoped change at a time on a dedicated branch or the explicitly designated PR branch.
5. Update every related document, test, manifest, and release note affected by the change.
6. Run the repository's documented checks and inspect the exact-head GitHub Actions result.
7. Review the final diff for permission expansion, privacy regressions, wake-lock leaks, lifecycle races, and stale documentation.
8. Report commit SHA, changed files, test results, CI run URL, and unresolved device/release gates.
9. Never merge or publish unless the repository owner explicitly authorizes it.

## 5. Hard safety constraints

- Do not enable Accessibility, Device Admin, or any special access automatically.
- Do not add Accessibility event subscriptions or window-content retrieval for convenience.
- Do not add screen reading, app monitoring, click automation, or payment-app-specific logic.
- Do not add a payment/banking app blocklist or bypass another app's security warning.
- Do not ask users to disable Play Protect or bypass Android security controls.
- Do not claim a partial wake lock guarantees background playback or defeats OEM power management.
- Do not claim physical display power-off.
- Do not commit signing keys, passwords, tokens, or private credentials.
- Do not mark a device test passed without an actual physical-device observation.

## 6. What remains

Use the live [PR #3](https://github.com/prosenjit-Adhikary/ScreenOffPlay/pull/3), [Actions run #104](https://github.com/prosenjit-Adhikary/ScreenOffPlay/actions/runs/46103789051), [device test matrix](DEVICE-TEST-MATRIX.md), and [release readiness](../RELEASE-READINESS.md) as entry points. Complete physical-device tests, document UPI/banking and media-app observations, record Play Protect's exact result, verify production signing, and obtain maintainer review before release.

If Google AI Studio proposes a feature that conflicts with these constraints, stop and explain the conflict before changing code.
