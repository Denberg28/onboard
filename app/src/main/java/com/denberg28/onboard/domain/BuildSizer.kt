package com.denberg28.onboard.domain

import kotlin.math.roundToInt

// Sizing — Multirotor motor layout options
enum class AirframeConfig(val displayName: String, val motorCount: Int) {
    QUAD("Quad (4)", 4),
    HEX("Hex (6)", 6),
    OCTO("Octo (8)", 8)
}

// Sizing — Flight mission profiles with target minimum Thrust-to-Weight Ratios (TWR)
// Values reflect conservative club engineering targets for safe control authority and climb margin.
enum class MissionProfile(val displayName: String, val targetTwr: Double) {
    FPV_FREESTYLE("FPV Acro", 4.0),
    GPS_CINEMA("GPS / Cine", 2.5),
    HEAVY_AUTONOMOUS("Autonomous", 2.0)
}

// Regulatory — CAAP PCAR Part 11 operation intent
enum class OperationIntent(val displayName: String) {
    RECREATIONAL("Recreational"),
    COMMERCIAL("Commercial")
}

// Regulatory — CAAP PCAR Part 11 compliance classification
enum class CaapComplianceStatus(val label: String) {
    SMALL_RECREATIONAL("CAAP Small RPA · Non-Commercial"),
    LARGE_RPA_REQUIRED("CAAP Large RPA (> 7 kg) · Permit Required"),
    COMMERCIAL_REQUIRED("CAAP Commercial · Permit Required")
}

// Sizing — Propulsion headroom verdict
enum class BuildSizingVerdict(val label: String) {
    OPTIMAL("Optimal Margin"),
    MARGINAL("Flyable · Below Target"),
    UNDERPOWERED("Underpowered · Unsafe")
}

data class BuildSizingResult(
    val mtowGrams: Int,
    val mtowKg: Double,
    val payloadFractionPercent: Int,
    val totalMaxThrustGrams: Int,
    val thrustToWeightRatio: Double,
    val hoverThrustPercent: Int,
    val payloadMarginForTargetGrams: Int,
    val caapHeadroomGrams: Int?,
    val recommendedClass: String,
    val verdict: BuildSizingVerdict,
    val sizingNote: String,
    val caapStatus: CaapComplianceStatus,
    val caapGuidance: String
)

// Sizing — Authoritative MTOW, TWR, and CAAP PCAR Part 11 compliance engine
// Pure deterministic calculator; verify real thrust on a bench stand before maiden flight.
object BuildSizer {

    // Regulatory — CAAP PCAR Part 11 recreational Small RPA gross weight ceiling (grams)
    // Verify against latest CAAP Memorandum Circulars (caap.gov.ph) before modifying.
    const val CAAP_SMALL_RPA_MAX_GRAMS = 7000

    // Safety — Minimum Thrust-to-Weight Ratio for safe hover and recovery authority
    const val MIN_SAFE_TWR = 2.0

    fun evaluate(
        airframe: AirframeConfig,
        mission: MissionProfile,
        operation: OperationIntent,
        airframeGrams: Int,
        batteryGrams: Int,
        payloadGrams: Int,
        maxThrustPerMotorGrams: Int
    ): BuildSizingResult? {
        if (airframeGrams !in 20..50000) return null
        if (batteryGrams !in 10..30000) return null
        if (payloadGrams !in 0..30000) return null
        if (maxThrustPerMotorGrams !in 30..25000) return null

        val mtow = airframeGrams + batteryGrams + payloadGrams
        val mtowKg = round2(mtow / 1000.0)
        val totalThrust = maxThrustPerMotorGrams * airframe.motorCount
        val twr = round2(totalThrust.toDouble() / mtow.toDouble())
        val hoverPercent = ((mtow.toDouble() / totalThrust.toDouble()) * 100.0).roundToInt()
        val payloadFraction = ((payloadGrams.toDouble() / mtow.toDouble()) * 100.0).roundToInt()

        val maxMtowForTarget = (totalThrust / mission.targetTwr).toInt()
        val payloadMarginForTarget = maxMtowForTarget - mtow

        val (verdict, sizingNote) = when {
            twr < MIN_SAFE_TWR -> BuildSizingVerdict.UNDERPOWERED to
                "Hover exceeds 50% thrust (TWR < 2.0:1). Poor wind/recovery authority and high ESC heat risk. Reduce weight or increase motor/prop thrust."
            twr < mission.targetTwr -> BuildSizingVerdict.MARGINAL to
                "Safe to hover (≥ 2.0:1), but below ${mission.displayName} target (${mission.targetTwr}:1). Expect sluggish climb or reduced agility."
            else -> BuildSizingVerdict.OPTIMAL to
                "Meets ${mission.displayName} target (≥ ${mission.targetTwr}:1) with clean hover throttle headroom. Confirm actual amps on bench telemetry."
        }

        val recommendedClass = when {
            mtow <= 250 -> "Micro 2–3\" · 1103–1404 · 2S–4S"
            mtow <= 900 -> "5\" Standard · 2207/2306 · 4S–6S"
            mtow <= 2500 -> "7–10\" Long-Range/Cine · 2806–3115 · 6S"
            mtow <= CAAP_SMALL_RPA_MAX_GRAMS -> "10–15\" Heavy Lift · 4006–5010 · 6S–12S"
            else -> "> 15\" Heavy Platform · Large RPA Class"
        }

        val (caapStatus, caapGuidance, caapHeadroom) = when {
            operation == OperationIntent.COMMERCIAL -> Triple(
                CaapComplianceStatus.COMMERCIAL_REQUIRED,
                "Commercial use at ANY weight requires CAAP Registration, RPA Controller Certificate, RPAS Operator Certificate (ROC), and insurance.",
                null
            )
            mtow > CAAP_SMALL_RPA_MAX_GRAMS -> Triple(
                CaapComplianceStatus.LARGE_RPA_REQUIRED,
                "Exceeds 7.0 kg gross weight: requires CAAP Aircraft Registration, RPA Controller Certificate, and ROC even for non-commercial flights.",
                CAAP_SMALL_RPA_MAX_GRAMS - mtow
            )
            else -> Triple(
                CaapComplianceStatus.SMALL_RECREATIONAL,
                "Under 7.0 kg recreational limit: no CAAP registration required if within 400 ft (122 m) AGL, 10 km airport buffer, 30 m from people, Daylight & VLOS.",
                CAAP_SMALL_RPA_MAX_GRAMS - mtow
            )
        }

        return BuildSizingResult(
            mtowGrams = mtow,
            mtowKg = mtowKg,
            payloadFractionPercent = payloadFraction,
            totalMaxThrustGrams = totalThrust,
            thrustToWeightRatio = twr,
            hoverThrustPercent = hoverPercent,
            payloadMarginForTargetGrams = payloadMarginForTarget,
            caapHeadroomGrams = caapHeadroom,
            recommendedClass = recommendedClass,
            verdict = verdict,
            sizingNote = sizingNote,
            caapStatus = caapStatus,
            caapGuidance = caapGuidance
        )
    }

    private fun round2(value: Double): Double = (value * 100.0).roundToInt() / 100.0
}
