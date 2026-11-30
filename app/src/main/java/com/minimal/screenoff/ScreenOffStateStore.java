package com.minimal.screenoff;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * Thread-safe observable in-memory state store synchronizing the Activity,
 * DarkScreenActivity, AccessibilityService, WakeLockCoordinator, and Quick Settings Tile.
 */
public final class ScreenOffStateStore {
    public enum EventCode {
        NONE,
        LOCK_SUCCEEDED,
        LOCK_FAILED,
        API_UNSUPPORTED,
        SERVICE_DISABLED,
        SERVICE_DISCONNECTED,
        WAKELOCK_ACQUIRE_FAILED,
        WAKELOCK_RELEASED_SCREEN_ON,
        WAKELOCK_RELEASED_MANUAL,
        WAKELOCK_RELEASED_SERVICE_STOP
    }

    public static final class StatusSnapshot {
        public final boolean apiSupported;
        public final boolean serviceEnabledInSettings;
        public final boolean serviceConnected;
        public final boolean wakeLockActive;
        public final long wakeLockExpiresAtElapsedMs;
        public final EventCode lastEvent;
        public final boolean lastEventIsError;
        public final boolean darkScreenActive;

        public StatusSnapshot(
                boolean apiSupported,
                boolean serviceEnabledInSettings,
                boolean serviceConnected,
                boolean wakeLockActive,
                long wakeLockExpiresAtElapsedMs,
                EventCode lastEvent,
                boolean lastEventIsError
        ) {
            this(apiSupported, serviceEnabledInSettings, serviceConnected,
                    wakeLockActive, wakeLockExpiresAtElapsedMs, lastEvent, lastEventIsError, false);
        }

        public StatusSnapshot(
                boolean apiSupported,
                boolean serviceEnabledInSettings,
                boolean serviceConnected,
                boolean wakeLockActive,
                long wakeLockExpiresAtElapsedMs,
                EventCode lastEvent,
                boolean lastEventIsError,
                boolean darkScreenActive
        ) {
            this.apiSupported = apiSupported;
            this.serviceEnabledInSettings = serviceEnabledInSettings;
            this.serviceConnected = serviceConnected;
            this.wakeLockActive = wakeLockActive;
            this.wakeLockExpiresAtElapsedMs = wakeLockExpiresAtElapsedMs;
            this.lastEvent = lastEvent;
            this.lastEventIsError = lastEventIsError;
            this.darkScreenActive = darkScreenActive;
        }

        public int getRemainingMinutes() {
            if (!wakeLockActive || wakeLockExpiresAtElapsedMs <= 0L) {
                return 0;
            }
            long remainingMs = wakeLockExpiresAtElapsedMs - SystemClock.elapsedRealtime();
            if (remainingMs <= 0L) {
                return 0;
            }
            return (int) Math.ceil(remainingMs / 60_000.0);
        }
    }

    public interface Listener {
        void onStateChanged();
    }

    private static final ScreenOffStateStore INSTANCE = new ScreenOffStateStore();
    private final Set<Listener> listeners = new CopyOnWriteArraySet<>();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private volatile boolean serviceConnected = false;
    private volatile boolean wakeLockActive = false;
    private volatile long wakeLockExpiresAtElapsedMs = 0L;
    private volatile EventCode lastEvent = EventCode.NONE;
    private volatile boolean lastEventIsError = false;
    private volatile boolean darkScreenActive = false;

    private ScreenOffStateStore() {}

    public static ScreenOffStateStore getInstance() {
        return INSTANCE;
    }

    public void addListener(Listener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    public void removeListener(Listener listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    public synchronized void setServiceConnected(boolean connected) {
        this.serviceConnected = connected;
        if (!connected) {
            this.wakeLockActive = false;
            this.wakeLockExpiresAtElapsedMs = 0L;
        }
        notifyListeners();
    }

    public synchronized void setWakeLockState(boolean active, long expiresAtElapsedMs) {
        this.wakeLockActive = active;
        this.wakeLockExpiresAtElapsedMs = active ? expiresAtElapsedMs : 0L;
        notifyListeners();
    }

    public synchronized void setDarkScreenActive(boolean active) {
        if (this.darkScreenActive != active) {
            this.darkScreenActive = active;
            notifyListeners();
        }
    }

    public synchronized void recordEvent(EventCode eventCode, boolean isError) {
        this.lastEvent = eventCode != null ? eventCode : EventCode.NONE;
        this.lastEventIsError = isError;
        notifyListeners();
    }

    public synchronized void clearLastEvent() {
        this.lastEvent = EventCode.NONE;
        this.lastEventIsError = false;
        notifyListeners();
    }

    public synchronized void resetForTesting() {
        this.serviceConnected = false;
        this.wakeLockActive = false;
        this.wakeLockExpiresAtElapsedMs = 0L;
        this.lastEvent = EventCode.NONE;
        this.lastEventIsError = false;
        this.darkScreenActive = false;
    }

    public StatusSnapshot snapshot(Context context) {
        return snapshot(context, CompatibilityHelper.isLockScreenSupported());
    }

    public synchronized StatusSnapshot snapshot(Context context, boolean apiSupported) {
        boolean enabled = CompatibilityHelper.isAccessibilityServiceEnabled(context);
        return new StatusSnapshot(
                apiSupported,
                enabled,
                serviceConnected,
                wakeLockActive,
                wakeLockExpiresAtElapsedMs,
                lastEvent,
                lastEventIsError,
                darkScreenActive
        );
    }

    private void notifyListeners() {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            for (Listener listener : listeners) {
                listener.onStateChanged();
            }
        } else {
            mainHandler.post(() -> {
                for (Listener listener : listeners) {
                    listener.onStateChanged();
                }
            });
        }
    }
}
