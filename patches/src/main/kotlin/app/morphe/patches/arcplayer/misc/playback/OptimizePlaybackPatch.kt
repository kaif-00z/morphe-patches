/*
 * Copyright 2026 kaif-00z.
 * https://github.com/kaif-00z/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.arcplayer.misc.playback

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.arcplayer.shared.Constants.COMPATIBILITY_ARC_PLAYER
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/morphe/extension/arcplayer/PlaybackOptimizer;"

@Suppress("unused")
val optimizePlaybackPatch = patch(
    name = "Optimize video playback",
    description = "Tunes IjkMediaPlayer buffering, MediaCodec HEVC/sync, frame-drop threshold, and multi-threaded decoding to reduce stuttering."
) {
    compatibleWith(COMPATIBILITY_ARC_PLAYER)

    extendWith("extensions/arcplayer/arcplayer.mpe")

    execute {
        IjkPlayerFactoryFingerprint.method.let { method ->
            val instructions = method.implementation!!.instructions
            val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
            val returnReg = method.getInstruction<OneRegisterInstruction>(returnIndex).registerA

            method.addInstructions(
                returnIndex,
                """
                    invoke-static { v$returnReg }, $EXTENSION_CLASS->configure(Ljava/lang/Object;)V
                """
            )
        }
    }
}
