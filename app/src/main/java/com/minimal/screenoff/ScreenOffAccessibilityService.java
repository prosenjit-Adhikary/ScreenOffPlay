package com.minimal.screenoff;

import android.accessibilityservice.AccessibilityService;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.service.quicksettings.TileService;
import android.view.accessibility.AccessibilityEvent;

/**
 * Privacy-minimal AccessibilityService whose sole responsibility is invoking
 * {@link AccessibilityService#GLOBAL_ACTION_LOCK_SCREEN} on explicit user request
 * while coordinating a bounded partial CPU wake lock.
 */
public class ScreenOffAccessibilityService extends AccessibilityService {
    private static final Object LOCK_GUARD = new Object();
    private static volatile ScreenOffAccessibilityService activeInstance;
    private WakeLockCoordinator wakeLockCoordinator;

    @Override
    public void onCreate() {
        super.onCreate();
        ensureCoordinator();
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        WakeLockCoordinator coordinator = ensureCoordinator();
        activeInstance = this;
        ScreenOffStateStore.getInstance().setServiceConnected(true);
        if (!coordinator.isWakeLockActive()) {
            ScreenOffStateStore.getInstance().setWakeLockState(false, 0L);
        }
        requestTileRefresh(this);
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // Intentionally empty: zero event subscriptions and zero screen-content inspection.
    }

    @Override
    public void onInterrupt() {
        releaseCoordinatorOnStop("service_interrupted");
        requestTileRefresh(this);
    }

    @Override
    public boolean onUnbind(Intent intent) {
        releaseCoordinatorOnStop("service_unbound");
        if (activeInstance == this) {
            activeInstance = null;
        }
        ScreenOffStateStore.getInstance().setServiceConnected(false);
        requestTileRefresh(this);
        return super.onUnbind(intent);
    }

    @Override
    public void onDestroy() {
        releaseCoordinatorOnStop("service_destroyed");
        if (activeInstance == this) {
            activeInstance = null;
        }
        ScreenOffStateStore.getInstance().setServiceConnected(false);
        requestTileRefresh(this);
        super.onDestroy();
    }

    public static boolean isConnected() {
        return activeInstance != null;
    }

    public static boolean requestLock(Context context) {
        synchronized (LOCK_GUARD) {
            if (!isApiSupported()) {
                ScreenOffStateStore.getInstance().recordEvent(
                        ScreenOffStateStore.EventCode.API_UNSUPPORTED, true);
                requestTileRefresh(context);
                return false;
            }

            ScreenOffAccessibilityService service = activeInstance;
            if (service == null) {
                boolean enabledInSettings = CompatibilityHelper.isAccessibilityServiceEnabled(context);
                ScreenOffStateStore.getInstance().recordEvent(
                        enabledInSettings
                                ? ScreenOffStateStore.EventCode.SERVICE_DISCONNECTED
                                : ScreenOffStateStore.EventCode.SERVICE_DISABLED,
                        true
                );
                requestTileRefresh(context);
                return false;
            }

            return service.lockScreenAndKeepCpuAwake();
        }
    }

    public static void releaseWakeLock(Context context, String reason) {
        ScreenOffAccessibilityService service = activeInstance;
        if (service != null) {
            service.ensureCoordinator().release(reason);
        } else {
            ScreenOffStateStore.getInstance().setWakeLockState(false, 0L);
        }
        requestTileRefresh(context);
    }

    public boolean lockScreenAndKeepCpuAwake() {
        if (!isApiSupported()) {
            ScreenOffStateStore.getInstance().recordEvent(
                    ScreenOffStateStore.EventCode.API_UNSUPPORTED, true);
            requestTileRefresh(this);
            return false;
        }

        WakeLockCoordinator coordinator = ensureCoordinator();
        if (!coordinator.acquire(WakeLockCoordinator.MAX_WAKE_LOCK_TIMEOUT_MS)) {
            ScreenOffStateStore.getInstance().recordEvent(
                    ScreenOffStateStore.EventCode.WAKELOCK_ACQUIRE_FAILED, true);
            requestTileRefresh(this);
            return false;
        }

        boolean locked = false;
        try {
            locked = performLockGlobalAction();
        } catch (RuntimeException ignored) {
            locked = false;
        }

        if (!locked) {
            coordinator.release("lock_action_failed");
            ScreenOffStateStore.getInstance().recordEvent(
                    ScreenOffStateStore.EventCode.LOCK_FAILED, true);
            requestTileRefresh(this);
            return false;
        }

        ScreenOffStateStore.getInstance().recordEvent(
                ScreenOffStateStore.EventCode.LOCK_SUCCEEDED, false);
        requestTileRefresh(this);
        return true;
    }

    protected boolean performLockGlobalAction() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            return performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN);
        }
        return false;
    }

    protected static boolean isApiSupported() {
        return CompatibilityHelper.isLockScreenSupported();
    }

    WakeLockCoordinator getWakeLockCoordinatorForTesting() {
        return ensureCoordinator();
    }

    private WakeLockCoordinator ensureCoordinator() {
        if (wakeLockCoordinator == null) {
            wakeLockCoordinator = new WakeLockCoordinator(this, reason -> {
                if ("screen_on".equals(reason)) {
                    ScreenOffStateStore.getInstance().recordEvent(
                            ScreenOffStateStore.EventCode.WAKELOCK_RELEASED_SCREEN_ON, false);
                } else if ("manual".equals(reason)) {
                    ScreenOffStateStore.getInstance().recordEvent(
                            ScreenOffStateStore.EventCode.WAKELOCK_RELEASED_MANUAL, false);
                } else if (reason != null && reason.startsWith("service_")) {
                    ScreenOffStateStore.getInstance().recordEvent(
                            ScreenOffStateStore.EventCode.WAKELOCK_RELEASED_SERVICE_STOP, false);
                }
                requestTileRefresh(this);
            });
        }
        return wakeLockCoordinator;
    }

    private void releaseCoordinatorOnStop(String reason) {
        if (wakeLockCoordinator != null) {
            wakeLockCoordinator.release(reason);
        }
    }

    static void requestTileRefresh(Context context) {
        if (context == null) {
            return;
        }
        try {
            TileService.requestListeningState(
                    context.getApplicationContext(),
                    new ComponentName(context.getApplicationContext(), BlackoutTileService.class)
            );
        } catch (RuntimeException ignored) {
            // Safe fallback if system tile manager is unavailable in tests or background state.
        }
    }
}
