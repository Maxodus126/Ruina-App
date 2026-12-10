package com.ruina.ruinamusic.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RetroLookTest {

    @Test
    fun stepProgress_endpoints() {
        assertEquals(0f, RetroLook.stepProgress(0f))
        assertEquals(1f, RetroLook.stepProgress(1f))
        assertEquals(1f, RetroLook.stepProgress(2f))
        assertEquals(0f, RetroLook.stepProgress(-1f))
    }

    @Test
    fun stepProgress_boundedAndNonDecreasing() {
        var prev = 0f
        for (i in 0..100) {
            val t = i / 100f
            val s = RetroLook.stepProgress(t)
            assertTrue("step=$s not in [0,1] at t=$t", s in 0f..1f)
            assertTrue("step went down at t=$t ($prev -> $s)", s >= prev)
            prev = s
        }
    }

    @Test
    fun flickerOf_endpointsAndRange() {
        assertEquals(0f, RetroLook.flickerOf(0f))
        assertEquals(1f, RetroLook.flickerOf(1f))
        for (i in 0..100) {
            val t = i / 100f
            val f = RetroLook.flickerOf(t)
            assertTrue("flicker=$f out of range at t=$t", f in 0f..1f)
        }
    }

    @Test
    fun glitchJitter_endsCleanAndBounded() {
        assertEquals(0f, RetroLook.glitchJitterDp(0f))
        assertEquals(0f, RetroLook.glitchJitterDp(1f))
        for (i in 0..100) {
            val t = i / 100f
            val j = RetroLook.glitchJitterDp(t)
            assertTrue("jitter=$j out of range at t=$t", kotlin.math.abs(j) <= 20f)
        }
    }

    @Test
    fun glitchScaleY_endsAtOneAndPositive() {
        assertEquals(1f, RetroLook.glitchScaleY(0f))
        assertEquals(1f, RetroLook.glitchScaleY(1f))
        for (i in 0..100) {
            val t = i / 100f
            val s = RetroLook.glitchScaleY(t)
            assertTrue("scale=$s not positive at t=$t", s > 0f)
        }
    }
}
