package com.minimal.screenoff;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

/**
 * MODE 1: DARK SCREEN.
 *
 * Dedicated pure-black (#000000) in-app fullscreen Activity using
 * {@link WindowManager.LayoutParams#FLAG_KEEP_SCREEN_ON} and minimum window brightness (0.0f).
 *
 * Restores prior window brightness and clears {@link WindowManager.LayoutParams#FLAG_KEEP_SCREEN_ON}
 * on exit, pause, or destroy. Supports GestureDetector double-tap (with movement-slop filtering),
 * Back navigation (including API 33+ predictive back), and TalkBack click activation.
 * Never uses SYSTEM_ALERT_WINDOW, never holds a PARTIAL_WAKE_LOCK, and never interferes
 * with other applications, emergency calls, authentication, or payment apps.
 */
public class DarkScreenActivity extends Activity {
    public static final long DOUBLE_TAP_WINDOW_MS = 400L;
    private static final String STATE_PREVIOUS_BRIGHTNESS = "state_previous_brightness";

    private TextView hintView;
    private long lastTapTimeMs = 0L;
    private float previousBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
    private boolean previousBrightnessCaptured = false;
    private boolean exiting = false;
    private GestureDetector gestureDetector;
    private Object onBackInvokedCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (savedInstanceState != null && savedInstanceState.containsKey(STATE_PREVIOUS_BRIGHTNESS)) {
            previousBrightness = savedInstanceState.getFloat(
                    STATE_PREVIOUS_BRIGHTNESS,
                    WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            );
            previousBrightnessCaptured = true;
        } else {
            Window window = getWindow();
            if (window != null) {
                previousBrightness = window.getAttributes().screenBrightness;
                previousBrightnessCaptured = true;
            }
        }

        gestureDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDown(MotionEvent e) {
                return true;
            }

            @Override
            public boolean onDoubleTap(MotionEvent e) {
                lastTapTimeMs = 0L;
                exitDarkScreen();
                return true;
            }

            @Override
            public boolean onSingleTapConfirmed(MotionEvent e) {
                showExitHint();
                return true;
            }
        });

        DarkScreenSurfaceView root = new DarkScreenSurfaceView(this);
        root.setId(R.id.dark_screen_root);
        root.setBackgroundColor(Color.BLACK);
        root.setClickable(true);
        root.setFocusable(true);
        root.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        root.setContentDescription(getString(R.string.cd_dark_screen_surface));

        hintView = new TextView(this);
        hintView.setId(R.id.dark_screen_hint);
        hintView.setText(R.string.dark_screen_hint);
        hintView.setTextColor(0xFF64748B);
        hintView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        hintView.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams hintParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
        );
        root.addView(hintView, hintParams);

        hintView.animate().alpha(0f).setStartDelay(1800L).setDuration(500L).start();

        setContentView(root);
        registerBackCallbackIfSupported();
        applyDarkScreenWindowState();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        exiting = false;
        applyDarkScreenWindowState();
        showExitHint();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!exiting && !isFinishing()) {
            applyDarkScreenWindowState();
            ScreenOffStateStore.getInstance().setDarkScreenActive(true);
            ScreenOffAccessibilityService.requestTileRefresh(this);
        }
    }

    @Override
    protected void onPause() {
        ScreenOffStateStore.getInstance().setDarkScreenActive(false);
        ScreenOffAccessibilityService.requestTileRefresh(this);
        restoreWindowState();
        super.onPause();
    }

    @Override
    protected void onStop() {
        ScreenOffStateStore.getInstance().setDarkScreenActive(false);
        restoreWindowState();
        super.onStop();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        if (previousBrightnessCaptured) {
            outState.putFloat(STATE_PREVIOUS_BRIGHTNESS, previousBrightness);
        }
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {
        ScreenOffStateStore.getInstance().setDarkScreenActive(false);
        restoreWindowState();
        unregisterBackCallbackIfSupported();
        super.onDestroy();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus && !exiting && !isFinishing()) {
            applyImmersiveSystemBars();
        }
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onBackPressed() {
        exitDarkScreen();
    }

    @Override
    public void finish() {
        exiting = true;
        ScreenOffStateStore.getInstance().setDarkScreenActive(false);
        restoreWindowState();
        super.finish();
    }

    void handleTap(long nowElapsedMs) {
        if (lastTapTimeMs > 0L && (nowElapsedMs - lastTapTimeMs) <= DOUBLE_TAP_WINDOW_MS) {
            lastTapTimeMs = 0L;
            exitDarkScreen();
            return;
        }
        lastTapTimeMs = nowElapsedMs;
        showExitHint();
    }

    float getSavedPreviousBrightness() {
        return previousBrightness;
    }

    protected void exitDarkScreen() {
        if (!exiting && !isFinishing()) {
            exiting = true;
            finish();
        }
    }

    private void showExitHint() {
        if (hintView != null) {
            hintView.animate().cancel();
            hintView.setAlpha(1f);
            hintView.animate().alpha(0f).setStartDelay(1200L).setDuration(400L).start();
        }
    }

    private void applyDarkScreenWindowState() {
        Window window = getWindow();
        if (window != null) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            WindowManager.LayoutParams params = window.getAttributes();
            params.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_OFF;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                params.layoutInDisplayCutoutMode =
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            }
            window.setAttributes(params);
        }
        applyImmersiveSystemBars();
    }

    private void restoreWindowState() {
        if (hintView != null) {
            hintView.animate().cancel();
        }
        lastTapTimeMs = 0L;
        Window window = getWindow();
        if (window != null) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            if (previousBrightnessCaptured) {
                WindowManager.LayoutParams params = window.getAttributes();
                params.screenBrightness = previousBrightness;
                window.setAttributes(params);
            }
        }
    }

    private void applyImmersiveSystemBars() {
        Window window = getWindow();
        if (window == null) {
            return;
        }
        View decorView = window.getDecorView();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController controller = decorView.getWindowInsetsController();
            if (controller != null) {
                controller.hide(WindowInsets.Type.statusBars()
                        | WindowInsets.Type.navigationBars());
                controller.setSystemBarsBehavior(
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                );
            }
        } else {
            applyLegacyImmersiveFlags(decorView);
        }
    }

    @SuppressWarnings("deprecation")
    private void applyLegacyImmersiveFlags(View decorView) {
        decorView.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
        );
    }

    private void registerBackCallbackIfSupported() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && onBackInvokedCallback == null) {
            OnBackInvokedCallback callback = this::exitDarkScreen;
            onBackInvokedCallback = callback;
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    OnBackInvokedDispatcher.PRIORITY_DEFAULT,
                    callback
            );
        }
    }

    private void unregisterBackCallbackIfSupported() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && onBackInvokedCallback != null) {
            getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(
                    (OnBackInvokedCallback) onBackInvokedCallback
            );
            onBackInvokedCallback = null;
        }
    }

    private final class DarkScreenSurfaceView extends FrameLayout {
        DarkScreenSurfaceView(DarkScreenActivity context) {
            super(context);
        }

        @SuppressLint("ClickableViewAccessibility")
        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event != null && gestureDetector != null) {
                gestureDetector.onTouchEvent(event);
            }
            return true;
        }

        @Override
        public boolean performClick() {
            super.performClick();
            exitDarkScreen();
            return true;
        }
    }
}
