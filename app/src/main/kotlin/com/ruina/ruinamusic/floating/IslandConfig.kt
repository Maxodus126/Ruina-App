// IslandConfig.kt
// Ruina Dynamic Island — a configurable camera-punch-hole overlay pill.
// Concept adapted from Auvalys (GPL-3.0, https://github.com/zouvaa040/Auvalys)
// and built on Ruina's existing PillWindow floating-pill infrastructure.

package com.ruina.ruinamusic.floating

import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color

/** The content shown inside the island pill/card. */
enum class IslandContent { COVER, EQ, LYRICS, TITLE }

/** The pill style. */
enum class IslandStyle { CLASSIC, GLASS, NEON, LIQUID }

/** The pill size multiplier. */
enum class IslandSize(val scale: Float) {
    SMALL(0.85f), NORMAL(1f), LARGE(1.15f)
}

/** The expanded-card layout. */
enum class IslandCardLayout { CARD, ROW }

/** One-tap looks, each a bundle of style, roundness and glow. */
enum class IslandPreset {
    IPHONE, GLASS, LIQUID, MINIMAL, NEON, COLORFUL
}

/** Whether the island sits attached under the camera hole or floats freely. */
enum class IslandPosition { ATTACHED, FLOATING }

/** Runtime state for the Ruina Dynamic Island. */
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
    val showLyricLine: Boolean = true,
    // a one-tap look; Custom means the style/roundness/glow below are used as-is
    val preset: IslandPreset? = null,
    // a soft halo behind the pill, in the cover's colour
    val glow: Boolean = true,
    val glowIntensity: Float = 0.55f,
    // content
    val content: IslandContent = IslandContent.COVER,
    val showProgress: Boolean = true,
    val showButtons: Boolean = true,
    // colors
    val accent: Color = Color.Unspecified,
    val textColor: Color = Color.Unspecified,
    // geometry
    val width: Float = 200f,
    val height: Float = 44f,
    val cardWidth: Float = 320f,
    // auto hide
    val autoCollapse: Int = 0, // seconds, 0 = never
) {
    companion object {
        val Default = IslandConfig()
    }
}
