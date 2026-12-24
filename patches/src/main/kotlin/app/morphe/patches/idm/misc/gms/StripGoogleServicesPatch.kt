/*
 * Copyright 2026 kaif-00z.
 * https://github.com/kaif-00z/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.idm.misc.gms

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.idm.shared.Constants.COMPATIBILITY_1DM

private val firebaseManifestFlags = mapOf(
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_analytics_collection_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_sessions_enabled" to "false",
    "firebase_performance_collection_enabled" to "false",
    "firebase_performance_collection_deactivated" to "true"
)

private val removedPermissions = setOf(
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    "com.android.vending.CHECK_LICENSE",
    "com.google.android.c2dm.permission.RECEIVE"
)

private val removedComponents = setOf(
    "idm.internet.download.manager.IDMFirebaseMessagingService",
    "com.google.firebase.iid.FirebaseInstanceIdReceiver",
    "com.google.firebase.messaging.FirebaseMessagingService",
    "com.google.firebase.components.ComponentDiscoveryService",
    "com.google.android.gms.common.api.GoogleApiActivity",
    "com.google.firebase.provider.FirebaseInitProvider",
    "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver"
)

private val removedMetadata = setOf(
    "com.google.firebase.messaging.default_notification_icon",
    "com.google.android.gms.version",
    "com.android.vending.splits.required",
    "com.android.stamp.source",
    "com.android.stamp.type",
    "com.android.vending.splits",
    "com.android.vending.derived.apk.id"
)

@Suppress("unused")
val stripGoogleServicesPatch = patch(
    name = "Remove Google services",
    description = "Removes Firebase Cloud Messaging, Google Play licensing, the install referrer service, " +
        "and Google Play distribution metadata. Google Drive backup remains available."
) {
    compatibleWith(COMPATIBILITY_1DM)

    execute {
        // Report the install referrer service as unavailable, just as when Play Store is not installed.
        InstallReferrerSetupFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x2
                invoke-interface { p1, v0 }, Li/j61;->onInstallReferrerSetupFinished(I)V
                return-void
            """
        )

        // Do not bind to the Play licensing service or invoke its linked/not-linked callbacks.
        AppLinkerLinkFingerprint.method.addInstruction(0, "return-void")

        // Treat the app as linked everywhere so BrowserActivity does not show its blocking dialog.
        LinkAppIsLinkedFingerprint.method.returnEarly(true)

        // Return a completed successful Task from the FCM topic methods.
        val completedTask = """
            const/4 v0, 0x0
            invoke-static { v0 }, Lcom/google/android/gms/tasks/Tasks;->forResult(Ljava/lang/Object;)Lcom/google/android/gms/tasks/Task;
            move-result-object v0
            return-object v0
        """
        SubscribeToTopicFingerprint.method.addInstructions(0, completedTask)
        UnsubscribeFromTopicFingerprint.method.addInstructions(0, completedTask)

        resourceXml("AndroidManifest.xml").use { manifest ->
            val manifestRoot = manifest.elements("manifest").first()
            manifestRoot.children("uses-permission").toList().forEach { permission ->
                if (permission.attribute("android:name") in removedPermissions) {
                    permission.remove()
                }
            }

            val application = manifestRoot.elements("application").first()
            listOf("activity", "service", "receiver", "provider").forEach { tagName ->
                application.children(tagName).toList().forEach { component ->
                    if (component.attribute("android:name") in removedComponents) {
                        component.remove()
                    }
                }
            }

            application.children("meta-data").toList().forEach { metaData ->
                if (metaData.attribute("android:name") in removedMetadata) {
                    metaData.remove()
                }
            }

            firebaseManifestFlags.forEach { (name, value) ->
                val metaData = application.children("meta-data").firstOrNull {
                    it.attribute("android:name") == name
                } ?: application.appendChild("meta-data") {
                    setAttribute("android:name", name)
                }
                metaData.setAttribute("android:value", value)
            }
        }
    }
}
