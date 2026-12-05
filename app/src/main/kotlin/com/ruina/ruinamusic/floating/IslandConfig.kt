// IslandConfig.kt
// Ruina Dynamic Island — a configurable camera-punch-hole overlay pill.
// Concept adapted from Auvalys (GPL-3.0, https://github.com/zouvaa040/Auvalys)
// and built on Ruina's existing PillWindow floating-pill infrastructure.

package com.ruina.ruinamusic.floating

import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/** The content shown inside the island pill/card. */
enum class IslandContent { COVER, EQ, LYRICS, TITLE, COVER_EQ, COVER_TITLE, COVER_LYRIC }

/** The pill style (mirrors Auvalys's IslandStyle). */
enum class IslandStyle { CLASSIC, GLASS, NEON, LIQUID, COVER, LIGHT, CUSTOM }

/** Where the halo glow takes its colour from. */
enum class IslandGlowTint { COVER, ACCENT, WHITE }

/** The equaliser's look. */
enum class IslandEqStyle { BARS, DOTS, WAVE }

/** The equaliser colour. */
enum class IslandEqTint { COVER, WHITE }

/** Expanded-card layout. */
enum class IslandCardLayout { CARD, ROW }

/** Transport button style. */
enum class IslandButtonStyle { FILLED, OUTLINE }

/** What a tap on the pill does. */
enum class IslandTapAction { EXPAND, OPEN_APP, PLAY_PAUSE }

/** What a long-press on the pill does. */
enum class IslandLongPressAction { DRAG, HIDE }

/** The pill size multiplier. */
enum class IslandSize(val scale: Float) {
    SMALL(0.85f), NORMAL(1f), LARGE(1.15f)
}

/** One-tap looks, each a bundle of style, roundness and glow. */
enum class IslandPreset {
    IPHONE, GLASS, LIQUID, MINIMAL, NEON, COLORFUL
}

/** Whether the island sits attached under the camera hole or floats freely. */
enum class IslandPosition { ATTACHED, FLOATING }

/** Runtime state for the Ruina Dynamic Island. Mirrors Auvalys's configuration surface. */
@Stable
data class IslandConfig(
    // presence
    val enabled: Boolean = false,
    // behavior
    val position: IslandPosition = IslandPosition.ATTACHED,
    val size: IslandSize = IslandSize.NORMAL,
    val attached: Boolean = true,
    val rising: Float = 0.5f,
    // look
    val style: IslandStyle = IslandStyle.GLASS,
    val roundness: Float = 60f,
    val opacity: Float = 100f,
    val coverBlur: Float = 60f,
    val shine: Float = 70f,
    val customTop: Color = Color(0xFF2A3042),
    val customBottom: Color = Color(0xFF0B0D13),
    // a one-tap look; Custom means the style/roundness/glow below are used as-is
    val preset: IslandPreset? = null,
    // a soft halo behind the pill, in the cover's colour
    val glow: Boolean = true,
    val glowIntensity: Float = 0.6f,
    val glowTint: IslandGlowTint = IslandGlowTint.COVER,
    val borderWidth: Float = -1f, // -1 = auto, 0 = none
    val borderColor: Color = Color.Unspecified,
    val shape: CoverShape = CoverShape.ROUNDED,
    val spin: Boolean = false,
    val showLyricLine: Boolean = true,
    // content
    val content: IslandContent = IslandContent.COVER_EQ,
    val eqStyle: IslandEqStyle = IslandEqStyle.BARS,
    val eqTint: IslandEqTint = IslandEqTint.COVER,
    val showProgress: Boolean = true,
    val showButtons: Boolean = true,
    val showArtist: Boolean = true,
    val showLyrics: Boolean = true,
    val buttonStyle: IslandButtonStyle = IslandButtonStyle.FILLED,
    val layout: IslandCardLayout = IslandCardLayout.CARD,
    val cardRoundness: Float = 100f,
    val coverSize: Float = 100f,
    val textSize: Float = 100f,
    // colors
    val accent: Color = Color.Unspecified,
    val textColor: Color = Color.Unspecified,
    // geometry
    val width: Float = 190f,
    val height: Float = 38f,
    val cardWidth: Float = 360f,
    // gestures
    val tapAction: IslandTapAction = IslandTapAction.EXPAND,
    val longPressAction: IslandLongPressAction = IslandLongPressAction.DRAG,
    val haptics: Boolean = true,
    // auto hide
    val autoClose: Float = 4f, // seconds
    val autoCollapse: Int = 0, // seconds, 0 = never
) {
    companion object {
        val Default = IslandConfig()
    }
}

/** The cover's shape in the pill/card. */
enum class CoverShape { ROUNDED, CIRCLE }

/** Resolved colours for one style + cover (mirrors Auvalys's IslandColors). */
@Stable
data class IslandColors(
    val top: Color,
    val middle: Color,
    val bottom: Color,
    val text: Color,
    val accent: Color,
    val border: Color,
    val borderDp: Float,
    val glow: Color,
    val eq: Color,
    val light: Boolean,
) {
    companion object {
        private val NO_COVER_ACCENT = Color(0xFF9DB4FF)

        internal fun luminance(c: Color): Float {
            val r = c.red
            val g = c.green
            val b = c.blue
            return 0.2126f * r + 0.7152f * g + 0.0722f * b
        }

        private fun darken(c: Color, by: Float): Color = lerp(c, Color.Black, by)
        private fun withAlpha(c: Color, a: Float): Color = c.copy(alpha = a)

        internal fun coverAccent(p: CoverPalette?): Color {
            if (p == null) return NO_COVER_ACCENT
            val c = p.lightVibrant ?: p.vibrant ?: p.dominant
            return if (luminance(c) < 0.35f) lerp(c, Color.White, 0.45f) else c
        }

        fun appAccent(fallback: Color): Color = fallback

        internal fun resolve(
            style: IslandStyle,
            accent: Color,
            palette: CoverPalette?,
            appAccent: Color,
            textOverride: Color = Color.Unspecified,
            borderOverride: Color = Color.Unspecified,
            glowOverride: Color = Color.Unspecified,
            glowTint: IslandGlowTint = IslandGlowTint.COVER,
            borderWidth: Float = -1f,
            eqTint: IslandEqTint = IslandEqTint.COVER,
            customTop: Color = Color(0xFF2A3042),
            customBottom: Color = Color(0xFF0B0D13),
        ): IslandColors {
            val a = if (accent != Color.Unspecified) accent else coverAccent(palette)
            val (top, middle, bottom, text0, light) =
                when (style) {
                    IslandStyle.CLASSIC -> Four(Color.Black, Color.Black, Color.Black, Color.White, false)
                    IslandStyle.GLASS -> Four(withAlpha(Color(0xFF383A43), 0.9f), withAlpha(Color(0xFF1B1C22), 0.85f), withAlpha(Color(0xFF0F1014), 0.89f), Color.White, false)
                    IslandStyle.NEON -> Four(Color(0xFF1A0F2E), Color(0xFF120A20), Color(0xFF0D0718), Color.White, false)
                    IslandStyle.COVER -> {
                        val t = if (palette == null) Color(0xFF2E3040) else darken(palette.muted, 0.38f)
                        val b = if (palette == null) Color(0xFF15161D) else darken(palette.dark, 0.62f)
                        val mid = lerp(t, b, 0.5f)
                        val lightMid = luminance(mid) > 0.45f
                        Four(t, mid, b, if (lightMid) Color(0xFF111114) else Color.White, lightMid)
                    }
                    IslandStyle.LIGHT -> Four(Color.White, lerp(Color.White, Color(0xFFF0F1F4), 0.5f), Color(0xFFF0F1F4), Color(0xFF121216), true)
                    IslandStyle.LIQUID -> Four(Color(0xFF59607A), Color(0xFF3F4458), Color(0xFF2E3242), Color.White, false)
                    IslandStyle.CUSTOM -> {
                        val mid = lerp(customTop, customBottom, 0.5f)
                        val l = luminance(mid) > 0.45f
                        Four(customTop, mid, customBottom, if (l) Color(0xFF111114) else Color.White, l)
                    }
                }
            val text = if (textOverride != Color.Unspecified) textOverride else text0
            val borderDp = if (borderWidth < 0f) {
                when (style) {
                    IslandStyle.GLASS -> 0.8f
                    IslandStyle.LIQUID -> 0.9f
                    else -> 0.6f
                }
            } else borderWidth
            val autoBorder = when (style) {
                IslandStyle.LIGHT -> withAlpha(Color.Black, 0.08f)
                IslandStyle.CLASSIC -> withAlpha(Color.White, 0.09f)
                else -> withAlpha(if (light) Color.Black else Color.White, if (light) 0.1f else 0.14f)
            }
            val border = if (borderOverride != Color.Unspecified) borderOverride else autoBorder
            val glow =
                when {
                    glowOverride != Color.Unspecified -> glowOverride
                    glowTint == IslandGlowTint.COVER -> if (palette == null) withAlpha(Color.White, 0.35f) else coverAccent(palette)
                    glowTint == IslandGlowTint.ACCENT -> appAccent
                    else -> Color.White
                }
            val eq = when (eqTint) {
                IslandEqTint.COVER -> a
                IslandEqTint.WHITE -> text
            }
            return IslandColors(top, middle, bottom, text, a, border, borderDp, glow, eq, light)
        }
    }
}

private data class Four(val a: Color, val b: Color, val c: Color, val d: Color, val e: Boolean)

/**
 * Applies a one-tap preset, mirroring Auvalys's 18.9 presets: each resets the colour/glass
 * options to their defaults, then sets its own bundle. All non-look settings (content, size,
 * position, gestures) are left untouched.
 */
fun presetConfig(p: IslandPreset, base: IslandConfig): IslandConfig {
    val d = IslandConfig()
    val reset =
        base.copy(
            style = d.style, opacity = d.opacity, glow = d.glow, glowIntensity = d.glowIntensity, glowTint = d.glowTint,
            eqTint = d.eqTint, eqStyle = d.eqStyle, customTop = d.customTop, customBottom = d.customBottom,
            textColor = d.textColor, accent = d.accent, borderWidth = d.borderWidth, borderColor = d.borderColor,
            coverBlur = d.coverBlur, shine = d.shine,
        )
    return when (p) {
        IslandPreset.IPHONE -> reset
        IslandPreset.GLASS -> reset.copy(style = IslandStyle.GLASS, glowIntensity = 0.35f, glowTint = IslandGlowTint.WHITE, eqTint = IslandEqTint.WHITE, opacity = 96f)
        IslandPreset.COLORFUL -> reset.copy(style = IslandStyle.COVER, glowIntensity = 1f, glowTint = IslandGlowTint.COVER, eqTint = IslandEqTint.WHITE, eqStyle = IslandEqStyle.WAVE)
        IslandPreset.MINIMAL -> reset.copy(glow = false)
        IslandPreset.LIQUID -> reset.copy(style = IslandStyle.LIQUID, glow = false, glowIntensity = 0.45f, glowTint = IslandGlowTint.COVER, eqTint = IslandEqTint.WHITE, coverBlur = 70f, shine = 85f)
        IslandPreset.NEON ->
            reset.copy(
                style = IslandStyle.CUSTOM, customTop = Color(0xFF0A0F1C), customBottom = Color(0xFF05070D), accent = Color(0xFF22E6FF),
                borderWidth = 1f, borderColor = Color(0xFF22E6FF), glowIntensity = 0.8f, glowTint = IslandGlowTint.WHITE, eqStyle = IslandEqStyle.WAVE, shine = 40f,
            )
    }
}
