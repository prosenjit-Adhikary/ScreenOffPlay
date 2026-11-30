package com.minimal.screenoff;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;

/**
 * Persists the user's preferred Quick Settings tile action between
 * Mode 1 (in-app Dark Screen) and Mode 2 (Native Accessibility Screen Lock).
 */
public final class TileModePreferences {
    public enum TileMode {
        DARK_SCREEN,
        NATIVE_LOCK
    }

    private static final String PREFS_NAME = "screenoff_prefs";
    private static final String KEY_TILE_MODE = "qs_tile_mode";

    private TileModePreferences() {}

    public static TileMode getDefaultMode() {
        return getDefaultMode(Build.VERSION.SDK_INT);
    }

    public static TileMode getDefaultMode(int sdkInt) {
        return CompatibilityHelper.isLockScreenSupported(sdkInt)
                ? TileMode.NATIVE_LOCK
                : TileMode.DARK_SCREEN;
    }

    public static TileMode getTileMode(Context context) {
        if (context == null) {
            return getDefaultMode();
        }
        SharedPreferences prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String raw = prefs.getString(KEY_TILE_MODE, null);
        if (TileMode.DARK_SCREEN.name().equals(raw)) {
            return TileMode.DARK_SCREEN;
        }
        if (TileMode.NATIVE_LOCK.name().equals(raw)) {
            return TileMode.NATIVE_LOCK;
        }
        return getDefaultMode();
    }

    public static void setTileMode(Context context, TileMode mode) {
        if (context == null || mode == null) {
            return;
        }
        context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_TILE_MODE, mode.name())
                .apply();
        ScreenOffAccessibilityService.requestTileRefresh(context);
    }

    public static void resetForTesting(Context context) {
        if (context == null) {
            return;
        }
        context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .clear()
                .apply();
    }
}
