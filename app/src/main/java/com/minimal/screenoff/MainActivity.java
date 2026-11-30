package com.minimal.screenoff;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Onboarding, Dual-Mode Launcher (Mode 1: Dark Screen, Mode 2: Native Screen Off / Lock),
 * Quick Settings Tile mode selector, and live Accessibility & WakeLock status dashboard.
 */
public class MainActivity extends Activity implements ScreenOffStateStore.Listener {
    private LinearLayout unsupportedBanner;
    private Button tileModeDarkScreenButton;
    private Button tileModeNativeLockButton;
    private Button startDarkScreenButton;
    private TextView statusBadge;
    private TextView statusDetail;
    private LinearLayout noticeBanner;
    private TextView noticeText;
    private Button dismissNoticeButton;
    private Button primaryActionButton;
    private Button secondaryActionButton;
    private Button releaseWakeLockButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildUi();
        renderState();
    }

    @Override
    protected void onResume() {
        super.onResume();
        ScreenOffStateStore.getInstance().addListener(this);
        ScreenOffAccessibilityService.requestTileRefresh(this);
        renderState();
    }

    @Override
    protected void onPause() {
        ScreenOffStateStore.getInstance().removeListener(this);
        super.onPause();
    }

    @Override
    public void onStateChanged() {
        renderState();
    }

    protected boolean isApiSupported() {
        return CompatibilityHelper.isLockScreenSupported();
    }

    private void buildUi() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackgroundColor(getColor(R.color.bg_canvas));

        FrameLayout outerFrame = new FrameLayout(this);
        final int basePad = dp(20);
        outerFrame.setPadding(basePad, basePad, basePad, basePad);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            outerFrame.setOnApplyWindowInsetsListener((view, insets) -> {
                android.graphics.Insets sys = insets.getInsets(
                        android.view.WindowInsets.Type.systemBars()
                                | android.view.WindowInsets.Type.displayCutout()
                );
                view.setPadding(
                        basePad + sys.left,
                        basePad + sys.top,
                        basePad + sys.right,
                        basePad + sys.bottom
                );
                return insets;
            });
        } else {
            outerFrame.setFitsSystemWindows(true);
        }

        LinearLayout contentColumn = new LinearLayout(this);
        contentColumn.setOrientation(LinearLayout.VERTICAL);
        int maxWidthPx = dp(600);
        FrameLayout.LayoutParams columnParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER_HORIZONTAL
        );
        contentColumn.post(() -> {
            if (outerFrame.getWidth() > maxWidthPx + basePad * 2) {
                ViewGroup.LayoutParams lp = contentColumn.getLayoutParams();
                lp.width = maxWidthPx;
                contentColumn.setLayoutParams(lp);
            }
        });
        outerFrame.addView(contentColumn, columnParams);

        // Header
        LinearLayout headerRow = new LinearLayout(this);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);
        headerRow.setPadding(0, dp(4), 0, dp(16));

        ImageView appIcon = new ImageView(this);
        appIcon.setImageResource(R.mipmap.ic_launcher);
        appIcon.setContentDescription(getString(R.string.cd_app_logo));
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(48), dp(48));
        iconParams.setMarginEnd(dp(14));
        headerRow.addView(appIcon, iconParams);

        LinearLayout titleCol = new LinearLayout(this);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = new TextView(this);
        titleView.setText(R.string.app_name);
        titleView.setTextColor(getColor(R.color.text_primary));
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleCol.addView(titleView);

        TextView subtitleView = new TextView(this);
        subtitleView.setText(R.string.app_subtitle);
        subtitleView.setTextColor(getColor(R.color.text_secondary));
        subtitleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        titleCol.addView(subtitleView);

        headerRow.addView(titleCol, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        contentColumn.addView(headerRow);

        // API 26-27 unsupported notice banner (applies to Mode 2 only)
        unsupportedBanner = createCardContainer(R.color.status_warn_bg, R.color.status_warn_fg);
        unsupportedBanner.setId(R.id.unsupported_banner);
        TextView unsupportedTitle = new TextView(this);
        unsupportedTitle.setText(R.string.banner_unsupported_title);
        unsupportedTitle.setTextColor(getColor(R.color.status_warn_fg));
        unsupportedTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        unsupportedTitle.setTypeface(Typeface.DEFAULT_BOLD);
        unsupportedBanner.addView(unsupportedTitle);

        TextView unsupportedBody = new TextView(this);
        unsupportedBody.setText(R.string.banner_unsupported_body);
        unsupportedBody.setTextColor(getColor(R.color.status_warn_fg));
        unsupportedBody.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        unsupportedBody.setPadding(0, dp(6), 0, 0);
        unsupportedBanner.addView(unsupportedBody);
        addCardWithMargin(contentColumn, unsupportedBanner);

        // Notice / Error banner
        noticeBanner = createCardContainer(R.color.status_info_bg, R.color.border_subtle);
        noticeBanner.setId(R.id.notice_banner);
        noticeText = new TextView(this);
        noticeText.setId(R.id.notice_text);
        noticeText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        noticeBanner.addView(noticeText);

        dismissNoticeButton = createSecondaryButton(getString(R.string.action_dismiss_notice));
        dismissNoticeButton.setId(R.id.dismiss_notice_button);
        dismissNoticeButton.setOnClickListener(v -> {
            ScreenOffStateStore.getInstance().clearLastEvent();
            renderState();
        });
        LinearLayout.LayoutParams dismissParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dismissParams.topMargin = dp(10);
        noticeBanner.addView(dismissNoticeButton, dismissParams);
        addCardWithMargin(contentColumn, noticeBanner);

        // MODE 1 CARD: DARK SCREEN
        LinearLayout mode1Card = createCardContainer(R.color.bg_surface, R.color.border_subtle);
        LinearLayout mode1Header = new LinearLayout(this);
        mode1Header.setOrientation(LinearLayout.HORIZONTAL);
        mode1Header.setGravity(Gravity.CENTER_VERTICAL);

        TextView mode1Title = new TextView(this);
        mode1Title.setText(R.string.mode1_section_title);
        mode1Title.setTextColor(getColor(R.color.text_primary));
        mode1Title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        mode1Title.setTypeface(Typeface.DEFAULT_BOLD);
        mode1Header.addView(mode1Title, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView mode1Badge = new TextView(this);
        mode1Badge.setText(R.string.mode1_badge_available);
        mode1Badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        mode1Badge.setTypeface(Typeface.DEFAULT_BOLD);
        mode1Badge.setPadding(dp(12), dp(6), dp(12), dp(6));
        applyBadgeStyle(mode1Badge, R.color.status_ok_bg, R.color.status_ok_fg);
        mode1Header.addView(mode1Badge);
        mode1Card.addView(mode1Header);

        TextView mode1Detail = new TextView(this);
        mode1Detail.setText(R.string.mode1_detail);
        mode1Detail.setTextColor(getColor(R.color.text_secondary));
        mode1Detail.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        mode1Detail.setLineSpacing(dp(2), 1.0f);
        mode1Detail.setPadding(0, dp(10), 0, dp(14));
        mode1Card.addView(mode1Detail);

        startDarkScreenButton = createPrimaryButton(getString(R.string.action_start_dark_screen));
        startDarkScreenButton.setId(R.id.start_dark_screen_button);
        startDarkScreenButton.setOnClickListener(v -> {
            Intent darkIntent = new Intent(this, DarkScreenActivity.class);
            darkIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(darkIntent);
        });
        mode1Card.addView(startDarkScreenButton, fullWidthButtonParams(0));
        addCardWithMargin(contentColumn, mode1Card);

        // MODE 2 CARD: NATIVE SCREEN OFF / LOCK
        LinearLayout statusCard = createCardContainer(R.color.bg_surface, R.color.border_subtle);
        LinearLayout statusHeader = new LinearLayout(this);
        statusHeader.setOrientation(LinearLayout.HORIZONTAL);
        statusHeader.setGravity(Gravity.CENTER_VERTICAL);

        TextView statusTitle = new TextView(this);
        statusTitle.setText(R.string.status_section_title);
        statusTitle.setTextColor(getColor(R.color.text_primary));
        statusTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        statusTitle.setTypeface(Typeface.DEFAULT_BOLD);
        statusHeader.addView(statusTitle, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        statusBadge = new TextView(this);
        statusBadge.setId(R.id.status_badge);
        statusBadge.setContentDescription(getString(R.string.cd_status_indicator));
        statusBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        statusBadge.setTypeface(Typeface.DEFAULT_BOLD);
        statusBadge.setPadding(dp(12), dp(6), dp(12), dp(6));
        statusHeader.addView(statusBadge);
        statusCard.addView(statusHeader);

        statusDetail = new TextView(this);
        statusDetail.setId(R.id.status_detail);
        statusDetail.setTextColor(getColor(R.color.text_secondary));
        statusDetail.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        statusDetail.setLineSpacing(dp(2), 1.0f);
        statusDetail.setPadding(0, dp(10), 0, dp(16));
        statusCard.addView(statusDetail);

        primaryActionButton = createPrimaryButton("");
        primaryActionButton.setId(R.id.primary_action_button);
        statusCard.addView(primaryActionButton, fullWidthButtonParams(0));

        secondaryActionButton = createSecondaryButton(
                getString(R.string.action_manage_accessibility_settings));
        secondaryActionButton.setId(R.id.secondary_action_button);
        secondaryActionButton.setOnClickListener(v -> openAccessibilitySettings());
        statusCard.addView(secondaryActionButton, fullWidthButtonParams(dp(10)));

        releaseWakeLockButton = createSecondaryButton(getString(R.string.action_release_wakelock));
        releaseWakeLockButton.setId(R.id.release_wakelock_button);
        releaseWakeLockButton.setOnClickListener(v -> {
            ScreenOffAccessibilityService.releaseWakeLock(this, "manual");
            renderState();
        });
        statusCard.addView(releaseWakeLockButton, fullWidthButtonParams(dp(10)));
        addCardWithMargin(contentColumn, statusCard);

        // QUICK SETTINGS TILE MODE SELECTOR CARD
        LinearLayout tileModeCard = createCardContainer(R.color.bg_surface, R.color.border_subtle);
        TextView tileModeTitle = new TextView(this);
        tileModeTitle.setText(R.string.tile_mode_section_title);
        tileModeTitle.setTextColor(getColor(R.color.text_primary));
        tileModeTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        tileModeTitle.setTypeface(Typeface.DEFAULT_BOLD);
        tileModeCard.addView(tileModeTitle);

        TextView tileModeDetail = new TextView(this);
        tileModeDetail.setText(R.string.tile_mode_section_detail);
        tileModeDetail.setTextColor(getColor(R.color.text_secondary));
        tileModeDetail.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tileModeDetail.setPadding(0, dp(6), 0, dp(12));
        tileModeCard.addView(tileModeDetail);

        LinearLayout tileToggleRow = new LinearLayout(this);
        tileToggleRow.setOrientation(LinearLayout.HORIZONTAL);

        tileModeDarkScreenButton = createSecondaryButton(
                getString(R.string.tile_mode_option_dark_screen));
        tileModeDarkScreenButton.setId(R.id.tile_mode_dark_screen_button);
        tileModeDarkScreenButton.setOnClickListener(v -> {
            TileModePreferences.setTileMode(this, TileModePreferences.TileMode.DARK_SCREEN);
            renderState();
        });
        LinearLayout.LayoutParams leftBtnParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        leftBtnParams.setMarginEnd(dp(8));
        tileToggleRow.addView(tileModeDarkScreenButton, leftBtnParams);

        tileModeNativeLockButton = createSecondaryButton(
                getString(R.string.tile_mode_option_native_lock));
        tileModeNativeLockButton.setId(R.id.tile_mode_native_lock_button);
        tileModeNativeLockButton.setOnClickListener(v -> {
            TileModePreferences.setTileMode(this, TileModePreferences.TileMode.NATIVE_LOCK);
            renderState();
        });
        LinearLayout.LayoutParams rightBtnParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        rightBtnParams.setMarginStart(dp(8));
        tileToggleRow.addView(tileModeNativeLockButton, rightBtnParams);

        tileModeCard.addView(tileToggleRow);
        addCardWithMargin(contentColumn, tileModeCard);

        // How-to card
        contentColumn.addView(createInfoCard(
                getString(R.string.guide_section_title),
                getString(R.string.guide_steps)
        ));

        // Payment app safety & privacy card
        contentColumn.addView(createInfoCard(
                getString(R.string.privacy_section_title),
                getString(R.string.privacy_points)
        ));

        // Limitations card
        contentColumn.addView(createInfoCard(
                getString(R.string.limitations_section_title),
                getString(R.string.limitations_points)
        ));

        scrollView.addView(outerFrame);
        setContentView(scrollView);
    }

    void renderState() {
        ScreenOffStateStore.StatusSnapshot snapshot =
                ScreenOffStateStore.getInstance().snapshot(this, isApiSupported());

        unsupportedBanner.setVisibility(snapshot.apiSupported ? View.GONE : View.VISIBLE);

        renderTileModeSelector(snapshot.apiSupported);

        if (!snapshot.apiSupported) {
            applyBadgeStyle(statusBadge, R.color.status_warn_bg, R.color.status_warn_fg);
            statusBadge.setText(R.string.status_badge_unsupported);
            statusDetail.setText(R.string.status_detail_unsupported);

            primaryActionButton.setText(R.string.status_badge_unsupported);
            primaryActionButton.setEnabled(false);
            primaryActionButton.setAlpha(0.55f);
            primaryActionButton.setOnClickListener(null);
            secondaryActionButton.setVisibility(View.GONE);
            releaseWakeLockButton.setVisibility(View.GONE);
        } else if (snapshot.serviceConnected) {
            primaryActionButton.setEnabled(true);
            primaryActionButton.setAlpha(1.0f);
            primaryActionButton.setText(R.string.action_lock_screen_now);
            primaryActionButton.setOnClickListener(v -> {
                ScreenOffAccessibilityService.requestLock(this);
                renderState();
            });
            secondaryActionButton.setVisibility(View.VISIBLE);

            if (snapshot.wakeLockActive) {
                applyBadgeStyle(statusBadge, R.color.status_info_bg, R.color.status_info_fg);
                statusBadge.setText(R.string.status_badge_wakelock);
                int mins = Math.max(1, snapshot.getRemainingMinutes());
                statusDetail.setText(getString(R.string.status_detail_wakelock, mins));
                releaseWakeLockButton.setVisibility(View.VISIBLE);
            } else {
                applyBadgeStyle(statusBadge, R.color.status_ok_bg, R.color.status_ok_fg);
                statusBadge.setText(R.string.status_badge_ready);
                statusDetail.setText(R.string.status_detail_ready);
                releaseWakeLockButton.setVisibility(View.GONE);
            }
        } else if (snapshot.serviceEnabledInSettings) {
            applyBadgeStyle(statusBadge, R.color.status_warn_bg, R.color.status_warn_fg);
            statusBadge.setText(R.string.status_badge_rebinding);
            statusDetail.setText(R.string.status_detail_rebinding);

            primaryActionButton.setEnabled(true);
            primaryActionButton.setAlpha(1.0f);
            primaryActionButton.setText(R.string.action_open_accessibility_settings);
            primaryActionButton.setOnClickListener(v -> openAccessibilitySettings());
            secondaryActionButton.setVisibility(View.GONE);
            releaseWakeLockButton.setVisibility(View.GONE);
        } else {
            applyBadgeStyle(statusBadge, R.color.status_warn_bg, R.color.status_warn_fg);
            statusBadge.setText(R.string.status_badge_setup);
            statusDetail.setText(R.string.status_detail_setup);

            primaryActionButton.setEnabled(true);
            primaryActionButton.setAlpha(1.0f);
            primaryActionButton.setText(R.string.action_open_accessibility_settings);
            primaryActionButton.setOnClickListener(v -> openAccessibilitySettings());
            secondaryActionButton.setVisibility(View.GONE);
            releaseWakeLockButton.setVisibility(View.GONE);
        }

        renderNoticeBanner(snapshot);
    }

    private void renderTileModeSelector(boolean apiSupported) {
        TileModePreferences.TileMode currentMode = TileModePreferences.getTileMode(this);
        boolean darkSelected = currentMode == TileModePreferences.TileMode.DARK_SCREEN;

        applyToggleButtonStyle(tileModeDarkScreenButton, darkSelected, true);
        applyToggleButtonStyle(tileModeNativeLockButton, !darkSelected && apiSupported, apiSupported);
        tileModeNativeLockButton.setEnabled(apiSupported);
        tileModeNativeLockButton.setAlpha(apiSupported ? 1.0f : 0.55f);
    }

    private void applyToggleButtonStyle(Button button, boolean selected, boolean enabled) {
        if (selected && enabled) {
            button.setTextColor(getColor(R.color.text_on_accent));
            button.setTypeface(Typeface.DEFAULT_BOLD);
            button.setBackground(createRippleDrawable(
                    getColor(R.color.accent_primary),
                    getColor(R.color.accent_primary_pressed),
                    0,
                    12
            ));
        } else {
            button.setTextColor(getColor(R.color.text_primary));
            button.setTypeface(Typeface.DEFAULT);
            button.setBackground(createRippleDrawable(
                    getColor(R.color.bg_surface_alt),
                    getColor(R.color.border_subtle),
                    getColor(R.color.border_subtle),
                    12
            ));
        }
        button.setSelected(selected);
    }

    private void renderNoticeBanner(ScreenOffStateStore.StatusSnapshot snapshot) {
        String message = resolveEventMessage(snapshot.lastEvent);
        if (message == null) {
            noticeBanner.setVisibility(View.GONE);
            return;
        }
        noticeBanner.setVisibility(View.VISIBLE);
        int bgRes = snapshot.lastEventIsError ? R.color.status_error_bg : R.color.status_info_bg;
        int fgRes = snapshot.lastEventIsError ? R.color.status_error_fg : R.color.status_info_fg;
        noticeBanner.setBackground(createRoundedDrawable(getColor(bgRes), getColor(fgRes), 14, 1));
        noticeText.setTextColor(getColor(fgRes));
        noticeText.setText(message);
    }

    private String resolveEventMessage(ScreenOffStateStore.EventCode code) {
        if (code == null) {
            return null;
        }
        switch (code) {
            case LOCK_FAILED:
                return getString(R.string.error_lock_failed);
            case SERVICE_DISCONNECTED:
                return getString(R.string.error_service_disconnected);
            case SERVICE_DISABLED:
                return getString(R.string.error_service_disabled);
            case API_UNSUPPORTED:
                return getString(R.string.error_api_unsupported);
            case WAKELOCK_ACQUIRE_FAILED:
                return getString(R.string.error_wakelock_acquire_failed);
            case WAKELOCK_RELEASED_SCREEN_ON:
                return getString(R.string.info_wakelock_released_screen_on);
            case WAKELOCK_RELEASED_MANUAL:
                return getString(R.string.info_wakelock_released_manual);
            case WAKELOCK_RELEASED_SERVICE_STOP:
                return getString(R.string.info_wakelock_released_service_stop);
            case LOCK_SUCCEEDED:
            case NONE:
            default:
                return null;
        }
    }

    private void openAccessibilitySettings() {
        Intent intent = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException | SecurityException e) {
            Toast.makeText(this, R.string.error_settings_unavailable, Toast.LENGTH_LONG).show();
        }
    }

    private LinearLayout createInfoCard(String title, String body) {
        LinearLayout card = createCardContainer(R.color.bg_surface, R.color.border_subtle);
        TextView titleTv = new TextView(this);
        titleTv.setText(title);
        titleTv.setTextColor(getColor(R.color.text_primary));
        titleTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        titleTv.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(titleTv);

        TextView bodyTv = new TextView(this);
        bodyTv.setText(body);
        bodyTv.setTextColor(getColor(R.color.text_secondary));
        bodyTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        bodyTv.setLineSpacing(dp(3), 1.0f);
        bodyTv.setPadding(0, dp(8), 0, 0);
        card.addView(bodyTv);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(14);
        card.setLayoutParams(params);
        return card;
    }

    private LinearLayout createCardContainer(int bgColorRes, int strokeColorRes) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(16), dp(18), dp(16));
        card.setBackground(createRoundedDrawable(
                getColor(bgColorRes), getColor(strokeColorRes), 16, 1));
        return card;
    }

    private void addCardWithMargin(LinearLayout parent, View card) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(14);
        parent.addView(card, params);
    }

    private Button createPrimaryButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setAllCaps(false);
        button.setTextColor(getColor(R.color.text_on_accent));
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        button.setTypeface(Typeface.DEFAULT_BOLD);
        button.setMinimumHeight(dp(48));
        button.setPadding(dp(18), dp(12), dp(18), dp(12));
        button.setBackground(createRippleDrawable(
                getColor(R.color.accent_primary),
                getColor(R.color.accent_primary_pressed),
                0,
                12
        ));
        return button;
    }

    private Button createSecondaryButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setAllCaps(false);
        button.setTextColor(getColor(R.color.text_primary));
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        button.setMinimumHeight(dp(48));
        button.setPadding(dp(16), dp(10), dp(16), dp(10));
        button.setBackground(createRippleDrawable(
                getColor(R.color.bg_surface_alt),
                getColor(R.color.border_subtle),
                getColor(R.color.border_subtle),
                12
        ));
        return button;
    }

    private LinearLayout.LayoutParams fullWidthButtonParams(int topMarginPx) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = topMarginPx;
        return params;
    }

    private void applyBadgeStyle(TextView badge, int bgRes, int fgRes) {
        badge.setTextColor(getColor(fgRes));
        badge.setBackground(createRoundedDrawable(getColor(bgRes), 0, 999, 0));
    }

    private Drawable createRoundedDrawable(int fillColor, int strokeColor, int radiusDp, int strokeDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(fillColor);
        drawable.setCornerRadius(dp(radiusDp));
        if (strokeDp > 0 && strokeColor != 0) {
            drawable.setStroke(dp(strokeDp), strokeColor);
        }
        return drawable;
    }

    private Drawable createRippleDrawable(
            int fillColor, int rippleColor, int strokeColor, int radiusDp) {
        Drawable content = createRoundedDrawable(fillColor, strokeColor, radiusDp, strokeColor != 0 ? 1 : 0);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, null);
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                getResources().getDisplayMetrics()
        ));
    }
}
