/*
 * Copyright 2026 kaif-00z.
 * https://github.com/kaif-00z/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.arcplayer;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.view.View;
import android.view.accessibility.CaptioningManager;
import android.widget.CompoundButton;
import android.widget.TextView;

/**
 * Settings toggle and subtitle font override to use the system font for subtitles.
 */
@SuppressWarnings("unused")
public final class SystemSubtitleFontHelper {

    private static final String PREFS_NAME = "morphe_subtitle_prefs";
    private static final String KEY_USE_SYSTEM_FONT = "use_system_font";
    private static final String ROW_TAG = "morphe_system_subtitle_font_row";

    private SystemSubtitleFontHelper() {
    }

    public static boolean isEnabled(Context context) {
        if (context == null) {
            return false;
        }
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            return prefs.getBoolean(KEY_USE_SYSTEM_FONT, false);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void apply(TextView view, Typeface original) {
        if (view != null) {
            view.setTypeface(overrideTypeface(view, original));
        }
    }

    public static Typeface overrideTypeface(View view, Typeface original) {
        try {
            Context context = view != null ? view.getContext() : null;
            if (isEnabled(context)) {
                boolean bold = original != null && original.isBold();
                Typeface sysTypeface = null;
                CaptioningManager cm = (CaptioningManager) context.getSystemService(Context.CAPTIONING_SERVICE);
                if (cm != null && cm.getUserStyle() != null) {
                    sysTypeface = cm.getUserStyle().getTypeface();
                }
                if (sysTypeface == null && context != null) {
                    sysTypeface = new TextView(context).getTypeface();
                }
                if (sysTypeface == null) {
                    sysTypeface = Typeface.DEFAULT;
                }
                return Typeface.create(sysTypeface, bold ? Typeface.BOLD : Typeface.NORMAL);
            }
        } catch (Throwable ignored) {
        }
        return original;
    }

    public static void attachToSettings(View root) {
        if (root == null) {
            return;
        }
        try {
            Context context = root.getContext();
            String packageName = context.getPackageName();
            int rowId = context.getResources().getIdentifier(
                    "morphe_system_subtitle_font", "id", packageName);
            int switchId = context.getResources().getIdentifier(
                    "morphe_system_subtitle_fontSwitch", "id", packageName);
            if (rowId == 0 || switchId == 0) {
                return;
            }

            final View row = root.findViewById(rowId);
            View switchView = root.findViewById(switchId);
            if (!(switchView instanceof CompoundButton)) {
                return;
            }

            final CompoundButton toggle = (CompoundButton) switchView;
            if (ROW_TAG.equals(toggle.getTag())) {
                return;
            }
            toggle.setTag(ROW_TAG);
            toggle.setOnCheckedChangeListener(null);
            toggle.setChecked(isEnabled(context));
            toggle.jumpDrawablesToCurrentState();
            toggle.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    try {
                        Context ctx = buttonView.getContext();
                        ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                                .edit()
                                .putBoolean(KEY_USE_SYSTEM_FONT, isChecked)
                                .apply();
                    } catch (Throwable ignored) {
                    }
                }
            });

            if (row != null) {
                row.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        toggle.toggle();
                    }
                });
            }
        } catch (Throwable ignored) {
        }
    }
}
