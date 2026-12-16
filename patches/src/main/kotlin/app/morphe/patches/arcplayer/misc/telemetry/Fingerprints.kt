/*
 * Copyright 2026 kaif-00z.
 * https://github.com/kaif-00z/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.arcplayer.misc.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/**
 * Matches FirebaseAnalytics.setCurrentScreen(Activity, String, String), which dispatches
 * through the obfuscated AppMeasurement scheduler enqueue method.
 */
internal object FirebaseAnalyticsSetCurrentScreenFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "setCurrentScreen",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Ljava/lang/String;", "Ljava/lang/String;"),
    filters = listOf(
        methodCall(
            returnType = "V",
            parameters = listOf("L")
        )
    )
)

/**
 * Matches the app's central analytics event helper (xl1.a).
 */
internal object AnalyticsLogEventFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "L", "L"),
    filters = listOf(
        methodCall(
            definingClass = "Ljava/util/Collections;",
            name = "singletonMap"
        ),
        methodCall(
            name = "putString"
        )
    )
)

/**
 * Matches the app's foreground service analytics helper (xl1.b).
 */
internal object AnalyticsLogFgsFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "L"),
    filters = listOf(
        string("fgs_start"),
        string("service"),
        string("source")
    )
)

/**
 * Matches the app's Crashlytics logging helper (xl1.d).
 */
internal object CrashlyticsLogFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/Throwable;", "Ljava/lang/String;", "L"),
    filters = listOf(
        string("FirebaseCrashlytics component is not present.")
    )
)
