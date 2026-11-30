package com.minimal.screenoff;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {34})
public class DarkScreenActivityTest {

    @Before
    public void setUp() {
        ScreenOffStateStore.getInstance().resetForTesting();
    }

    @After
    public void tearDown() {
        ScreenOffStateStore.getInstance().resetForTesting();
    }

    @Test
    public void setsBlackBackgroundKeepScreenOnMinBrightnessAndZeroWakeLock() {
        ActivityController<DarkScreenActivity> controller =
                Robolectric.buildActivity(DarkScreenActivity.class).setup();
        DarkScreenActivity activity = controller.get();

        int flags = activity.getWindow().getAttributes().flags;
        assertTrue((flags & WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) != 0);
        assertEquals(0.0f, activity.getWindow().getAttributes().screenBrightness, 0.0001f);

        View root = activity.findViewById(R.id.dark_screen_root);
        assertTrue(root.getBackground() instanceof ColorDrawable);
        assertEquals(Color.BLACK, ((ColorDrawable) root.getBackground()).getColor());

        assertFalse(ScreenOffStateStore.getInstance()
                .snapshot(RuntimeEnvironment.getApplication(), true).wakeLockActive);

        controller.pause().stop().destroy();
    }

    @Test
    public void doubleTapExitsWhileSlowOrSingleTapKeepsDarkScreenActive() {
        ActivityController<DarkScreenActivity> controller =
                Robolectric.buildActivity(DarkScreenActivity.class).setup();
        DarkScreenActivity activity = controller.get();
        TextView hint = activity.findViewById(R.id.dark_screen_hint);

        activity.handleTap(1000L);
        assertFalse(activity.isFinishing());
        assertEquals(1.0f, hint.getAlpha(), 0.01f);

        // Tap outside the 400ms double-tap window should not exit
        activity.handleTap(1600L);
        assertFalse(activity.isFinishing());

        // Tap within 400ms should exit immediately
        activity.handleTap(1850L);
        assertTrue(activity.isFinishing());

        controller.pause().stop().destroy();
    }

    @Test
    @Config(sdk = {27})
    @SuppressWarnings("deprecation")
    public void worksOnApi27AndExitsOnBackPress() {
        ActivityController<DarkScreenActivity> controller =
                Robolectric.buildActivity(DarkScreenActivity.class).setup();
        DarkScreenActivity activity = controller.get();

        assertFalse(activity.isFinishing());
        activity.onBackPressed();
        assertTrue(activity.isFinishing());

        controller.pause().stop().destroy();
    }
}
