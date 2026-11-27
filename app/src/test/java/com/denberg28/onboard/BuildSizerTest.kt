package com.denberg28.onboard

import com.denberg28.onboard.domain.AirframeConfig
import com.denberg28.onboard.domain.BuildSizer
import com.denberg28.onboard.domain.BuildSizingVerdict
import com.denberg28.onboard.domain.CaapComplianceStatus
import com.denberg28.onboard.domain.MissionProfile
import com.denberg28.onboard.domain.OperationIntent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Tests — MTOW, TWR, hover thrust %, payload headroom, and CAAP PCAR Part 11 classification
class BuildSizerTest {

    @Test
    fun recreational5InchQuad_isOptimalAndWithinCaap7KgSmallRpaLimit() {
        val result = BuildSizer.evaluate(
            airframe = AirframeConfig.QUAD,
            mission = MissionProfile.FPV_FREESTYLE,
            operation = OperationIntent.RECREATIONAL,
            airframeGrams = 400,
            batteryGrams = 220,
            payloadGrams = 130,
            maxThrustPerMotorGrams = 1200
        )
        assertNotNull(result)
        result!!
        assertEquals(750, result.mtowGrams)
        assertEquals(0.75, result.mtowKg, 0.001)
        assertEquals(4800, result.totalMaxThrustGrams)
        assertEquals(6.4, result.thrustToWeightRatio, 0.01)
        assertEquals(16, result.hoverThrustPercent)
        assertEquals(BuildSizingVerdict.OPTIMAL, result.verdict)
        assertEquals(CaapComplianceStatus.SMALL_RECREATIONAL, result.caapStatus)
        assertEquals(6250, result.caapHeadroomGrams)
    }

    @Test
    fun commercialSub250gDrone_stillRequiresCaapCommercialCertification() {
        val result = BuildSizer.evaluate(
            airframe = AirframeConfig.QUAD,
            mission = MissionProfile.GPS_CINEMA,
            operation = OperationIntent.COMMERCIAL,
            airframeGrams = 140,
            batteryGrams = 80,
            payloadGrams = 20,
            maxThrustPerMotorGrams = 200
        )
        assertNotNull(result)
        result!!
        assertEquals(240, result.mtowGrams)
        assertEquals(CaapComplianceStatus.COMMERCIAL_REQUIRED, result.caapStatus)
        assertNull(result.caapHeadroomGrams)
    }

    @Test
    fun recreationalOver7KgHex_flagsCaapLargeRpaAndNegativeHeadroom() {
        val result = BuildSizer.evaluate(
            airframe = AirframeConfig.HEX,
            mission = MissionProfile.HEAVY_AUTONOMOUS,
            operation = OperationIntent.RECREATIONAL,
            airframeGrams = 3200,
            batteryGrams = 2400,
            payloadGrams = 1800,
            maxThrustPerMotorGrams = 3000
        )
        assertNotNull(result)
        result!!
        assertEquals(7400, result.mtowGrams)
        assertEquals(CaapComplianceStatus.LARGE_RPA_REQUIRED, result.caapStatus)
        assertEquals(-400, result.caapHeadroomGrams)
        assertEquals(BuildSizingVerdict.OPTIMAL, result.verdict)
    }

    @Test
    fun underpoweredBuild_flagsUnsafeWhenTwrBelow2() {
        val result = BuildSizer.evaluate(
            airframe = AirframeConfig.QUAD,
            mission = MissionProfile.HEAVY_AUTONOMOUS,
            operation = OperationIntent.RECREATIONAL,
            airframeGrams = 1000,
            batteryGrams = 800,
            payloadGrams = 600,
            maxThrustPerMotorGrams = 1000
        )
        assertNotNull(result)
        result!!
        assertTrue(result.thrustToWeightRatio < BuildSizer.MIN_SAFE_TWR)
        assertEquals(BuildSizingVerdict.UNDERPOWERED, result.verdict)
        assertTrue(result.hoverThrustPercent > 50)
    }

    @Test
    fun invalidWeightOrThrustBounds_returnNullSafely() {
        assertNull(
            BuildSizer.evaluate(
                AirframeConfig.QUAD,
                MissionProfile.GPS_CINEMA,
                OperationIntent.RECREATIONAL,
                airframeGrams = 0,
                batteryGrams = 200,
                payloadGrams = 0,
                maxThrustPerMotorGrams = 1000
            )
        )
        assertNull(
            BuildSizer.evaluate(
                AirframeConfig.QUAD,
                MissionProfile.GPS_CINEMA,
                OperationIntent.RECREATIONAL,
                airframeGrams = 400,
                batteryGrams = 200,
                payloadGrams = -10,
                maxThrustPerMotorGrams = 1000
            )
        )
    }
}
