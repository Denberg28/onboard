package com.denberg28.onboard.domain

import kotlin.math.roundToInt

// Safety — Authoritative lithium battery chemistry per-cell limits (Volts)
// Single source of truth for voltage guidance across calculators and tests.
// Validate against manufacturer datasheets before modifying any threshold.
enum class BatteryChemistry(
    val displayName: String,
    val fullChargeCellV: Double,
    val nominalCellV: Double,
    val storageCellV: Double,
    val landNowCellV: Double,
    val damageFloorCellV: Double,
    val safetyNote: String
) {
    LIPO(
        displayName = "LiPo (Standard)",
        fullChargeCellV = 4.20,
        nominalCellV = 3.70,
        storageCellV = 3.85,
        landNowCellV = 3.50,
        damageFloorCellV = 3.00,
        safetyNote = "Never charge above 4.20V/cell. Land by 3.50V/cell under load to preserve cycle life; return to 3.80-3.85V/cell within 24 hours."
    ),
    LIHV(
        displayName = "LiHV (High Voltage)",
        fullChargeCellV = 4.35,
        nominalCellV = 3.80,
        storageCellV = 3.85,
        landNowCellV = 3.50,
        damageFloorCellV = 3.00,
        safetyNote = "Use LiHV mode ONLY on packs explicitly rated for 4.35V/cell. Charging standard LiPo in LiHV mode causes thermal runaway."
    ),
    LI_ION(
        displayName = "Li-Ion (18650 / 21700)",
        fullChargeCellV = 4.20,
        nominalCellV = 3.60,
        storageCellV = 3.75,
        landNowCellV = 3.00,
        damageFloorCellV = 2.50,
        safetyNote = "High energy density for long-range cruising, lower continuous current than LiPo. Never exceed cell datasheet continuous amp rating."
    )
}

data class PackVoltageReference(
    val chemistry: BatteryChemistry,
    val cellCount: Int,
    val fullChargeV: Double,
    val nominalV: Double,
    val storageV: Double,
    val landNowV: Double,
    val damageFloorV: Double
)

enum class PowerHeadroomStatus(val label: String) {
    SAFE("Healthy Headroom"),
    CAUTION("Near Continuous Limit"),
    OVERLOAD("Exceeds Safe Continuous Rating")
}

data class PowerBudgetEstimate(
    val theoreticalMaxAmps: Double,
    val safeContinuousAmps: Double,
    val utilizationPercent: Int,
    val estimatedMinutesAt80PercentUsable: Double,
    val status: PowerHeadroomStatus,
    val guidance: String
)

// Safety — Deterministic offline battery and power calculators
// Pure functions with explicit input bounds; estimates do not replace a wattmeter or real telemetry.
object SafetyCalculators {

    const val MIN_CELL_COUNT = 1
    const val MAX_CELL_COUNT = 6

    // Safety — Conservative C-rating derating factor (0.80 = 20% headroom against optimistic labels)
    const val C_RATING_SAFETY_DERATING = 0.80

    // Safety — Usable battery capacity reserve (0.80 = keep 20% reserve for landing/RTH)
    const val USABLE_CAPACITY_FRACTION = 0.80

    fun calculatePackVoltages(
        chemistry: BatteryChemistry,
        cellCount: Int
    ): PackVoltageReference? {
        if (cellCount !in MIN_CELL_COUNT..MAX_CELL_COUNT) return null
        return PackVoltageReference(
            chemistry = chemistry,
            cellCount = cellCount,
            fullChargeV = round2(chemistry.fullChargeCellV * cellCount),
            nominalV = round2(chemistry.nominalCellV * cellCount),
            storageV = round2(chemistry.storageCellV * cellCount),
            landNowV = round2(chemistry.landNowCellV * cellCount),
            damageFloorV = round2(chemistry.damageFloorCellV * cellCount)
        )
    }

    fun calculatePowerBudget(
        capacityMah: Int,
        cRating: Int,
        estimatedDrawAmps: Double
    ): PowerBudgetEstimate? {
        if (capacityMah !in 100..30000) return null
        if (cRating !in 1..200) return null
        if (estimatedDrawAmps <= 0.0 || estimatedDrawAmps > 500.0) return null

        val capacityAh = capacityMah / 1000.0
        val theoreticalMax = capacityAh * cRating
        val safeContinuous = theoreticalMax * C_RATING_SAFETY_DERATING
        val utilization = ((estimatedDrawAmps / safeContinuous) * 100.0).roundToInt()

        val usableAh = capacityAh * USABLE_CAPACITY_FRACTION
        val estimatedMinutes = (usableAh / estimatedDrawAmps) * 60.0

        val (status, guidance) = when {
            estimatedDrawAmps > safeContinuous -> PowerHeadroomStatus.OVERLOAD to
                "Draw exceeds 80%-derated pack continuous capability. Risk of severe voltage sag, overheating, or puffed cells. Increase pack capacity/C-rating or reduce prop load."
            utilization >= 75 -> PowerHeadroomStatus.CAUTION to
                "Operating close to derated continuous rating. Verify pack temperature and voltage sag on a short hover test before aggressive flight."
            else -> PowerHeadroomStatus.SAFE to
                "Current draw sits comfortably within conservative continuous pack limits. Verify actual draw with calibrated FC current telemetry."
        }

        return PowerBudgetEstimate(
            theoreticalMaxAmps = round1(theoreticalMax),
            safeContinuousAmps = round1(safeContinuous),
            utilizationPercent = utilization,
            estimatedMinutesAt80PercentUsable = round1(estimatedMinutes),
            status = status,
            guidance = guidance
        )
    }

    private fun round1(value: Double): Double = (value * 10.0).roundToInt() / 10.0
    private fun round2(value: Double): Double = (value * 100.0).roundToInt() / 100.0
}
