/*
 * Copyright 2026 kaif-00z.
 * https://github.com/kaif-00z/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.arcplayer.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    val COMPATIBILITY_ARC_PLAYER = Compatibility(
        name = "Arc Player",
        packageName = "com.videoplayer.arcplayer",
        apkFileType = ApkFileType.APKM,
        targets = listOf(
            AppTarget(
                version = "1.5.1.147",
                minSdk = 23
            )
        )
    )
}
