/*
 * Copyright 2026 kaif-00z.
 * https://github.com/kaif-00z/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.idm.layout.cleanup

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.addMethod
import app.morphe.patches.idm.shared.Constants.COMPATIBILITY_1DM
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val removePromosAndFeedbackPatch = patch(
    name = "Remove promos and feedback",
    description = "Removes the top Telegram/promo banner in download lists, the '1DM+ on sale' header notice, and the Feedback & Reddit options from the 3-dots menu."
) {
    compatibleWith(COMPATIBILITY_1DM)

    execute {
        // Force hide-banner parameter z = true so the top Telegram/ad banner always stays GONE.
        ListNoticeBannerFingerprint.method.addInstructions(
            0,
            """
                const/4 p1, 0x1
            """
        )

        // Bypass the "1DM+ on sale" / "Update app" notice branch in MainActivity.m11794(String)
        // by nop-ing the conditional jumps before the clean header object is constructed.
        HeaderNoticeFingerprint.method.let { method ->
            val instructions = method.implementation!!.instructions
            val newInstanceIdx = instructions.indexOfFirst { it.opcode == Opcode.NEW_INSTANCE }
            for (i in 0 until newInstanceIdx) {
                val op = instructions[i].opcode
                if (op == Opcode.IF_NEZ || op == Opcode.IF_EQZ) {
                    method.replaceInstruction(i, "nop")
                }
            }
        }

        // Remove "Submit feedback/report issue", "Join our Reddit community", and "Update app" from the 3-dots menu.
        MainMenuInflateFingerprint.let { match ->
            val cleanMenuMethod = match.classDef.addMethod(
                name = "patch_cleanOptionsMenu",
                accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC),
                parameters = listOf("Landroid/view/Menu;"),
                smali = """
                    if-eqz p0, :done
                    const v0, $ACTION_SUBMIT_FEEDBACK_ID
                    invoke-interface { p0, v0 }, Landroid/view/Menu;->removeItem(I)V
                    const v0, $ACTION_REDDIT_ID
                    invoke-interface { p0, v0 }, Landroid/view/Menu;->removeItem(I)V
                    const v0, $ACTION_UPDATE_APP_ID
                    invoke-interface { p0, v0 }, Landroid/view/Menu;->removeItem(I)V
                    :done
                    return-void
                """
            )
            val inflateIndex = match.instructionMatches.first().index
            match.method.addInstructions(
                inflateIndex + 1,
                """
                    invoke-static { p1 }, $cleanMenuMethod
                """
            )
        }

        // Hide R.id.nav_upgrade in MainActivity drawer without clobbering any registers.
        NavUpgradeFingerprint.let { match ->
            val hideViewMethod = match.classDef.addMethod(
                name = "patch_hideNavUpgrade",
                accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC),
                parameters = listOf("Landroid/view/View;"),
                smali = """
                    if-eqz p0, :done
                    const/16 v0, 0x8
                    invoke-virtual { p0, v0 }, Landroid/view/View;->setVisibility(I)V
                    invoke-virtual { p0 }, Landroid/view/View;->getParent()Landroid/view/ViewParent;
                    move-result-object v0
                    instance-of v1, v0, Landroid/view/ViewGroup;
                    if-eqz v1, :done
                    check-cast v0, Landroid/view/ViewGroup;
                    invoke-virtual { v0, p0 }, Landroid/view/ViewGroup;->removeView(Landroid/view/View;)V
                    :done
                    return-void
                """
            )
            val findIdx = match.instructionMatches.last().index
            val viewReg = match.method.getInstruction<OneRegisterInstruction>(findIdx + 1).registerA
            match.method.addInstructions(
                findIdx + 2,
                """
                    invoke-static { v$viewReg }, $hideViewMethod
                """
            )
        }

        // Hide R.id.install_shoppers_search button without clobbering any registers.
        ShoppersButtonFingerprint.let { match ->
            val hideViewMethod = match.classDef.addMethod(
                name = "patch_hideShoppersButton",
                accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC),
                parameters = listOf("Landroid/view/View;"),
                smali = """
                    if-eqz p0, :done
                    const/16 v0, 0x8
                    invoke-virtual { p0, v0 }, Landroid/view/View;->setVisibility(I)V
                    invoke-virtual { p0 }, Landroid/view/View;->getParent()Landroid/view/ViewParent;
                    move-result-object v0
                    instance-of v1, v0, Landroid/view/ViewGroup;
                    if-eqz v1, :done
                    check-cast v0, Landroid/view/ViewGroup;
                    invoke-virtual { v0, p0 }, Landroid/view/ViewGroup;->removeView(Landroid/view/View;)V
                    :done
                    return-void
                """
            )
            val findIdx = match.instructionMatches.last().index
            val viewReg = match.method.getInstruction<OneRegisterInstruction>(findIdx + 1).registerA
            match.method.addInstructions(
                findIdx + 2,
                """
                    invoke-static { v$viewReg }, $hideViewMethod
                """
            )
        }

        // Hide "Contact Me" and "Telegram group" / "Rate 1DM+" rows in the About dialog layout.
        resourceXml("res/layout/dialog_about.xml").use { xml ->
            val hiddenAboutIds = setOf("@id/contact_me", "@+id/contact_me", "@id/telegram", "@+id/telegram")
            xml.root.elements().forEach { element ->
                if (element.attribute("android:id") in hiddenAboutIds) {
                    element.setAttribute("android:visibility", "gone")
                }
            }
        }

        // Remove the "Rate 1DM+" neutral button from the About dialog.
        AboutNeutralButtonFingerprint.let { match ->
            val callIdx = match.instructionMatches.last().index
            val callInsn = match.method.getInstruction<FiveRegisterInstruction>(callIdx)
            val methodRef = match.method.getInstruction<ReferenceInstruction>(callIdx).reference as MethodReference
            val builderType = methodRef.definingClass
            val skipNeutralMethod = match.classDef.addMethod(
                name = "patch_skipNeutralButton",
                accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC),
                parameters = listOf(builderType, "Ljava/lang/CharSequence;", "Z"),
                returnType = builderType,
                smali = """
                    return-object p0
                """
            )
            match.method.replaceInstruction(
                callIdx,
                "invoke-static { v${callInsn.registerC}, v${callInsn.registerD}, v${callInsn.registerE} }, $skipNeutralMethod"
            )
        }

        // Remove promotional/game banner shortcut tiles from the inbuilt browser start page
        // and disable browser promo banner loading/rendering.
        BannerInfoIsTileAdFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )
        BannerInfoShouldShowFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )
        BannerManagerLoadFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual { p0 }, Lacr/browser/lightning/view/BannerManager;->disable()V
                return-void
            """
        )
        BannerViewSetAdFingerprint.method.addInstructions(
            0,
            """
                const/16 v0, 0x8
                invoke-virtual { p0, v0 }, Landroid/view/View;->setVisibility(I)V
                return-void
            """
        )
    }
}
