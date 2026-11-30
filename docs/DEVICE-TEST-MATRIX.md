# Physical Device Test Matrix — Screen Off Play (SofP v1.3.0)

> [!IMPORTANT]
> Physical-device tests cannot run in the cloud build sandbox. All hardware test rows below are intentionally marked `NOT TESTED` until executed by a maintainer or QA tester on real devices.

## 1. Required Hardware Verification Scenarios

### Mode 1: Dark Screen
1. **Launch & Visuals**: Tap **Start Dark Screen** -> verify `#000000` fullscreen display, minimum brightness, hidden system bars, and fading exit hint.
2. **Exit Paths**: Verify immediate exit on double-tap, Back key/gesture, and app switch / power button, with normal brightness restored.
3. **Android 8.x Compatibility**: Verify Mode 1 launches and exits cleanly on API 26–27.

### Mode 2: Native Screen Off / Lock
4. **Explicit Opt-In & Rebind**: Enable Accessibility Service -> verify **Ready** status -> toggle off/on and verify status refresh.
5. **Quick Settings Tile Routing**: Toggle Quick Settings Tile Default Mode between Mode 1 and Mode 2 -> tap tile -> verify Mode 1 opens `DarkScreenActivity` and Mode 2 locks the screen.
6. **Wake Lock & Screen-On Release**: Lock via Mode 2 -> wake device -> confirm `com.minimal.screenoff:ScreenOffPlayWakeLock` releases automatically on screen-on and after `onInterrupt` / `onUnbind` / 2h cap.
7. **API 26–27 Guardrail**: On Android 8.x, verify Mode 2 shows the unsupported banner and disables Mode 2 lock triggers.

### Payment & Banking Application Compatibility (Independent Verification)
8. **Installation & Launch Coexistence**: Install SofP alongside Google Pay, PhonePe, Paytm, BHIM UPI, and banking apps -> confirm zero Play Protect or installation conflicts.
9. **Active Mode Non-Interference**:
   - With SofP Accessibility enabled (Mode 2 ready), open **Google Pay**, **PhonePe**, **Paytm**, **BHIM UPI**, and a banking app -> confirm PIN entry, biometric prompts, QR scanning, and touch input work with zero blocking or lag.
   - Switch from Mode 1 (`DarkScreenActivity`) to a payment app -> confirm no overlay remains over the payment screen.

## 2. Device & Payment App Test Matrix

| Target / Scenario | Android / API | Build | Mode 1 (Dark Screen) | Mode 2 (Native Lock) | Tile Mode Routing | Payment / UPI Apps | Status |
|---|---|---|---|---|---|---|---|
| Google Pixel (Stock Android) | Android 14 (API 34) | v1.3.0 (4) | NOT TESTED | NOT TESTED | NOT TESTED | NOT TESTED | NOT TESTED |
| Google Pixel | Android 15 (API 35) | v1.3.0 (4) | NOT TESTED | NOT TESTED | NOT TESTED | NOT TESTED | NOT TESTED |
| Samsung Galaxy (One UI) | Android 13/14 (API 33–34) | v1.3.0 (4) | NOT TESTED | NOT TESTED | NOT TESTED | NOT TESTED | NOT TESTED |
| Xiaomi / Poco (HyperOS/MIUI) | Android 13/14 (API 33–34) | v1.3.0 (4) | NOT TESTED | NOT TESTED | NOT TESTED | NOT TESTED | NOT TESTED |
| Legacy Android 8.x Device | Android 8.0/8.1 (API 26–27) | v1.3.0 (4) | NOT TESTED | Expected Disabled | NOT TESTED | NOT TESTED | NOT TESTED |

### Payment App Independent Checklist

| Payment / Banking App | Normal Install | Launch & Touch Input | Biometric / UPI PIN Screen | Background Audio / Lock Coexistence | Status |
|---|---|---|---|---|---|
| Google Pay | NOT TESTED | NOT TESTED | NOT TESTED | NOT TESTED | NOT TESTED |
| PhonePe | NOT TESTED | NOT TESTED | NOT TESTED | NOT TESTED | NOT TESTED |
| Paytm | NOT TESTED | NOT TESTED | NOT TESTED | NOT TESTED | NOT TESTED |
| BHIM UPI | NOT TESTED | NOT TESTED | NOT TESTED | NOT TESTED | NOT TESTED |
| Banking Apps (Device Specific) | NOT TESTED | NOT TESTED | NOT TESTED | NOT TESTED | NOT TESTED |
