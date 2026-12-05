package com.ruina.ruinamusic.ui.screens.settings

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.ruina.ruinamusic.R
import com.ruina.ruinamusic.constants.CanvasBestQualityKey
import com.ruina.ruinamusic.constants.CanvasOrder
import com.ruina.ruinamusic.constants.CanvasOrderKey
import com.ruina.ruinamusic.constants.CanvasSource
import com.ruina.ruinamusic.constants.CanvasThumbnailAnimationKey
import com.ruina.ruinamusic.constants.CanvasWifiOnlyKey
import com.ruina.ruinamusic.constants.DisableVideoAutoplayKey
import com.ruina.ruinamusic.constants.KeepCanvasesKey
import com.ruina.ruinamusic.constants.NotificationLyricsKey
import com.ruina.ruinamusic.constants.LyricsHighBloomKey
import com.ruina.ruinamusic.constants.LyricsSoftLightKey
import com.ruina.ruinamusic.constants.LyricsMotionStyle
import com.ruina.ruinamusic.constants.LyricsMotionStyleKey
import com.ruina.ruinamusic.constants.LyricsRomanizeAsMainKey
import com.ruina.ruinamusic.constants.PlayVideoBackgroundKey
import com.ruina.ruinamusic.constants.ShowFormatBadgeKey
import com.ruina.ruinamusic.constants.ShowFormatSampleRateKey
import com.ruina.ruinamusic.constants.SpotifyCanvasKey
import com.ruina.ruinamusic.constants.StudioForVideosKey
import com.ruina.ruinamusic.constants.SyncLyricsToVideoKey
import com.ruina.ruinamusic.constants.VideoQuality
import com.ruina.ruinamusic.constants.VideoQualityKey
import com.ruina.ruinamusic.constants.YouTubeCaptionTranslationKey
import com.ruina.ruinamusic.constants.YtVideoBackgroundLyricsSyncKey
import com.ruina.ruinamusic.floating.rememberFloatingLyricsSwitch
import com.ruina.ruinamusic.floating.requestOverlayPermission
import com.ruina.ruinamusic.floating.overlayManualPath
import com.ruina.ruinamusic.floating.rememberIslandConfig
import com.ruina.ruinamusic.floating.rememberIslandSwitch
import com.ruina.ruinamusic.floating.writeIslandConfig
import com.ruina.ruinamusic.floating.IslandConfig
import com.ruina.ruinamusic.floating.IslandContent
import com.ruina.ruinamusic.floating.IslandPosition
import com.ruina.ruinamusic.floating.IslandSize
import com.ruina.ruinamusic.floating.IslandStyle
import com.ruina.ruinamusic.playback.IslandLyricsSupported
import com.ruina.ruinamusic.playback.rememberIslandLyricsSwitch
import com.ruina.ruinamusic.ui.component.AppSwitch
import com.ruina.ruinamusic.ui.component.LocalZoomOutOverlayState
import com.ruina.ruinamusic.ui.component.SettingsHighlight
import com.ruina.ruinamusic.ui.component.SettingsItem
import com.ruina.ruinamusic.ui.component.SubSettingsScaffold
import com.ruina.ruinamusic.ui.component.SubSettingsSearchBar
import com.ruina.ruinamusic.ui.player.SoftLightSupported
import com.ruina.ruinamusic.ui.player.forgetKeptCanvases
import com.ruina.ruinamusic.floating.IslandPreset
import com.ruina.ruinamusic.floating.presetConfig
import com.ruina.ruinamusic.floating.IslandGlowTint
import com.ruina.ruinamusic.floating.IslandEqStyle
import com.ruina.ruinamusic.ui.screens.audiolab.LabSelect
import com.ruina.ruinamusic.ui.screens.settings.integrations.spotify.SpotifyRoute
import com.ruina.ruinamusic.utils.rememberEnumPreference
import com.ruina.ruinamusic.utils.rememberPreference
import com.ruina.ruinamusic.utils.dataStore
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

const val NowPlayingSettingsRoute = "now_playing_settings"

// opens the overlay permission page; some skins hide it, so it tries the dedicated page,
// then the app info page, then the all-apps list, and explains the OEM manual path
private fun askForIslandPermission(context: android.content.Context) {
    requestOverlayPermission(context)
}

// opens the battery optimisation page where the user can whitelist the app so the player
// isn't killed in the background on aggressive OEM skins. Never requests the exemption itself:
// Google Play forbids that for music players, only the user may grant it.
private fun askForBatteryWhitelist(context: android.content.Context) {
    val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
}


// what customize answers to when a search or the related row asks for its top bar card
const val TopBarHighlightKey = "Top Bar on player"

// the same for its bottom bar card
const val BottomBarHighlightKey = "Bottom Bar on player"

// settings > now playing: what the open player shows around the song, its badge, lyrics, videos and canvas
@Composable
fun NowPlayingSettingsScreen(navController: NavController) {
    var query by remember { mutableStateOf("") }

    SubSettingsScaffold(
        title = stringResource(R.string.settings_now_playing),
        onBack = { navController.navigateUp() },
        searchBar = { SubSettingsSearchBar(query = query, onQueryChange = { query = it }) },
    ) {
        SettingsSection(stringResource(R.string.settings_on_the_player), badgeItems().matching(query))
        SettingsSection(stringResource(R.string.settings_section_lyrics), lyricsItems().matching(query))
        SettingsSection(stringResource(R.string.settings_section_videos), videoItems().matching(query))
        SettingsSection(stringResource(R.string.settings_section_canvas), canvasItems(navController).matching(query))
        SettingsSection(stringResource(R.string.settings_related), relatedItems(navController).matching(query))
        Spacer(Modifier.height(140.dp))
    }
}

@Composable
private fun badgeItems(): List<SettingsItem> {
    val (formatBadge, onFormatBadgeChange) = rememberPreference(ShowFormatBadgeKey, defaultValue = true)
    val (formatSampleRate, onFormatSampleRateChange) = rememberPreference(ShowFormatSampleRateKey, defaultValue = false)
    return listOf(
        switchItem(
            key = "Audio format badge",
            title = stringResource(R.string.appearance_format_badge),
            description = stringResource(R.string.appearance_format_badge_desc),
            icon = painterResource(R.drawable.graphic_eq),
            checked = formatBadge,
            onCheckedChange = onFormatBadgeChange,
        ),
        switchItem(
            key = "Show sample rate",
            title = stringResource(R.string.appearance_sample_rate),
            description = stringResource(R.string.appearance_sample_rate_desc),
            icon = painterResource(R.drawable.speed),
            checked = formatSampleRate,
            onCheckedChange = onFormatSampleRateChange,
            subOptionOf = formatBadge,
        ),
    )
}

@Composable
private fun lyricsItems(): List<SettingsItem> {
    val context = LocalContext.current
    val (youtubeTranslations, onYoutubeTranslationsChange) = rememberPreference(YouTubeCaptionTranslationKey, defaultValue = true)
    val (syncLyricsToVideo, onSyncLyricsToVideoChange) = rememberPreference(SyncLyricsToVideoKey, defaultValue = true)
    val (romanizeAsMain, onRomanizeAsMainChange) = rememberPreference(LyricsRomanizeAsMainKey, defaultValue = false)
    val (highBloom, onHighBloomChange) = rememberPreference(LyricsHighBloomKey, defaultValue = true)
    val (softLight, onSoftLightChange) = rememberPreference(LyricsSoftLightKey, defaultValue = true)
    val (lyricsStyle) = rememberEnumPreference(LyricsMotionStyleKey, defaultValue = LyricsMotionStyle.MOTION)
    val (floatingLyrics, onFloatingLyricsChange) = rememberFloatingLyricsSwitch()
    val (dynamicIsland, onDynamicIslandChange) = rememberIslandSwitch()
    val islandCfg = rememberIslandConfig()
    val (notificationLyrics, onNotificationLyricsChange) = rememberPreference(NotificationLyricsKey, defaultValue = false)
    val (islandLyrics, onIslandLyricsChange) = rememberIslandLyricsSwitch()
    // the island's look and behaviour are always on show, so they can be set up before the toggle is on
    val islandConfigRows = islandConfigItems(islandCfg)
    return listOf(
        switchItem(
            key = "Translations from YouTube",
            title = stringResource(R.string.settings_youtube_translations),
            description = stringResource(R.string.settings_youtube_translations_desc),
            detail = stringResource(R.string.settings_youtube_translations_detail),
            icon = painterResource(R.drawable.translate),
            checked = youtubeTranslations,
            onCheckedChange = onYoutubeTranslationsChange,
        ),
        switchItem(
            key = "Sync lyrics to music videos",
            title = stringResource(R.string.settings_sync_lyrics_video),
            description = stringResource(R.string.settings_sync_lyrics_video_desc),
            detail = stringResource(R.string.settings_sync_lyrics_video_detail),
            icon = painterResource(R.drawable.lyrics),
            checked = syncLyricsToVideo,
            onCheckedChange = onSyncLyricsToVideoChange,
        ),
        switchItem(
            key = "Romanisation as the main line",
            title = stringResource(R.string.settings_romanize_as_main),
            description = stringResource(R.string.settings_romanize_as_main_desc),
            icon = painterResource(R.drawable.lyrics),
            checked = romanizeAsMain,
            onCheckedChange = onRomanizeAsMainChange,
        ),
        // only the shaded lyric styles have a bloom to make softer
        switchItem(
            key = "High quality bloom",
            title = stringResource(R.string.appearance_bloom),
            description = stringResource(R.string.appearance_bloom_desc),
            icon = painterResource(R.drawable.sparks),
            checked = highBloom,
            onCheckedChange = onHighBloomChange,
            visible = lyricsStyle.shaded,
        ),
        // the blend needs android 10, older phones never see it
        switchItem(
            key = "Tinted lyrics",
            title = stringResource(R.string.appearance_lyrics_soft_light),
            description = stringResource(R.string.appearance_lyrics_soft_light_desc),
            icon = painterResource(R.drawable.palette),
            checked = softLight,
            onCheckedChange = onSoftLightChange,
            visible = SoftLightSupported,
        ),
        switchItem(
            key = "Dynamic Island",
            title = stringResource(R.string.settings_dynamic_island),
            description = stringResource(R.string.settings_dynamic_island_desc),
            detail = stringResource(R.string.settings_dynamic_island_detail),
            icon = painterResource(R.drawable.graphic_eq),
            checked = dynamicIsland,
            onCheckedChange = onDynamicIslandChange,
        ),
        linkItem(
            key = "Dynamic Island permission",
            title = stringResource(R.string.settings_dynamic_island_permission),
            description = stringResource(R.string.settings_dynamic_island_permission_desc),
            icon = painterResource(R.drawable.graphic_eq),
            onClick = { askForIslandPermission(context) },
        ),
        *buildList {
            // some OEM skins hide or block the overlay toggle; show where to find it manually
            overlayManualPath()?.let { path ->
                add(
                    linkItem(
                        key = "Dynamic Island permission manual",
                        title = stringResource(R.string.settings_dynamic_island_permission_manual),
                        description = path,
                        icon = painterResource(R.drawable.graphic_eq),
                        onClick = { askForIslandPermission(context) },
                    ),
                )
            }
        }.toTypedArray(),
        linkItem(
            key = "Allow running in background",
            title = stringResource(R.string.settings_allow_background),
            description = stringResource(R.string.settings_allow_background_desc),
            icon = painterResource(R.drawable.graphic_eq),
            onClick = { askForBatteryWhitelist(context) },
        ),
        *islandConfigRows.toTypedArray(),
        switchItem(
            key = "Floating lyrics overlay bubble",
            title = stringResource(R.string.settings_floating_lyrics),
            description = stringResource(R.string.settings_floating_lyrics_desc),
            detail = stringResource(R.string.settings_floating_lyrics_detail),
            icon = painterResource(R.drawable.lyrics),
            checked = floatingLyrics,
            onCheckedChange = onFloatingLyricsChange,
        ),
        switchItem(
            key = "Lyrics in the notification",
            title = stringResource(R.string.settings_notification_lyrics),
            description = stringResource(R.string.settings_notification_lyrics_desc),
            icon = painterResource(R.drawable.lyrics),
            checked = notificationLyrics,
            onCheckedChange = onNotificationLyricsChange,
        ),
        switchItem(
            key = "Lyrics on the island",
            title = stringResource(R.string.settings_island_lyrics),
            description = stringResource(R.string.settings_island_lyrics_desc),
            icon = painterResource(R.drawable.lyrics),
            checked = islandLyrics,
            onCheckedChange = onIslandLyricsChange,
            visible = IslandLyricsSupported,
        ),
    )
}

@Composable
private fun videoItems(): List<SettingsItem> {
    val (playVideoBackground, onPlayVideoBackgroundChange) = rememberPreference(PlayVideoBackgroundKey, defaultValue = false)
    val (lyricsSync, onLyricsSyncChange) = rememberPreference(YtVideoBackgroundLyricsSyncKey, defaultValue = true)
    val (disableVideoAutoplay, onDisableVideoAutoplayChange) = rememberPreference(DisableVideoAutoplayKey, defaultValue = false)
    val (studioForVideos, onStudioForVideosChange) = rememberPreference(StudioForVideosKey, defaultValue = false)
    return listOf(
        switchItem(
            key = "Always enable Youtube background",
            title = stringResource(R.string.appearance_youtube_background),
            description = stringResource(R.string.appearance_youtube_background_desc),
            icon = painterResource(R.drawable.slow_motion_video),
            checked = playVideoBackground,
            onCheckedChange = onPlayVideoBackgroundChange,
        ),
        // right under the background switch it belongs to, a sub row only joins the row just above it
        switchItem(
            key = "Timestamp matching",
            title = stringResource(R.string.appearance_timestamp_matching),
            description = stringResource(R.string.appearance_timestamp_matching_desc),
            icon = painterResource(R.drawable.lyrics),
            checked = lyricsSync,
            onCheckedChange = onLyricsSyncChange,
            subOptionOf = playVideoBackground,
        ),
        videoQualityItem(),
        switchItem(
            key = "Disable auto-playing YouTube video",
            title = stringResource(R.string.settings_disable_video_autoplay),
            description = stringResource(R.string.settings_disable_video_autoplay_desc),
            icon = painterResource(R.drawable.slow_motion_video),
            checked = disableVideoAutoplay,
            onCheckedChange = onDisableVideoAutoplayChange,
        ),
        switchItem(
            key = "Studio version for music videos",
            title = stringResource(R.string.settings_studio_for_videos),
            description = stringResource(R.string.settings_studio_for_videos_desc),
            icon = painterResource(R.drawable.music_note),
            checked = studioForVideos,
            onCheckedChange = onStudioForVideosChange,
        ),
    )
}

@Composable
private fun islandConfigItems(cfg: IslandConfig): List<SettingsItem> {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val update = { block: (IslandConfig) -> IslandConfig ->
        scope.launch { context.dataStore.writeIslandConfig(block(cfg)) }
    }
    val contentNames = IslandContent.entries.map {
        when (it) {
            IslandContent.COVER -> stringResource(R.string.island_content_cover)
            IslandContent.EQ -> stringResource(R.string.island_content_eq)
            IslandContent.LYRICS -> stringResource(R.string.island_content_lyrics)
            IslandContent.TITLE -> stringResource(R.string.island_content_title)
            IslandContent.COVER_EQ -> stringResource(R.string.island_content_cover_eq)
            IslandContent.COVER_TITLE -> stringResource(R.string.island_content_cover_title)
            IslandContent.COVER_LYRIC -> stringResource(R.string.island_content_cover_lyric)
        }
    }
    val styleNames = IslandStyle.entries.map {
        when (it) {
            IslandStyle.CLASSIC -> stringResource(R.string.island_style_classic)
            IslandStyle.GLASS -> stringResource(R.string.island_style_glass)
            IslandStyle.NEON -> stringResource(R.string.island_style_neon)
            IslandStyle.LIQUID -> stringResource(R.string.island_style_liquid)
            IslandStyle.COVER -> stringResource(R.string.island_style_cover)
            IslandStyle.LIGHT -> stringResource(R.string.island_style_light)
            IslandStyle.CUSTOM -> stringResource(R.string.island_style_custom)
        }
    }
    val sizeNames = IslandSize.entries.map {
        when (it) {
            IslandSize.SMALL -> stringResource(R.string.island_size_small)
            IslandSize.NORMAL -> stringResource(R.string.island_size_normal)
            IslandSize.LARGE -> stringResource(R.string.island_size_large)
        }
    }
    val positionNames = IslandPosition.entries.map {
        when (it) {
            IslandPosition.ATTACHED -> stringResource(R.string.island_position_attached)
            IslandPosition.FLOATING -> stringResource(R.string.island_position_floating)
        }
    }
    val presetNames = listOf(stringResource(R.string.island_preset_custom)) +
        IslandPreset.entries.map {
            when (it) {
                IslandPreset.IPHONE -> stringResource(R.string.island_preset_iphone)
                IslandPreset.GLASS -> stringResource(R.string.island_preset_glass)
                IslandPreset.LIQUID -> stringResource(R.string.island_preset_liquid)
                IslandPreset.MINIMAL -> stringResource(R.string.island_preset_minimal)
                IslandPreset.NEON -> stringResource(R.string.island_preset_neon)
                IslandPreset.COLORFUL -> stringResource(R.string.island_preset_colorful)
            }
        }
    return listOf(
        SettingsItem(
            title = { Text(stringResource(R.string.island_preset)) },
            highlightKey = "Island preset",
            searchText = stringResource(R.string.island_preset),
            description = {
                LabSelect(
                    options = presetNames,
                    selectedIndex = cfg.preset?.ordinal?.plus(1) ?: 0,
                    onSelect = { index ->
                        if (index == 0) {
                            update { it.copy(preset = null) }
                        } else {
                            val p = IslandPreset.entries[index - 1]
                            update { old -> presetConfig(p, old).copy(preset = p) }
                        }
                    },
                    contentDescription = stringResource(R.string.island_preset),
                    modifier = Modifier.padding(top = 8.dp),
                )
            },
            icon = painterResource(R.drawable.palette),
            iconShape = CircleShape,
            isSubOption = true,
        ),
        SettingsItem(
            title = { Text(stringResource(R.string.island_content)) },
            highlightKey = "Island content",
            searchText = stringResource(R.string.island_content),
            description = {
                LabSelect(
                    options = contentNames,
                    selectedIndex = cfg.content.ordinal,
                    onSelect = { index -> update { it.copy(content = IslandContent.entries[index]) } },
                    contentDescription = stringResource(R.string.island_content),
                    modifier = Modifier.padding(top = 8.dp),
                )
            },
            icon = painterResource(R.drawable.graphic_eq),
            iconShape = CircleShape,
            isSubOption = true,
        ),
        SettingsItem(
            title = { Text(stringResource(R.string.island_style)) },
            highlightKey = "Island style",
            searchText = stringResource(R.string.island_style),
            description = {
                LabSelect(
                    options = styleNames,
                    selectedIndex = cfg.style.ordinal,
                    onSelect = { index -> update { it.copy(style = IslandStyle.entries[index]) } },
                    contentDescription = stringResource(R.string.island_style),
                    modifier = Modifier.padding(top = 8.dp),
                )
            },
            icon = painterResource(R.drawable.palette),
            iconShape = CircleShape,
            isSubOption = true,
        ),
        SettingsItem(
            title = { Text(stringResource(R.string.island_opacity)) },
            highlightKey = "Island opacity",
            searchText = stringResource(R.string.island_opacity),
            description = {
                LabSelect(
                    options = listOf("60", "70", "80", "90", "100"),
                    selectedIndex = listOf(60, 70, 80, 90, 100).indexOf(cfg.opacity.roundToInt()).coerceAtLeast(0),
                    onSelect = { index -> update { it.copy(opacity = listOf(60, 70, 80, 90, 100)[index].toFloat()) } },
                    contentDescription = stringResource(R.string.island_opacity),
                    modifier = Modifier.padding(top = 8.dp),
                )
            },
            icon = painterResource(R.drawable.palette),
            iconShape = CircleShape,
            isSubOption = true,
        ),
        SettingsItem(
            title = { Text(stringResource(R.string.island_border)) },
            highlightKey = "Island border",
            searchText = stringResource(R.string.island_border),
            description = {
                LabSelect(
                    options = listOf(stringResource(R.string.island_border_auto), stringResource(R.string.island_border_none), "1dp", "2dp", "3dp"),
                    selectedIndex = when (cfg.borderWidth) {
                        -1f -> 0
                        0f -> 1
                        1f -> 2
                        2f -> 3
                        else -> 4
                    },
                    onSelect = { index -> update { it.copy(borderWidth = when (index) { 0 -> -1f; 1 -> 0f; 2 -> 1f; 3 -> 2f; else -> 3f }) } },
                    contentDescription = stringResource(R.string.island_border),
                    modifier = Modifier.padding(top = 8.dp),
                )
            },
            icon = painterResource(R.drawable.palette),
            iconShape = CircleShape,
            isSubOption = true,
        ),
        SettingsItem(
            title = { Text(stringResource(R.string.island_size)) },
            highlightKey = "Island size",
            searchText = stringResource(R.string.island_size),
            description = {
                LabSelect(
                    options = sizeNames,
                    selectedIndex = cfg.size.ordinal,
                    onSelect = { index -> update { it.copy(size = IslandSize.entries[index]) } },
                    contentDescription = stringResource(R.string.island_size),
                    modifier = Modifier.padding(top = 8.dp),
                )
            },
            icon = painterResource(R.drawable.graphic_eq),
            iconShape = CircleShape,
            isSubOption = true,
        ),
        SettingsItem(
            title = { Text(stringResource(R.string.island_position)) },
            highlightKey = "Island position",
            searchText = stringResource(R.string.island_position),
            description = {
                LabSelect(
                    options = positionNames,
                    selectedIndex = cfg.position.ordinal,
                    onSelect = { index -> update { it.copy(position = IslandPosition.entries[index]) } },
                    contentDescription = stringResource(R.string.island_position),
                    modifier = Modifier.padding(top = 8.dp),
                )
            },
            icon = painterResource(R.drawable.tune),
            iconShape = CircleShape,
            isSubOption = true,
        ),
        SettingsItem(
            title = { Text(stringResource(R.string.island_glow)) },
            highlightKey = "Island glow",
            searchText = stringResource(R.string.island_glow),
            descriptionText = stringResource(R.string.island_glow_desc),
            icon = painterResource(R.drawable.sparks),
            iconShape = CircleShape,
            isSubOption = true,
            onClick = { update { it.copy(glow = !it.glow) } },
            trailingContent = {
                AppSwitch(checked = cfg.glow, onCheckedChange = { on -> update { it.copy(glow = on) } })
            },
        ),
        SettingsItem(
            title = { Text(stringResource(R.string.island_glow_intensity)) },
            highlightKey = "Island glow intensity",
            searchText = stringResource(R.string.island_glow_intensity),
            description = {
                LabSelect(
                    options = listOf("0.2", "0.4", "0.6", "0.8", "1.0"),
                    selectedIndex = listOf(0.2f, 0.4f, 0.6f, 0.8f, 1.0f).indexOf(cfg.glowIntensity).coerceAtLeast(0),
                    onSelect = { index -> update { it.copy(glowIntensity = listOf(0.2f, 0.4f, 0.6f, 0.8f, 1.0f)[index]) } },
                    contentDescription = stringResource(R.string.island_glow_intensity),
                    modifier = Modifier.padding(top = 8.dp),
                )
            },
            icon = painterResource(R.drawable.sparks),
            iconShape = CircleShape,
            isSubOption = true,
            isVisible = cfg.glow,
        ),
        SettingsItem(
            title = { Text(stringResource(R.string.island_glow_tint)) },
            highlightKey = "Island glow tint",
            searchText = stringResource(R.string.island_glow_tint),
            description = {
                LabSelect(
                    options = IslandGlowTint.entries.map {
                        when (it) {
                            IslandGlowTint.COVER -> stringResource(R.string.island_glow_tint_cover)
                            IslandGlowTint.ACCENT -> stringResource(R.string.island_glow_tint_accent)
                            IslandGlowTint.WHITE -> stringResource(R.string.island_glow_tint_white)
                        }
                    },
                    selectedIndex = cfg.glowTint.ordinal,
                    onSelect = { index -> update { it.copy(glowTint = IslandGlowTint.entries[index]) } },
                    contentDescription = stringResource(R.string.island_glow_tint),
                    modifier = Modifier.padding(top = 8.dp),
                )
            },
            icon = painterResource(R.drawable.sparks),
            iconShape = CircleShape,
            isSubOption = true,
            isVisible = cfg.glow,
        ),
        SettingsItem(
            title = { Text(stringResource(R.string.island_eq_style)) },
            highlightKey = "Island equalizer style",
            searchText = stringResource(R.string.island_eq_style),
            description = {
                LabSelect(
                    options = IslandEqStyle.entries.map {
                        when (it) {
                            IslandEqStyle.BARS -> stringResource(R.string.island_eq_bars)
                            IslandEqStyle.DOTS -> stringResource(R.string.island_eq_dots)
                            IslandEqStyle.WAVE -> stringResource(R.string.island_eq_wave)
                        }
                    },
                    selectedIndex = cfg.eqStyle.ordinal,
                    onSelect = { index -> update { it.copy(eqStyle = IslandEqStyle.entries[index]) } },
                    contentDescription = stringResource(R.string.island_eq_style),
                    modifier = Modifier.padding(top = 8.dp),
                )
            },
            icon = painterResource(R.drawable.graphic_eq),
            iconShape = CircleShape,
            isSubOption = true,
            isVisible = cfg.content == IslandContent.EQ || cfg.content == IslandContent.COVER_EQ,
        ),
    )
}

// how sharp youtube videos play, on the cover and in the full video mode
@Composable
private fun videoQualityItem(): SettingsItem {
    val (quality, onQuality) = rememberEnumPreference(VideoQualityKey, defaultValue = VideoQuality.AUTO)
    val overlay = LocalZoomOutOverlayState.current
    val title = stringResource(R.string.video_quality)
    return SettingsItem(
        title = { Text(title) },
        highlightKey = "Video quality",
        descriptionText = videoQualityName(quality),
        detail = stringResource(R.string.video_quality_settings_desc),
        searchText = title,
        icon = rememberVectorPainter(Icons.Rounded.HighQuality),
        iconShape = CircleShape,
        onClick = { overlay.showVideoQualitySheet(selected = quality, onSelect = onQuality) },
    )
}

@Composable
private fun canvasItems(navController: NavController): List<SettingsItem> {
    val (canvasEnabled, onCanvasEnabledChange) = rememberPreference(CanvasThumbnailAnimationKey, defaultValue = true)
    val (canvasWifiOnly, onCanvasWifiOnlyChange) = rememberPreference(CanvasWifiOnlyKey, defaultValue = true)
    val (canvasBest, onCanvasBestChange) = rememberPreference(CanvasBestQualityKey, defaultValue = true)
    val (keepCanvases, onKeepCanvasesChange) = rememberPreference(KeepCanvasesKey, defaultValue = true)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val (canvasOrder, onCanvasOrderChange) = rememberEnumPreference(CanvasOrderKey, defaultValue = CanvasOrder.APPLE_TIDAL_SPOTIFY)
    val (spotifyCanvas) = rememberPreference(SpotifyCanvasKey, defaultValue = false)
    val canvasSourceNames = mapOf(
        CanvasSource.APPLE_MUSIC to stringResource(R.string.canvas_source_apple),
        CanvasSource.TIDAL to stringResource(R.string.canvas_source_tidal),
        CanvasSource.SPOTIFY to stringResource(R.string.canvas_source_spotify),
    )
    return listOf(
        switchItem(
            key = "Enable animated canvas",
            title = stringResource(R.string.appearance_canvas),
            description = stringResource(R.string.appearance_canvas_desc),
            icon = painterResource(R.drawable.sparks),
            checked = canvasEnabled,
            onCheckedChange = onCanvasEnabledChange,
        ),
        SettingsItem(
            title = { Text(stringResource(R.string.canvas_order)) },
            highlightKey = "Canvas order",
            searchText = stringResource(R.string.canvas_order),
            description = {
                LabSelect(
                    options = CanvasOrder.entries.map { order -> order.sources.joinToString(" → ") { canvasSourceNames.getValue(it) } },
                    selectedIndex = canvasOrder.ordinal,
                    onSelect = { onCanvasOrderChange(CanvasOrder.entries[it]) },
                    contentDescription = stringResource(R.string.canvas_order),
                    modifier = Modifier.padding(top = 8.dp),
                )
            },
            icon = painterResource(R.drawable.sparks),
            iconShape = CircleShape,
            isVisible = canvasEnabled,
            isSubOption = true,
        ),
        linkItem(
            key = "Spotify canvas",
            title = stringResource(R.string.spotify_canvas),
            description = stringResource(if (spotifyCanvas) R.string.spotify_canvas_row_on else R.string.spotify_canvas_row_off),
            icon = painterResource(R.drawable.sparks),
            onClick = { navController.navigate(SpotifyRoute) },
            visible = canvasEnabled,
            isSubOption = true,
        ),
        switchItem(
            key = "Canvas on Wi-Fi only",
            title = stringResource(R.string.appearance_canvas_wifi),
            description = stringResource(R.string.appearance_canvas_wifi_desc),
            icon = painterResource(R.drawable.wifi_proxy),
            checked = canvasWifiOnly,
            onCheckedChange = onCanvasWifiOnlyChange,
            subOptionOf = canvasEnabled,
        ),
        switchItem(
            key = "Sharpest animated covers",
            title = stringResource(R.string.canvas_best_quality),
            description = stringResource(R.string.canvas_best_quality_desc),
            icon = rememberVectorPainter(Icons.Rounded.HighQuality),
            checked = canvasBest,
            onCheckedChange = onCanvasBestChange,
            subOptionOf = canvasEnabled,
        ),
        switchItem(
            key = "Keep animated covers",
            title = stringResource(R.string.canvas_keep),
            description = stringResource(R.string.canvas_keep_desc),
            icon = painterResource(R.drawable.cached),
            checked = keepCanvases,
            onCheckedChange = { on ->
                onKeepCanvasesChange(on)
                // off frees the space at once instead of leaving the old covers behind
                if (!on) scope.launch { forgetKeptCanvases(context) }
            },
            subOptionOf = canvasEnabled,
        ),
    )
}

// how the player looks lives in customize, these take people to the right card there
@Composable
private fun relatedItems(navController: NavController): List<SettingsItem> {
    val openCustomise = { key: String ->
        SettingsHighlight.pending = key
        navController.navigate("customisation_settings")
    }
    return listOf(
        linkItem(
            key = "Lyrics animation style",
            title = stringResource(R.string.appearance_lyrics_animation),
            description = stringResource(R.string.settings_lyrics_animation_link_desc),
            icon = painterResource(R.drawable.lyrics),
            onClick = { openCustomise("Lyrics animation") },
        ),
        linkItem(
            key = "Hide Top Bar status bar player",
            title = stringResource(R.string.settings_hide_top_bar),
            description = stringResource(R.string.settings_hide_top_bar_desc),
            icon = painterResource(R.drawable.tune),
            onClick = { openCustomise(TopBarHighlightKey) },
        ),
        linkItem(
            key = "Hide Bottom Bar navigation bar player",
            title = stringResource(R.string.settings_hide_bottom_bar),
            description = stringResource(R.string.settings_hide_bottom_bar_desc),
            icon = painterResource(R.drawable.tune),
            onClick = { openCustomise(BottomBarHighlightKey) },
        ),
    )
}
