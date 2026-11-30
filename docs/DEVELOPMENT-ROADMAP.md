# Development roadmap

This roadmap distinguishes implemented source, automated evidence, and work that still requires device or maintainer action.

## v1.3.0 — Accessibility screen lock + bounded CPU wake lock

**Implementation in Draft PR #3**
- User opt-in to Android Accessibility Settings.
- Accessibility service requests Android's global Lock Screen action.
- Zero declared Accessibility event subscriptions and no window-content retrieval.
- Maximum two-hour `PARTIAL_WAKE_LOCK`, with lifecycle and screen-on release paths.
- Quick Settings tile fallback to the app when service is unavailable.
- Remove Device Admin and overlay implementation.
- Keep payment/banking apps free of SofP-specific blocking or automation.

**Automated evidence**
- Exact-head Android Build CI #104 passed on `953f94dc3e3c779116d1472e14098a3237db8339`.

**Still open**
- Physical-device tests on Android 9+ and older install-only API levels.
- Wake-lock release and lifecycle verification on devices.
- Quick Settings and OEM-specific behavior.
- Media-app playback observations.
- UPI/banking app compatibility observations.
- Play Protect verdict for exact signed APK.
- Production signing configuration and release verification.
- PR review and merge decision by repository maintainer.

## Future research — only after v1.3.0 gates

Potential investigations must start with Android platform/API research and a threat/privacy review. Do not assume Android grants third-party apps physical display power-off or unrestricted CPU control. Do not add Device Admin, hidden APIs, root requirements, Accessibility event subscriptions, overlay permissions, or battery-optimization exemptions without a documented user need, platform feasibility review, and explicit approval.

Possible research areas:
1. Evaluate whether supported Android APIs can meet the product's display/power goal on specific device classes.
2. Define precise user-visible behavior and failure states before implementation.
3. Prototype only on a dedicated branch and document API/OEM limitations.
4. Add automated tests for deterministic logic and a physical-device matrix for platform behavior.
5. Keep the existing safe screen-lock mode as a fallback if a future feature is not supported.

## Release sequencing

1. Complete exact-head CI for the final PR head.
2. Complete physical-device test matrix.
3. Review payment/banking and Play Protect observations without bypassing security warnings.
4. Configure and verify the maintainer's long-term signing key.
5. Build and sign from a tagged commit; verify signature and SHA-256.
6. Publish only after all release gates are checked and the maintainer approves.

## Definition of done

A feature is not complete merely because code compiles or CI passes. Completion requires:
- Implementation and related documentation agree.
- Relevant automated tests pass on the exact commit.
- Physical-device behavior is tested wherever Android/OEM behavior is involved.
- Permissions and privacy claims are re-audited.
- Known limitations and unsupported scenarios are documented.
- Release artifacts are signed and independently verified before public release.
