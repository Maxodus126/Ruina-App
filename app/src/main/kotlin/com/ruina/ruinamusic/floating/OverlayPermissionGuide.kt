// OverlayPermissionGuide.kt
// "Display over other apps" is needed by the island and floating lyrics. Some OEM skins
// (HyperOS, ColorOS, OriginOS, MagicOS) hide or block the system page, or gray out the
// toggle. This opens the right page — the dedicated overlay page when it works, otherwise
// the app-info page and then the generic all-apps page — and describes the manual path
// for the OEM in use, so the user can still get there.

package com.ruina.ruinamusic.floating

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

private val brand: String = android.os.Build.MANUFACTURER.lowercase()

/** True when the current device is a Chinese ROM known to hide the overlay toggle. */
internal fun isRestrictiveOem(): Boolean =
    listOf("xiaomi", "redmi", "poco", "oppo", "realme", "oneplus", "vivo", "iqoo", "honor", "huawei", "transsion", "infinix", "tecno", "itel")
        .any { brand.contains(it) }

/** The human-readable path to the overlay toggle on this device, or null on stock Android. */
internal fun overlayManualPath(): String? = when {
    brand.contains("xiaomi") || brand.contains("redmi") || brand.contains("poco") ->
        "Settings → Apps → Manage apps → Ruina Music → Other permissions → Display pop-up windows → Allow"
    brand.contains("oppo") || brand.contains("realme") || brand.contains("oneplus") ->
        "Settings → Apps → App management → Ruina Music → Other settings → Display pop-up windows → Allow"
    brand.contains("vivo") || brand.contains("iqoo") ->
        "Settings → Apps & permissions → App management → Ruina Music → Display over other apps → Allow"
    brand.contains("honor") || brand.contains("huawei") ->
        "Settings → Apps → Apps → Ruina Music → Other permissions → Display over other apps → Allow"
    brand.contains("transsion") || brand.contains("infinix") || brand.contains("tecno") || brand.contains("itel") ->
        "Settings → Apps → Manage apps → Ruina Music → Other permissions → Display pop-up windows → Allow"
    else -> null
}

/** Opens the page where the user can grant "Display over other apps". */
fun requestOverlayPermission(context: Context): Boolean {
    val pkg = Uri.parse("package:" + context.packageName)
    val newTask = Intent.FLAG_ACTIVITY_NEW_TASK

    // 1) the dedicated overlay page
    val direct = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, pkg).addFlags(newTask)
    if (runCatching { context.startActivity(direct); true }.getOrDefault(false)) return true

    // 2) the app-info page (always exists; some skins put the toggle here)
    val info = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, pkg).addFlags(newTask)
    if (runCatching { context.startActivity(info); true }.getOrDefault(false)) return true

    // 3) the per-app "Other permissions"/"All permissions" page. This is where Transsion
    //    (Infinix/Tecno/Itel), Xiaomi, Oppo and Vivo hide the overlay toggle.
    val other = Intent("com.android.settings.OTHER_APPLICATION_PERMISSIONS", pkg).addFlags(newTask)
    if (runCatching { context.startActivity(other); true }.getOrDefault(false)) return true

    // 4) the global "All permissions" list
    val all = Intent("android.settings.ALL_APPLICATION_PERMISSIONS", pkg).addFlags(newTask)
    if (runCatching { context.startActivity(all); true }.getOrDefault(false)) return true

    // 5) the all-apps overlay list as a last resort
    val list = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION).addFlags(newTask)
    return runCatching { context.startActivity(list); true }.getOrDefault(false)
}
