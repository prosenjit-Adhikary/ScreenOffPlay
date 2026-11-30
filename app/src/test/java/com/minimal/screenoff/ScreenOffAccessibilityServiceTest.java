package com.minimal.screenoff;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ServiceController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {34})
public class ScreenOffAccessibilityServiceTest {

    public static class TestableAccessibilityService extends ScreenOffAccessibilityService {
        boolean lockResult = true;
        boolean throwOnLock = false;
        int lockAttempts = 0;

        public void connectForTest() {
            onServiceConnected();
        }

        @Override
        protected boolean performLockGlobalAction() {
            lockAttempts++;
            if (throwOnLock) {
                throw new IllegalStateException("Simulated lock exception");
            }
            return lockResult;
        }
    }

    private ServiceController<TestableAccessibilityService> controller;
    private TestableAccessibilityService service;
    private Context context;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        ScreenOffStateStore.getInstance().resetForTesting();
        controller = Robolectric.buildService(TestableAccessibilityService.class);
        service = controller.create().get();
    }

    @After
    public void tearDown() {
        controller.destroy();
        ScreenOffStateStore.getInstance().resetForTesting();
    }

    @Test
    public void lockSucceedsAndReleasesWakeLockWhenScreenTurnsOn() {
        service.connectForTest();
        assertTrue(ScreenOffAccessibilityService.isConnected());

        assertTrue(ScreenOffAccessibilityService.requestLock(context));
        assertEquals(1, service.lockAttempts);
        assertTrue(service.getWakeLockCoordinatorForTesting().isWakeLockActive());
        assertEquals(
                ScreenOffStateStore.EventCode.LOCK_SUCCEEDED,
                ScreenOffStateStore.getInstance().snapshot(context, true).lastEvent
        );

        context.sendBroadcast(new Intent(Intent.ACTION_SCREEN_ON));
        ShadowLooper.idleMainLooper();

        assertFalse(service.getWakeLockCoordinatorForTesting().isWakeLockActive());
        assertEquals(
                ScreenOffStateStore.EventCode.WAKELOCK_RELEASED_SCREEN_ON,
                ScreenOffStateStore.getInstance().snapshot(context, true).lastEvent
        );
    }

    @Test
    public void failedGlobalActionImmediatelyReleasesWakeLock() {
        service.connectForTest();
        service.lockResult = false;

        assertFalse(ScreenOffAccessibilityService.requestLock(context));
        assertFalse(service.getWakeLockCoordinatorForTesting().isWakeLockActive());
        assertFalse(service.getWakeLockCoordinatorForTesting().isScreenOnReceiverRegistered());
        ScreenOffStateStore.StatusSnapshot snapshot =
                ScreenOffStateStore.getInstance().snapshot(context, true);
        assertEquals(ScreenOffStateStore.EventCode.LOCK_FAILED, snapshot.lastEvent);
        assertTrue(snapshot.lastEventIsError);
    }

    @Test
    public void exceptionInGlobalActionRollsBackWakeLockSafely() {
        service.connectForTest();
        service.throwOnLock = true;

        assertFalse(ScreenOffAccessibilityService.requestLock(context));
        assertFalse(service.getWakeLockCoordinatorForTesting().isWakeLockActive());
        assertEquals(
                ScreenOffStateStore.EventCode.LOCK_FAILED,
                ScreenOffStateStore.getInstance().snapshot(context, true).lastEvent
        );
    }

    @Test
    public void interruptUnbindAndDestroyAlwaysReleaseWakeLock() {
        service.connectForTest();
        assertTrue(ScreenOffAccessibilityService.requestLock(context));
        assertTrue(service.getWakeLockCoordinatorForTesting().isWakeLockActive());

        service.onInterrupt();
        assertFalse(service.getWakeLockCoordinatorForTesting().isWakeLockActive());

        assertTrue(ScreenOffAccessibilityService.requestLock(context));
        assertTrue(service.getWakeLockCoordinatorForTesting().isWakeLockActive());

        service.onUnbind(new Intent());
        assertFalse(service.getWakeLockCoordinatorForTesting().isWakeLockActive());
        assertFalse(ScreenOffAccessibilityService.isConnected());
    }

    @Test
    @Config(sdk = {27})
    public void api27RejectsLockWithoutAcquiringWakeLock() {
        service.connectForTest();

        assertFalse(ScreenOffAccessibilityService.requestLock(context));
        assertEquals(0, service.lockAttempts);
        assertFalse(service.getWakeLockCoordinatorForTesting().isWakeLockActive());
        assertEquals(
                ScreenOffStateStore.EventCode.API_UNSUPPORTED,
                ScreenOffStateStore.getInstance().snapshot(context, false).lastEvent
        );
    }
}
