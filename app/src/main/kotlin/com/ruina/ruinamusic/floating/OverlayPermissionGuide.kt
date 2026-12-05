// OverlayPermissionGuide.kt
// "Display over other apps" is needed by the Dynamic Island and floating lyrics. Android
// never lets an app force this permission; the best an app can do is open the right system
// page and tell the user where the toggle is. OEM skins (XOS / Infinix-Tecno-Itel,
// HyperOS, ColorOS, OriginOS, MagicOS) hide or block the standard page, and several gates
// (sideload installs, battery whitelist, autostart) can gray the toggle out. This file
// opens the correct page after trying as many known fallbacks as possible, and describes
// the manual path (including the gates) for the device in use.

package com.ruina.ruinamusic.floating

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.os.Build

private val brand: String = Build.MANUFACTURER.lowercase()

/** Android SDK version, 12 = API 31 … 16 = API 36. */
internal val androidSdk: Int get() = Build.VERSION.SDK_INT

/** True when this device is a Chinese/Transsion ROM known to hide or block the overlay toggle. */
internal fun isRestrictiveOem(): Boolean =
    listOf("xiaomi", "redmi", "poco", "oppo", "realme", "oneplus", "vivo", "iqoo", "honor", "huawei", "transsion", "infinix", "tecno", "itel")
        .any { brand.contains(it) }

/**
 * The complete manual path for this device, including the gates that must be open first
 * (sideload installs, battery whitelist, autostart). Null on stock Android, where the
 * standard page works without extra steps.
 */
internal fun overlayManualPath(): String? {
    val toggle = when {
        brand.contains("xiaomi") || brand.contains("redmi") || brand.contains("poco") ->
            "Apps → Manage apps → Ruina Music → Other permissions → Display pop-up windows → Allow"
        brand.contains("oppo") || brand.contains("realme") || brand.contains("oneplus") ->
            "Apps → App management → Ruina Music → Other settings → Display pop-up windows → Allow"
        brand.contains("vivo") || brand.contains("iqoo") ->
            "Apps & permissions → App management → Ruina Music → Display over other apps → Allow"
        brand.contains("honor") || brand.contains("huawei") ->
            "Apps → Apps → Ruina Music → Other permissions → Display over other apps → Allow"
        brand.contains("transsion") || brand.contains("infinix") || brand.contains("tecno") || brand.contains("itel") ->
            "Apps → Manage apps → Ruina Music → Other permissions → Display pop-up windows → Allow"
        else -> null
    } ?: return null

    // The gates are the usual reason the toggle is grayed out; only list the ones that apply.
    val gates = buildList {
        add("Install unknown apps → allow for Ruina Music (needed for sideloaded APKs)")
        if (brand.contains("transsion") || brand.contains("infinix") || brand.contains("tecno") || brand.contains("itel") ||
            brand.contains("xiaomi") || brand.contains("redmi") || brand.contains("poco") || brand.contains("oppo") ||
            brand.contains("vivo")
        ) {
            add("Battery → Not optimized (whitelist Ruina)")
            add("Autostart / background activity → On")
        }
    }
    return buildString {
        append("Settings → ")
        append(toggle)
        gates.forEach { append("\n• ").append(it) }
    }
}

/**
 * Opens the page where the user can grant "Display over other apps". Tries, in order:
 * the dedicated overlay page, the app-info page, the per-app "Other permissions" page
 * (where Transsion/Xiaomi/Oppo/Vivo hide the toggle), the global "All permissions" list,
 * and the all-apps overlay list. Returns true if any of them opened.
 */
fun requestOverlayPermission(context: Context): Boolean {
    val pkg = Uri.parse("package:" + context.packageName)
    val newTask = Intent.FLAG_ACTIVITY_NEW_TASK

    // 1) the dedicated overlay page
    val direct = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, pkg).addFlags(newTask)
    if (runCatching { context.startActivity(direct); true }.getOrDefault(false)) return true

    // 2) the app-info page (always exists; some skins put the toggle here)
    val info = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, pkg).addFlags(newTask)
    if (runCatching { context.startActivity(info); true }.getOrDefault(false)) return true

    // 3) the per-app "Other permissions"/"All permissions" page
    val other = Intent("com.android.settings.OTHER_APPLICATION_PERMISSIONS", pkg).addFlags(newTask)
    if (runCatching { context.startActivity(other); true }.getOrDefault(false)) return true

    // 4) the global "All permissions" list
    val all = Intent("android.settings.ALL_APPLICATION_PERMISSIONS", pkg).addFlags(newTask)
    if (runCatching { context.startActivity(all); true }.getOrDefault(false)) return true

    // 5) the all-apps overlay list as a last resort
    val list = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION).addFlags(newTask)
    return runCatching { context.startActivity(list); true }.getOrDefault(false)
}

/** Opens the battery whitelist ("Not optimized") page so the island isn't killed in the background. */
fun requestBatteryWhitelist(context: Context): Boolean {
    val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    return runCatching { context.startActivity(intent); true }.getOrDefault(false)
}

/** Opens the app-info page (where "Autostart"/"Background activity" lives on some ROMs). */
fun requestAppInfo(context: Context): Boolean {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + context.packageName))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    return runCatching { context.startActivity(intent); true }.getOrDefault(false)
}
