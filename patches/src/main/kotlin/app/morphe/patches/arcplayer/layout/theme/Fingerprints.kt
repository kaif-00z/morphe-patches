/*
 * Copyright 2026 kaif-00z.
 * https://github.com/kaif-00z/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.arcplayer.layout.theme

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

/**
 * Matches the Appearance dialog's theme selection handler (fq3.u0) that gates
 * the Pure black theme (value 3) behind the Premium flag (fa1.c).
 */
internal object ThemeSelectionApplyFingerprint : Fingerprint(
    definingClass = "Lfq3;",
    name = "u0",
    returnType = "V",
    parameters = listOf("I", "Ljava/util/List;"),
    filters = listOf(
        methodCall(
            smali = "Ljc;->b()I"
        ),
        fieldAccess(
            smali = "Lfa1;->c:Z",
            opcode = Opcode.SGET_BOOLEAN
        )
    )
)

/**
 * Matches the Appearance dialog's theme setup method (fq3.a0), which shows
 * the PRO badge next to the Pure black theme when not Premium.
 */
internal object ThemeSelectionIconFingerprint : Fingerprint(
    definingClass = "Lfq3;",
    name = "a0",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            smali = "Ljc;->b()I"
        ),
        fieldAccess(
            smali = "Lfa1;->c:Z",
            opcode = Opcode.SGET_BOOLEAN
        )
    )
)
