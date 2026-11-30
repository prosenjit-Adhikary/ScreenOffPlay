package com.minimal.screenoff;

import static org.junit.Assert.assertEquals;

import android.content.Context;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {34})
public class TileModePreferencesTest {
    private Context context;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        TileModePreferences.resetForTesting(context);
    }

    @After
    public void tearDown() {
        TileModePreferences.resetForTesting(context);
    }

    @Test
    public void defaultModeMatchesApiCapability() {
        assertEquals(TileModePreferences.TileMode.DARK_SCREEN,
                TileModePreferences.getDefaultMode(26));
        assertEquals(TileModePreferences.TileMode.DARK_SCREEN,
                TileModePreferences.getDefaultMode(27));
        assertEquals(TileModePreferences.TileMode.NATIVE_LOCK,
                TileModePreferences.getDefaultMode(28));
        assertEquals(TileModePreferences.TileMode.NATIVE_LOCK,
                TileModePreferences.getDefaultMode(34));
    }

    @Test
    public void setTileModePersistsToSharedPreferencesForRestartAndReboot() {
        assertEquals(TileModePreferences.TileMode.NATIVE_LOCK,
                TileModePreferences.getTileMode(context));

        TileModePreferences.setTileMode(context, TileModePreferences.TileMode.DARK_SCREEN);
        assertEquals(
                TileModePreferences.TileMode.DARK_SCREEN.name(),
                context.getSharedPreferences("screenoff_prefs", Context.MODE_PRIVATE)
                        .getString("qs_tile_mode", null)
        );
        assertEquals(TileModePreferences.TileMode.DARK_SCREEN,
                TileModePreferences.getTileMode(context));

        TileModePreferences.setTileMode(context, TileModePreferences.TileMode.NATIVE_LOCK);
        assertEquals(TileModePreferences.TileMode.NATIVE_LOCK,
                TileModePreferences.getTileMode(context));
    }
}
