package com.minimal.screenoff;

import android.app.Activity;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;

/**
 * MODE 1: DARK SCREEN.
 *
 * Dedicated pure-black (#000000) in-app fullscreen Activity using
 * {@link WindowManager.LayoutParams#FLAG_KEEP_SCREEN_ON} and minimum window brightness (0.0f).
 *
 * Never uses SYSTEM_ALERT_WINDOW, never holds a PARTIAL_WAKE_LOCK, and never interferes
 * with other applications, emergency calls, authentication, or payment apps.
 */
public class DarkScreenActivity extends Activity {
    public static final long DOUBLE_TAP_WINDOW_MS = 400L;

    private TextView hintView;
    private long lastTapTimeMs = 0L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Window window = getWindow();
        if (window != null) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            WindowManager.LayoutParams params = window.getAttributes();
            params.screenBrightness = 0.0f;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                params.layoutInDisplayCutoutMode =
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            }
            window.setAttributes(params);
        }

        FrameLayout root = new FrameLayout(this);
        root.setId(R.id.dark_screen_root);
        root.setBackgroundColor(Color.BLACK);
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

        root.setOnTouchListener((view, event) -> {
            if (event != null && event.getAction() == MotionEvent.ACTION_DOWN) {
                handleTap(SystemClock.elapsedRealtime());
            }
            return true;
        });

        setContentView(root);
        applyImmersiveSystemBars();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            applyImmersiveSystemBars();
        }
    }

    void handleTap(long nowElapsedMs) {
        if (lastTapTimeMs > 0L && (nowElapsedMs - lastTapTimeMs) <= DOUBLE_TAP_WINDOW_MS) {
            lastTapTimeMs = 0L;
            exitDarkScreen();
            return;
        }
        lastTapTimeMs = nowElapsedMs;
        if (hintView != null) {
            hintView.animate().cancel();
            hintView.setAlpha(1f);
            hintView.animate().alpha(0f).setStartDelay(1200L).setDuration(400L).start();
        }
    }

    protected void exitDarkScreen() {
        finish();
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
}
