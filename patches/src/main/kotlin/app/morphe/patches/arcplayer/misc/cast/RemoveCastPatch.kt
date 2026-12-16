/*
 * Copyright 2026 kaif-00z.
 * https://github.com/kaif-00z/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.arcplayer.misc.cast

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patches.arcplayer.shared.Constants.COMPATIBILITY_ARC_PLAYER

private val castButtonLayouts = listOf(
    "res/layout/layout_toolbar_menu_cast.xml",
    "res/layout/item_player_top_cast_butn.xml",
    "res/layout/item_player_top_cast_butn_land.xml"
)

private val bottomCastContainerLayouts = listOf(
    "res/layout/activity_main.xml",
    "res/layout/activity_folder_detail.xml",
    "res/layout/activity_playlist.xml",
    "res/layout/activity_playlist_detail.xml",
    "res/layout/activity_video.xml"
)

private val disabledCastComponents = setOf(
    "com.teeter.videoplayer.CastPlayerActivity",
    "com.teeter.videoplayer.player.cast.CastPlayerService",
    "com.google.android.gms.cast.framework.media.MediaIntentReceiver",
    "com.google.android.gms.cast.framework.ReconnectionService"
)

@Suppress("unused")
val removeCastPatch = patch(
    name = "Remove Chromecast",
    description = "Hides Chromecast buttons and mini-player containers and disables Google Cast services."
) {
    compatibleWith(COMPATIBILITY_ARC_PLAYER)

    execute {
        castButtonLayouts.forEach { layoutPath ->
            resourceXml(layoutPath).use { xml ->
                xml.root.elements().forEach { element ->
                    val id = element.attribute("android:id")
                    if (element.attribute("class") != null ||
                        id == "@id/mrb" || id == "@+id/mrb" ||
                        element === xml.root
                    ) {
                        element.setAttribute("android:visibility", "gone")
                        element.setAttribute("android:layout_width", "0dp")
                        element.setAttribute("android:layout_height", "0dp")
                    }
                }
            }
        }

        bottomCastContainerLayouts.forEach { layoutPath ->
            resourceXml(layoutPath).use { xml ->
                xml.root.elements().forEach { element ->
                    val id = element.attribute("android:id")
                    if (id == "@id/bottomCastContainer" || id == "@+id/bottomCastContainer") {
                        element.setAttribute("android:visibility", "gone")
                    }
                }
            }
        }

        resourceXml("AndroidManifest.xml").use { manifest ->
            val manifestRoot = manifest.elements("manifest").first()
            manifestRoot.children("queries").forEach { queries ->
                queries.children("package").toList().forEach { pkg ->
                    if (pkg.attribute("android:name") == "com.google.android.gms.policy_cast_dynamite") {
                        pkg.remove()
                    }
                }
            }

            val application = manifestRoot.elements("application").first()
            application.children("meta-data").toList().forEach { meta ->
                if (meta.attribute("android:name") == "com.google.android.gms.cast.framework.OPTIONS_PROVIDER_CLASS_NAME") {
                    meta.remove()
                }
            }

            listOf("activity", "service", "receiver").forEach { tag ->
                application.children(tag).forEach { component ->
                    if (component.attribute("android:name") in disabledCastComponents) {
                        component.setAttribute("android:enabled", "false")
                    }
                }
            }
        }
    }
}
