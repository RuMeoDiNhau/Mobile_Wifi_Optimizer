package com.mobilelegend.wlo.regression

import com.mobilelegend.wlo.data.sensor.coordinateCacheKey
import com.mobilelegend.wlo.data.sensor.formatCoordinatePair
import com.mobilelegend.wlo.data.sensor.formatResolvedAddress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReverseGeocoderFormatTest {

    @Test
    fun formatsVietnameseStreetDistrictAndCityWithoutDuplicates() {
        val formatted = formatResolvedAddress(
            subThoroughfare = "268",
            thoroughfare = "Lý Thường Kiệt",
            subLocality = "Phường 14",
            subAdminArea = "Quận 10",
            locality = "Quận 10",
            adminArea = "Thành phố Hồ Chí Minh"
        )
        assertEquals("268 Lý Thường Kiệt, Phường 14, Quận 10", formatted)
    }

    @Test
    fun fallsBackGracefullyWhenStreetMissing() {
        val formatted = formatResolvedAddress(
            subThoroughfare = null,
            thoroughfare = null,
            subLocality = "Đông Hòa",
            subAdminArea = "Dĩ An",
            locality = null,
            adminArea = "Bình Dương"
        )
        assertEquals("Đông Hòa, Dĩ An, Bình Dương", formatted)
    }

    @Test
    fun returnsNullWhenAllAddressFieldsBlank() {
        val formatted = formatResolvedAddress(" ", "", null, null, null, "")
        assertNull(formatted)
    }

    @Test
    fun cacheKeyBucketsNearbyCoordinatesWithinRoughlyHundredMeters() {
        val k1 = coordinateCacheKey(10.77211, 106.65789)
        val k2 = coordinateCacheKey(10.77242, 106.65761)
        assertEquals(k1, k2)
    }

    @Test
    fun formatsFallbackCoordinatesWithFixedUsDecimal() {
        assertEquals("10.7721, 106.6579", formatCoordinatePair(10.7721095, 106.6578910))
    }
}
