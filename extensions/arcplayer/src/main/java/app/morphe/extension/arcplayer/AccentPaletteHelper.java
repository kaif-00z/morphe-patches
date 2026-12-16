/*
 * Copyright 2026 kaif-00z.
 * https://github.com/kaif-00z/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.arcplayer;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

/**
 * Provides an in-app Material You / Material 3 color palette picker inside the
 * Appearance dialog and applies the selected ThemeOverlay across all Activities.
 */
@SuppressWarnings("unused")
public final class AccentPaletteHelper {

    private static final String PREFS_NAME = "morphe_theme_prefs";
    private static final String KEY_OVERLAY = "accent_overlay_style";

    private AccentPaletteHelper() {
    }

    public static void init(Application app) {
        if (app == null) {
            return;
        }
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                applySavedOverlay(activity);
            }

            @Override public void onActivityStarted(Activity activity) {}
            @Override public void onActivityResumed(Activity activity) {}
            @Override public void onActivityPaused(Activity activity) {}
            @Override public void onActivityStopped(Activity activity) {}
            @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}
            @Override public void onActivityDestroyed(Activity activity) {}
        });
    }

    private static void applySavedOverlay(Activity activity) {
        try {
            SharedPreferences prefs = activity.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            String styleName = prefs.getString(KEY_OVERLAY, "");
            if (styleName == null || styleName.isEmpty()) {
                return;
            }
            int styleId = activity.getResources().getIdentifier(
                    styleName, "style", activity.getPackageName());
            if (styleId != 0) {
                activity.getTheme().applyStyle(styleId, true);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void attachToThemeDialog(View themeContainer) {
        if (!(themeContainer instanceof LinearLayout)) {
            return;
        }
        try {
            LinearLayout container = (LinearLayout) themeContainer;
            Context ctx = container.getContext();
            if (container.findViewWithTag("morphe_palette_root") != null) {
                return;
            }

            SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            String current = prefs.getString(KEY_OVERLAY, "");

            LinearLayout wrapper = new LinearLayout(ctx);
            wrapper.setTag("morphe_palette_root");
            wrapper.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams wrapperLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            wrapperLp.topMargin = dp(ctx, 12);
            wrapper.setLayoutParams(wrapperLp);

            TextView label = new TextView(ctx);
            label.setText("Accent Color");
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            label.setPadding(dp(ctx, 16), 0, dp(ctx, 16), dp(ctx, 8));
            TypedValue tv = new TypedValue();
            if (ctx.getTheme().resolveAttribute(android.R.attr.textColorSecondary, tv, true)) {
                if (tv.resourceId != 0) {
                    label.setTextColor(ctx.getColor(tv.resourceId));
                } else {
                    label.setTextColor(tv.data);
                }
            }
            wrapper.addView(label);

            HorizontalScrollView scroll = new HorizontalScrollView(ctx);
            scroll.setHorizontalScrollBarEnabled(false);
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(dp(ctx, 12), dp(ctx, 4), dp(ctx, 12), dp(ctx, 4));
            scroll.addView(row);
            wrapper.addView(scroll);

            List<Swatch> swatches = buildSwatches(ctx);
            int size = dp(ctx, 36);
            int margin = dp(ctx, 6);
            int stroke = dp(ctx, 2);

            for (final Swatch s : swatches) {
                View circle = new View(ctx);
                boolean selected = s.styleName.equals(current);
                GradientDrawable gd = new GradientDrawable();
                gd.setShape(GradientDrawable.OVAL);
                gd.setColor(s.previewColor);
                gd.setStroke(selected ? stroke * 2 : stroke,
                        selected ? Color.WHITE : 0x44888888);
                circle.setBackground(gd);

                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(size, size);
                lp.setMargins(margin, 0, margin, 0);
                circle.setLayoutParams(lp);
                circle.setContentDescription(s.label);
                circle.setOnClickListener(v -> {
                    prefs.edit().putString(KEY_OVERLAY, s.styleName).apply();
                    Activity act = unwrapActivity(ctx);
                    if (act != null) {
                        act.recreate();
                    }
                });
                row.addView(circle);
            }

            container.addView(wrapper);
        } catch (Throwable ignored) {
        }
    }

    private static List<Swatch> buildSwatches(Context ctx) {
        List<Swatch> list = new ArrayList<>();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            list.add(new Swatch("", "OS Default (Rich)",
                    ctx.getColor(android.R.color.system_accent1_400)));
            list.add(new Swatch("ThemeOverlay.Morphe.OsAccent1Shade500", "OS Dark",
                    ctx.getColor(android.R.color.system_accent1_500)));
            list.add(new Swatch("ThemeOverlay.Morphe.OsAccent1Shade600", "OS Deep",
                    ctx.getColor(android.R.color.system_accent1_600)));
            list.add(new Swatch("ThemeOverlay.Morphe.OsAccent2", "OS Secondary",
                    ctx.getColor(android.R.color.system_accent2_400)));
            list.add(new Swatch("ThemeOverlay.Morphe.OsAccent3", "OS Tertiary",
                    ctx.getColor(android.R.color.system_accent3_400)));
            list.add(new Swatch("ThemeOverlay.Morphe.OsAccent1Shade100", "OS Light",
                    ctx.getColor(android.R.color.system_accent1_100)));
        } else {
            list.add(new Swatch("", "Default", 0xFF4C8CF5));
        }

        list.add(new Swatch("ThemeOverlay.Morphe.Purple", "Purple", 0xFFD0BCFF));
        list.add(new Swatch("ThemeOverlay.Morphe.Teal", "Teal", 0xFF80D5D4));
        list.add(new Swatch("ThemeOverlay.Morphe.Green", "Green", 0xFF9CD67D));
        list.add(new Swatch("ThemeOverlay.Morphe.Red", "Red", 0xFFFFB4AB));
        list.add(new Swatch("ThemeOverlay.Morphe.Amber", "Amber", 0xFFFFB951));
        list.add(new Swatch("ThemeOverlay.Morphe.Pink", "Pink", 0xFFFFB1C8));
        return list;
    }

    private static Activity unwrapActivity(Context ctx) {
        Context cur = ctx;
        while (cur instanceof ContextWrapper) {
            if (cur instanceof Activity) {
                return (Activity) cur;
            }
            cur = ((ContextWrapper) cur).getBaseContext();
        }
        return null;
    }

    private static int dp(Context ctx, int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, ctx.getResources().getDisplayMetrics()));
    }

    private static final class Swatch {
        final String styleName;
        final String label;
        final int previewColor;

        Swatch(String styleName, String label, int previewColor) {
            this.styleName = styleName;
            this.label = label;
            this.previewColor = previewColor;
        }
    }
}
