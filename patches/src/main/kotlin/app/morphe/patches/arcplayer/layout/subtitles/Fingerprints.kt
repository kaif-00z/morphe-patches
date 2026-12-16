/*
 * Copyright 2026 kaif-00z.
 * https://github.com/kaif-00z/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.arcplayer.layout.subtitles

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

/**
 * Matches the caption customization "Import font file" handler (hk3.w0) that
 * opens PremiumActivity when the Premium flag (fa1.c) is false.
 */
internal object FontImportHandlerFingerprint : Fingerprint(
    definingClass = "Lhk3;",
    name = "w0",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            smali = "Lfa1;->c:Z",
            opcode = Opcode.SGET_BOOLEAN
        ),
        methodCall(
            smali = "Loz0;->n0(Landroid/content/Intent;)V"
        )
    )
)

/**
 * Matches the font picker adapter constructor (rk3.<init>), which stores the
 * Premium flag in rk3.h to show the PRO badge on the "Import font file" row.
 */
internal object FontPickerAdapterFlagFingerprint : Fingerprint(
    definingClass = "Lrk3;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/util/List;",
        "I",
        "Lak3;",
        "Lbk3;"
    ),
    filters = listOf(
        fieldAccess(
            smali = "Lfa1;->c:Z",
            opcode = Opcode.SGET_BOOLEAN
        )
    )
)

/**
 * Matches the Settings fragment's onViewCreated method (wa3.c0), where the
 * added "Use system font for subtitles" row is wired to SharedPreferences.
 */
internal object SettingsFragmentViewCreatedFingerprint : Fingerprint(
    definingClass = "Lwa3;",
    name = "c0",
    returnType = "V",
    parameters = listOf(
        "Landroid/view/View;",
        "Landroid/os/Bundle;"
    )
)

/**
 * Matches SubtitleTextView.h where the subtitle typeface is resolved and
 * applied, allowing it to be replaced with the system font.
 */
internal object SubtitleTextTypefaceFingerprint : Fingerprint(
    definingClass = "Lcom/teeter/videoplayer/player/widget/SubtitleTextView;",
    name = "h",
    returnType = "V",
    filters = listOf(
        methodCall(
            smali = "Lyd2;->w(Ljava/lang/String;Ljava/lang/String;Z)Landroid/graphics/Typeface;"
        ),
        methodCall(
            smali = "Landroid/graphics/Typeface;->create(Landroid/graphics/Typeface;I)Landroid/graphics/Typeface;"
        ),
        methodCall(
            smali = "Landroid/widget/TextView;->setTypeface(Landroid/graphics/Typeface;)V"
        )
    )
)
