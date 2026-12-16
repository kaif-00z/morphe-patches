/*
 * Copyright 2026 kaif-00z.
 * https://github.com/kaif-00z/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.arcplayer.layout.theme

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.arcplayer.shared.Constants.COMPATIBILITY_ARC_PLAYER
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val BRAND_TITLE_HELPER_CLASS = "Lapp/morphe/extension/arcplayer/BrandTitleHelper;"
private const val ACCENT_PALETTE_HELPER_CLASS = "Lapp/morphe/extension/arcplayer/AccentPaletteHelper;"

private data class PaletteColors(
    val lightPrimary: String,
    val lightPrimaryVariant: String,
    val lightContainer: String,
    val lightSoftBg: String,
    val lightTintBg: String,
    val darkPrimary: String,
    val darkPrimaryVariant: String,
    val darkContainer: String,
    val darkSurface: String
)

private val presetPalettes = mapOf(
    "purple" to PaletteColors(
        lightPrimary = "#6750A4",
        lightPrimaryVariant = "#4F378B",
        lightContainer = "#EADDFF",
        lightSoftBg = "#F3EDF7",
        lightTintBg = "#FEF7FF",
        darkPrimary = "#D0BCFF",
        darkPrimaryVariant = "#B69DF8",
        darkContainer = "#4A4458",
        darkSurface = "#1D1B20"
    ),
    "teal" to PaletteColors(
        lightPrimary = "#006A6A",
        lightPrimaryVariant = "#004F4F",
        lightContainer = "#9CF1F0",
        lightSoftBg = "#E0F2F1",
        lightTintBg = "#F4FBFB",
        darkPrimary = "#80D5D4",
        darkPrimaryVariant = "#4FD8EB",
        darkContainer = "#004F4F",
        darkSurface = "#141D1D"
    ),
    "green" to PaletteColors(
        lightPrimary = "#386A20",
        lightPrimaryVariant = "#22500A",
        lightContainer = "#B8F397",
        lightSoftBg = "#E6F4DF",
        lightTintBg = "#F8FBF5",
        darkPrimary = "#9CD67D",
        darkPrimaryVariant = "#81BA64",
        darkContainer = "#22500A",
        darkSurface = "#161D13"
    ),
    "red" to PaletteColors(
        lightPrimary = "#BA1A1A",
        lightPrimaryVariant = "#93000A",
        lightContainer = "#FFDAD6",
        lightSoftBg = "#FCEEEE",
        lightTintBg = "#FFF8F7",
        darkPrimary = "#FFB4AB",
        darkPrimaryVariant = "#FF897D",
        darkContainer = "#73231D",
        darkSurface = "#201716"
    ),
    "amber" to PaletteColors(
        lightPrimary = "#825500",
        lightPrimaryVariant = "#633F00",
        lightContainer = "#FFDDB3",
        lightSoftBg = "#FDF1DF",
        lightTintBg = "#FFF9F2",
        darkPrimary = "#FFB951",
        darkPrimaryVariant = "#E59E36",
        darkContainer = "#633F00",
        darkSurface = "#1F1B13"
    ),
    "pink" to PaletteColors(
        lightPrimary = "#984061",
        lightPrimaryVariant = "#7B2949",
        lightContainer = "#FFD9E2",
        lightSoftBg = "#FCEBF0",
        lightTintBg = "#FFF8F9",
        darkPrimary = "#FFB1C8",
        darkPrimaryVariant = "#F58EAD",
        darkContainer = "#7B2949",
        darkSurface = "#20171A"
    )
)

private val systemLightV31Colors = mapOf(
    "blue_bright_500" to "@android:color/system_accent1_600",
    "blue_medium_600" to "@android:color/system_accent1_700",
    "blue_pale_400" to "@android:color/system_accent1_100",
    "blue_light_450" to "@android:color/system_accent1_50",
    "blue_tint_50" to "@android:color/system_neutral1_10",
    "blackColorAccent" to "@android:color/system_accent1_400",
    "blackSecondaryContainer" to "@android:color/system_accent2_700",
    "dnColorPrimary" to "@android:color/system_accent1_600",
    "dnColorPrimaryVariant" to "@android:color/system_accent1_700",
    "dnSecondaryContainer" to "@android:color/system_accent1_100"
)

private val systemNightV31Colors = mapOf(
    "blue_bright_500" to "@android:color/system_accent1_400",
    "blue_medium_600" to "@android:color/system_accent1_500",
    "blue_gray_700" to "@android:color/system_accent2_700",
    "blue_gray_900" to "@android:color/system_neutral1_900",
    "dnColorPrimary" to "@android:color/system_accent1_400",
    "dnColorPrimaryVariant" to "@android:color/system_accent1_500",
    "dnSecondaryContainer" to "@android:color/system_accent2_700"
)

@Suppress("unused")
val materialUiAccentPatch = patch(
    name = "Material UI OS accent",
    description = "Applies OS Material UI or a chosen Material 3 color palette and themes the ArcPlayer heading."
) {
    compatibleWith(COMPATIBILITY_ARC_PLAYER)

    extendWith("extensions/arcplayer/arcplayer.mpe")

    val accentPalette by stringOption(
        key = "accentPalette",
        default = "system",
        values = mapOf(
            "OS Material UI (Default)" to "system",
            "Material Purple" to "purple",
            "Material Teal" to "teal",
            "Material Green" to "green",
            "Material Red" to "red",
            "Material Amber" to "amber",
            "Material Pink" to "pink"
        ),
        title = "Accent color palette",
        description = "Choose OS Material UI dynamic colors (Android 12+) or a preset Material 3 palette."
    )

    execute {
        val selected = accentPalette ?: "system"
        val preset = presetPalettes[selected]

        if (preset == null) {
            applyColorsXml("res/values-v31/colors.xml", systemLightV31Colors)
            writeColorsXml("res/values-night-v31/colors.xml", systemNightV31Colors)
        } else {
            val lightColors = mapOf(
                "blue_bright_500" to preset.lightPrimary,
                "blue_medium_600" to preset.lightPrimaryVariant,
                "blue_pale_400" to preset.lightContainer,
                "blue_light_450" to preset.lightSoftBg,
                "blue_tint_50" to preset.lightTintBg,
                "blackColorAccent" to preset.darkPrimary,
                "blackSecondaryContainer" to preset.darkContainer,
                "dnColorPrimary" to preset.lightPrimary,
                "dnColorPrimaryVariant" to preset.lightPrimaryVariant,
                "dnSecondaryContainer" to preset.lightContainer
            )
            val nightColors = mapOf(
                "blue_bright_500" to preset.darkPrimary,
                "blue_medium_600" to preset.darkPrimaryVariant,
                "blue_gray_700" to preset.darkContainer,
                "blue_gray_900" to preset.darkSurface,
                "dnColorPrimary" to preset.darkPrimary,
                "dnColorPrimaryVariant" to preset.darkPrimaryVariant,
                "dnSecondaryContainer" to preset.darkContainer
            )
            applyColorsXml("res/values/colors.xml", lightColors)
            applyColorsXml("res/values-night/colors.xml", nightColors)
            applyColorsXml("res/values-v31/colors.xml", lightColors)
            writeColorsXml("res/values-night-v31/colors.xml", nightColors)
        }

        // Add preset Accent ThemeOverlays to res/values/styles.xml.
        resourceXml("res/values/styles.xml").use { xml ->
            val root = xml.root

            val presetOverlays = mapOf(
                "ThemeOverlay.Morphe.Purple" to "#D0BCFF",
                "ThemeOverlay.Morphe.Teal" to "#80D5D4",
                "ThemeOverlay.Morphe.Green" to "#9CD67D",
                "ThemeOverlay.Morphe.Red" to "#FFB4AB",
                "ThemeOverlay.Morphe.Amber" to "#FFB951",
                "ThemeOverlay.Morphe.Pink" to "#FFB1C8"
            )
            presetOverlays.forEach { (styleName, colorHex) ->
                if (root.children("style").none { it.attribute("name") == styleName }) {
                    root.appendChild("style") {
                        setAttribute("name", styleName)
                        setAttribute("parent", "")
                        appendChild("item") {
                            setAttribute("name", "colorPrimary")
                            text = colorHex
                        }
                        appendChild("item") {
                            setAttribute("name", "colorAccent")
                            text = colorHex
                        }
                        appendChild("item") {
                            setAttribute("name", "colorPrimaryDark")
                            text = colorHex
                        }
                    }
                }
            }
        }

        resourceXml("res/values-v31/styles.xml").use { xml ->
            val root = xml.root
            val osOverlays = mapOf(
                "ThemeOverlay.Morphe.OsAccent1Shade100" to "@android:color/system_accent1_100",
                "ThemeOverlay.Morphe.OsAccent1Shade400" to "@android:color/system_accent1_400",
                "ThemeOverlay.Morphe.OsAccent1Shade500" to "@android:color/system_accent1_500",
                "ThemeOverlay.Morphe.OsAccent1Shade600" to "@android:color/system_accent1_600",
                "ThemeOverlay.Morphe.OsAccent2" to "@android:color/system_accent2_400",
                "ThemeOverlay.Morphe.OsAccent3" to "@android:color/system_accent3_400"
            )
            osOverlays.forEach { (styleName, colorRef) ->
                if (root.children("style").none { it.attribute("name") == styleName }) {
                    root.appendChild("style") {
                        setAttribute("name", styleName)
                        setAttribute("parent", "")
                        appendChild("item") {
                            setAttribute("name", "colorPrimary")
                            text = colorRef
                        }
                        appendChild("item") {
                            setAttribute("name", "colorAccent")
                            text = colorRef
                        }
                        appendChild("item") {
                            setAttribute("name", "colorPrimaryDark")
                            text = colorRef
                        }
                    }
                }
            }
        }

        // Register ActivityLifecycleCallbacks in MainApplication.onCreate to apply selected ThemeOverlay.
        MainApplicationOnCreateFingerprint.method.addInstructions(
            1,
            """
                invoke-static { p0 }, $ACCENT_PALETTE_HELPER_CLASS->init(Landroid/app/Application;)V
            """
        )

        // Attach the in-app OS Material You / Material 3 color swatch picker to the Appearance dialog.
        ThemeDialogCreateFingerprint.let { match ->
            val iputIndex = match.instructionMatches.last().index
            val viewReg = match.method.getInstruction<TwoRegisterInstruction>(iputIndex).registerA
            match.method.addInstructions(
                iputIndex,
                """
                    invoke-static { v$viewReg }, $ACCENT_PALETTE_HELPER_CLASS->attachToThemeDialog(Landroid/view/View;)V
                """
            )
        }

        // Theme the "ArcPlayer" toolbar heading so "Player" uses colorPrimary instead of static blue PNG.
        ToolbarControllerInitFingerprint.let { match ->
            val rootGroupField = match.instructionMatches.first().let {
                match.method.getInstruction<ReferenceInstruction>(it.index).reference as FieldReference
            }
            val bindingField = match.classDef.fields.first { field ->
                field.type == rootGroupField.definingClass
            }

            fun hookMethodEnd(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
                val impl = method.implementation ?: return
                val returnIndex = impl.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
                if (returnIndex < 0) return
                // Replace return-void in place so all goto/if branches targeting return-void execute our hook.
                method.replaceInstruction(
                    returnIndex,
                    "iget-object v0, p0, $bindingField"
                )
                method.addInstructions(
                    returnIndex + 1,
                    """
                        iget-object v0, v0, $rootGroupField
                        invoke-static { v0 }, $BRAND_TITLE_HELPER_CLASS->apply(Landroid/view/View;)V
                        return-void
                    """
                )
            }

            hookMethodEnd(match.method)

            // Also hook the toolbar mode-switch method (qr3.a(or3Var)) when exiting selection mode.
            match.classDef.methods.firstOrNull { m ->
                m.name != "<init>" && m.name != "onClick" &&
                    m.returnType == "V" && m.parameterTypes.size == 1 &&
                    m.parameterTypes.first().startsWith("L")
            }?.let { modeMethod ->
                hookMethodEnd(modeMethod)
            }
        }
    }
}

private fun applyColorsXml(path: String, colors: Map<String, String>) {
    resourceXml(path).use { xml ->
        val resources = xml.root
        val existing = resources.children("color").associateBy { it.attribute("name") }
        colors.forEach { (name, value) ->
            val node = existing[name]
            if (node != null) {
                node.text = value
            } else {
                resources.appendChild("color") {
                    setAttribute("name", name)
                    text = value
                }
            }
        }
    }
}

private fun writeColorsXml(path: String, colors: Map<String, String>) {
    val content = buildString {
        appendLine("""<?xml version="1.0" encoding="utf-8"?>""")
        appendLine("<resources>")
        colors.forEach { (name, value) ->
            appendLine("""    <color name="$name">$value</color>""")
        }
        appendLine("</resources>")
    }
    resourceFile(path, copy = false).apply {
        parentFile?.mkdirs()
        writeText(content)
    }
}
