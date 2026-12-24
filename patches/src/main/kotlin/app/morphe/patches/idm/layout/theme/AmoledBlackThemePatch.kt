/*
 * Copyright 2026 kaif-00z.
 * https://github.com/kaif-00z/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.idm.layout.theme

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.addMethod
import app.morphe.patcher.xml.XmlElement
import app.morphe.patches.idm.shared.Constants.COMPATIBILITY_1DM
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private val amoledColors = mapOf(
    "background_dark" to "#ff000000",
    "background_material_dark" to "#ff000000",
    "background_material_dark_app" to "#ff000000",
    "background_floating_material_dark" to "#ff0a0a0a",
    "cardview_dark_background" to "#ff0a0a0a",
    "drawer_background_dark" to "#ff000000",
    "primary_color_dark" to "#ff000000",
    "primary_material_dark" to "#ff000000",
    "primary_dark_material_dark" to "#ff000000",
    "material_grey_900" to "#ff000000",
    "material_grey_850" to "#ff000000",
    "material_grey_800" to "#ff0a0a0a",
    "ff212121" to "#ff000000",
    "ff424242" to "#ff0a0a0a",
    "design_dark_default_color_background" to "#ff000000",
    "design_dark_default_color_surface" to "#ff000000",
    "design_dark_default_color_primary_dark" to "#ff000000",
    "m3_ref_palette_grey20" to "#ff000000",
    "notification_material_background_media_default_color" to "#ff000000",
    "back_dark" to "#ff121212",
    "divider_dark" to "#18ffffff",
    "default_divider_color_dark" to "#1cffffff",
    "item_selected_dark" to "#24ffffff",
    "accent" to "#ff1e88e5",
    "accent_color" to "#ff1e88e5",
    "accent_material_dark" to "#ff1e88e5",
    "ff80cbc4" to "#ff1e88e5",
    "design_dark_default_color_primary" to "#ff1e88e5",
    "design_dark_default_color_primary_variant" to "#ff1565c0",
    "design_dark_default_color_secondary" to "#ff42a5f5",
    "design_dark_default_color_secondary_variant" to "#ff42a5f5"
)

private val amoledDynamicAccentColorsV31 = mapOf(
    "accent" to "@android:color/system_accent1_400",
    "accent_color" to "@android:color/system_accent1_500",
    "accent_material_dark" to "@android:color/system_accent1_400",
    "ff80cbc4" to "@android:color/system_accent1_400",
    "design_dark_default_color_primary" to "@android:color/system_accent1_400",
    "design_dark_default_color_primary_variant" to "@android:color/system_accent1_700",
    "design_dark_default_color_secondary" to "@android:color/system_accent2_400",
    "design_dark_default_color_secondary_variant" to "@android:color/system_accent2_400"
)

private val appThemeDarkItems = mapOf(
    "android:windowBackground" to "#ff000000",
    "android:colorBackground" to "#ff000000",
    "colorPrimary" to "#ff000000",
    "colorPrimaryDark" to "#ff000000",
    "android:statusBarColor" to "#ff000000",
    "android:navigationBarColor" to "#ff000000",
    "colorAccent" to "@color/accent",
    "cbrbColor" to "@color/accent",
    "colorControlActivated" to "@color/accent",
    "colorSecondary" to "@color/accent"
)

private val dialogDarkStyles = setOf(
    "DialogDark",
    "MD_Dark",
    "AppCompatDialogStyle.Dark",
    "AppCompatDialogStyle.Black"
)

private val dialogDarkItems = mapOf(
    "android:windowBackground" to "@drawable/morphe_dialog_bg_amoled",
    "android:colorBackground" to "#ff0c0c0c",
    "colorBackgroundFloating" to "#ff0c0c0c",
    "colorAccent" to "@color/accent"
)

private val roundedDialogDimens = mapOf(
    "abc_dialog_corner_radius_material" to "12dp",
    "md_bg_corner_radius" to "12dp",
    "md_action_corner_radius" to "8dp"
)

@Suppress("unused")
val amoledBlackThemePatch = patch(
    name = "AMOLED black theme",
    description = "Converts 1DM+ dark theme backgrounds, drawers, toolbars, cards, system bars, and dialogs to true AMOLED black."
) {
    compatibleWith(COMPATIBILITY_1DM)

    execute {
        resourceFile("res/drawable/morphe_dialog_bg_amoled.xml", copy = false).apply {
            parentFile?.mkdirs()
            writeText(
                """<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="#ff0c0c0c"/>
    <corners android:radius="12dp"/>
    <stroke android:width="1dp" android:color="#24ffffff"/>
</shape>
"""
            )
        }

        resourceXml("res/values/dimens.xml").use { xml ->
            val root = xml.root
            val existing = root.children("dimen").associateBy { it.attribute("name") }
            roundedDialogDimens.forEach { (name, value) ->
                existing[name]?.text = value
            }
        }

        resourceXml("res/values/colors.xml").use { xml ->
            applyColorEntries(xml.root, amoledColors)
        }

        resourceXml("res/values-v31/colors.xml").use { xml ->
            applyColorEntries(xml.root, amoledDynamicAccentColorsV31)
        }

        resourceXml("res/values/styles.xml").use { xml ->
            val styles = xml.root.children("style").associateBy { it.attribute("name") }

            styles["AppThemeDark"]?.let { style ->
                applyStyleItems(style, appThemeDarkItems)
            }

            dialogDarkStyles.forEach { styleName ->
                styles[styleName]?.let { style ->
                    applyStyleItems(style, dialogDarkItems)
                }
            }

            styles["AppTheme.PopupOverlay.Dark"]?.let { style ->
                applyStyleItems(
                    style,
                    mapOf(
                        "android:colorBackground" to "#ff0c0c0c",
                        "colorBackgroundFloating" to "#ff0c0c0c",
                        "android:popupBackground" to "@drawable/morphe_dialog_bg_amoled"
                    )
                )
            }
        }

        resourceXml("res/values/strings.xml").use { xml ->
            xml.root.children("string").firstOrNull { it.attribute("name") == "theme_dark_custom" }?.text =
                "Amoled Black"
        }

        // Replace the grey FAB menu overlay scrim with a pure black translucent scrim.
        FabOverlayFingerprint.let { match ->
            val findIdx = match.instructionMatches.last().index
            val moveIdx = findIdx + 1
            val viewReg = match.method.getInstruction<OneRegisterInstruction>(moveIdx).registerA
            val styleOverlayMethod = match.classDef.addMethod(
                name = "patch_styleFabOverlay",
                accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC),
                parameters = listOf("Landroid/view/View;"),
                returnType = "V",
                smali = """
                    if-eqz p0, :done
                    const v0, -0x4d000000
                    invoke-virtual { p0, v0 }, Landroid/view/View;->setBackgroundColor(I)V
                    :done
                    return-void
                """
            )
            match.method.addInstructions(
                moveIdx + 1,
                "invoke-static/range { v$viewReg .. v$viewReg }, $styleOverlayMethod"
            )
        }
    }
}

private fun applyColorEntries(root: XmlElement, colors: Map<String, String>) {
    val existing = root.children("color").associateBy { it.attribute("name") }
    colors.forEach { (name, value) ->
        val node = existing[name]
        if (node != null) {
            node.text = value
        } else {
            root.appendChild("color") {
                setAttribute("name", name)
                text = value
            }
        }
    }
}

private fun applyStyleItems(style: XmlElement, items: Map<String, String>) {
    val existing = style.children("item").associateBy { it.attribute("name") }
    items.forEach { (name, value) ->
        val node = existing[name]
        if (node != null) {
            node.text = value
        } else {
            style.appendChild("item") {
                setAttribute("name", name)
                text = value
            }
        }
    }
}
