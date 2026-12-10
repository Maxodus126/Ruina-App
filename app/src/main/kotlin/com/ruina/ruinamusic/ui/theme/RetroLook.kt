// RetroLook.kt

package com.ruina.ruinamusic.ui.theme

import androidx.compose.animation.core.Easing
import kotlin.math.floor

/**
 * The "Retro CRT" look: a switchable appearance that makes transitions and surfaces behave like an
 * old tube display. Everything here is a pure function of the normalized transition progress `t`
 * (0 = hidden, 1 = settled), so it is unit-testable and never touches state.
 */
object RetroLook {

    /** the low-fps step count used by [stepProgress]; 4..30 like a dying CRT */
    const val MotionFps = 12

    /** broken-tube flicker pattern (alpha over a fade), hard-stepped */
    private val FlickerSteps = floatArrayOf(0f, 0.92f, 0.08f, 1f, 0.22f, 0.96f, 0.45f, 1f)

    /** horizontal sync tear offsets in dp during a glitch cut; ends cleanly at 0 */
    private val GlitchJitterDp = floatArrayOf(-12f, 9f, -6f, 14f, -4f, 5f, -2f, 0f)

    /** slight vertical raster instability during a glitch cut; ends cleanly at 1 */
    private val GlitchScaleYSteps = floatArrayOf(0.94f, 1.03f, 0.97f, 1.02f, 0.99f, 1.01f, 1f, 1f)

    /** quantizes normalized progress into discrete low-fps steps so a transition chops like an old display */
    fun stepProgress(t: Float, durationMs: Int = 320, fps: Int = MotionFps): Float {
        val clamped = t.coerceIn(0f, 1f)
        if (clamped <= 0f) return 0f
        if (clamped >= 1f) return 1f
        val steps = ((durationMs / 1000f) * fps.coerceIn(4, 30)).toInt().coerceAtLeast(3)
        return floor(clamped * steps) / steps.toFloat()
    }

    /** the flicker at [t] from 0 to 1, hard-stepped at low fps with broken-tube dropouts */
    fun flickerOf(t: Float): Float {
        val clamped = t.coerceIn(0f, 1f)
        if (clamped <= 0f) return 0f
        if (clamped >= 1f) return 1f
        val idx = (clamped * FlickerSteps.size).toInt().coerceIn(0, FlickerSteps.lastIndex)
        return FlickerSteps[idx]
    }

    /** horizontal glitch tear in dp at progress [t] (0 when hidden, 0 when settled) */
    fun glitchJitterDp(t: Float): Float {
        val clamped = t.coerceIn(0f, 1f)
        if (clamped <= 0f || clamped >= 0.96f) return 0f
        val idx = (clamped * GlitchJitterDp.size).toInt().coerceIn(0, GlitchJitterDp.lastIndex)
        return GlitchJitterDp[idx]
    }

    /** vertical raster glitch scale at progress [t] (1 when hidden, 1 when settled) */
    fun glitchScaleY(t: Float): Float {
        val clamped = t.coerceIn(0f, 1f)
        if (clamped <= 0f || clamped >= 0.96f) return 1f
        val idx = (clamped * GlitchScaleYSteps.size).toInt().coerceIn(0, GlitchScaleYSteps.lastIndex)
        return GlitchScaleYSteps[idx]
    }

    /** an easing that steps a 0..1 animation in low-fps flicker, ready for Compose transitions */
    val FlickerEasing: Easing = Easing { t ->
        flickerOf(stepProgress(t, durationMs = 340))
    }
}
