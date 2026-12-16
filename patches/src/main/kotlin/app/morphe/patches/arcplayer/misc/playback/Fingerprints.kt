/*
 * Copyright 2026 kaif-00z.
 * https://github.com/kaif-00z/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.arcplayer.misc.playback

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/**
 * Matches m75.e(boolean, String, boolean), the IjkMediaPlayer factory method.
 */
internal object IjkPlayerFactoryFingerprint : Fingerprint(
    returnType = "Ltv/danmaku/ijk/media/player/IjkMediaPlayer;",
    parameters = listOf("Z", "Ljava/lang/String;", "Z"),
    filters = listOf(
        string("mediacodec-all-videos"),
        string("framedrop"),
        string("skip_loop_filter")
    ),
    custom = { method, _ ->
        method.implementation?.instructions?.any { it.opcode == Opcode.RETURN_OBJECT } == true
    }
)
