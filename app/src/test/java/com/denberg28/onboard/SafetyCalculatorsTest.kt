package com.denberg28.onboard

import com.denberg28.onboard.domain.BatteryChemistry
import com.denberg28.onboard.domain.PowerHeadroomStatus
import com.denberg28.onboard.domain.SafetyCalculators
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

// Tests — Authoritative battery voltage tables and conservative power budget estimation
class SafetyCalculatorsTest {

    @Test
    fun lipo6sVoltages_matchStandardSafetyThresholds() {
        val ref = SafetyCalculators.calculatePackVoltages(BatteryChemistry.LIPO, 6)
        assertNotNull(ref)
        ref!!
        assertEquals(25.20, ref.fullChargeV, 0.001)
        assertEquals(23.10, ref.storageV, 0.001)
        assertEquals(22.20, ref.nominalV, 0.001)
        assertEquals(21.00, ref.landNowV, 0.001)
        assertEquals(18.00, ref.damageFloorV, 0.001)
    }

    @Test
    fun outOfBoundsCellCounts_returnNullSafely() {
        assertNull(SafetyCalculators.calculatePackVoltages(BatteryChemistry.LIPO, 0))
        assertNull(SafetyCalculators.calculatePackVoltages(BatteryChemistry.LIPO, 7))
        assertNull(SafetyCalculators.calculatePackVoltages(BatteryChemistry.LI_ION, -2))
    }

    @Test
    fun powerBudgetCalculator_applies80PercentDeratingAndClassifiesOverload() {
        // 1300 mAh, 100C -> theoretical 130A, 80%-derated safe continuous = 104A
        val safe = SafetyCalculators.calculatePowerBudget(1300, 100, 35.0)
        assertNotNull(safe)
        safe!!
        assertEquals(130.0, safe.theoreticalMaxAmps, 0.1)
        assertEquals(104.0, safe.safeContinuousAmps, 0.1)
        assertEquals(PowerHeadroomStatus.SAFE, safe.status)

        // Draw exceeding 104A must flag OVERLOAD
        val overload = SafetyCalculators.calculatePowerBudget(1300, 100, 115.0)
        assertNotNull(overload)
        assertEquals(PowerHeadroomStatus.OVERLOAD, overload!!.status)

        // Invalid inputs rejected cleanly
        assertNull(SafetyCalculators.calculatePowerBudget(0, 50, 20.0))
        assertNull(SafetyCalculators.calculatePowerBudget(1500, 50, 0.0))
    }
}
