/*
 * Copyright 2026 kaif-00z.
 * https://github.com/kaif-00z/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.arcplayer.misc.telemetry

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patches.arcplayer.shared.Constants.COMPATIBILITY_ARC_PLAYER
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private val firebaseManifestFlags = mapOf(
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_analytics_collection_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_sessions_enabled" to "false",
    "firebase_performance_collection_enabled" to "false",
    "firebase_performance_collection_deactivated" to "true"
)

private val disabledTelemetryComponents = setOf(
    "com.google.android.gms.measurement.AppMeasurementReceiver",
    "com.google.android.gms.measurement.AppMeasurementService",
    "com.google.android.gms.measurement.AppMeasurementJobService",
    "com.google.firebase.sessions.SessionLifecycleService",
    "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver"
)

private val removedTelemetryPermissions = setOf(
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE"
)

@Suppress("unused")
val disableTelemetryPatch = patch(
    name = "Disable telemetry",
    description = "Disables Firebase Analytics, Crashlytics, Sessions, DataTransport, and AppMeasurement telemetry."
) {
    compatibleWith(COMPATIBILITY_ARC_PLAYER)

    execute {
        // Stub the underlying AppMeasurement command dispatcher used by FirebaseAnalytics.
        FirebaseAnalyticsSetCurrentScreenFingerprint.let { match ->
            val enqueueCall = match.instructionMatches.last().let {
                match.method.getInstruction<ReferenceInstruction>(it.index).reference as MethodReference
            }
            val schedulerClass = mutableClassDefBy(enqueueCall.definingClass)
            val enqueueMethod = schedulerClass.methods.first { method ->
                method.name == enqueueCall.name && method.parameterTypes == enqueueCall.parameterTypes
            }
            enqueueMethod.addInstruction(0, "return-void")
        }

        // Stub the app's own analytics & crashlytics helper methods.
        AnalyticsLogEventFingerprint.method.addInstruction(0, "return-void")
        AnalyticsLogFgsFingerprint.method.addInstruction(0, "return-void")
        CrashlyticsLogFingerprint.method.addInstruction(0, "return-void")

        resourceXml("AndroidManifest.xml").use { manifest ->
            val manifestRoot = manifest.elements("manifest").first()
            manifestRoot.children("uses-permission").toList().forEach { perm ->
                if (perm.attribute("android:name") in removedTelemetryPermissions) {
                    perm.remove()
                }
            }

            val application = manifestRoot.elements("application").first()

            firebaseManifestFlags.forEach { (name, value) ->
                val metaData = application.children("meta-data").firstOrNull {
                    it.attribute("android:name") == name
                } ?: application.appendChild("meta-data") {
                    setAttribute("android:name", name)
                }
                metaData.setAttribute("android:value", value)
            }

            listOf("service", "receiver").forEach { tagName ->
                application.children(tagName).forEach { component ->
                    if (component.attribute("android:name") in disabledTelemetryComponents) {
                        component.setAttribute("android:enabled", "false")
                    }
                }
            }
        }
    }
}
