package com.mobilelegend.wlo.regression

import com.mobilelegend.wlo.presentation.map.clampAccuracyRadiusMeters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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
}
