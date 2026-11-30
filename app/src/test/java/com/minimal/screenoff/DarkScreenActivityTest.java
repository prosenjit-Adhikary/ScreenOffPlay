package com.minimal.screenoff;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Looper;
import android.view.MotionEvent;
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
import org.robolectric.Shadows;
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

        ScreenOffStateStore.StatusSnapshot snapshot =
                ScreenOffStateStore.getInstance().snapshot(RuntimeEnvironment.getApplication(), true);
        assertFalse(snapshot.wakeLockActive);
        assertTrue(snapshot.darkScreenActive);

        controller.pause().stop().destroy();
    }

    @Test
    public void brightnessAndKeepScreenOnAreSavedAndRestoredOnPauseResumeAndExit() {
        ActivityController<DarkScreenActivity> controller =
                Robolectric.buildActivity(DarkScreenActivity.class).create();
        DarkScreenActivity activity = controller.get();

        // Simulate a non-default user window brightness prior to start/resume,
        // or verify default BRIGHTNESS_OVERRIDE_NONE restoration.
        float expectedRestored = activity.getSavedPreviousBrightness();
        assertEquals(WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE, expectedRestored, 0.0001f);

        controller.start().resume();
        assertEquals(0.0f, activity.getWindow().getAttributes().screenBrightness, 0.0001f);
        assertTrue((activity.getWindow().getAttributes().flags
                & WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) != 0);
        assertTrue(ScreenOffStateStore.getInstance()
                .snapshot(RuntimeEnvironment.getApplication(), true).darkScreenActive);

        // Backgrounding/pausing restores prior brightness and clears FLAG_KEEP_SCREEN_ON
        controller.pause();
        assertEquals(expectedRestored, activity.getWindow().getAttributes().screenBrightness, 0.0001f);
        assertEquals(0, activity.getWindow().getAttributes().flags
                & WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        assertFalse(ScreenOffStateStore.getInstance()
                .snapshot(RuntimeEnvironment.getApplication(), true).darkScreenActive);

        // Resuming re-applies minimum brightness and keep screen on
        controller.resume();
        assertEquals(0.0f, activity.getWindow().getAttributes().screenBrightness, 0.0001f);
        assertTrue((activity.getWindow().getAttributes().flags
                & WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) != 0);

        controller.pause().stop().destroy();
    }

    @Test
    public void processRecreationPreservesOriginalBrightnessWithoutOverwritingWithZero() {
        ActivityController<DarkScreenActivity> first =
                Robolectric.buildActivity(DarkScreenActivity.class).setup();
        DarkScreenActivity firstActivity = first.get();
        float originalBrightness = firstActivity.getSavedPreviousBrightness();

        Bundle savedState = new Bundle();
        first.pause().saveInstanceState(savedState).stop().destroy();

        ActivityController<DarkScreenActivity> recreated =
                Robolectric.buildActivity(DarkScreenActivity.class)
                        .create(savedState)
                        .start()
                        .restoreInstanceState(savedState)
                        .resume();
        DarkScreenActivity recreatedActivity = recreated.get();

        assertEquals(originalBrightness, recreatedActivity.getSavedPreviousBrightness(), 0.0001f);
        assertEquals(0.0f, recreatedActivity.getWindow().getAttributes().screenBrightness, 0.0001f);

        recreatedActivity.exitDarkScreen();
        assertTrue(recreatedActivity.isFinishing());
        assertEquals(originalBrightness,
                recreatedActivity.getWindow().getAttributes().screenBrightness, 0.0001f);
        assertEquals(0, recreatedActivity.getWindow().getAttributes().flags
                & WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        recreated.pause().stop().destroy();
    }

    @Test
    public void doubleTapExitsWhileSlowOrDistantTapsKeepDarkScreenActive() {
        ActivityController<DarkScreenActivity> controller =
                Robolectric.buildActivity(DarkScreenActivity.class).setup();
        DarkScreenActivity activity = controller.get();
        TextView hint = activity.findViewById(R.id.dark_screen_hint);
        View root = activity.findViewById(R.id.dark_screen_root);

        // Deterministic handleTap timing checks
        activity.handleTap(1000L);
        assertFalse(activity.isFinishing());
        assertEquals(1.0f, hint.getAlpha(), 0.01f);

        // Tap outside 400ms window does not exit
        activity.handleTap(1600L);
        assertFalse(activity.isFinishing());

        // Real GestureDetector touch slop rejection (two taps far apart should not exit)
        dispatchTap(root, 1000L, 50f, 50f);
        dispatchTap(root, 1100L, 800f, 1200f);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        assertFalse(activity.isFinishing());

        // Real GestureDetector double-tap within slop & timeout exits cleanly
        dispatchTap(root, 2000L, 120f, 120f);
        dispatchTap(root, 2120L, 122f, 122f);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        assertTrue(activity.isFinishing());

        controller.pause().stop().destroy();
    }

    @Test
    public void talkBackPerformClickAndNewIntentWorkSafely() {
        ActivityController<DarkScreenActivity> controller =
                Robolectric.buildActivity(DarkScreenActivity.class).setup();
        DarkScreenActivity activity = controller.get();

        // Repeated launch via onNewIntent reuses the active instance cleanly
        controller.newIntent(new Intent(activity, DarkScreenActivity.class));
        assertFalse(activity.isFinishing());
        assertEquals(0.0f, activity.getWindow().getAttributes().screenBrightness, 0.0001f);

        // Accessibility/TalkBack click action exits safely
        View root = activity.findViewById(R.id.dark_screen_root);
        assertTrue(root.performClick());
        assertTrue(activity.isFinishing());
        assertEquals(0, activity.getWindow().getAttributes().flags
                & WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        controller.pause().stop().destroy();
    }

    @Test
    @Config(sdk = {27})
    @SuppressWarnings("deprecation")
    public void worksOnApi27AndExitsOnBackPressRestoringBrightness() {
        ActivityController<DarkScreenActivity> controller =
                Robolectric.buildActivity(DarkScreenActivity.class).setup();
        DarkScreenActivity activity = controller.get();
        float original = activity.getSavedPreviousBrightness();

        assertFalse(activity.isFinishing());
        activity.onBackPressed();
        assertTrue(activity.isFinishing());
        assertEquals(original, activity.getWindow().getAttributes().screenBrightness, 0.0001f);
        assertEquals(0, activity.getWindow().getAttributes().flags
                & WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        controller.pause().stop().destroy();
    }

    private static void dispatchTap(View target, long downTimeMs, float x, float y) {
        MotionEvent down = MotionEvent.obtain(downTimeMs, downTimeMs, MotionEvent.ACTION_DOWN, x, y, 0);
        MotionEvent up = MotionEvent.obtain(downTimeMs, downTimeMs + 25L, MotionEvent.ACTION_UP, x, y, 0);
        target.dispatchTouchEvent(down);
        target.dispatchTouchEvent(up);
        down.recycle();
        up.recycle();
    }
}
