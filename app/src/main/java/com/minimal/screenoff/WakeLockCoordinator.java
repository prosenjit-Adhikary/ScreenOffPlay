package com.minimal.screenoff;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.PowerManager;
import android.os.SystemClock;

/**
 * Coordinates a bounded {@link PowerManager#PARTIAL_WAKE_LOCK} (max 2 hours)
 * and guarantees idempotent release on {@link Intent#ACTION_SCREEN_ON},
 * lock failure, service interruption/destruction, or manual release.
 */
public final class WakeLockCoordinator {
    public static final long MAX_WAKE_LOCK_TIMEOUT_MS = 2L * 60L * 60L * 1000L; // 2 hours
    public static final String WAKE_LOCK_TAG = "com.minimal.screenoff:ScreenOffPlayWakeLock";

    public interface ReleaseCallback {
        void onWakeLockReleased(String reason);
    }

    private final Context appContext;
    private final ReleaseCallback releaseCallback;

    private PowerManager.WakeLock wakeLock;
    private BroadcastReceiver screenOnReceiver;
    private boolean receiverRegistered = false;
    private long expiresAtElapsedMs = 0L;

    public WakeLockCoordinator(Context context, ReleaseCallback releaseCallback) {
        this.appContext = context.getApplicationContext();
        this.releaseCallback = releaseCallback;
    }

    public static long clampTimeoutMs(long requestedTimeoutMs) {
        if (requestedTimeoutMs <= 0L || requestedTimeoutMs > MAX_WAKE_LOCK_TIMEOUT_MS) {
            return MAX_WAKE_LOCK_TIMEOUT_MS;
        }
        return requestedTimeoutMs;
    }

    public synchronized boolean acquire(long requestedTimeoutMs) {
        PowerManager powerManager = (PowerManager) appContext.getSystemService(Context.POWER_SERVICE);
        if (powerManager == null) {
            return false;
        }

        long timeoutMs = clampTimeoutMs(requestedTimeoutMs);

        if (wakeLock == null) {
            wakeLock = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, WAKE_LOCK_TAG);
            wakeLock.setReferenceCounted(false);
        }

        try {
            registerScreenOnReceiverIfNeeded();
            wakeLock.acquire(timeoutMs);
            if (!wakeLock.isHeld()) {
                releaseInternal("acquire_not_held", false);
                return false;
            }
            expiresAtElapsedMs = SystemClock.elapsedRealtime() + timeoutMs;
            ScreenOffStateStore.getInstance().setWakeLockState(true, expiresAtElapsedMs);
            return true;
        } catch (RuntimeException ignored) {
            releaseInternal("acquire_failed", false);
            return false;
        }
    }

    public synchronized void release(String reason) {
        releaseInternal(reason, true);
    }

    private void releaseInternal(String reason, boolean notifyCallback) {
        boolean wasActive = receiverRegistered || expiresAtElapsedMs > 0L
                || (wakeLock != null && wakeLock.isHeld());

        unregisterScreenOnReceiverSafely();
        if (wakeLock != null) {
            try {
                if (wakeLock.isHeld()) {
                    wakeLock.release();
                }
            } catch (RuntimeException ignored) {
                // Defensive catch if system already timed out or released the wake lock.
            }
        }
        expiresAtElapsedMs = 0L;
        ScreenOffStateStore.getInstance().setWakeLockState(false, 0L);

        if (notifyCallback && wasActive && releaseCallback != null) {
            releaseCallback.onWakeLockReleased(reason);
        }
    }

    public synchronized boolean isWakeLockActive() {
        if (wakeLock == null) {
            return false;
        }
        boolean held = wakeLock.isHeld();
        if (!held) {
            if (receiverRegistered || expiresAtElapsedMs > 0L) {
                unregisterScreenOnReceiverSafely();
                expiresAtElapsedMs = 0L;
                ScreenOffStateStore.getInstance().setWakeLockState(false, 0L);
            }
            return false;
        }
        return true;
    }

    public synchronized long getExpiresAtElapsedMs() {
        return isWakeLockActive() ? expiresAtElapsedMs : 0L;
    }

    public synchronized boolean isScreenOnReceiverRegistered() {
        return receiverRegistered;
    }

    private void registerScreenOnReceiverIfNeeded() {
        if (receiverRegistered) {
            return;
        }
        screenOnReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (intent != null && Intent.ACTION_SCREEN_ON.equals(intent.getAction())) {
                    release("screen_on");
                }
            }
        };
        IntentFilter filter = new IntentFilter(Intent.ACTION_SCREEN_ON);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            appContext.registerReceiver(screenOnReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            appContext.registerReceiver(screenOnReceiver, filter);
        }
        receiverRegistered = true;
    }

    private void unregisterScreenOnReceiverSafely() {
        if (screenOnReceiver != null && receiverRegistered) {
            try {
                appContext.unregisterReceiver(screenOnReceiver);
            } catch (IllegalArgumentException | IllegalStateException ignored) {
                // Receiver may already have been unregistered.
            }
        }
        screenOnReceiver = null;
        receiverRegistered = false;
    }
}
