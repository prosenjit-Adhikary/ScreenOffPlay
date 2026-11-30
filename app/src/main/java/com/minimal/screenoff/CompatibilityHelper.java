package com.minimal.screenoff;

import android.content.ComponentName;
import android.content.Context;
import android.os.Build;
import android.provider.Settings;
import android.text.TextUtils;

/**
 * Compatibility and Accessibility opt-in verification helpers.
 */
public final class CompatibilityHelper {
    public static final int MIN_LOCK_API = Build.VERSION_CODES.P;

    private CompatibilityHelper() {}

    public static boolean isLockScreenSupported() {
        return isLockScreenSupported(Build.VERSION.SDK_INT);
    }

    public static boolean isLockScreenSupported(int sdkInt) {
        return sdkInt >= MIN_LOCK_API;
    }

    /**
     * Checks whether {@link ScreenOffAccessibilityService} is explicitly enabled
     * in Android's secure Accessibility settings using exact ComponentName matching.
     */
    public static boolean isAccessibilityServiceEnabled(Context context) {
        if (context == null) {
            return false;
        }
        try {
            int accessibilityEnabled = Settings.Secure.getInt(
                    context.getContentResolver(),
                    Settings.Secure.ACCESSIBILITY_ENABLED,
                    0
            );
            if (accessibilityEnabled != 1) {
                return false;
            }
            String enabledServices = Settings.Secure.getString(
                    context.getContentResolver(),
                    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            );
            return isComponentEnabledInSetting(
                    enabledServices,
                    new ComponentName(context, ScreenOffAccessibilityService.class)
            );
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    static boolean isComponentEnabledInSetting(String enabledServicesSetting, ComponentName target) {
        if (TextUtils.isEmpty(enabledServicesSetting) || target == null) {
            return false;
        }
        String[] entries = enabledServicesSetting.split(":");
        for (String entry : entries) {
            if (TextUtils.isEmpty(entry)) {
                continue;
            }
            ComponentName parsed = ComponentName.unflattenFromString(entry.trim());
            if (target.equals(parsed)) {
                return true;
            }
        }
        return false;
    }
}
