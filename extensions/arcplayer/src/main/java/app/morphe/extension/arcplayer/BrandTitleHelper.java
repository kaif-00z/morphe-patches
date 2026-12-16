/*
 * Copyright 2026 kaif-00z.
 * https://github.com/kaif-00z/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.arcplayer;

import android.content.Context;
import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.util.TypedValue;
import android.view.View;
import android.widget.TextView;

/**
 * Replaces the static blue-tinted ArcPlayer PNG logo in the home toolbar with
 * dynamic spanned text ("Arc" in primary text color + "Player" in theme colorPrimary).
 */
@SuppressWarnings("unused")
public final class BrandTitleHelper {

    private BrandTitleHelper() {
    }

    public static void apply(View toolbarRoot) {
        if (toolbarRoot == null) {
            return;
        }
        try {
            Context ctx = toolbarRoot.getContext();
            String pkg = ctx.getPackageName();
            int logoId = ctx.getResources().getIdentifier("tbLogoIcon", "id", pkg);
            int titleId = ctx.getResources().getIdentifier("tbTitle", "id", pkg);
            if (logoId == 0 || titleId == 0) {
                return;
            }
            View logoView = toolbarRoot.findViewById(logoId);
            View titleRaw = toolbarRoot.findViewById(titleId);
            if (logoView == null || !(titleRaw instanceof TextView)) {
                return;
            }
            if (logoView.getVisibility() != View.VISIBLE) {
                return;
            }

            TextView titleView = (TextView) titleRaw;
            logoView.setVisibility(View.GONE);
            titleView.setVisibility(View.VISIBLE);

            TypedValue tv = new TypedValue();
            int colorPrimaryAttr = ctx.getResources().getIdentifier("colorPrimary", "attr", pkg);
            int accentColor = 0xFF4C8CF5;
            if (colorPrimaryAttr != 0 && ctx.getTheme().resolveAttribute(colorPrimaryAttr, tv, true)) {
                accentColor = tv.resourceId != 0 ? ctx.getColor(tv.resourceId) : tv.data;
            }

            SpannableStringBuilder ssb = new SpannableStringBuilder("ArcPlayer");
            ssb.setSpan(new StyleSpan(Typeface.BOLD), 0, ssb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            ssb.setSpan(new ForegroundColorSpan(accentColor), 3, ssb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            titleView.setText(ssb);
        } catch (Throwable ignored) {
        }
    }
}
