/*
 * Copyright 2026 kaif-00z.
 * https://github.com/kaif-00z/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.arcplayer.layout.prompts

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/**
 * Matches the automatic "Rate us" bottom sheet trigger in b51.
 */
internal object AutoRatePromptFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string("hasRate"),
        string("showRateCount"),
        string("playCompleteCount")
    )
)

/**
 * Matches PremiumActivity.onCreate(Bundle).
 */
internal object PremiumActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/teeter/videoplayer/PremiumActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        methodCall(
            name = "onCreate",
            parameters = listOf("Landroid/os/Bundle;")
        )
    )
)

/**
 * Matches the billing manager's connect/init method (jn.u) that starts BillingClient.
 */
internal object BillingConnectFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/android/billingclient/api/BillingClient;",
            returnType = "Z"
        ),
        methodCall(
            definingClass = "Lcom/android/billingclient/api/BillingClient;",
            returnType = "V"
        )
    )
)

/**
 * Matches the billing manager's exponential backoff retry method (jn.A).
 */
internal object BillingRetryFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Ljava/util/concurrent/atomic/AtomicBoolean;",
            name = "compareAndSet"
        ),
        methodCall(
            definingClass = "Landroid/os/Handler;",
            name = "postDelayed"
        ),
        methodCall(
            definingClass = "Ljava/lang/Math;",
            name = "min"
        )
    )
)

/**
 * Matches the home fragment's quick-actions list builder (ey0.r0) where the
 * "Upgrade to Premium" shortcut (qx0.d) is added when not premium.
 */
internal object HomeShortcutsBuildFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_BOOLEAN),
        opcode(Opcode.IF_NEZ, location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.SGET_OBJECT, location = MatchAfterImmediately()),
        methodCall(
            definingClass = "Ljava/util/ArrayList;",
            name = "add",
            location = MatchAfterImmediately()
        )
    ),
    custom = { _, classDef ->
        classDef.methods.any { method ->
            method.implementation?.instructions?.any { insn ->
                insn.opcode == Opcode.CONST_STRING &&
                    (insn as? com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21c)
                        ?.reference?.toString()?.contains("all_files_guide_state_changed_request") == true
            } == true
        }
    }
)
