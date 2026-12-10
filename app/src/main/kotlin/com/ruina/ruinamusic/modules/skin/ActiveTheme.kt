// a look theme with the module's settings as they are now, and the theme's shaders once they compiled (android 13+)

package com.ruina.ruinamusic.modules.skin

import androidx.compose.runtime.Immutable

@Immutable
class ActiveTheme(
    val theme: SkinTheme,
    val values: Map<String, String>,
) {
    val square: Boolean get() = theme.corners == ThemeCorners.Square
    val flickerPress: Boolean get() = theme.press == ThemePress.Flicker && theme.pressWhen?.holdsFor(values) != false
    val flickerMotion: Boolean get() = (theme.motion == ThemeMotion.Flicker || theme.motion == ThemeMotion.Glitch) && theme.motionWhen?.holdsFor(values) != false
    val glitchMotion: Boolean get() = theme.motion == ThemeMotion.Glitch && theme.motionWhen?.holdsFor(values) != false
    val motionFps: Int get() = theme.motionFps
    val hideTopBar: Boolean get() = theme.topBar == ThemeTopBar.Hidden && theme.topBarWhen?.holdsFor(values) != false
    val noBlur: Boolean get() = !theme.blur && theme.blurWhen?.holdsFor(values) != false
    val noCoverTint: Boolean get() = !theme.coverTint
    val terminalLyrics: Boolean get() = theme.lyrics == ThemeLyrics.Terminal && theme.lyricsWhen?.holdsFor(values) != false
    val treeQueue: Boolean get() = theme.queue == ThemeQueue.Tree && theme.queueWhen?.holdsFor(values) != false
    val detailLayout: ThemeDetailLayout get() = if (theme.detailLayoutWhen?.holdsFor(values) != false) theme.detailLayout else ThemeDetailLayout.Ruina
    val outlinedDropdown: Boolean get() = (theme.dropdown == ThemeDropdown.Outlined && theme.dropdownWhen?.holdsFor(values) != false) || theme.outline.value > 0f
    val startup: ThemeStartup? get() = theme.startup?.takeIf { it.condition?.holdsFor(values) != false }

    /** one of the theme's colours as the module's settings have it now, null for one it leaves to ruina */
    fun color(pick: ThemeColors.() -> SkinColor?): androidx.compose.ui.graphics.Color? {
        val c = theme.colors.pick() ?: return null
        return resolveColor(c)
    }

    private fun resolveColor(c: SkinColor): androidx.compose.ui.graphics.Color? = when (c) {
        is SkinColor.Fixed -> c.color
        is SkinColor.Setting -> {
            val raw = values[c.key]
            if (raw.isNullOrBlank()) resolveColor(c.fallback)
            else skinColor(raw)?.let { resolveColor(it) } ?: resolveColor(c.fallback)
        }
        // named slots (ink, chip, cover, ...) are left to ruina's own scheme
        else -> null
    }
}
