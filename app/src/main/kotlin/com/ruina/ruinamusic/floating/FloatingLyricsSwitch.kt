// FloatingLyricsSwitch.kt

package com.ruina.ruinamusic.floating

import android.content.Context
import android.provider.Settings
import android.widget.Toast
import androidx.compose.runtime.Composable
import com.ruina.ruinamusic.R
import com.ruina.ruinamusic.constants.FloatingLyricsKey
import com.ruina.ruinamusic.utils.rememberAllowedSwitch

// the floating lyrics switch the player menu, customisation and app behaviour share; it only reads as on once android lets ruina show over other apps
@Composable
fun rememberFloatingLyricsSwitch(): Pair<Boolean, (Boolean) -> Unit> =
    rememberAllowedSwitch(FloatingLyricsKey, isAllowed = Settings::canDrawOverlays, ask = ::askForOverlay)

// false when no screen to ask on could be opened at all
private fun askForOverlay(context: Context): Boolean {
    Toast.makeText(context, R.string.floating_lyrics_permission, Toast.LENGTH_LONG).show()
    // stock Android opens the standard overlay page; restrictive OEMs (Transsion/Xiaomi/
    // Oppo/vivo…) hide or block it, so walk the full fallback chain — including the per-app
    // "Other permissions" page where those ROMs actually keep the toggle.
    val opened = requestOverlayPermission(context)
    if (!opened && isRestrictiveOem()) {
        overlayManualPath()?.let { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
        requestBatteryWhitelist(context)
    }
    return opened
}
