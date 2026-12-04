// IslandPrefs.kt
// Ruina Dynamic Island — preferences (toggle + config) backed by DataStore.

package com.ruina.ruinamusic.floating

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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

/** Reads the stored IslandConfig as a flow (defaults when unset). */
fun DataStore<Preferences>.islandConfigFlow(): Flow<IslandConfig> = data.map { p ->
    IslandConfig(
        enabled = p[IslandEnabledKey] ?: false,
        content = IslandContent.entries.getOrElse(p[IslandContentKey] ?: IslandContent.COVER.ordinal) { IslandContent.COVER },
        style = IslandStyle.entries.getOrElse(p[IslandStyleKey] ?: IslandStyle.GLASS.ordinal) { IslandStyle.GLASS },
        size = IslandSize.entries.getOrElse(p[IslandSizeKey] ?: IslandSize.NORMAL.ordinal) { IslandSize.NORMAL },
        position = IslandPosition.entries.getOrElse(p[IslandPositionKey] ?: IslandPosition.ATTACHED.ordinal) { IslandPosition.ATTACHED },
        roundness = p[IslandRoundnessKey] ?: 60f,
        showLyricLine = p[IslandShowLyricsKey] ?: true,
        preset = p[IslandPresetKey]?.let { IslandPreset.entries.getOrNull(it) },
        glow = p[IslandGlowKey] ?: true,
        glowIntensity = p[IslandGlowIntensityKey] ?: 0.55f,
        width = p[IslandWidthKey] ?: 200f,
        height = p[IslandHeightKey] ?: 44f,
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
        p[IslandShowLyricsKey] = cfg.showLyricLine
        p[IslandPresetKey] = cfg.preset?.ordinal ?: -1
        p[IslandGlowKey] = cfg.glow
        p[IslandGlowIntensityKey] = cfg.glowIntensity
        p[IslandWidthKey] = cfg.width
        p[IslandHeightKey] = cfg.height
    }
}
