package com.minimal.screenoff;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.android.controller.ServiceController;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {34})
public class MainActivityTest {
    private Context context;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        ScreenOffStateStore.getInstance().resetForTesting();
        TileModePreferences.resetForTesting(context);
        Settings.Secure.putInt(context.getContentResolver(), Settings.Secure.ACCESSIBILITY_ENABLED, 0);
        Settings.Secure.putString(context.getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES, "");
    }

    @After
    public void tearDown() {
        ScreenOffStateStore.getInstance().resetForTesting();
        TileModePreferences.resetForTesting(context);
    }

    @Test
    @Config(sdk = {27})
    public void api27ShowsUnsupportedBannerForMode2WhileMode1RemainsEnabled() {
        ActivityController<MainActivity> controller = Robolectric.buildActivity(MainActivity.class).setup();
        MainActivity activity = controller.get();

        View banner = activity.findViewById(R.id.unsupported_banner);
        TextView badge = activity.findViewById(R.id.status_badge);
        Button primary = activity.findViewById(R.id.primary_action_button);
        Button darkScreenBtn = activity.findViewById(R.id.start_dark_screen_button);
        Button tileModeNativeBtn = activity.findViewById(R.id.tile_mode_native_lock_button);

        assertEquals(View.VISIBLE, banner.getVisibility());
        assertEquals(activity.getString(R.string.status_badge_unsupported), badge.getText().toString());
        assertFalse(primary.isEnabled());
        assertFalse(tileModeNativeBtn.isEnabled());

        assertTrue(darkScreenBtn.isEnabled());
        darkScreenBtn.performClick();
        Intent launched = Shadows.shadowOf(activity).getNextStartedActivity();
        assertNotNull(launched);
        assertEquals(DarkScreenActivity.class.getName(), launched.getComponent().getClassName());

        controller.pause().stop().destroy();
    }

    @Test
    public void disabledStateOpensAccessibilitySettingsAndAllowsTileModeSelection() {
        ActivityController<MainActivity> controller = Robolectric.buildActivity(MainActivity.class).setup();
        MainActivity activity = controller.get();

        View banner = activity.findViewById(R.id.unsupported_banner);
        TextView badge = activity.findViewById(R.id.status_badge);
        Button primary = activity.findViewById(R.id.primary_action_button);
        Button tileDarkBtn = activity.findViewById(R.id.tile_mode_dark_screen_button);
        Button tileLockBtn = activity.findViewById(R.id.tile_mode_native_lock_button);

        assertEquals(View.GONE, banner.getVisibility());
        assertEquals(activity.getString(R.string.status_badge_setup), badge.getText().toString());
        assertTrue(primary.isEnabled());
        assertEquals(activity.getString(R.string.action_open_accessibility_settings), primary.getText().toString());

        tileDarkBtn.performClick();
        assertEquals(TileModePreferences.TileMode.DARK_SCREEN,
                TileModePreferences.getTileMode(context));
        assertTrue(tileDarkBtn.isSelected());
        assertFalse(tileLockBtn.isSelected());

        tileLockBtn.performClick();
        assertEquals(TileModePreferences.TileMode.NATIVE_LOCK,
                TileModePreferences.getTileMode(context));
        assertTrue(tileLockBtn.isSelected());

        primary.performClick();
        Intent nextIntent = Shadows.shadowOf(activity).getNextStartedActivity();
        assertNotNull(nextIntent);
        assertEquals(Settings.ACTION_ACCESSIBILITY_SETTINGS, nextIntent.getAction());
        controller.pause().stop().destroy();
    }

    @Test
    public void enabledInSettingsButNotBoundShowsReconnectNeeded() {
        Settings.Secure.putInt(context.getContentResolver(), Settings.Secure.ACCESSIBILITY_ENABLED, 1);
        Settings.Secure.putString(
                context.getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
                new ComponentName(context, ScreenOffAccessibilityService.class).flattenToString()
        );

        ActivityController<MainActivity> controller = Robolectric.buildActivity(MainActivity.class).setup();
        MainActivity activity = controller.get();

        TextView badge = activity.findViewById(R.id.status_badge);
        assertEquals(activity.getString(R.string.status_badge_rebinding), badge.getText().toString());
        controller.pause().stop().destroy();
    }

    @Test
    public void connectedServiceShowsLockButtonAndReleaseWakeLockControls() {
        ServiceController<ScreenOffAccessibilityServiceTest.TestableAccessibilityService> accController =
                Robolectric.buildService(ScreenOffAccessibilityServiceTest.TestableAccessibilityService.class);
        ScreenOffAccessibilityServiceTest.TestableAccessibilityService accService =
                accController.create().get();
        accService.connectForTest();

        ActivityController<MainActivity> activityController =
                Robolectric.buildActivity(MainActivity.class).setup();
        MainActivity activity = activityController.get();

        try {
            TextView badge = activity.findViewById(R.id.status_badge);
            Button primary = activity.findViewById(R.id.primary_action_button);
            Button release = activity.findViewById(R.id.release_wakelock_button);

            assertEquals(activity.getString(R.string.status_badge_ready), badge.getText().toString());
            assertEquals(activity.getString(R.string.action_lock_screen_now), primary.getText().toString());
            assertEquals(View.GONE, release.getVisibility());

            primary.performClick();
            assertEquals(1, accService.lockAttempts);
            assertEquals(activity.getString(R.string.status_badge_wakelock), badge.getText().toString());
            assertEquals(View.VISIBLE, release.getVisibility());

            release.performClick();
            assertFalse(accService.getWakeLockCoordinatorForTesting().isWakeLockActive());
            assertEquals(View.GONE, release.getVisibility());
            assertEquals(activity.getString(R.string.status_badge_ready), badge.getText().toString());
        } finally {
            activityController.pause().stop().destroy();
            accController.destroy();
        }
    }

    @Test
    public void processRecreationPreservesSelectedTileModeAndStatus() {
        ActivityController<MainActivity> first = Robolectric.buildActivity(MainActivity.class).setup();
        MainActivity firstActivity = first.get();

        Button tileDarkBtn = firstActivity.findViewById(R.id.tile_mode_dark_screen_button);
        tileDarkBtn.performClick();
        assertTrue(tileDarkBtn.isSelected());

        android.os.Bundle saved = new android.os.Bundle();
        first.pause().saveInstanceState(saved).stop().destroy();

        ActivityController<MainActivity> recreated = Robolectric.buildActivity(MainActivity.class)
                .create(saved)
                .start()
                .restoreInstanceState(saved)
                .resume();
        MainActivity recreatedActivity = recreated.get();

        assertTrue(recreatedActivity.findViewById(R.id.tile_mode_dark_screen_button).isSelected());
        assertFalse(recreatedActivity.findViewById(R.id.tile_mode_native_lock_button).isSelected());

        recreated.pause().stop().destroy();
    }
}
