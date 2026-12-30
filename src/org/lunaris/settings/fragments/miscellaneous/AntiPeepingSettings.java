/*
 * Copyright (C) 2026 Alai CLO
 * SPDX-License-Identifier: Apache-2.0
 */
package org.lunaris.settings.fragments.miscellaneous;

import android.content.ContentResolver;
import android.database.ContentObserver;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.UserHandle;
import android.provider.Settings;
import android.view.View;
import android.view.WindowInsets;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.preference.Preference;
import androidx.recyclerview.widget.RecyclerView;

import com.android.internal.logging.nano.MetricsProto;
import com.android.settings.R;
import com.android.settings.SettingsPreferenceFragment;
import com.android.settingslib.widget.LayoutPreference;

import org.lunaris.settings.preferences.SystemSettingSeekBarPreference;
import org.lunaris.settings.preferences.SystemSettingSwitchPreference;

public class AntiPeepingSettings extends SettingsPreferenceFragment {

    private static final String KEY_PREVIEW = "anti_peep_preview";
    private static final String KEY_ENABLED = "anti_peep_enabled";
    private static final String KEY_OPACITY = "anti_peep_opacity";
    private static final String KEY_RESET = "anti_peep_reset";
    private static final String KEY_NOTIF_PREVIEW = "anti_peep_notif_preview";
    private static final String KEY_NOTIF_ENABLED = "anti_peep_notif_enabled";
    private static final String KEY_NOTIF_STRENGTH = "anti_peep_notif_strength";

    private static final int DEFAULT_STRENGTH = 75;
    private static final int[] PREVIEW_ICON_COLORS = {0xFF6B8AFD, 0xFF4CAF50, 0xFFFF9800};

    private LayoutPreference mPreviewPref;
    private SystemSettingSwitchPreference mEnabledPref;
    private SystemSettingSeekBarPreference mOpacityPref;
    private LayoutPreference mNotifPreviewPref;
    private SystemSettingSwitchPreference mNotifEnabledPref;
    private SystemSettingSeekBarPreference mNotifStrengthPref;

    private final ContentObserver mObserver = new ContentObserver(
            new Handler(Looper.getMainLooper())) {
        @Override
        public void onChange(boolean selfChange) {
            syncPreferences();
        }
    };

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        addPreferencesFromResource(R.xml.anti_peeping_settings);

        mPreviewPref = findPreference(KEY_PREVIEW);
        mEnabledPref = findPreference(KEY_ENABLED);
        mOpacityPref = findPreference(KEY_OPACITY);
        mNotifPreviewPref = findPreference(KEY_NOTIF_PREVIEW);
        mNotifEnabledPref = findPreference(KEY_NOTIF_ENABLED);
        mNotifStrengthPref = findPreference(KEY_NOTIF_STRENGTH);

        initNotifPreviewIcons();

        if (mEnabledPref != null) {
            mEnabledPref.setOnPreferenceChangeListener((preference, newValue) -> {
                if (Boolean.TRUE.equals(newValue)) {
                    Settings.System.putIntForUser(
                            getContentResolver(), KEY_NOTIF_ENABLED, 0, UserHandle.USER_CURRENT);
                    if (mNotifEnabledPref != null && mNotifEnabledPref.isChecked()) {
                        mNotifEnabledPref.setChecked(false);
                    }
                }
                return true;
            });
        }

        if (mOpacityPref != null) {
            mOpacityPref.setOnPreferenceChangeListener((preference, newValue) -> {
                if (newValue instanceof Integer) {
                    updateScreenPreview((Integer) newValue);
                }
                return true;
            });
        }

        if (mNotifEnabledPref != null) {
            mNotifEnabledPref.setOnPreferenceChangeListener((preference, newValue) -> {
                if (Boolean.TRUE.equals(newValue)) {
                    Settings.System.putIntForUser(
                            getContentResolver(), KEY_ENABLED, 0, UserHandle.USER_CURRENT);
                    if (mEnabledPref != null && mEnabledPref.isChecked()) {
                        mEnabledPref.setChecked(false);
                    }
                }
                return true;
            });
        }

        if (mNotifStrengthPref != null) {
            mNotifStrengthPref.setOnPreferenceChangeListener((preference, newValue) -> {
                if (newValue instanceof Integer) {
                    updateNotifPreview((Integer) newValue);
                }
                return true;
            });
        }

        Preference resetPref = findPreference(KEY_RESET);
        if (resetPref != null) {
            resetPref.setOnPreferenceClickListener(preference -> {
                ContentResolver cr = getContentResolver();
                Settings.System.putIntForUser(
                        cr, KEY_OPACITY, DEFAULT_STRENGTH, UserHandle.USER_CURRENT);
                Settings.System.putFloatForUser(cr, "anti_peep_top_ratio", 0.62f,
                        UserHandle.USER_CURRENT);
                Settings.System.putFloatForUser(cr, "anti_peep_bottom_ratio", 0.80f,
                        UserHandle.USER_CURRENT);
                Settings.System.putFloatForUser(cr, "anti_peep_exit_x_ratio", 0.84f,
                        UserHandle.USER_CURRENT);
                Settings.System.putFloatForUser(cr, "anti_peep_exit_y_ratio", 0.12f,
                        UserHandle.USER_CURRENT);
                if (mOpacityPref != null) {
                    mOpacityPref.setValue(DEFAULT_STRENGTH);
                }
                updateScreenPreview(DEFAULT_STRENGTH);
                Toast.makeText(getContext(), R.string.anti_peeping_reset_done,
                        Toast.LENGTH_SHORT).show();
                return true;
            });
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        RecyclerView listView = getListView();
        if (listView != null) {
            final int baseBottom = listView.getPaddingBottom();
            listView.setClipToPadding(false);
            listView.setOnApplyWindowInsetsListener((v, insets) -> {
                int bottom = insets.getInsets(WindowInsets.Type.systemBars()).bottom;
                v.setPadding(v.getPaddingLeft(), v.getPaddingTop(),
                        v.getPaddingRight(), baseBottom + bottom);
                return insets;
            });
            listView.requestApplyInsets();
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        ContentResolver cr = getContentResolver();
        cr.registerContentObserver(Settings.System.getUriFor(KEY_ENABLED), false, mObserver);
        cr.registerContentObserver(Settings.System.getUriFor(KEY_OPACITY), false, mObserver);
        cr.registerContentObserver(Settings.System.getUriFor(KEY_NOTIF_ENABLED), false, mObserver);
        cr.registerContentObserver(Settings.System.getUriFor(KEY_NOTIF_STRENGTH), false, mObserver);
        syncPreferences();
    }

    @Override
    public void onStop() {
        super.onStop();
        getContentResolver().unregisterContentObserver(mObserver);
    }

    private void initNotifPreviewIcons() {
        if (mNotifPreviewPref == null) {
            return;
        }
        int[] iconIds = {
                R.id.anti_peep_notif_preview_icon_1,
                R.id.anti_peep_notif_preview_icon_2,
                R.id.anti_peep_notif_preview_icon_3,
        };
        for (int i = 0; i < iconIds.length; i++) {
            View icon = mNotifPreviewPref.findViewById(iconIds[i]);
            if (icon != null) {
                GradientDrawable bg = new GradientDrawable();
                bg.setShape(GradientDrawable.OVAL);
                bg.setColor(PREVIEW_ICON_COLORS[i]);
                icon.setBackground(bg);
            }
        }
    }

    private void updateScreenPreview(int opacity) {
        if (mPreviewPref == null) {
            return;
        }
        int clamped = Math.max(10, Math.min(95, opacity));
        float alpha = Math.max(25, Math.min(242, Math.round((clamped / 100f) * 255f))) / 255f;
        View topShade = mPreviewPref.findViewById(R.id.anti_peep_preview_top_shade);
        View bottomShade = mPreviewPref.findViewById(R.id.anti_peep_preview_bottom_shade);
        if (topShade != null) {
            topShade.setAlpha(alpha);
        }
        if (bottomShade != null) {
            bottomShade.setAlpha(alpha);
        }
    }

    private void updateNotifPreview(int strength) {
        if (mNotifPreviewPref == null || getContext() == null) {
            return;
        }
        int clamped = Math.max(10, Math.min(95, strength));
        float density = getResources().getDisplayMetrics().density;
        float scrimAlpha =
                Math.max(20, Math.min(210, Math.round((clamped / 100f) * 220f))) / 255f;
        float blurPx = (2f + (clamped / 100f) * 18f) * 0.55f * density;
        RenderEffect blur = RenderEffect.createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP);

        int[] contentIds = {
                R.id.anti_peep_notif_preview_content_1,
                R.id.anti_peep_notif_preview_content_2,
                R.id.anti_peep_notif_preview_content_3,
        };
        int[] scrimIds = {
                R.id.anti_peep_notif_preview_scrim_1,
                R.id.anti_peep_notif_preview_scrim_2,
                R.id.anti_peep_notif_preview_scrim_3,
        };
        for (int contentId : contentIds) {
            View content = mNotifPreviewPref.findViewById(contentId);
            if (content != null) {
                content.setRenderEffect(blur);
            }
        }
        for (int scrimId : scrimIds) {
            View scrim = mNotifPreviewPref.findViewById(scrimId);
            if (scrim != null) {
                scrim.setAlpha(scrimAlpha);
            }
        }
    }

    private void syncPreferences() {
        ContentResolver cr = getContentResolver();
        if (mEnabledPref != null) {
            boolean enabled = Settings.System.getIntForUser(
                    cr, KEY_ENABLED, 0, UserHandle.USER_CURRENT) == 1;
            if (mEnabledPref.isChecked() != enabled) {
                mEnabledPref.setChecked(enabled);
            }
        }
        int opacity = Settings.System.getIntForUser(
                cr, KEY_OPACITY, DEFAULT_STRENGTH, UserHandle.USER_CURRENT);
        if (mOpacityPref != null && mOpacityPref.getValue() != opacity) {
            mOpacityPref.setValue(opacity);
        }
        updateScreenPreview(opacity);

        if (mNotifEnabledPref != null) {
            boolean notifEnabled = Settings.System.getIntForUser(
                    cr, KEY_NOTIF_ENABLED, 0, UserHandle.USER_CURRENT) == 1;
            if (mNotifEnabledPref.isChecked() != notifEnabled) {
                mNotifEnabledPref.setChecked(notifEnabled);
            }
        }
        int notifStrength = Settings.System.getIntForUser(
                cr, KEY_NOTIF_STRENGTH, DEFAULT_STRENGTH, UserHandle.USER_CURRENT);
        if (mNotifStrengthPref != null && mNotifStrengthPref.getValue() != notifStrength) {
            mNotifStrengthPref.setValue(notifStrength);
        }
        updateNotifPreview(notifStrength);
    }

    @Override
    public int getMetricsCategory() {
        return MetricsProto.MetricsEvent.LUNARIS;
    }
}
