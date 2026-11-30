# Physical-device test matrix

## Current evidence

No physical-device results are recorded as verified in this document. Automated CI run #104 passed on commit `953f94dc3e3c779116d1472e14098a3237db8339`, but CI does not replace device testing. Keep the matrix blank until a person records actual device observations.

## Device inventory

| Manufacturer / model | Android / API | Security patch | App version / commit | Test date | Overall |
|---|---|---|---|---|---|
| Not yet recorded | — | — | — | — | NOT TESTED |

## Required scenarios

| ID | Scenario | Expected result | Result |
|---|---|---|---|
| D-01 | Clean install | No runtime permission dialog; Accessibility remains disabled. | NOT TESTED |
| D-02 | First launch without opt-in | Explanation shown; no Settings launch until explicit tap. | NOT TESTED |
| D-03 | Tap opt-in | Android Accessibility Settings opens; user manually enables SofP. | NOT TESTED |
| D-04 | Disable service in Settings | App reflects disabled state; no automatic re-enable. | NOT TESTED |
| D-05 | Android 8.x (API 26–27) | App installs; screen-lock action remains disabled with clear Android 9+ message. | NOT TESTED |
| D-06 | Android 9+ (API 28+) | Connected service requests Android global Lock Screen action. | NOT TESTED |
| D-07 | Service enabled in Settings but disconnected | App/tile handles failure safely and does not claim lock succeeded. | NOT TESTED |
| D-08 | Quick Settings tile, service disabled | Tile opens the app for user opt-in. | NOT TESTED |
| D-09 | Quick Settings tile, service enabled | Tile requests lock action. | NOT TESTED |
| D-10 | Wake then screen-on | CPU wake lock is released. | NOT TESTED |
| D-11 | Service interruption/unbind/destroy | Wake lock and receiver are cleaned up. | NOT TESTED |
| D-12 | Two-hour safety timeout | Wake lock is no longer held after timeout. | NOT TESTED |
| D-13 | Repeated lock/wake cycles | No stale receiver, leaked wake lock, crash, or ANR. | NOT TESTED |
| D-14 | Battery saver / Doze / OEM power manager | Record actual behavior; do not assume the wake lock overrides policy. | NOT TESTED |
| D-15 | Media app playback | Record each app's actual foreground/background behavior; no guarantee is implied. | NOT TESTED |
| D-16 | UPI/banking apps, Accessibility off/on | Record exact warnings and restrictions; do not bypass them. | NOT TESTED |
| D-17 | Play Protect scan | Record exact verdict for APK hash and signing certificate. | NOT TESTED |

## Recording template

For each test run, copy and complete:

- Test ID(s):
- Manufacturer / exact model:
- Android version / API:
- Security patch:
- SofP version:
- Git commit:
- APK SHA-256:
- Signing certificate SHA-256 fingerprint:
- Date and tester:
- Steps performed:
- Expected result:
- Actual result:
- Pass / Fail / Blocked:
- Logs, screenshots, crash or ANR details:
- Relevant media or payment app name/version:
- Follow-up issue:

## Acceptance policy

A scenario is PASS only when performed on a real device and supported by a recorded observation. Source inspection and CI may support an expectation but must not be entered as a physical-device pass. A model is supported only for the exact tested model/build configuration; broader claims require broader evidence.
