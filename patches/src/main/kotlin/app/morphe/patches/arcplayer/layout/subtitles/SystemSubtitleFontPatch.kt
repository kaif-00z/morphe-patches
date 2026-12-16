/*
 * Copyright 2026 kaif-00z.
 * https://github.com/kaif-00z/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply.
 */

package app.morphe.patches.arcplayer.layout.subtitles

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.xml.XmlElement
import app.morphe.patches.arcplayer.shared.Constants.COMPATIBILITY_ARC_PLAYER
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val SYSTEM_FONT_HELPER_CLASS = "Lapp/morphe/extension/arcplayer/SystemSubtitleFontHelper;"
private const val SETTINGS_LAYOUT = "res/layout/fragment_settings.xml"
private const val STRINGS_XML = "res/values/strings.xml"
private const val ROW_ID = "morphe_system_subtitle_font"
private const val ROW_TITLE = "morphe_system_subtitle_font_title"
private const val ROW_SUMMARY = "morphe_system_subtitle_font_summary"

@Suppress("unused")
val systemSubtitleFontPatch = patch(
    name = "Use system font for subtitles",
    description = "Adds a toggle below Show subtitles in Settings to render subtitles with the system font instead of the selected caption font."
) {
    compatibleWith(COMPATIBILITY_ARC_PLAYER)

    extendWith("extensions/arcplayer/arcplayer.mpe")

    execute {
        // Wire up the new Settings toggle when the settings fragment view is created.
        SettingsFragmentViewCreatedFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1 }, $SYSTEM_FONT_HELPER_CLASS->attachToSettings(Landroid/view/View;)V
            """
        )

        // Override the resolved subtitle typeface with a 1-for-1 replaceInstruction (zero register writes).
        SubtitleTextTypefaceFingerprint.let { fingerprint ->
            val setTypefaceIndex = fingerprint.instructionMatches.last().index
            val setTypefaceInsn = fingerprint.method
                .getInstruction<FiveRegisterInstruction>(setTypefaceIndex)
            val viewRegister = setTypefaceInsn.registerC
            val typefaceRegister = setTypefaceInsn.registerD
            fingerprint.method.replaceInstruction(
                setTypefaceIndex,
                "invoke-static { v$viewRegister, v$typefaceRegister }, $SYSTEM_FONT_HELPER_CLASS->apply(Landroid/widget/TextView;Landroid/graphics/Typeface;)V"
            )
        }

        // Add the toggle row directly below the "Show subtitles" row in Settings.
        resourceXml(SETTINGS_LAYOUT).use { xml ->
            val showSubtitles = xml.root.findElementById("show_subtitles")
            if (showSubtitles != null) {
                val parent = showSubtitles.parent!!
                val row = parent.insertChild(showSubtitles.index + 1, "androidx.constraintlayout.widget.ConstraintLayout") { }
                row.copyAttributesFrom(showSubtitles)
                showSubtitles.children.forEach { child -> appendCopy(row, child) }
                configureSystemFontRow(row)
            }
        }

        // Add the strings used by the new row.
        resourceXml(STRINGS_XML).use { strings ->
            val root = strings.root
            if (root.children("string").none { it.attribute("name") == ROW_TITLE }) {
                root.appendChild("string") {
                    setAttribute("name", ROW_TITLE)
                    text = "Use system font for subtitles"
                }
            }
            if (root.children("string").none { it.attribute("name") == ROW_SUMMARY }) {
                root.appendChild("string") {
                    setAttribute("name", ROW_SUMMARY)
                    text = "Render subtitles with the system font instead of the selected caption font"
                }
            }
        }
    }
}

private fun XmlElement.findElementById(id: String): XmlElement? {
    val androidId = attribute("android:id")
    if (androidId == "@id/$id" || androidId == "@+id/$id") {
        return this
    }
    children.forEach { child ->
        child.findElementById(id)?.let { return it }
    }
    return null
}

private fun appendCopy(parent: XmlElement, source: XmlElement): XmlElement {
    val copy = parent.appendChild(source.tag) { }
    copy.copyAttributesFrom(source)
    copy.text = source.text
    source.children.forEach { child -> appendCopy(copy, child) }
    return copy
}

private fun configureSystemFontRow(element: XmlElement) {
    element.attributeNames.forEach { attributeName ->
        val value = element.attribute(attributeName) ?: return@forEach
        when {
            attributeName == "android:text" && value == "@string/show_subtitles" -> {
                element.setAttribute(attributeName, "@string/$ROW_TITLE")
            }
            attributeName == "android:text" && value == "@string/show_subtitles_by_default" -> {
                element.setAttribute(attributeName, "@string/$ROW_SUMMARY")
            }
            attributeName == "app:srcCompat" && value == "@drawable/ic_subtitle" -> {
                element.setAttribute(attributeName, "@drawable/ic_font")
            }
            value.contains("show_subtitles") -> {
                val newValue = value.replace("show_subtitles", ROW_ID)
                element.setAttribute(
                    attributeName,
                    if (attributeName == "android:id") {
                        "@+id/" + newValue.substringAfter('/')
                    } else {
                        newValue
                    }
                )
            }
        }
    }
    element.children.forEach { child -> configureSystemFontRow(child) }
}
