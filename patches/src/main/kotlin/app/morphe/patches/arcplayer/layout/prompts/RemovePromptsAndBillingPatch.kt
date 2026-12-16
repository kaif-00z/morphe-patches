/*
 * Copyright 2026 kaif-00z.
 * https://github.com/kaif-00z/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.arcplayer.layout.prompts

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patches.arcplayer.shared.Constants.COMPATIBILITY_ARC_PLAYER
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val OLD_FEEDBACK_EMAIL = "arcplayer.feedback@gmail.com"
private const val NEW_FEEDBACK_EMAIL = "maybe@askthekaif.dev"

private val hiddenSettingsIds = setOf(
    "@id/premium_card",
    "@id/feedback",
    "@id/rate",
    "@id/help",
    "@id/thanks",
    "@+id/premium_card",
    "@+id/feedback",
    "@+id/rate",
    "@+id/help",
    "@+id/thanks"
)

private val disabledBillingComponents = setOf(
    "com.android.billingclient.api.ProxyBillingActivity",
    "com.android.billingclient.api.ProxyBillingActivityV2"
)

private val removedBillingQueryActions = setOf(
    "com.android.vending.billing.InAppBillingService.BIND",
    "com.google.android.apps.play.billingtestcompanion.BillingOverrideService.BIND"
)

@Suppress("unused")
val removePromptsAndBillingPatch = patch(
    name = "Remove prompts and billing",
    description = "Hides premium upsells, rate/feedback prompts, and disables Google Play Billing."
) {
    compatibleWith(COMPATIBILITY_ARC_PLAYER)

    execute {
        // Disable Play Billing client connection and retry scheduling.
        BillingConnectFingerprint.method.addInstruction(0, "return-void")
        BillingRetryFingerprint.method.addInstruction(0, "return-void")

        // Disable automatic "Rate us" bottom sheet after video playback.
        AutoRatePromptFingerprint.method.addInstruction(0, "return-void")

        // Immediately finish PremiumActivity if anything tries to launch it.
        // Let the rest of onCreate run so required fields (e.g. loadingUIManager)
        // are initialized before onDestroy is called, avoiding a lateinit crash.
        PremiumActivityOnCreateFingerprint.let { match ->
            val superIndex = match.instructionMatches.first().index
            match.method.addInstruction(
                superIndex + 1,
                "invoke-virtual { p0 }, Landroid/app/Activity;->finish()V"
            )
        }

        // Remove the "Premium" shortcut tile from the home quick-actions list.
        HomeShortcutsBuildFingerprint.let { match ->
            val addIndex = match.instructionMatches.last().index
            match.method.removeInstruction(addIndex)
        }

        // Replace feedback email in DEX code (HelpActivity, feedback intent helper) and FAQ HTML asset.
        Fingerprint(
            filters = listOf(string(OLD_FEEDBACK_EMAIL))
        ).matchAllMethodIndicesForEach(requireMatches = false) { index ->
            val reg = getInstruction<OneRegisterInstruction>(index).registerA
            replaceInstruction(index, """const-string v$reg, "$NEW_FEEDBACK_EMAIL"""")
        }

        resourceFile("assets/help/faq-template.html").let { faqFile ->
            if (faqFile.exists()) {
                val content = faqFile.readText()
                if (content.contains(OLD_FEEDBACK_EMAIL)) {
                    faqFile.writeText(content.replace(OLD_FEEDBACK_EMAIL, NEW_FEEDBACK_EMAIL))
                }
            }
        }

        // Hide the Premium card and the entire About section (divider, header, feedback, rate, help, thanks) in Settings.
        resourceXml("res/layout/fragment_settings.xml").use { xml ->
            val elements = xml.root.elements().toList()
            elements.forEachIndexed { index, element ->
                val id = element.attribute("android:id")
                val text = element.attribute("android:text")
                if (id in hiddenSettingsIds || text == "@string/about") {
                    element.setAttribute("android:visibility", "gone")
                    if (text == "@string/about" && index > 0 &&
                        elements[index - 1].attribute("android:background") == "?attr/colorOutline"
                    ) {
                        elements[index - 1].setAttribute("android:visibility", "gone")
                    }
                }
            }
        }

        // Hide the divider above Pure Black in the appearance selection dialog (keep view for ViewBinding).
        resourceXml("res/layout/dialog_theme_selection.xml").use { xml ->
            xml.root.elements().forEach { element ->
                if (element.attribute("android:id") == "@id/divider" ||
                    element.attribute("android:id") == "@+id/divider"
                ) {
                    element.setAttribute("android:visibility", "gone")
                }
            }
        }

        // Remove Play Billing permission and disable billing activities in AndroidManifest.xml.
        resourceXml("AndroidManifest.xml").use { manifest ->
            val manifestRoot = manifest.elements("manifest").first()
            manifestRoot.children("uses-permission").toList().forEach { perm ->
                if (perm.attribute("android:name") == "com.android.vending.BILLING") {
                    perm.remove()
                }
            }

            manifestRoot.children("queries").forEach { queries ->
                queries.children("intent").toList().forEach { intent ->
                    val hasBillingAction = intent.children("action").any { action ->
                        action.attribute("android:name") in removedBillingQueryActions
                    }
                    if (hasBillingAction) {
                        intent.remove()
                    }
                }
            }

            val application = manifestRoot.elements("application").first()
            application.children("activity").forEach { activity ->
                if (activity.attribute("android:name") in disabledBillingComponents) {
                    activity.setAttribute("android:enabled", "false")
                }
            }
        }
    }
}
