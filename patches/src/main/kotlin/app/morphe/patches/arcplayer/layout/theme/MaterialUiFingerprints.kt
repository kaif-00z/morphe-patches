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
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21c

/**
 * Matches qr3.<init>(r3, int, String, g31) where LayoutInflater.from(r3.b.getContext()) is called.
 */
internal object ToolbarControllerInitFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            type = "Landroid/view/ViewGroup;"
        ),
        methodCall(
            definingClass = "Landroid/view/LayoutInflater;",
            name = "from"
        )
    ),
    custom = { _, classDef ->
        classDef.methods.any { method ->
            method.implementation?.instructions?.any { insn ->
                insn.opcode == Opcode.CONST_STRING &&
                    (insn as? Instruction21c)
                        ?.reference?.toString()?.contains("MenuPopupHelper cannot be used without an anchor") == true
            } == true
        }
    }
)

/**
 * Matches MainApplication.onCreate() to register ActivityLifecycleCallbacks for dynamic accent overlays.
 */
internal object MainApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/teeter/videoplayer/MainApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = emptyList()
)

/**
 * Matches the Appearance dialog's onCreateDialog(Bundle) (fq3.r0) where dialog_theme_selection is inflated.
 */
internal object ThemeDialogCreateFingerprint : Fingerprint(
    returnType = "Landroid/app/Dialog;",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/view/LayoutInflater;",
            name = "inflate"
        ),
        fieldAccess(
            opcode = Opcode.IPUT_OBJECT,
            type = "Landroid/view/View;"
        )
    ),
    custom = { _, classDef ->
        classDef.methods.any { method ->
            method.implementation?.instructions?.any { insn ->
                insn.opcode == Opcode.SGET_BOOLEAN &&
                    (insn as? ReferenceInstruction)?.reference?.toString() == "Lfa1;->c:Z"
            } == true
        }
    }
)
