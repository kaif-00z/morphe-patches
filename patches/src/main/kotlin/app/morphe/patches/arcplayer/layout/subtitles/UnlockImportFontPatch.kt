/*
 * Copyright 2026 kaif-00z.
 * https://github.com/kaif-00z/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.arcplayer.layout.subtitles

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.arcplayer.shared.Constants.COMPATIBILITY_ARC_PLAYER
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val unlockImportFontPatch = patch(
    name = "Unlock font file import",
    description = "Unlocks importing custom caption font files in Caption customization without requiring Premium."
) {
    compatibleWith(COMPATIBILITY_ARC_PLAYER)

    execute {
        // Force the premium flag check to true in the "Import font file" handler,
        // so the file picker opens instead of PremiumActivity.
        FontImportHandlerFingerprint.let { fingerprint ->
            val index = fingerprint.instructionMatches.first().index
            val register = fingerprint.method
                .getInstruction<OneRegisterInstruction>(index).registerA
            fingerprint.method.replaceInstruction(index, "const/4 v$register, 0x1")
        }

        // Hide the PRO badge shown next to the "Import font file" font option.
        FontPickerAdapterFlagFingerprint.let { fingerprint ->
            val index = fingerprint.instructionMatches.first().index
            val register = fingerprint.method
                .getInstruction<OneRegisterInstruction>(index).registerA
            fingerprint.method.replaceInstruction(index, "const/4 v$register, 0x1")
        }
    }
}
