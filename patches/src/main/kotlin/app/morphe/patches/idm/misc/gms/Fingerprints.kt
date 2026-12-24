/*
 * Copyright 2026 kaif-00z.
 * https://github.com/kaif-00z/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.idm.misc.gms

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/**
 * Matches the install referrer setup method in the obfuscated InstallReferrerClient (i61).
 */
internal object InstallReferrerSetupFingerprint : Fingerprint(
    definingClass = "Li/i61;",
    returnType = "V",
    parameters = listOf("Li/j61;"),
    filters = listOf(
        string("com.google.android.finsky.BIND_GET_INSTALL_REFERRER_SERVICE"),
        methodCall(
            definingClass = "Li/j61;",
            name = "onInstallReferrerSetupFinished",
            parameters = listOf("I"),
            returnType = "V"
        )
    )
)

/**
 * Matches AppLinker.link(AppLinkerCallback), which binds the Play licensing service.
 */
internal object AppLinkerLinkFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/vending/licensing/AppLinker;",
    name = "link",
    returnType = "V",
    parameters = listOf("Lcom/google/android/vending/licensing/AppLinkerCallback;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/content/Context;",
            name = "bindService",
            returnType = "Z"
        )
    )
)

/**
 * Matches LinkApp.isLinked()Z, the persisted Play licensing state check.
 */
internal object LinkAppIsLinkedFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/vending/licensing/LinkApp;",
    name = "isLinked",
    returnType = "Z",
    parameters = emptyList()
)

/**
 * Matches FirebaseMessaging.subscribeToTopic(String)Task.
 */
internal object SubscribeToTopicFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/messaging/FirebaseMessaging;",
    name = "subscribeToTopic",
    returnType = "Lcom/google/android/gms/tasks/Task;",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/google/android/gms/tasks/Task;",
            name = "onSuccessTask",
            returnType = "Lcom/google/android/gms/tasks/Task;"
        )
    )
)

/**
 * Matches FirebaseMessaging.unsubscribeFromTopic(String)Task.
 */
internal object UnsubscribeFromTopicFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/messaging/FirebaseMessaging;",
    name = "unsubscribeFromTopic",
    returnType = "Lcom/google/android/gms/tasks/Task;",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/google/android/gms/tasks/Task;",
            name = "onSuccessTask",
            returnType = "Lcom/google/android/gms/tasks/Task;"
        )
    )
)
