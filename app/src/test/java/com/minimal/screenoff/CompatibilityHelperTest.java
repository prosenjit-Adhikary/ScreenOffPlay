package com.minimal.screenoff;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.ComponentName;
import android.content.Context;
import android.provider.Settings;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {34})
public class CompatibilityHelperTest {

    @Test
    public void lockScreenSupportMatchesApi28Threshold() {
        assertFalse(CompatibilityHelper.isLockScreenSupported(26));
        assertFalse(CompatibilityHelper.isLockScreenSupported(27));
        assertTrue(CompatibilityHelper.isLockScreenSupported(28));
        assertTrue(CompatibilityHelper.isLockScreenSupported(34));
    }

    @Test
    public void componentMatchingHandlesShortAndFullNamesSafely() {
        ComponentName target = new ComponentName(
                "com.minimal.screenoff",
                "com.minimal.screenoff.ScreenOffAccessibilityService"
        );

        assertTrue(CompatibilityHelper.isComponentEnabledInSetting(
                "com.minimal.screenoff/.ScreenOffAccessibilityService", target));
        assertTrue(CompatibilityHelper.isComponentEnabledInSetting(
                "com.other.pkg/.Service:com.minimal.screenoff/com.minimal.screenoff.ScreenOffAccessibilityService",
                target));
        assertFalse(CompatibilityHelper.isComponentEnabledInSetting(
                "com.minimal.screenoff.extra/.ScreenOffAccessibilityService", target));
        assertFalse(CompatibilityHelper.isComponentEnabledInSetting("", target));
        assertFalse(CompatibilityHelper.isComponentEnabledInSetting(null, target));
    }

    @Test
    public void settingsSecureRequiresMasterToggleAndExactComponent() {
        Context context = RuntimeEnvironment.getApplication();
        String component = new ComponentName(context, ScreenOffAccessibilityService.class)
                .flattenToString();

        Settings.Secure.putInt(context.getContentResolver(), Settings.Secure.ACCESSIBILITY_ENABLED, 0);
        Settings.Secure.putString(
                context.getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
                component
        );
        assertFalse(CompatibilityHelper.isAccessibilityServiceEnabled(context));

        Settings.Secure.putInt(context.getContentResolver(), Settings.Secure.ACCESSIBILITY_ENABLED, 1);
        assertTrue(CompatibilityHelper.isAccessibilityServiceEnabled(context));

        Settings.Secure.putString(
                context.getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
                "com.other.app/.OtherService"
        );
        assertFalse(CompatibilityHelper.isAccessibilityServiceEnabled(context));
    }
}
