package com.minimal.screenoff;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/**
 * Quick Settings tile supporting both operating modes based on {@link TileModePreferences}:
 * - Mode 1 (DARK_SCREEN): opens {@link DarkScreenActivity} without requiring Accessibility or API 28+.
 * - Mode 2 (NATIVE_LOCK): invokes {@link ScreenOffAccessibilityService#requestLock} on API 28+.
 */
public class BlackoutTileService extends TileService {

    @Override
    public void onStartListening() {
        super.onStartListening();
        updateTileState();
    }

    @Override
    public void onClick() {
        super.onClick();

        TileModePreferences.TileMode tileMode = TileModePreferences.getTileMode(this);
        if (tileMode == TileModePreferences.TileMode.DARK_SCREEN) {
            openDarkScreenActivity();
            updateTileState();
            return;
        }

        if (!isApiSupported()) {
            ScreenOffStateStore.getInstance().recordEvent(
                    ScreenOffStateStore.EventCode.API_UNSUPPORTED, true);
            openMainActivity();
            updateTileState();
            return;
        }

        if (!ScreenOffAccessibilityService.isConnected()) {
            boolean enabledInSettings = CompatibilityHelper.isAccessibilityServiceEnabled(this);
            ScreenOffStateStore.getInstance().recordEvent(
                    enabledInSettings
                            ? ScreenOffStateStore.EventCode.SERVICE_DISCONNECTED
                            : ScreenOffStateStore.EventCode.SERVICE_DISABLED,
                    true
            );
            openMainActivity();
            updateTileState();
            return;
        }

        boolean locked = ScreenOffAccessibilityService.requestLock(this);
        if (!locked) {
            openMainActivity();
        }
        updateTileState();
    }

    protected boolean isApiSupported() {
        return CompatibilityHelper.isLockScreenSupported();
    }

    protected void openMainActivity() {
        openActivityFromTile(MainActivity.class);
    }

    protected void openDarkScreenActivity() {
        openActivityFromTile(DarkScreenActivity.class);
    }

    @SuppressLint("StartActivityAndCollapseDeprecated")
    @SuppressWarnings("deprecation")
    private void openActivityFromTile(Class<? extends Activity> targetActivity) {
        Intent intent = new Intent(this, targetActivity);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            PendingIntent pendingIntent = PendingIntent.getActivity(
                    this,
                    targetActivity.getName().hashCode(),
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
            startActivityAndCollapse(pendingIntent);
        } else {
            startActivityAndCollapse(intent);
        }
    }

    void updateTileState() {
        Tile tile = getQsTile();
        if (tile == null) {
            return;
        }
        TileModePreferences.TileMode tileMode = TileModePreferences.getTileMode(this);
        tile.setLabel(getString(R.string.tile_label));

        if (tileMode == TileModePreferences.TileMode.DARK_SCREEN) {
            tile.setState(Tile.STATE_INACTIVE);
            setTileSubtitle(tile, getString(R.string.tile_subtitle_mode_dark_screen));
            tile.updateTile();
            return;
        }

        ScreenOffStateStore.StatusSnapshot snapshot =
                ScreenOffStateStore.getInstance().snapshot(this, isApiSupported());

        if (!snapshot.apiSupported) {
            tile.setState(Tile.STATE_UNAVAILABLE);
            setTileSubtitle(tile, getString(R.string.tile_subtitle_unsupported));
        } else if (snapshot.serviceConnected && snapshot.wakeLockActive) {
            tile.setState(Tile.STATE_ACTIVE);
            setTileSubtitle(tile, getString(R.string.tile_subtitle_wakelock_active));
        } else if (snapshot.serviceConnected) {
            tile.setState(Tile.STATE_INACTIVE);
            setTileSubtitle(tile, getString(R.string.tile_subtitle_ready));
        } else {
            tile.setState(Tile.STATE_INACTIVE);
            setTileSubtitle(tile, getString(R.string.tile_subtitle_setup_needed));
        }
        tile.updateTile();
    }

    private void setTileSubtitle(Tile tile, CharSequence subtitle) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.setSubtitle(subtitle);
        }
    }
}
