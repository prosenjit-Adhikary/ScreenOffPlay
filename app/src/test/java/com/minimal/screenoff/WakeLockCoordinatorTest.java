package com.minimal.screenoff;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Application;
import android.content.Context;
import android.content.Intent;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowApplication;
import org.robolectric.shadows.ShadowLooper;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {34})
public class WakeLockCoordinatorTest {
    private Context context;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        ScreenOffStateStore.getInstance().resetForTesting();
    }

    @Test
    public void timeoutIsBoundedToTwoHoursMaximum() {
        long twoHoursMs = WakeLockCoordinator.MAX_WAKE_LOCK_TIMEOUT_MS;
        assertEquals(7_200_000L, twoHoursMs);
        assertEquals(twoHoursMs, WakeLockCoordinator.clampTimeoutMs(0L));
        assertEquals(twoHoursMs, WakeLockCoordinator.clampTimeoutMs(-5000L));
        assertEquals(twoHoursMs, WakeLockCoordinator.clampTimeoutMs(twoHoursMs + 60_000L));
        assertEquals(30_000L, WakeLockCoordinator.clampTimeoutMs(30_000L));
    }

    @Test
    public void acquireRegistersReceiverAndScreenOnBroadcastReleasesWakeLock() {
        List<String> reasons = new ArrayList<>();
        WakeLockCoordinator coordinator = new WakeLockCoordinator(context, reasons::add);

        assertTrue(coordinator.acquire(WakeLockCoordinator.MAX_WAKE_LOCK_TIMEOUT_MS));
        assertTrue(coordinator.isWakeLockActive());
        assertTrue(coordinator.isScreenOnReceiverRegistered());
        assertTrue(ScreenOffStateStore.getInstance().snapshot(context, true).wakeLockActive);

        context.sendBroadcast(new Intent(Intent.ACTION_SCREEN_ON));
        ShadowLooper.idleMainLooper();

        assertFalse(coordinator.isWakeLockActive());
        assertFalse(coordinator.isScreenOnReceiverRegistered());
        assertFalse(ScreenOffStateStore.getInstance().snapshot(context, true).wakeLockActive);
        assertEquals(1, reasons.size());
        assertEquals("screen_on", reasons.get(0));
    }

    @Test
    public void repeatedAcquireDoesNotStackAndReleaseIsIdempotent() {
        List<String> reasons = new ArrayList<>();
        WakeLockCoordinator coordinator = new WakeLockCoordinator(context, reasons::add);

        assertTrue(coordinator.acquire(60_000L));
        assertTrue(coordinator.acquire(120_000L));
        assertTrue(coordinator.isWakeLockActive());

        coordinator.release("manual");
        assertFalse(coordinator.isWakeLockActive());
        assertFalse(coordinator.isScreenOnReceiverRegistered());

        // Second release must be a safe no-op without extra callbacks or crashes.
        coordinator.release("manual");
        assertEquals(1, reasons.size());
        assertEquals("manual", reasons.get(0));
    }

    @Test
    public void repeatedLockUnlockCyclesLeaveZeroLeakedReceivers() {
        ShadowApplication shadowApp = Shadows.shadowOf((Application) context);
        int baselineReceivers = countScreenOnReceivers(shadowApp);

        List<String> reasons = new ArrayList<>();
        WakeLockCoordinator coordinator = new WakeLockCoordinator(context, reasons::add);

        for (int i = 0; i < 5; i++) {
            assertTrue(coordinator.acquire(60_000L));
            assertEquals(baselineReceivers + 1, countScreenOnReceivers(shadowApp));

            if (i % 2 == 0) {
                context.sendBroadcast(new Intent(Intent.ACTION_SCREEN_ON));
                ShadowLooper.idleMainLooper();
            } else {
                coordinator.release("manual");
            }

            assertFalse(coordinator.isWakeLockActive());
            assertFalse(coordinator.isScreenOnReceiverRegistered());
            assertEquals(baselineReceivers, countScreenOnReceivers(shadowApp));
        }
        assertEquals(5, reasons.size());
    }

    private static int countScreenOnReceivers(ShadowApplication shadowApp) {
        int count = 0;
        for (ShadowApplication.Wrapper wrapper : shadowApp.getRegisteredReceivers()) {
            if (wrapper.intentFilter != null
                    && wrapper.intentFilter.hasAction(Intent.ACTION_SCREEN_ON)) {
                count++;
            }
        }
        return count;
    }
}
