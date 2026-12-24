/*
 * Copyright 2026 kaif-00z.
 * https://github.com/kaif-00z/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.idm.layout.cleanup

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

internal const val ACTION_REDDIT_ID = 0x7f0a00f3L
internal const val ACTION_SUBMIT_FEEDBACK_ID = 0x7f0a0125L
internal const val ACTION_UPDATE_APP_ID = 0x7f0a013bL
internal const val NAV_UPGRADE_ID = 0x7f0a050cL
internal const val INSTALL_SHOPPERS_SEARCH_ID = 0x7f0a043dL
internal const val ABOUT_CONTACT_ME_ID = 0x7f0a0269L

/**
 * Matches the downloads list notice banner updater (MainActivity$...m11820(boolean))
 * that shows Telegram / Shoppers / VPN promo banners at the top of the list.
 */
internal object ListNoticeBannerFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        string("0"),
        literal(0x7f1305b4L)
    )
)

/**
 * Matches MainActivity.m11794(String) which builds the header title & "1DM+ on sale" / "Update app" notice.
 */
internal object HeaderNoticeFingerprint : Fingerprint(
    definingClass = "Lidm/internet/download/manager/MainActivity;",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        literal(0x7f130582L)
    )
)

/**
 * Matches MainActivity.onCreateOptionsMenu(Menu) where main_menu_idm is inflated.
 */
internal object MainMenuInflateFingerprint : Fingerprint(
    definingClass = "Lidm/internet/download/manager/MainActivity;",
    name = "onCreateOptionsMenu",
    returnType = "Z",
    parameters = listOf("Landroid/view/Menu;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/view/MenuInflater;",
            name = "inflate"
        )
    )
)

/**
 * Matches MainActivity.onCreate(Bundle) where R.id.nav_upgrade is wired.
 */
internal object NavUpgradeFingerprint : Fingerprint(
    definingClass = "Lidm/internet/download/manager/MainActivity;",
    returnType = "V",
    filters = listOf(
        literal(NAV_UPGRADE_ID),
        methodCall(
            name = "findViewById",
            returnType = "Landroid/view/View;"
        )
    )
)

/**
 * Matches the list fragment's view setup where R.id.install_shoppers_search is bound.
 */
internal object ShoppersButtonFingerprint : Fingerprint(
    returnType = "Landroid/view/View;",
    filters = listOf(
        literal(INSTALL_SHOPPERS_SEARCH_ID),
        methodCall(
            name = "findViewById",
            returnType = "Landroid/view/View;"
        )
    )
)

/**
 * Matches qh1's About dialog builder where neutralText("Rate 1DM+", boolean) is called.
 */
internal object AboutNeutralButtonFingerprint : Fingerprint(
    filters = listOf(
        literal(ABOUT_CONTACT_ME_ID),
        methodCall(
            name = "neutralText",
            parameters = listOf("Ljava/lang/CharSequence;", "Z")
        )
    )
)

/**
 * Matches BannerInfo.isTileAd() used to populate promotional/game shortcuts on the browser start page.
 */
internal object BannerInfoIsTileAdFingerprint : Fingerprint(
    definingClass = "Lcom/aspsine/multithreaddownload/core/BannerInfo;",
    name = "isTileAd",
    returnType = "Z"
)

/**
 * Matches BannerInfo.shouldShowBasedOnTime() gating all promo banners and browser start page tiles.
 */
internal object BannerInfoShouldShowFingerprint : Fingerprint(
    definingClass = "Lcom/aspsine/multithreaddownload/core/BannerInfo;",
    name = "shouldShowBasedOnTime",
    returnType = "Z"
)

/**
 * Matches BannerManager.load(boolean) which loads promotional banners for the browser UI.
 */
internal object BannerManagerLoadFingerprint : Fingerprint(
    definingClass = "Lacr/browser/lightning/view/BannerManager;",
    name = "load",
    parameters = listOf("Z"),
    returnType = "V"
)

/**
 * Matches BannerView.setAd(Integer, BannerInfo) which displays promotional banners inside the browser.
 */
internal object BannerViewSetAdFingerprint : Fingerprint(
    definingClass = "Lacr/browser/lightning/view/BannerView;",
    name = "setAd",
    parameters = listOf("Ljava/lang/Integer;", "Lcom/aspsine/multithreaddownload/core/BannerInfo;"),
    returnType = "V"
)
