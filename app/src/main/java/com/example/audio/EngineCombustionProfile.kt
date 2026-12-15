package com.example.audio

import com.example.data.model.EngineType
import kotlin.math.PI
import kotlin.math.exp

/**
 * Combustion timing used by the procedural engine layer.
 * These are architecture-level firing patterns, not recorded OEM samples.
 */
data class EngineCombustionProfile(
    val cycleDegrees: Float,
    val firingAnglesDegrees: List<Float>,
    val pulseGain: Double,
    val pulseDecaySeconds: Double,
    val intakeResonance: Double,
    val mechanicalRattle: Double
) {
    init {
        require(cycleDegrees > 0f)
        require(firingAnglesDegrees.isNotEmpty())
        require(firingAnglesDegrees.all { it >= 0f && it < cycleDegrees })
        require(firingAnglesDegrees == firingAnglesDegrees.sorted())
        require(pulseDecaySeconds > 0.0)
    }

    fun firingIntervalsDegrees(): List<Float> =
        firingAnglesDegrees.mapIndexed { index, angle ->
            val next = firingAnglesDegrees.getOrNull(index + 1) ?: (firingAnglesDegrees.first() + cycleDegrees)
            next - angle
        }

    /** 0..1 envelope based on time since the most recent ignition event. */
    fun pulseEnvelope(cycleAngleRadians: Double, rpm: Double): Double {
        val cycleRadians = cycleDegrees.toDouble() * PI / 180.0
        val normalizedAngle = ((cycleAngleRadians % cycleRadians) + cycleRadians) % cycleRadians
        var ageRadians = cycleRadians
        for (eventDegrees in firingAnglesDegrees) {
            val eventRadians = eventDegrees.toDouble() * PI / 180.0
            val difference = (normalizedAngle - eventRadians + cycleRadians) % cycleRadians
            if (difference < ageRadians) ageRadians = difference
        }
        val crankRadiansPerSecond = (rpm.coerceAtLeast(500.0) * 2.0 * PI) / 60.0
        val ageSeconds = ageRadians / crankRadiansPerSecond
        return exp(-ageSeconds / pulseDecaySeconds).coerceIn(0.0, 1.0)
    }

    companion object {
        fun forEngine(type: EngineType): EngineCombustionProfile = when (type) {
            EngineType.CVT_SCOOTER -> EngineCombustionProfile(720f, listOf(0f), 0.78, 0.012, 0.90, 0.010)
            EngineType.SINGLE_4T -> EngineCombustionProfile(720f, listOf(0f), 0.98, 0.014, 0.92, 0.018)
            EngineType.TWO_STROKE -> EngineCombustionProfile(360f, listOf(0f), 1.18, 0.007, 0.72, 0.008)
            // Parallel twin with a 180-degree crank: alternating short/long firing gaps.
            EngineType.PARALLEL_TWIN_180 -> EngineCombustionProfile(720f, listOf(0f, 180f), 0.92, 0.013, 1.04, 0.024)
            // 270-degree twin (CP2-style): uneven 270/450-degree gaps.
            EngineType.PARALLEL_TWIN_270 -> EngineCombustionProfile(720f, listOf(0f, 270f), 1.02, 0.014, 1.12, 0.022)
            EngineType.INLINE_3 -> EngineCombustionProfile(720f, listOf(0f, 240f, 480f), 0.84, 0.011, 1.08, 0.012)
            EngineType.INLINE_4_SCREAMER -> EngineCombustionProfile(720f, listOf(0f, 180f, 360f, 540f), 0.72, 0.009, 1.18, 0.008)
            // Common crossplane-style 270/180/90/180-degree pulse sequence.
            EngineType.INLINE_4_CROSSPLANE -> EngineCombustionProfile(720f, listOf(0f, 270f, 450f, 540f), 0.98, 0.013, 1.20, 0.014)
            // Generic V4 intervals; the exact order varies by manufacturer and model.
            EngineType.V4_DESMO -> EngineCombustionProfile(720f, listOf(0f, 90f, 290f, 380f), 1.04, 0.013, 1.22, 0.016)
            EngineType.SUPERCHARGED_4 -> EngineCombustionProfile(720f, listOf(0f, 180f, 360f, 540f), 0.74, 0.009, 1.28, 0.006)
        }
    }
}
