package com.minimal.screenoff;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.ComponentName;
import android.content.Context;
import android.provider.Settings;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ServiceController;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {34})
public class BlackoutTileServiceTest {

    public static class TestableTileService extends BlackoutTileService {
        int openMainCount = 0;
        int openDarkScreenCount = 0;
        long nowElapsedMs = 10_000L;

        @Override
        protected long getElapsedRealtimeMs() {
            return nowElapsedMs;
        }

        @Override
        protected void openMainActivity() {
            openMainCount++;
        }

        @Override
        protected void openDarkScreenActivity() {
            openDarkScreenCount++;
        }
    }

    private Context context;
    private ServiceController<TestableTileService> tileController;
    private TestableTileService tileService;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        ScreenOffStateStore.getInstance().resetForTesting();
        TileModePreferences.resetForTesting(context);
        tileController = Robolectric.buildService(TestableTileService.class);
        tileService = tileController.create().get();
    }

    @After
    public void tearDown() {
        // Robolectric 4.12.2 ShadowTileService does not extend ShadowService, so
        // ServiceController.destroy() throws ClassCastException inside Service.onDestroy().
        ScreenOffStateStore.getInstance().resetForTesting();
        TileModePreferences.resetForTesting(context);
    }

    @Test
    @Config(sdk = {27})
    public void defaultTileOnApi27UsesDarkScreenModeWithoutError() {
        tileService.onTileAdded();
        tileService.onStartListening();
        tileService.onClick();

        assertEquals(1, tileService.openDarkScreenCount);
        assertEquals(0, tileService.openMainCount);
    }

    @Test
    @Config(sdk = {27})
    public void explicitNativeModeOnApi27OpensMainActivityAndRecordsUnsupported() {
        TileModePreferences.setTileMode(context, TileModePreferences.TileMode.NATIVE_LOCK);
        tileService.onStartListening();
        tileService.onClick();

        assertEquals(1, tileService.openMainCount);
        assertEquals(0, tileService.openDarkScreenCount);
        assertEquals(
                ScreenOffStateStore.EventCode.API_UNSUPPORTED,
                ScreenOffStateStore.getInstance().snapshot(context, false).lastEvent
        );
    }

    @Test
    public void clickingTileInDarkScreenModeLaunchesDarkScreenWithoutAccessibility() {
        TileModePreferences.setTileMode(context, TileModePreferences.TileMode.DARK_SCREEN);
        tileService.onClick();

        assertEquals(1, tileService.openDarkScreenCount);
        assertEquals(0, tileService.openMainCount);
    }

    @Test
    public void rapidRepeatedTileTapsWithinDebounceWindowExecuteOnlyOnce() {
        TileModePreferences.setTileMode(context, TileModePreferences.TileMode.DARK_SCREEN);

        tileService.nowElapsedMs = 1_000L;
        tileService.onClick();
        assertEquals(1, tileService.openDarkScreenCount);

        // Rapid second tap inside 750ms debounce window is ignored
        tileService.nowElapsedMs = 1_300L;
        tileService.onClick();
        assertEquals(1, tileService.openDarkScreenCount);

        // Tap after 750ms window executes normally
        tileService.nowElapsedMs = 1_800L;
        tileService.onClick();
        assertEquals(2, tileService.openDarkScreenCount);
    }

    @Test
    public void clickingTileWhenDisabledOpensMainActivity() {
        Settings.Secure.putInt(context.getContentResolver(), Settings.Secure.ACCESSIBILITY_ENABLED, 0);
        tileService.onClick();

        assertEquals(1, tileService.openMainCount);
        assertEquals(
                ScreenOffStateStore.EventCode.SERVICE_DISABLED,
                ScreenOffStateStore.getInstance().snapshot(context, true).lastEvent
        );
    }

    @Test
    public void clickingTileWhenEnabledButDisconnectedRecordsDisconnected() {
        Settings.Secure.putInt(context.getContentResolver(), Settings.Secure.ACCESSIBILITY_ENABLED, 1);
        Settings.Secure.putString(
                context.getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
                new ComponentName(context, ScreenOffAccessibilityService.class).flattenToString()
        );

        tileService.onClick();

        assertEquals(1, tileService.openMainCount);
        assertEquals(
                ScreenOffStateStore.EventCode.SERVICE_DISCONNECTED,
                ScreenOffStateStore.getInstance().snapshot(context, true).lastEvent
        );
    }

    @Test
    public void clickingTileWhenConnectedTriggersLockWithoutDuplicateExecution() {
        ServiceController<ScreenOffAccessibilityServiceTest.TestableAccessibilityService> accController =
                Robolectric.buildService(ScreenOffAccessibilityServiceTest.TestableAccessibilityService.class);
        ScreenOffAccessibilityServiceTest.TestableAccessibilityService accService =
                accController.create().get();
        try {
            accService.connectForTest();
            tileService.nowElapsedMs = 5_000L;
            tileService.onClick();
            tileService.nowElapsedMs = 5_200L;
            tileService.onClick();

            assertEquals(0, tileService.openMainCount);
            assertEquals(0, tileService.openDarkScreenCount);
            assertEquals(1, accService.lockAttempts);
            assertTrue(accService.getWakeLockCoordinatorForTesting().isWakeLockActive());
            assertEquals(
                    ScreenOffStateStore.EventCode.LOCK_SUCCEEDED,
                    ScreenOffStateStore.getInstance().snapshot(context, true).lastEvent
            );
        } finally {
            accController.destroy();
            assertFalse(accService.getWakeLockCoordinatorForTesting().isWakeLockActive());
        }
    }
}
