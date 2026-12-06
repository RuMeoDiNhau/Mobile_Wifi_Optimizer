package com.mobilelegend.wlo.regression

import com.mobilelegend.wlo.presentation.map.clampAccuracyRadiusMeters
import com.mobilelegend.wlo.presentation.map.shouldReleaseFollowOnScroll
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MapVisualConfigTest {

    @Test
    fun returnsNullForInvalidOrMissingAccuracy() {
        assertNull(clampAccuracyRadiusMeters(null))
        assertNull(clampAccuracyRadiusMeters(0f))
        assertNull(clampAccuracyRadiusMeters(-12f))
        assertNull(clampAccuracyRadiusMeters(Float.NaN))
        assertNull(clampAccuracyRadiusMeters(Float.POSITIVE_INFINITY))
    }

    @Test
    fun clampsAccuracyRadiusIntoVisualRange() {
        assertEquals(5.0, clampAccuracyRadiusMeters(1.5f)!!, 0.001)
        assertEquals(18.0, clampAccuracyRadiusMeters(18f)!!, 0.001)
        assertEquals(250.0, clampAccuracyRadiusMeters(900f)!!, 0.001)
    }

    @Test
    fun ignoresProgrammaticScrollDuringAnimationWindow() {
        assertFalse(shouldReleaseFollowOnScroll(nowMs = 1_200L, ignoreUntilMs = 1_700L, dx = 12, dy = -4))
        assertFalse(shouldReleaseFollowOnScroll(nowMs = 2_000L, ignoreUntilMs = 1_700L, dx = 0, dy = 0))
        assertTrue(shouldReleaseFollowOnScroll(nowMs = 1_700L, ignoreUntilMs = 1_700L, dx = 10, dy = 0))
    }
}
