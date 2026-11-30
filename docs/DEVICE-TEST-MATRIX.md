# Physical Device Test Matrix — Screen Off Play (SofP v1.3.0)

> [!IMPORTANT]
> Physical-device tests cannot run in the cloud build sandbox. All hardware test rows below remain `NOT TESTED` until executed by the maintainer or QA engineer on real devices. Never mark any scenario `PASS` without physical execution evidence.

## 1. Required 16-Point Physical Verification Checklist

| # | Scenario | Verification Criteria | Status |
|---|---|---|---|
| 1 | **First installation** | Clean install of v1.3.0 APK (`com.minimal.screenoff`), no Play Protect warnings, correct `Screen Off Play` label and adaptive icon. | `NOT TESTED` |
| 2 | **Accessibility activation** | Enable **Screen Off Play** in Android Accessibility Settings -> status badge changes from **Setup Required** to **Ready**. | `NOT TESTED` |
| 3 | **Accessibility deactivation** | Disable **Screen Off Play** in Accessibility Settings -> app recovers cleanly to **Setup Required** and releases any active wake lock. | `NOT TESTED` |
| 4 | **Dark Screen activation** | Tap **Start Dark Screen** -> pure `#000000` fullscreen display, hidden system bars, screen stays awake, hint fades cleanly. | `NOT TESTED` |
| 5 | **Dark Screen double-tap exit** | Single tap reveals hint only; distant two taps do not exit; rapid double-tap exits cleanly (and TalkBack single-click exits cleanly). | `NOT TESTED` |
| 6 | **Dark Screen Back exit** | System Back key or gesture (including Android 13+ predictive back) exits `DarkScreenActivity` cleanly. | `NOT TESTED` |
| 7 | **Brightness restoration** | Set device/window brightness prior to Mode 1 -> confirm Dark Screen dims to min -> confirm normal brightness and auto-sleep restore on exit, `onPause`, or power-off. | `NOT TESTED` |
| 8 | **Repeated Dark Screen activation** | Launch Dark Screen repeatedly from `MainActivity` and Quick Settings tile -> verify single instance (`singleTask`) without stacked Activities. | `NOT TESTED` |
| 9 | **Native Screen Lock** | Tap **Lock Screen Now** or Mode 2 tile on API 28+ -> device locks natively (`GLOBAL_ACTION_LOCK_SCREEN`); verify API 26–27 disables Mode 2 safely. | `NOT TESTED` |
| 10 | **Quick Settings mode selection** | Toggle default tile mode between Mode 1 and Mode 2 -> kill/reopen app -> confirm selection and tile subtitle update persist. | `NOT TESTED` |
| 11 | **Quick Settings repeated activation** | Rapidly double-tap **Screen Off** Quick Settings tile -> verify `750 ms` debounce prevents duplicate lock/launch triggers. | `NOT TESTED` |
| 12 | **Process recreation** | Trigger configuration change / rotation / background kill while in `MainActivity` or `DarkScreenActivity` -> verify tile mode & original brightness survive. | `NOT TESTED` |
| 13 | **Device reboot** | Reboot device -> unlock -> confirm selected Quick Settings tile default mode persists and Mode 2 reconnects smoothly if Accessibility remains enabled. | `NOT TESTED` |
| 14 | **Background audio behaviour** | Start background-capable media app -> trigger Mode 1 or Mode 2 -> verify expected audio behavior (and release of wake lock on wake). | `NOT TESTED` |
| 15 | **UPI and banking application compatibility** | Install and run **Google Pay**, **PhonePe**, **Paytm**, **BHIM UPI**, and banking apps while SofP is installed/enabled -> confirm UPI PIN pads, biometrics, QR scanner, and transactions work with zero blocking or lag. | `NOT TESTED` |
| 16 | **Battery and wake-lock behaviour** | Inspect `adb shell dumpsys power` during Mode 2 lock and after wake/manual release/2h timeout -> verify `com.minimal.screenoff:ScreenOffPlayWakeLock` (`PARTIAL_WAKE_LOCK`) releases cleanly with zero leaks. | `NOT TESTED` |

## 2. Target Device Matrix

| Target / OEM | Android / API | Build | Mode 1 (Dark Screen) | Mode 2 (Native Lock) | Tile Mode Routing | Payment / UPI Apps | Overall Status |
|---|---|---|---|---|---|---|---|
| Google Pixel (Stock Android) | Android 14 (API 34) | v1.3.0 (4) | `NOT TESTED` | `NOT TESTED` | `NOT TESTED` | `NOT TESTED` | `NOT TESTED` |
| Google Pixel | Android 15 (API 35) | v1.3.0 (4) | `NOT TESTED` | `NOT TESTED` | `NOT TESTED` | `NOT TESTED` | `NOT TESTED` |
| Google Pixel / Emulator | Android 16 (API 36) | v1.3.0 (4) | `NOT TESTED` | `NOT TESTED` | `NOT TESTED` | `NOT TESTED` | `NOT TESTED` |
| Samsung Galaxy (One UI) | Android 13–15 (API 33–35) | v1.3.0 (4) | `NOT TESTED` | `NOT TESTED` | `NOT TESTED` | `NOT TESTED` | `NOT TESTED` |
| Xiaomi / Poco (HyperOS / MIUI) | Android 13–14 (API 33–34) | v1.3.0 (4) | `NOT TESTED` | `NOT TESTED` | `NOT TESTED` | `NOT TESTED` | `NOT TESTED` |
| Legacy Android 8.x Device | Android 8.0 / 8.1 (API 26–27) | v1.3.0 (4) | `NOT TESTED` | Expected Disabled | `NOT TESTED` | `NOT TESTED` | `NOT TESTED` |

## 3. Payment App Independent Checklist

| Payment / Banking App | Normal Install | Launch & Touch Input | Biometric / UPI PIN Screen | Background Audio / Lock Coexistence | Status |
|---|---|---|---|---|---|
| Google Pay | `NOT TESTED` | `NOT TESTED` | `NOT TESTED` | `NOT TESTED` | `NOT TESTED` |
| PhonePe | `NOT TESTED` | `NOT TESTED` | `NOT TESTED` | `NOT TESTED` | `NOT TESTED` |
| Paytm | `NOT TESTED` | `NOT TESTED` | `NOT TESTED` | `NOT TESTED` | `NOT TESTED` |
| BHIM UPI | `NOT TESTED` | `NOT TESTED` | `NOT TESTED` | `NOT TESTED` | `NOT TESTED` |
| Banking Apps (Device Specific) | `NOT TESTED` | `NOT TESTED` | `NOT TESTED` | `NOT TESTED` | `NOT TESTED` |
