/*
 * Copyright 2026 kaif-00z.
 * https://github.com/kaif-00z/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.arcplayer.layout.theme

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.arcplayer.shared.Constants.COMPATIBILITY_ARC_PLAYER
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val unlockPureBlackThemePatch = patch(
    name = "Unlock pure black theme",
    description = "Unlocks the Pure black (OLED) theme in Appearance without requiring Premium."
) {
    compatibleWith(COMPATIBILITY_ARC_PLAYER)

    execute {
        // Force the premium flag check in the theme selection handler to true,
        // so selecting Pure black applies the theme instead of opening PremiumActivity.
        ThemeSelectionApplyFingerprint.let { fingerprint ->
            val index = fingerprint.instructionMatches.last().index
            val register = fingerprint.method
                .getInstruction<OneRegisterInstruction>(index).registerA
            fingerprint.method.replaceInstruction(index, "const/4 v$register, 0x1")
        }

        // Hide the PRO badge shown next to the Pure black theme row.
        ThemeSelectionIconFingerprint.let { fingerprint ->
            val index = fingerprint.instructionMatches.last().index
            val register = fingerprint.method
                .getInstruction<OneRegisterInstruction>(index).registerA
            fingerprint.method.replaceInstruction(index, "const/4 v$register, 0x1")
        }
    }
}
