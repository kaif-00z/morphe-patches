/*
 * Copyright 2026 kaif-00z.
 * https://github.com/kaif-00z/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.idm.layout.theme

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall

internal const val FAB_OVERLAY_ID = 0x7f0a0568L

/**
 * Matches MainActivity.onCreate(Bundle) where R.id.overlay (the FAB menu scrim) is bound.
 */
internal object FabOverlayFingerprint : Fingerprint(
    definingClass = "Lidm/internet/download/manager/MainActivity;",
    returnType = "V",
    filters = listOf(
        literal(FAB_OVERLAY_ID),
        methodCall(
            name = "findViewById",
            returnType = "Landroid/view/View;"
        )
    )
)
