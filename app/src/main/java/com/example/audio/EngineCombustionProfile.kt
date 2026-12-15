package com.example.audio

import com.example.data.model.EngineType
import com.example.data.model.MotorcycleSpec
import com.example.data.model.MotorcycleTechSheet
import kotlin.math.PI
import kotlin.math.exp

enum class EngineSoundCharacter {
    TWO_STROKE, CVT_SCOOTER, SINGLE_4T,
    PARALLEL_TWIN_180, PARALLEL_TWIN_270, V_TWIN_75, V_TWIN_90,
    INLINE_3, INLINE_4_SCREAMER, INLINE_4_CROSSPLANE, V4_DESMO, SUPERCHARGED_4
}

/**
 * Compact combustion model built from each motorcycle's technical sheet.
 *
 * It is an informed procedural synthesis model, not a claim of recorded OEM audio.
 * Crank/firing intervals represent known engine architecture where available;
 * bore/stroke, compression, torque/power band, cooling and valvetrain shape the tone.
 */
data class EngineCombustionProfile(
    val cycleDegrees: Float,
    val firingAnglesDegrees: List<Float>,
    val pulseGain: Double,
    val pulseDecaySeconds: Double,
    val intakeResonance: Double,
    val mechanicalRattle: Double,
    val powerBandRatio: Double = 0.78,
    val boreStrokeRatio: Double = 1.0,
    val compressionRatio: Double = 9.5,
    val lowBodyGain: Double = 1.0,
    val midHarmonicGain: Double = 1.0,
    val highHarmonicGain: Double = 1.0,
    val pulseSharpness: Double = 1.0,
    val modelSpecific: Boolean = false,
    val soundCharacter: EngineSoundCharacter = EngineSoundCharacter.SINGLE_4T
) {
    init {
        require(cycleDegrees > 0f)
        require(firingAnglesDegrees.isNotEmpty())
        require(firingAnglesDegrees.all { it >= 0f && it < cycleDegrees })
        require(firingAnglesDegrees == firingAnglesDegrees.sorted())
        require(pulseDecaySeconds > 0.0)
    }

    /** Mean ignition events per crankshaft revolution. */
    val firingFrequencyMultiplier: Double
        get() = 360.0 * firingAnglesDegrees.size / cycleDegrees.toDouble()

    fun firingIntervalsDegrees(): List<Float> =
        firingAnglesDegrees.mapIndexed { index, angle ->
            val next = firingAnglesDegrees.getOrNull(index + 1) ?: (firingAnglesDegrees.first() + cycleDegrees)
            next - angle
        }

    /** 0..1 envelope based on crank angle elapsed since the most recent ignition event. */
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
        private val soundPersonalizationExceptions = setOf(
            "freedomzs150", "zs150", "nano200", "nano200cc"
        )

        fun isSoundPersonalizationException(modelId: String): Boolean {
            val normalized = modelId.lowercase().filter { it.isLetterOrDigit() }
            return normalized in soundPersonalizationExceptions ||
                normalized.contains("freedomzs150") ||
                normalized.contains("nano200")
        }

        /** Legacy family tone retained for the two user-exempt models. */
        fun forEngine(type: EngineType): EngineCombustionProfile {
            val base = when (type) {
                EngineType.CVT_SCOOTER -> EngineCombustionProfile(720f, listOf(0f), 0.78, 0.012, 0.90, 0.010)
                EngineType.SINGLE_4T -> EngineCombustionProfile(720f, listOf(0f), 0.98, 0.014, 0.92, 0.018)
                EngineType.TWO_STROKE -> EngineCombustionProfile(360f, listOf(0f), 1.18, 0.007, 0.72, 0.008)
                EngineType.PARALLEL_TWIN_180 -> EngineCombustionProfile(720f, listOf(0f, 180f), 0.92, 0.013, 1.04, 0.024)
                EngineType.PARALLEL_TWIN_270 -> EngineCombustionProfile(720f, listOf(0f, 270f), 1.02, 0.014, 1.12, 0.022)
                EngineType.INLINE_3 -> EngineCombustionProfile(720f, listOf(0f, 240f, 480f), 0.84, 0.011, 1.08, 0.012)
                EngineType.INLINE_4_SCREAMER -> EngineCombustionProfile(720f, listOf(0f, 180f, 360f, 540f), 0.72, 0.009, 1.18, 0.008)
                EngineType.INLINE_4_CROSSPLANE -> EngineCombustionProfile(720f, listOf(0f, 270f, 450f, 540f), 0.98, 0.013, 1.20, 0.014)
                EngineType.V4_DESMO -> EngineCombustionProfile(720f, listOf(0f, 90f, 290f, 380f), 1.04, 0.013, 1.22, 0.016)
                EngineType.SUPERCHARGED_4 -> EngineCombustionProfile(720f, listOf(0f, 180f, 360f, 540f), 0.74, 0.009, 1.28, 0.006)
            }
            val character = when (type) {
                EngineType.TWO_STROKE -> EngineSoundCharacter.TWO_STROKE
                EngineType.CVT_SCOOTER -> EngineSoundCharacter.CVT_SCOOTER
                EngineType.SINGLE_4T -> EngineSoundCharacter.SINGLE_4T
                EngineType.PARALLEL_TWIN_180 -> EngineSoundCharacter.PARALLEL_TWIN_180
                EngineType.PARALLEL_TWIN_270 -> EngineSoundCharacter.PARALLEL_TWIN_270
                EngineType.INLINE_3 -> EngineSoundCharacter.INLINE_3
                EngineType.INLINE_4_SCREAMER -> EngineSoundCharacter.INLINE_4_SCREAMER
                EngineType.INLINE_4_CROSSPLANE -> EngineSoundCharacter.INLINE_4_CROSSPLANE
                EngineType.V4_DESMO -> EngineSoundCharacter.V4_DESMO
                EngineType.SUPERCHARGED_4 -> EngineSoundCharacter.SUPERCHARGED_4
            }
            return base.copy(soundCharacter = character)
        }

        fun forMotorcycle(spec: MotorcycleSpec, sheet: MotorcycleTechSheet): EngineCombustionProfile {
            if (isSoundPersonalizationException(spec.id)) return forEngine(spec.engineType)

            val base = forEngine(spec.engineType)
            val firingPattern = when (spec.id) {
                // These V-twins are represented separately from parallel-twin sound despite
                // the older catalog enum grouping some of them together.
                "ktm_duke_1290" -> 720f to listOf(0f, 285f) // 75-degree LC8-style V-twin, modelled as uneven pulses.
                "suzuki_sv650", "ducati_monster_937" -> 720f to listOf(0f, 270f) // 90-degree V-twin pulse family.
                "cfmoto_800nk" -> 720f to listOf(0f, 285f)
                "ducati_panigale_v4r", "ducati_streetfighter_v4" -> 720f to listOf(0f, 90f, 290f, 380f)
                "aprilia_rsv4_factory" -> 720f to listOf(0f, 180f, 270f, 450f)
                else -> base.cycleDegrees to base.firingAnglesDegrees
            }

            val torquePeakRpm = (sheet.maxTorqueRpm
                ?: (spec.idleRpm + (spec.redlineRpm - spec.idleRpm) * spec.peakTorqueRpmRatio).toInt())
                .coerceAtLeast(spec.idleRpm.toInt())
            val powerPeakRpm = (sheet.maxPowerRpm ?: (spec.redlineRpm * 0.86f).toInt())
                .coerceAtLeast(torquePeakRpm)
            val torqueBandRatio = (torquePeakRpm / spec.redlineRpm.coerceAtLeast(1000f)).toDouble().coerceIn(0.12, 0.95)
            val powerBandRatio = (powerPeakRpm / spec.redlineRpm.coerceAtLeast(1000f)).toDouble().coerceIn(0.35, 1.08)

            val bore = sheet.boreMm?.toDouble()
            val stroke = sheet.strokeMm?.toDouble()
            val boreStroke = if (bore != null && stroke != null && stroke > 0.0) {
                (bore / stroke).coerceIn(0.55, 1.65)
            } else {
                1.0
            }
            val compression = Regex("""(\d+(?:\.\d+)?)\s*:\s*1""")
                .find(sheet.compressionRatio)?.groupValues?.getOrNull(1)?.toDoubleOrNull()
                ?.coerceIn(7.0, 15.0) ?: 9.5

            val valveTrain = sheet.valvetrain.lowercase()
            val cooling = sheet.cooling.lowercase()
            val fuel = (sheet.fuelSystemLabel ?: "").lowercase()
            val layout = sheet.engineLayout.lowercase()
            val torqueFromSheet = sheet.oemMaxTorqueNm?.toDouble() ?: spec.maxTorqueNm.toDouble()
            val torqueDensity = (torqueFromSheet / spec.displacementCc.coerceAtLeast(50)).coerceIn(0.025, 0.16)
            val curve = sheet.torqueCurve
            val lowCurve = curve.filter { it.first <= 0.50f }.map { it.second }.average().takeIf { it.isFinite() } ?: 0.62
            val highCurve = curve.filter { it.first >= 0.70f }.map { it.second }.average().takeIf { it.isFinite() } ?: 0.72
            val curveTopEnd = (highCurve - lowCurve).coerceIn(-0.35, 0.35)

            val valveRattle = when {
                valveTrain.contains("ohv") -> 1.24
                valveTrain.contains("dohc") -> 0.88
                valveTrain.contains("sohc") || valveTrain.contains("ohc") -> 1.0
                else -> 1.06
            }
            val airCooled = cooling.contains("aire") || cooling.contains("air")
            val injection = fuel.contains("inye") || fuel.contains("efi") || fuel.contains("pgm-fi")
            val twoValve = valveTrain.contains("2 válv") || valveTrain.contains("2 valv")
            val fourValve = valveTrain.contains("4 válv") || valveTrain.contains("4 valv")

            val compressionAttack = (compression / 9.5).coerceIn(0.78, 1.28)
            val strokeBody = (1.12 - boreStroke * 0.15).coerceIn(0.88, 1.12)
            val torqueThrob = (0.92 + torqueDensity * 0.72 + (1.0 - torqueBandRatio) * 0.10).coerceIn(0.90, 1.16)
            val powerEdge = (0.82 + powerBandRatio * 0.20 + curveTopEnd * 0.18).coerceIn(0.86, 1.12)

            val pulseGain = (base.pulseGain * compressionAttack * torqueThrob * strokeBody).coerceIn(0.55, 1.55)
            val pulseDecay = (base.pulseDecaySeconds * (0.94 + (1.0 - torqueBandRatio) * 0.18) *
                (1.08 - powerBandRatio * 0.12)).coerceIn(0.005, 0.020)
            val intakeTone = base.intakeResonance *
                (if (injection) 1.08 else 0.96) *
                (if (boreStroke > 1.12) 1.08 else 1.0) *
                powerEdge
            val rattle = base.mechanicalRattle * valveRattle *
                (if (airCooled) 1.18 else 0.90) *
                (if (twoValve) 1.08 else if (fourValve) 0.94 else 1.0)

            // Translate measured engine construction into independent spectral controls.
            // Long-stroke engines keep more low body; oversquare/high-rev engines retain
            // more upper harmonics. Compression and valve/fuel architecture shape attack.
            val lowBodyGain = (
                1.0 + (1.0 - boreStroke) * 0.11 + (torqueDensity - 0.075) * 0.20
            ).coerceIn(0.88, 1.14)
            val midHarmonicGain = (
                0.92 + compressionAttack * 0.06 + valveRattle * 0.025 + curveTopEnd * 0.08
            ).coerceIn(0.86, 1.15)
            val highHarmonicGain = (
                0.90 + (boreStroke - 1.0) * 0.14 +
                    (if (fourValve) 0.04 else 0.0) +
                    (if (valveTrain.contains("dohc")) 0.04 else 0.0) +
                    (powerEdge - 1.0) * 0.10
            ).coerceIn(0.84, 1.18)
            val pulseSharpness = (
                0.90 + (compressionAttack - 1.0) * 0.25 +
                    (if (injection) 0.04 else 0.0) +
                    (if (airCooled) -0.02 else 0.02)
            ).coerceIn(0.82, 1.18)

            val soundCharacter = when (spec.id) {
                "ktm_duke_1290" -> EngineSoundCharacter.V_TWIN_75
                "suzuki_sv650", "ducati_monster_937" -> EngineSoundCharacter.V_TWIN_90
                else -> base.soundCharacter
            }

            val modelCycle = firingPattern.first
            val modelEvents = firingPattern.second
            return EngineCombustionProfile(
                cycleDegrees = modelCycle,
                firingAnglesDegrees = modelEvents,
                pulseGain = pulseGain,
                pulseDecaySeconds = pulseDecay,
                intakeResonance = intakeTone.coerceIn(0.65, 1.60),
                mechanicalRattle = (rattle * (0.90 + compressionAttack * 0.10)).coerceIn(0.004, 0.055),
                powerBandRatio = powerEdge,
                boreStrokeRatio = boreStroke,
                compressionRatio = compression,
                lowBodyGain = lowBodyGain,
                midHarmonicGain = midHarmonicGain,
                highHarmonicGain = highHarmonicGain,
                pulseSharpness = pulseSharpness,
                modelSpecific = true,
                soundCharacter = soundCharacter
            )
        }
    }
}
