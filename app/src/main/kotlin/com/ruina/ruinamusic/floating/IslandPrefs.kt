// IslandPrefs.kt
// Ruina Dynamic Island — preferences (toggle + config) backed by DataStore.

package com.ruina.ruinamusic.floating

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import com.ruina.ruinamusic.utils.dataStore
import com.ruina.ruinamusic.utils.rememberAllowedSwitch
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val IslandEnabledKey = booleanPreferencesKey("islandEnabled")

private val IslandContentKey = intPreferencesKey("islandContent")
private val IslandStyleKey = intPreferencesKey("islandStyle")
private val IslandSizeKey = intPreferencesKey("islandSize")
private val IslandPositionKey = intPreferencesKey("islandPosition")
private val IslandRoundnessKey = floatPreferencesKey("islandRoundness")
private val IslandShowLyricsKey = booleanPreferencesKey("islandShowLyrics")
private val IslandPresetKey = intPreferencesKey("islandPreset")
private val IslandGlowKey = booleanPreferencesKey("islandGlow")
private val IslandGlowIntensityKey = floatPreferencesKey("islandGlowIntensity")
private val IslandWidthKey = floatPreferencesKey("islandWidth")
private val IslandHeightKey = floatPreferencesKey("islandHeight")
private val IslandOpacityKey = floatPreferencesKey("islandOpacity")
private val IslandCoverBlurKey = floatPreferencesKey("islandCoverBlur")
private val IslandShineKey = floatPreferencesKey("islandShine")
private val IslandCustomTopKey = intPreferencesKey("islandCustomTop")
private val IslandCustomBottomKey = intPreferencesKey("islandCustomBottom")
private val IslandGlowTintKey = intPreferencesKey("islandGlowTint")
private val IslandBorderWidthKey = floatPreferencesKey("islandBorderWidth")
private val IslandBorderColorKey = intPreferencesKey("islandBorderColor")
private val IslandShapeKey = intPreferencesKey("islandShape")
private val IslandSpinKey = booleanPreferencesKey("islandSpin")
private val IslandEqStyleKey = intPreferencesKey("islandEqStyle")
private val IslandEqTintKey = intPreferencesKey("islandEqTint")
private val IslandShowArtistKey = booleanPreferencesKey("islandShowArtist")
private val IslandShowProgressKey = booleanPreferencesKey("islandShowProgress")
private val IslandShowButtonsKey = booleanPreferencesKey("islandShowButtons")
private val IslandButtonStyleKey = intPreferencesKey("islandButtonStyle")
private val IslandLayoutKey = intPreferencesKey("islandLayout")
private val IslandCardRoundnessKey = floatPreferencesKey("islandCardRoundness")
private val IslandCoverSizeKey = floatPreferencesKey("islandCoverSize")
private val IslandTextSizeKey = floatPreferencesKey("islandTextSize")
private val IslandTextColorKey = intPreferencesKey("islandTextColor")
private val IslandAccentColorKey = intPreferencesKey("islandAccentColor")
private val IslandCardWidthKey = floatPreferencesKey("islandCardWidth")
private val IslandTapKey = intPreferencesKey("islandTap")
private val IslandLongPressKey = intPreferencesKey("islandLongPress")
private val IslandHapticsKey = booleanPreferencesKey("islandHaptics")
private val IslandAutoCloseKey = floatPreferencesKey("islandAutoClose")

/** The switch the player/customisation menus share; only on once overlay permission is granted. */
@Composable
fun rememberIslandSwitch(): Pair<Boolean, (Boolean) -> Unit> =
    rememberAllowedSwitch(IslandEnabledKey, isAllowed = Settings::canDrawOverlays, ask = ::askForOverlay)

private fun askForOverlay(context: Context): Boolean {
    val ask = Intent(
        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
        "package:${context.packageName}".let(android.net.Uri::parse),
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    // some skins (ColorOS/OriginOS/HyperOS) hide the "display over other apps" page; if the
    // intent can't open it, fall back to the app's details page so the user can still get there.
    return runCatching { context.startActivity(ask); true }.recoverCatching {
        val fallback = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            "package:${context.packageName}".let(android.net.Uri::parse),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(fallback); true
    }.getOrDefault(false)
}

private fun Int.intColor(): Color =
    if (this == 0) Color.Unspecified else Color(0xFF000000.toInt() or this) // cover alpha: stored as 24-bit
private fun Color.colorInt(): Int = if (this == Color.Unspecified) 0 else this.toArgb() and 0xFFFFFF

/** Reads the stored IslandConfig as a flow (defaults when unset). */
fun DataStore<Preferences>.islandConfigFlow(): Flow<IslandConfig> = data.map { p ->
    IslandConfig(
        enabled = p[IslandEnabledKey] ?: false,
        content = IslandContent.entries.getOrElse(p[IslandContentKey] ?: IslandContent.COVER_EQ.ordinal) { IslandContent.COVER_EQ },
        style = IslandStyle.entries.getOrElse(p[IslandStyleKey] ?: IslandStyle.GLASS.ordinal) { IslandStyle.GLASS },
        size = IslandSize.entries.getOrElse(p[IslandSizeKey] ?: IslandSize.NORMAL.ordinal) { IslandSize.NORMAL },
        position = IslandPosition.entries.getOrElse(p[IslandPositionKey] ?: IslandPosition.ATTACHED.ordinal) { IslandPosition.ATTACHED },
        roundness = p[IslandRoundnessKey] ?: 60f,
        opacity = p[IslandOpacityKey] ?: 100f,
        coverBlur = p[IslandCoverBlurKey] ?: 60f,
        shine = p[IslandShineKey] ?: 70f,
        customTop = (p[IslandCustomTopKey] ?: (0xFF2A3042.toInt() and 0xFFFFFF)).intColor().let {
            if (it == Color.Unspecified) Color(0xFF2A3042) else it
        },
        customBottom = (p[IslandCustomBottomKey] ?: (0xFF0B0D13.toInt() and 0xFFFFFF)).intColor().let {
            if (it == Color.Unspecified) Color(0xFF0B0D13) else it
        },
        showLyricLine = p[IslandShowLyricsKey] ?: true,
        preset = p[IslandPresetKey]?.let { IslandPreset.entries.getOrNull(it) },
        glow = p[IslandGlowKey] ?: true,
        glowIntensity = p[IslandGlowIntensityKey] ?: 0.6f,
        glowTint = IslandGlowTint.entries.getOrElse(p[IslandGlowTintKey] ?: IslandGlowTint.COVER.ordinal) { IslandGlowTint.COVER },
        borderWidth = p[IslandBorderWidthKey] ?: -1f,
        borderColor = (p[IslandBorderColorKey] ?: 0).intColor(),
        shape = CoverShape.entries.getOrElse(p[IslandShapeKey] ?: CoverShape.ROUNDED.ordinal) { CoverShape.ROUNDED },
        spin = p[IslandSpinKey] ?: false,
        eqStyle = IslandEqStyle.entries.getOrElse(p[IslandEqStyleKey] ?: IslandEqStyle.BARS.ordinal) { IslandEqStyle.BARS },
        eqTint = IslandEqTint.entries.getOrElse(p[IslandEqTintKey] ?: IslandEqTint.COVER.ordinal) { IslandEqTint.COVER },
        showArtist = p[IslandShowArtistKey] ?: true,
        showProgress = p[IslandShowProgressKey] ?: true,
        showButtons = p[IslandShowButtonsKey] ?: true,
        buttonStyle = IslandButtonStyle.entries.getOrElse(p[IslandButtonStyleKey] ?: IslandButtonStyle.FILLED.ordinal) { IslandButtonStyle.FILLED },
        layout = IslandCardLayout.entries.getOrElse(p[IslandLayoutKey] ?: IslandCardLayout.CARD.ordinal) { IslandCardLayout.CARD },
        cardRoundness = p[IslandCardRoundnessKey] ?: 100f,
        coverSize = p[IslandCoverSizeKey] ?: 100f,
        textSize = p[IslandTextSizeKey] ?: 100f,
        accent = (p[IslandAccentColorKey] ?: 0).intColor(),
        textColor = (p[IslandTextColorKey] ?: 0).intColor(),
        width = p[IslandWidthKey] ?: 190f,
        height = p[IslandHeightKey] ?: 38f,
        cardWidth = p[IslandCardWidthKey] ?: 360f,
        tapAction = IslandTapAction.entries.getOrElse(p[IslandTapKey] ?: IslandTapAction.EXPAND.ordinal) { IslandTapAction.EXPAND },
        longPressAction = IslandLongPressAction.entries.getOrElse(p[IslandLongPressKey] ?: IslandLongPressAction.DRAG.ordinal) { IslandLongPressAction.DRAG },
        haptics = p[IslandHapticsKey] ?: true,
        autoClose = p[IslandAutoCloseKey] ?: 4f,
    )
}

/** Reads the stored IslandConfig (defaults when unset). */
@Composable
fun rememberIslandConfig(): IslandConfig {
    val context = LocalContext.current
    val cfg by context.dataStore.islandConfigFlow().collectAsState(IslandConfig.Default)
    return cfg
}

/** Persists a new config. */
suspend fun DataStore<Preferences>.writeIslandConfig(cfg: IslandConfig) {
    edit { p ->
        p[IslandEnabledKey] = cfg.enabled
        p[IslandContentKey] = cfg.content.ordinal
        p[IslandStyleKey] = cfg.style.ordinal
        p[IslandSizeKey] = cfg.size.ordinal
        p[IslandPositionKey] = cfg.position.ordinal
        p[IslandRoundnessKey] = cfg.roundness
        p[IslandOpacityKey] = cfg.opacity
        p[IslandCoverBlurKey] = cfg.coverBlur
        p[IslandShineKey] = cfg.shine
        p[IslandCustomTopKey] = cfg.customTop.toArgb() and 0xFFFFFF
        p[IslandCustomBottomKey] = cfg.customBottom.toArgb() and 0xFFFFFF
        p[IslandShowLyricsKey] = cfg.showLyricLine
        p[IslandPresetKey] = cfg.preset?.ordinal ?: -1
        p[IslandGlowKey] = cfg.glow
        p[IslandGlowIntensityKey] = cfg.glowIntensity
        p[IslandGlowTintKey] = cfg.glowTint.ordinal
        p[IslandBorderWidthKey] = cfg.borderWidth
        p[IslandBorderColorKey] = cfg.borderColor.colorInt()
        p[IslandShapeKey] = cfg.shape.ordinal
        p[IslandSpinKey] = cfg.spin
        p[IslandEqStyleKey] = cfg.eqStyle.ordinal
        p[IslandEqTintKey] = cfg.eqTint.ordinal
        p[IslandShowArtistKey] = cfg.showArtist
        p[IslandShowProgressKey] = cfg.showProgress
        p[IslandShowButtonsKey] = cfg.showButtons
        p[IslandButtonStyleKey] = cfg.buttonStyle.ordinal
        p[IslandLayoutKey] = cfg.layout.ordinal
        p[IslandCardRoundnessKey] = cfg.cardRoundness
        p[IslandCoverSizeKey] = cfg.coverSize
        p[IslandTextSizeKey] = cfg.textSize
        p[IslandAccentColorKey] = cfg.accent.colorInt()
        p[IslandTextColorKey] = cfg.textColor.colorInt()
        p[IslandWidthKey] = cfg.width
        p[IslandHeightKey] = cfg.height
        p[IslandCardWidthKey] = cfg.cardWidth
        p[IslandTapKey] = cfg.tapAction.ordinal
        p[IslandLongPressKey] = cfg.longPressAction.ordinal
        p[IslandHapticsKey] = cfg.haptics
        p[IslandAutoCloseKey] = cfg.autoClose
    }
}
