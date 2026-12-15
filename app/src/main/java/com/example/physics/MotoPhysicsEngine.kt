package com.example.physics

import com.example.data.model.EffectiveBikeStats
import com.example.data.model.GameMode
import com.example.data.model.MotorcycleTechSpecs
import com.example.data.model.RoadSurface
import com.example.data.model.TireCompound
import com.example.data.model.TrackSpec
import com.example.data.model.TrafficDensity
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

data class Particle(
    var x: Float,
    var y: Float,
    var z: Float = 0f,
    var vx: Float,
    var vy: Float,
    var vz: Float = 0f,
    var life: Float,
    var maxLife: Float,
    var size: Float,
    var kind: ParticleKind
)

enum class ParticleKind {
    EXHAUST_FLAME,
    EXHAUST_SMOKE,
    ASPHALT_SPARK,
    TIRE_SMOKE,
    DIRT_DUST
}

data class ControlInputs(
    val throttle: Float = 0f,      // 0f..1f
    val rearBrake: Float = 0f,     // 0f..1f
    val frontBrake: Float = 0f,    // 0f..1f
    val clutchHeld: Boolean = false,
    val leanInput: Float = 0f,     // -1f (lean back / wheelie) .. +1f (lean forward / tuck)
    val steerInput: Float = 0f     // -1f (left) .. +1f (right)
)

data class RideTelemetry(
    val xMeters: Float = 0f,
    val yMeters: Float = 0f,
    val zMeters: Float = 0f,
    val yawRad: Float = 0f,
    val rollDeg: Float = 0f,
    val steerAngleDeg: Float = 0f,
    val speedMs: Float = 0f,
    val speedKmh: Float = 0f,
    val pitchDeg: Float = 0f,
    val angularVelDegSec: Float = 0f,
    val rpm: Float = 1400f,
    val redlineRpm: Float = 10000f,
    val gear: Int = 1,
    val maxGear: Int = 5,
    val frontSuspComp: Float = 0.15f,
    val rearSuspComp: Float = 0.15f,
    val frontLoadPct: Int = 48,
    val rearLoadPct: Int = 52,
    val wheelRotationRad: Float = 0f,
    val rearGrounded: Boolean = true,
    val frontGrounded: Boolean = true,
    val revLimiterActive: Boolean = false,
    val backfireTimer: Float = 0f,
    val scrapeActive: Boolean = false,
    val pegScrapeActive: Boolean = false,
    val wheelieActive: Boolean = false,
    val stoppieActive: Boolean = false,
    val airActive: Boolean = false,
    val wheelSpinActive: Boolean = false,
    val isEngineBraking: Boolean = false,
    val engineLoad: Float = 0f,
    val shiftTransientTimer: Float = 0f,
    val currentSurface: RoadSurface = RoadSurface.ASPHALT_DRY,
    val effectiveGrip: Float = 1.1f,
    val engineTempC: Float = 78f,
    val overheating: Boolean = false,
    val fuelLiters: Float = 12f,
    val fuelCapacityLiters: Float = 12f,
    val lowFuel: Boolean = false,
    val outOfFuel: Boolean = false,
    val oilHealthPct: Float = 100f,
    val tireHealthPct: Float = 100f,
    val chainHealthPct: Float = 100f,
    val sparkPlugHealthPct: Float = 100f,
    val sessionDistanceKm: Float = 0f,
    val inPitZone: Boolean = false,
    val currentWheelieMeters: Float = 0f,
    val maxWheelieMeters: Float = 0f,
    val maxAngleDeg: Float = 0f,
    val topSpeedKmh: Float = 0f,
    val activeComboPoints: Int = 0,
    val comboMultiplier: Int = 1,
    val totalScore: Long = 0L,
    val activeStuntLabel: String = "",
    val crashed: Boolean = false,
    val crashMessage: String = "",
    val leanInput: Float = 0f,
    val throttleInput: Float = 0f,
    val steerInput: Float = 0f,
    // Game mode, traffic & precision drag telemetry
    val gameMode: GameMode = GameMode.FREE_RIDE,
    val elapsedRunSec: Float = 0f,
    val zeroToHundredSec: Float = 0f,
    val quarterMileSec: Float = 0f,
    val timeTrialRemainingDistM: Float = 0f,
    val modeCompleted: Boolean = false,
    val nearMissCount: Int = 0,
    val lastNearMissBonus: Int = 0,
    val nearMissBannerTimer: Float = 0f
)

class MotoPhysicsEngine(
    private var stats: EffectiveBikeStats,
    private var track: TrackSpec,
    private var autoShift: Boolean = false,
    private var wheelieAssist: Boolean = false,
    initialFuelLiters: Float = stats.spec.fuelCapacityLiters,
    initialOilHealth: Float = 100f,
    initialTireHealth: Float = 100f,
    initialChainHealth: Float = 100f,
    initialSparkHealth: Float = 100f,
    private var gameMode: GameMode = GameMode.FREE_RIDE,
    private var trafficDensity: TrafficDensity = gameMode.defaultTraffic,
    private var twoWayTraffic: Boolean = gameMode.twoWayTraffic
) {
    private var x = 0f
    private var y = 0f // Rear axle height above datum
    private var z = 0f
    private var yawRad = 0f      // 0 = +X direction
    private var rollRad = 0f     // + = leaning right
    private var steerRad = 0f
    private var forwardSpeed = 0f
    private var lateralSlideVel = 0f
    private var vy = 0f
    private var pitchRad = 0f    // + = front wheel up (wheelie), - = rear wheel up (stoppie)
    private var pitchVel = 0f
    private var wheelAngleRad = 0f

    private var frontSuspComp = 0.16f
    private var rearSuspComp = 0.18f
    private var frontLoadPct = 48
    private var rearLoadPct = 52
    private var rpm = stats.spec.idleRpm
    private var gear = 1
    private var limiterPhase = 0f
    private var backfireTimer = 0f
    private var appliedThrottle = 0f
    private var prevThrottle = 0f
    private var clutchDumpBoost = 0f
    private var wheelSpinActive = false
    private var isEngineBraking = false
    private var shiftTransientTimer = 0f
    private var overLeanTimer = 0f
    private var pegScrapeActive = false

    // Engine thermal, fuel & maintenance state
    private var engineTempC = 62f
    private var fuelLiters = initialFuelLiters.coerceIn(0f, stats.spec.fuelCapacityLiters)
    private var oilHealth = initialOilHealth.coerceIn(0f, 100f)
    private var tireHealth = initialTireHealth.coerceIn(0f, 100f)
    private var chainHealth = initialChainHealth.coerceIn(0f, 100f)
    private var sparkHealth = initialSparkHealth.coerceIn(0f, 100f)
    private var sessionDistanceMeters = 0f

    // Stunt scoring & mode state
    private var wheelieMeters = 0f
    private var maxWheelieMeters = 0f
    private var maxAngleDeg = 0f
    private var topSpeedKmh = 0f
    private var comboPoints = 0f
    private var comboMultiplier = 1
    private var comboGraceTimer = 0f
    private var totalScore = 0L
    private var crashed = false
    private var crashMessage = ""
    private var airSeconds = 0f
    private var stoppieSeconds = 0f

    // Mode timers & near-miss tracking
    private var runStarted = false
    private var elapsedRunSec = 0f
    private var zeroToHundredSec = 0f
    private var quarterMileSec = 0f
    private var modeCompleted = false
    private var nearMissCount = 0
    private var lastNearMissBonus = 0
    private var nearMissBannerTimer = 0f
    private var sideBrushCooldown = 0f

    val particles = mutableListOf<Particle>()
    val trafficManager = TrafficManager(track, trafficDensity, twoWayTraffic)

    init {
        reset(stats, track, preserveConsumables = true)
    }

    fun reset(
        newStats: EffectiveBikeStats = stats,
        newTrack: TrackSpec = track,
        preserveConsumables: Boolean = true,
        newGameMode: GameMode = gameMode,
        newTrafficDensity: TrafficDensity = trafficDensity,
        newTwoWayTraffic: Boolean = twoWayTraffic
    ) {
        stats = newStats
        track = newTrack
        gameMode = newGameMode
        trafficDensity = newTrafficDensity
        twoWayTraffic = newTwoWayTraffic

        x = 0f
        // Place bike on the rightmost safe forward lane on corridor tracks when traffic is active
        z = if (RoadTrackGeometry.isCorridorTrack(track) && trafficDensity != TrafficDensity.NONE) {
            val total = RoadTrackGeometry.totalLanes(track, twoWayTraffic)
            RoadTrackGeometry.laneCenterOffset(track, total - 1, twoWayTraffic)
        } else 0f
        yawRad = RoadTrackGeometry.tangentYawAt(track, x)
        rollRad = 0f
        steerRad = 0f
        y = terrainHeightAt(x, z) + stats.spec.rearWheelRadiusM
        forwardSpeed = 0f
        lateralSlideVel = 0f
        vy = 0f
        pitchRad = 0f
        pitchVel = 0f
        wheelAngleRad = 0f
        frontSuspComp = 0.16f
        rearSuspComp = 0.18f
        rpm = if (fuelLiters > 0.01f) stats.spec.idleRpm else 0f
        gear = 1
        limiterPhase = 0f
        backfireTimer = 0f
        appliedThrottle = 0f
        prevThrottle = 0f
        clutchDumpBoost = 0f
        wheelSpinActive = false
        isEngineBraking = false
        shiftTransientTimer = 0f
        overLeanTimer = 0f
        pegScrapeActive = false
        wheelieMeters = 0f
        maxWheelieMeters = 0f
        maxAngleDeg = 0f
        topSpeedKmh = 0f
        comboPoints = 0f
        comboMultiplier = 1
        comboGraceTimer = 0f
        totalScore = 0L
        crashed = false
        crashMessage = ""
        airSeconds = 0f
        stoppieSeconds = 0f
        runStarted = false
        elapsedRunSec = 0f
        zeroToHundredSec = 0f
        quarterMileSec = 0f
        modeCompleted = false
        nearMissCount = 0
        lastNearMissBonus = 0
        nearMissBannerTimer = 0f
        sideBrushCooldown = 0f
        if (!preserveConsumables) {
            fuelLiters = stats.spec.fuelCapacityLiters
            oilHealth = 100f
            tireHealth = 100f
            chainHealth = 100f
            sparkHealth = 100f
            engineTempC = 62f
        }
        sessionDistanceMeters = 0f
        particles.clear()
        trafficManager.configure(track, trafficDensity, twoWayTraffic)
    }

    fun refuelAndServiceAtPit() {
        fuelLiters = stats.spec.fuelCapacityLiters
        oilHealth = 100f
        tireHealth = 100f
        chainHealth = 100f
        sparkHealth = 100f
        engineTempC = (engineTempC - 18f).coerceAtLeast(75f)
        if (rpm < stats.spec.idleRpm) {
            rpm = stats.spec.idleRpm
        }
    }

    fun updateSettings(autoShiftEnabled: Boolean, wheelieAssistEnabled: Boolean) {
        autoShift = autoShiftEnabled
        wheelieAssist = wheelieAssistEnabled
    }

    fun shiftUp() {
        if (!stats.spec.isCvt && gear < stats.spec.gearRatios.size) {
            gear++
            shiftTransientTimer = 0.16f
        }
    }

    fun shiftDown() {
        if (!stats.spec.isCvt && gear > 1) {
            gear--
            shiftTransientTimer = 0.18f
            // Downshift blip & slipper clutch check
            val newRatio = stats.spec.gearRatios[gear - 1] * stats.finalDriveRatio
            val projectedRpm = (forwardSpeed / stats.spec.rearWheelRadiusM) * (60f / (2f * PI.toFloat())) * newRatio
            if (projectedRpm > stats.redlineRpm * 0.84f && stats.clutchSlipperFactor > 0.85f) {
                wheelSpinActive = true
                backfireTimer = 0.11f
                spawnExhaustFlame()
            }
        }
    }

    fun isInPitZone(worldX: Float = x, worldZ: Float = z): Boolean {
        if (RoadTrackGeometry.isCorridorTrack(track)) return false
        return worldX in -32f..-8f && worldZ in -34f..-12f
    }

    fun surfaceAt(worldX: Float, worldZ: Float): RoadSurface {
        return RoadTrackGeometry.surfaceAt(track, worldX, worldZ, twoWayTraffic)
    }

    fun terrainHeightAt(worldX: Float, worldZ: Float = 0f): Float {
        return RoadTrackGeometry.terrainHeightAt(track, worldX, worldZ, twoWayTraffic)
    }

    fun terrainSlopeAlongYaw(worldX: Float, worldZ: Float, headingRad: Float): Float {
        val eps = 0.28f
        val dx = cos(headingRad) * eps
        val dz = sin(headingRad) * eps
        val h1 = terrainHeightAt(worldX + dx, worldZ + dz)
        val h0 = terrainHeightAt(worldX - dx, worldZ - dz)
        return atan2(h1 - h0, 2f * eps)
    }

    private fun computeTireGripFactor(surface: RoadSurface): Float {
        val tireBase = when (surface) {
            RoadSurface.ASPHALT_DRY, RoadSurface.CONCRETE_STUNT -> stats.tires.asphaltGrip
            RoadSurface.ASPHALT_WET -> stats.tires.asphaltGrip * 0.72f + if (stats.tires == TireCompound.COMMUTER) 0.14f else 0f
            RoadSurface.DIRT_GRAVEL, RoadSurface.GRASS_SHOULDER -> stats.tires.dirtGrip
        }
        val wearFactor = 0.72f + 0.28f * (tireHealth / 100f)
        return (surface.gripMultiplier * tireBase * track.gripFactor * wearFactor).coerceIn(0.32f, 1.55f)
    }

    fun step(dtSeconds: Float, inputs: ControlInputs): RideTelemetry {
        val clampedDt = dtSeconds.coerceIn(0.001f, 0.05f)
        val subSteps = 4
        val h = clampedDt / subSteps

        if (!crashed) {
            for (i in 0 until subSteps) {
                stepPhysics(h, inputs)
                if (crashed) break
            }
            trafficManager.step(clampedDt, x, forwardSpeed)
            evaluateTrafficInteraction()
        } else {
            trafficManager.step(clampedDt, x, 0f)
        }

        if (nearMissBannerTimer > 0f) nearMissBannerTimer = (nearMissBannerTimer - clampedDt).coerceAtLeast(0f)
        if (sideBrushCooldown > 0f) sideBrushCooldown = (sideBrushCooldown - clampedDt).coerceAtLeast(0f)
        if (shiftTransientTimer > 0f) shiftTransientTimer = (shiftTransientTimer - clampedDt).coerceAtLeast(0f)

        updateParticles(clampedDt)

        val surface = surfaceAt(x, z)
        val effGrip = computeTireGripFactor(surface)
        val speedMs = sqrt(forwardSpeed * forwardSpeed + vy * vy)
        val speedKmh = speedMs * 3.6f
        val pitchDeg = (pitchRad * 180f / PI.toFloat())
        val rollDeg = (rollRad * 180f / PI.toFloat())

        val rearGroundY = terrainHeightAt(x, z) + stats.spec.rearWheelRadiusM
        val rearGrounded = y <= rearGroundY + 0.06f

        val frontX = x + stats.spec.wheelbaseM * cos(pitchRad) * cos(yawRad)
        val frontZ = z + stats.spec.wheelbaseM * cos(pitchRad) * sin(yawRad)
        val frontY = y + stats.spec.wheelbaseM * sin(pitchRad)
        val frontGroundY = terrainHeightAt(frontX, frontZ) + stats.spec.frontWheelRadiusM
        val frontGrounded = frontY <= frontGroundY + 0.07f

        val wheelieActive = !crashed && rearGrounded && !frontGrounded && pitchDeg > 13f && speedKmh > 6f
        val stoppieActive = !crashed && frontGrounded && !rearGrounded && pitchDeg < -10f && speedKmh > 10f
        val scrapeActive = !crashed && rearGrounded && pitchDeg >= 81f && speedKmh > 12f
        val airActive = !crashed && !rearGrounded && !frontGrounded && (y - rearGroundY) > 0.28f
        val inPit = isInPitZone(x, z)
        val outOfFuel = fuelLiters <= 0.01f
        val lowFuel = fuelLiters < stats.spec.fuelCapacityLiters * 0.18f

        val targetDist = gameMode.targetDistanceMeters ?: 0f
        val remainingDist = if (targetDist > 0f) (targetDist - sessionDistanceMeters).coerceAtLeast(0f) else 0f

        val activeLabel = when {
            crashed -> "CAÍDA"
            modeCompleted -> "¡META COMPLETADA!"
            outOfFuel -> "SIN GASOLINA • VE A GASOLINERA"
            nearMissBannerTimer > 0f -> "¡ROSÓN +$lastNearMissBonus PTS!"
            inPit && speedKmh < 8f -> "PIT STOP LISTO"
            scrapeActive -> "¡RASPÃO EXTREMO!"
            pegScrapeActive -> "¡ROZANDO ESTRIBERA!"
            wheelieActive && pitchDeg in 54f..76f -> "¡PUNTO DE EQUILIBRIO!"
            wheelieActive && speedKmh >= 120f -> "¡GRAU EN ALTA!"
            wheelieActive -> "¡GRAU!"
            stoppieActive -> "¡RL / STOPPIE!"
            airActive -> "¡EN EL AIRE!"
            wheelSpinActive && surface == RoadSurface.DIRT_GRAVEL -> "¡DERRAPE EN LASTRE!"
            wheelSpinActive -> "¡PATINANDO LLANTA!"
            engineTempC >= 114f -> "¡MOTOR CALIENTE!"
            limiterPhase > 0f && inputs.throttle > 0.7f -> "¡CORTE DE GIRO!"
            else -> ""
        }

        return RideTelemetry(
            xMeters = x,
            yMeters = y,
            zMeters = z,
            yawRad = yawRad,
            rollDeg = rollDeg,
            steerAngleDeg = steerRad * 180f / PI.toFloat(),
            speedMs = speedMs,
            speedKmh = speedKmh,
            pitchDeg = pitchDeg,
            angularVelDegSec = pitchVel * 180f / PI.toFloat(),
            rpm = rpm,
            redlineRpm = stats.redlineRpm,
            gear = gear,
            maxGear = stats.spec.gearRatios.size,
            frontSuspComp = frontSuspComp,
            rearSuspComp = rearSuspComp,
            frontLoadPct = frontLoadPct,
            rearLoadPct = rearLoadPct,
            wheelRotationRad = wheelAngleRad,
            rearGrounded = rearGrounded,
            frontGrounded = frontGrounded,
            revLimiterActive = limiterPhase > 0f,
            backfireTimer = backfireTimer,
            scrapeActive = scrapeActive,
            pegScrapeActive = pegScrapeActive,
            wheelieActive = wheelieActive,
            stoppieActive = stoppieActive,
            airActive = airActive,
            wheelSpinActive = wheelSpinActive,
            isEngineBraking = isEngineBraking,
            engineLoad = appliedThrottle,
            shiftTransientTimer = shiftTransientTimer,
            currentSurface = surface,
            effectiveGrip = effGrip,
            engineTempC = engineTempC,
            overheating = engineTempC >= 114f,
            fuelLiters = fuelLiters,
            fuelCapacityLiters = stats.spec.fuelCapacityLiters,
            lowFuel = lowFuel,
            outOfFuel = outOfFuel,
            oilHealthPct = oilHealth,
            tireHealthPct = tireHealth,
            chainHealthPct = chainHealth,
            sparkPlugHealthPct = sparkHealth,
            sessionDistanceKm = sessionDistanceMeters / 1000f,
            inPitZone = inPit,
            currentWheelieMeters = wheelieMeters,
            maxWheelieMeters = maxWheelieMeters,
            maxAngleDeg = maxAngleDeg,
            topSpeedKmh = topSpeedKmh,
            activeComboPoints = comboPoints.toInt(),
            comboMultiplier = comboMultiplier,
            totalScore = totalScore,
            activeStuntLabel = activeLabel,
            crashed = crashed,
            crashMessage = crashMessage,
            leanInput = inputs.leanInput,
            throttleInput = appliedThrottle,
            steerInput = inputs.steerInput,
            gameMode = gameMode,
            elapsedRunSec = elapsedRunSec,
            zeroToHundredSec = zeroToHundredSec,
            quarterMileSec = quarterMileSec,
            timeTrialRemainingDistM = remainingDist,
            modeCompleted = modeCompleted,
            nearMissCount = nearMissCount,
            lastNearMissBonus = lastNearMissBonus,
            nearMissBannerTimer = nearMissBannerTimer
        )
    }

    private fun evaluateTrafficInteraction() {
        val rearGroundY = terrainHeightAt(x, z) + stats.spec.rearWheelRadiusM
        val grounded = y < rearGroundY + 1.25f
        when (val result = trafficManager.evaluateInteraction(x, z, forwardSpeed, grounded)) {
            TrafficInteractionResult.None -> Unit
            is TrafficInteractionResult.NearMiss -> {
                nearMissCount++
                val modeMult = if (gameMode == GameMode.ENDLESS_TRAFFIC || gameMode == GameMode.TWO_WAY_CHALLENGE) 1.35f else 1.0f
                val pts = (result.bonusPoints * modeMult).toInt()
                lastNearMissBonus = pts
                nearMissBannerTimer = 1.6f
                totalScore += pts
                comboPoints += pts * 0.45f
                comboGraceTimer = 1.6f
            }
            is TrafficInteractionResult.SideBrush -> {
                if (sideBrushCooldown <= 0f) {
                    sideBrushCooldown = 0.55f
                    forwardSpeed *= result.speedPenaltyFactor
                    lateralSlideVel += result.lateralImpulseMs
                    comboPoints = 0f
                    comboMultiplier = 1
                    spawnAsphaltSpark()
                }
            }
            is TrafficInteractionResult.HardCrash -> {
                crashed = true
                crashMessage = "¡Colisión frontal con ${result.vehicleLabel}!"
            }
        }
    }

    private fun stepPhysics(dt: Float, inputs: ControlInputs) {
        val spec = stats.spec
        val riderMass = 74f
        val totalMass = stats.massKg + riderMass
        val g = 9.81f
        val surface = surfaceAt(x, z)
        val effGrip = computeTireGripFactor(surface)

        val rearGroundY = terrainHeightAt(x, z) + spec.rearWheelRadiusM
        val rearGrounded = y <= rearGroundY + 0.03f

        val frontX = x + spec.wheelbaseM * cos(pitchRad) * cos(yawRad)
        val frontZ = z + spec.wheelbaseM * cos(pitchRad) * sin(yawRad)
        val frontY = y + spec.wheelbaseM * sin(pitchRad)
        val frontGroundY = terrainHeightAt(frontX, frontZ) + spec.frontWheelRadiusM
        val frontGrounded = frontY <= frontGroundY + 0.04f

        val hasFuel = fuelLiters > 0.005f
        val rawThrottle = if (hasFuel) inputs.throttle.coerceIn(0f, 1f) else 0f
        // Progressive throttle response tuned by Carburetor / EFI system
        appliedThrottle += (rawThrottle - appliedThrottle) * (dt * stats.throttleResponseRate).coerceAtMost(1f)
        val effectiveThrottle = appliedThrottle

        // Start mode clock once rider gives gas or rolls
        if (!runStarted && (rawThrottle > 0.08f || forwardSpeed > 1.2f)) {
            runStarted = true
        }
        if (runStarted && !modeCompleted) {
            elapsedRunSec += dt
        }

        // Detect clutch dump ("embreagem")
        if (inputs.clutchHeld && effectiveThrottle > 0.35f) {
            clutchDumpBoost = (((rpm - spec.idleRpm) / (stats.redlineRpm - spec.idleRpm)) * stats.clutchLaunchMultiplier)
                .coerceIn(0f, 1.45f)
        } else if (!inputs.clutchHeld && clutchDumpBoost > 0f) {
            clutchDumpBoost = (clutchDumpBoost - dt * 2.8f).coerceAtLeast(0f)
        }

        // Transmission ratio
        val gearRatio = if (spec.isCvt) {
            val speedNorm = (forwardSpeed / 38f).coerceIn(0f, 1f)
            2.65f - speedNorm * 1.65f
        } else {
            spec.gearRatios[(gear - 1).coerceIn(0, spec.gearRatios.lastIndex)]
        }
        val totalDriveRatio = gearRatio * stats.finalDriveRatio

        val wheelRpm = (forwardSpeed / spec.rearWheelRadiusM) * (60f / (2f * PI.toFloat()))
        val coupledEngineRpm = (wheelRpm * totalDriveRatio).coerceAtLeast(if (hasFuel) spec.idleRpm else 0f)

        // Engine RPM response with flywheel inertia
        if (!hasFuel) {
            rpm += (0f - rpm) * (dt * 2.8f).coerceAtMost(1f)
        } else if (inputs.clutchHeld || !rearGrounded) {
            val targetFreeRpm = spec.idleRpm + effectiveThrottle * (stats.redlineRpm * 1.02f - spec.idleRpm)
            val rate = if (targetFreeRpm > rpm) 6.5f else 3.2f
            rpm += (targetFreeRpm - rpm) * (dt * rate).coerceAtMost(1f)
        } else {
            val spinBonus = if (wheelSpinActive) effectiveThrottle * 1450f else effectiveThrottle * 580f
            val slipTarget = coupledEngineRpm + spinBonus
            rpm += (slipTarget - rpm) * (dt * 12f).coerceAtMost(1f)
            rpm = rpm.coerceAtLeast(spec.idleRpm)
        }

        // Auto-shift
        if (autoShift && hasFuel && !spec.isCvt && rearGrounded && !inputs.clutchHeld) {
            if (rpm > stats.redlineRpm * 0.92f && gear < spec.gearRatios.size) {
                gear++
                rpm *= 0.76f
                shiftTransientTimer = 0.14f
            } else if (rpm < stats.redlineRpm * 0.34f && gear > 1 && forwardSpeed < 22f) {
                gear--
                rpm *= 1.24f
                shiftTransientTimer = 0.14f
            }
        }

        // Rev Limiter ("Corte de Giro")
        var powerCut = 1f
        if (hasFuel && rpm >= stats.redlineRpm * 0.97f && effectiveThrottle > 0.3f) {
            limiterPhase += dt * 45f
            val cutCycle = sin(limiterPhase)
            if (cutCycle > 0f) {
                powerCut = 0.08f
                rpm = stats.redlineRpm * (0.955f + 0.03f * cutCycle)
                if (Random.nextFloat() < (0.20f + stats.exhaust.decelPopProb * 0.35f)) {
                    backfireTimer = 0.09f
                    spawnExhaustFlame()
                }
            } else {
                rpm = stats.redlineRpm * 0.99f
            }
        } else {
            limiterPhase = 0f
        }

        // Off-throttle exhaust decel pops (tuned by real exhaust brand!)
        if (hasFuel && prevThrottle > 0.50f && effectiveThrottle < 0.1f && rpm > stats.redlineRpm * 0.50f) {
            if (Random.nextFloat() < stats.exhaust.decelPopProb) {
                backfireTimer = 0.14f
                spawnExhaustFlame()
            }
        }
        prevThrottle = effectiveThrottle
        if (backfireTimer > 0f) backfireTimer = (backfireTimer - dt).coerceAtLeast(0f)

        // Thermal, Fuel & Mechanical Wear simulation (honoring carburetor & compression multipliers!)
        if (hasFuel) {
            val rpmRatio = (rpm / stats.redlineRpm).coerceIn(0.08f, 1.05f)
            val burnRateLitersPerSec = (0.00018f + (spec.displacementCc / 1000f) * 0.0014f) *
                (0.25f + rpmRatio * 0.95f) * (0.35f + effectiveThrottle * 0.95f) * stats.fuelBurnMultiplier
            fuelLiters = (fuelLiters - burnRateLitersPerSec * dt).coerceAtLeast(0f)

            val heatGen = (0.9f + rpmRatio * rpmRatio * 5.2f + if (limiterPhase > 0f) 5.5f else 0f) *
                (1.22f - 0.22f * (oilHealth / 100f)) * stats.thermalHeatMultiplier
            val airCooling = (0.45f + (forwardSpeed / 24f) * 1.85f) * ((engineTempC - 30f) / 68f).coerceAtLeast(0.1f)
            engineTempC = (engineTempC + (heatGen - airCooling) * dt * 1.4f).coerceIn(38f, 128f)
        } else {
            engineTempC = (engineTempC - dt * 1.8f).coerceAtLeast(32f)
        }

        val thermalPowerFactor = if (engineTempC > 114f) 0.86f else 1f

        // 7-point Torque Curve modulated by CamProfile low-end/top-end split
        val rpmNorm = ((rpm - spec.idleRpm) / (stats.redlineRpm - spec.idleRpm)).coerceIn(0f, 1.05f)
        val baseCurve = MotorcycleTechSpecs.sampleTorqueCurve(stats.techSheet.torqueCurve, rpmNorm)
        val camShapedCurve = if (rpmNorm < stats.peakTorqueRpmRatio) {
            baseCurve * stats.lowEndTorqueMult
        } else {
            baseCurve * stats.topEndTorqueMult
        }

        val engineTorque = if (inputs.clutchHeld || !hasFuel) {
            0f
        } else {
            stats.maxTorqueNm * camShapedCurve * effectiveThrottle * powerCut * thermalPowerFactor
        }

        // Engine braking when off throttle in gear
        isEngineBraking = !inputs.clutchHeld && effectiveThrottle < 0.08f && rearGrounded && forwardSpeed > 1.8f
        val engineBrakeForce = if (isEngineBraking && !spec.isCvt) {
            val downshiftFactor = stats.clutchSlipperFactor
            (stats.engineBrakingFactor * totalDriveRatio * (0.35f + rpmNorm * 0.85f) * downshiftFactor * 16f)
                .coerceAtMost(totalMass * g * effGrip * 0.45f)
        } else if (isEngineBraking && spec.isCvt) {
            18f
        } else 0f

        val wheelTorque = engineTorque * totalDriveRatio * (1f + clutchDumpBoost * 0.85f)
        val maxRearNormalForce = totalMass * g * (rearLoadPct / 100f).coerceIn(0.35f, 1.0f)
        val maxGripForce = maxRearNormalForce * effGrip * 1.48f

        var driveForce = 0f
        wheelSpinActive = false
        if (rearGrounded) {
            val rawForce = wheelTorque / spec.rearWheelRadiusM
            if (rawForce > maxGripForce && forwardSpeed < 38f) {
                wheelSpinActive = true
                driveForce = maxGripForce * 0.92f
                if (Random.nextFloat() < 0.35f) {
                    spawnSurfaceParticle(surface)
                }
            } else {
                driveForce = rawForce.coerceAtMost(maxGripForce)
            }
        }

        // Brakes (capped by tire grip too!)
        val rawRearBrake = if (rearGrounded) (inputs.rearBrake * stats.rearBrakeTorqueNm) / spec.rearWheelRadiusM else 0f
        val rawFrontBrake = if (frontGrounded) (inputs.frontBrake * stats.frontBrakeTorqueNm) / spec.frontWheelRadiusM else 0f
        val rearBrakeForce = rawRearBrake.coerceAtMost(totalMass * g * effGrip * 0.85f)
        val frontBrakeForce = rawFrontBrake.coerceAtMost(totalMass * g * effGrip * 1.15f)

        val aeroDrag = 0.5f * 1.225f * stats.dragCoeffArea * forwardSpeed * abs(forwardSpeed)
        val rollingResistance = if (rearGrounded || frontGrounded) {
            totalMass * g * surface.rollingResistance
        } else 0f

        val slope = terrainSlopeAlongYaw(x, z, yawRad)
        val gravitySlopeForce = totalMass * g * sin(slope)

        val netFx = driveForce -
            (if (forwardSpeed > 0.1f) rearBrakeForce + frontBrakeForce + rollingResistance + engineBrakeForce else 0f) -
            aeroDrag - gravitySlopeForce

        val accelMs2 = netFx / totalMass
        forwardSpeed = (forwardSpeed + accelMs2 * dt).coerceAtLeast(0f)

        // Steering, Rake/Trail & Gyroscopic Lean Physics
        val maxSafeLeanDeg = (37f + effGrip * 11.5f).coerceIn(36f, 52f)
        val targetRoll = if (forwardSpeed > 1.2f) {
            val speedFactor = (forwardSpeed / 18f).coerceIn(0.25f, 1.0f)
            inputs.steerInput * (maxSafeLeanDeg * PI.toFloat() / 180f) * speedFactor
        } else {
            inputs.steerInput * 0.12f
        }
        val gyroStabilize = (1f + (forwardSpeed / 36f) * stats.gyroInertiaFactor * 0.35f).coerceIn(1f, 1.7f)
        val rakeTurnResponsiveness = (27f / stats.rakeDeg.coerceIn(21f, 32f)).coerceIn(0.82f, 1.22f)
        val rollRate = if (rearGrounded && frontGrounded) {
            (4.8f * rakeTurnResponsiveness / gyroStabilize).coerceIn(2.6f, 6.2f)
        } else 2.0f

        rollRad += (targetRoll - rollRad) * (dt * rollRate).coerceAtMost(1f)
        steerRad += ((inputs.steerInput * 0.36f * (1f - (forwardSpeed / 45f).coerceIn(0f, 0.75f))) - steerRad) * (dt * 9f).coerceAtMost(1f)

        val absRollDeg = abs(rollRad * 180f / PI.toFloat())
        pegScrapeActive = !crashed && rearGrounded && frontGrounded && absRollDeg >= 41f && forwardSpeed > 8f
        if (pegScrapeActive && Random.nextFloat() < 0.45f) {
            spawnFootpegSpark(if (rollRad >= 0f) 1f else -1f)
        }

        if (absRollDeg > maxSafeLeanDeg + 2.5f && effGrip < 0.72f && forwardSpeed > 12f) {
            overLeanTimer += dt
            if (overLeanTimer > 0.38f) {
                crashed = true
                crashMessage = "¡Pérdida de adherencia en curva! (Lowside por falta de grip)"
            }
        } else {
            overLeanTimer = (overLeanTimer - dt * 2f).coerceAtLeast(0f)
        }

        if (forwardSpeed > 0.4f && (rearGrounded || frontGrounded)) {
            val desiredTurnRate = if (forwardSpeed > 3f) {
                (g * sin(rollRad) / forwardSpeed.coerceAtLeast(4.5f)) * 1.15f * rakeTurnResponsiveness
            } else {
                inputs.steerInput * 0.85f
            }
            val maxLateralTurnRate = (effGrip * g) / forwardSpeed.coerceAtLeast(5f)
            val actualTurnRate = desiredTurnRate.coerceIn(-maxLateralTurnRate, maxLateralTurnRate)
            yawRad += actualTurnRate * dt
            if (abs(desiredTurnRate) > maxLateralTurnRate * 0.96f && forwardSpeed > 8f) {
                wheelSpinActive = true
                if (Random.nextFloat() < 0.3f) spawnSurfaceParticle(surface)
            }
        }

        // Advance 3D Position + lateral brush velocity decay
        val stepDist = forwardSpeed * dt
        x += cos(yawRad) * stepDist - sin(yawRad) * lateralSlideVel * dt
        z += sin(yawRad) * stepDist + cos(yawRad) * lateralSlideVel * dt
        lateralSlideVel *= (1f - dt * 6f).coerceAtLeast(0f)

        // Boundary / Guardrail containment
        if (!RoadTrackGeometry.isCorridorTrack(track)) {
            if (abs(x) > 480f) x = x.coerceIn(-480f, 480f)
            if (abs(z) > 480f) z = z.coerceIn(-480f, 480f)
        } else {
            if (x < -12f) x = -12f
            val roadSample = RoadTrackGeometry.sampleAtWorld(track, x, z, twoWayTraffic)
            val guardrailLimit = roadSample.roadHalfWidthM + 3.4f
            if (abs(roadSample.lateralOffsetM) > guardrailLimit) {
                val sign = if (roadSample.lateralOffsetM > 0f) 1f else -1f
                val clampedLat = sign * guardrailLimit
                val tangent = roadSample.tangentYawRad
                z = roadSample.centerZ + clampedLat / cos(tangent).coerceAtLeast(0.5f)
                // Gently steer back onto road tangent on guardrail scrape
                yawRad += (tangent - yawRad) * (dt * 6f).coerceAtMost(1f)
                forwardSpeed *= (1f - dt * 0.45f).coerceAtLeast(0.5f)
                if (Random.nextFloat() < 0.5f) spawnAsphaltSpark()
            }
        }

        sessionDistanceMeters += stepDist
        wheelAngleRad += (forwardSpeed / spec.rearWheelRadiusM) * dt

        // Mode & Drag Telemetry milestones
        val kmh = forwardSpeed * 3.6f
        if (kmh > topSpeedKmh) topSpeedKmh = kmh
        if (runStarted && zeroToHundredSec <= 0f && kmh >= 100f) {
            zeroToHundredSec = elapsedRunSec
        }
        if (runStarted && quarterMileSec <= 0f && sessionDistanceMeters >= 400f) {
            quarterMileSec = elapsedRunSec
        }
        val targetDist = gameMode.targetDistanceMeters
        if (targetDist != null && !modeCompleted && sessionDistanceMeters >= targetDist) {
            modeCompleted = true
        }

        // Mechanical Wear increments
        val kmStep = stepDist / 1000f
        if (kmStep > 0f) {
            val heatMult = if (engineTempC > 108f) 2.2f else 1.0f
            oilHealth = (oilHealth - kmStep * 0.28f * heatMult).coerceAtLeast(0f)
            tireHealth = (tireHealth - kmStep * 0.32f * stats.tires.wearRate * (if (wheelSpinActive) 2.5f else 1f)).coerceAtLeast(0f)
            chainHealth = (chainHealth - kmStep * 0.22f * (if (clutchDumpBoost > 0.3f) 2.2f else 1f)).coerceAtLeast(0f)
            sparkHealth = (sparkHealth - kmStep * 0.16f * (if (limiterPhase > 0f) 2.5f else 1f)).coerceAtLeast(0f)
        }

        // Vertical & Terrain tracking
        if (rearGrounded) {
            val targetVy = forwardSpeed * sin(slope)
            if (vy < targetVy - 1.4f) {
                rearSuspComp = (rearSuspComp + abs(vy - targetVy) * 0.14f).coerceIn(0f, 1f)
            }
            y = rearGroundY
            vy = targetVy
        } else {
            vy -= g * dt
            y += vy * dt
            if (y < rearGroundY) {
                y = rearGroundY
                vy = forwardSpeed * sin(slope)
            }
        }

        // Weight Transfer & Suspension Compression
        val pitchFactor = (pitchRad / 1.1f).coerceIn(-0.4f, 0.9f)
        val dynamicRearLoad = (0.52f + (accelMs2 / g) * 0.24f + pitchFactor * 0.45f).coerceIn(0.10f, 0.98f)
        rearLoadPct = (dynamicRearLoad * 100f).toInt()
        frontLoadPct = 100 - rearLoadPct

        val accelSquat = (driveForce / (totalMass * g)) * 0.45f
        val brakeDive = (frontBrakeForce / (totalMass * g)) * 0.65f
        val bumpJitter = if (forwardSpeed > 3f) sin(x * 0.7f + z * 0.7f) * surface.bumpRoughness * 0.25f else 0f
        val targetRearComp = if (rearGrounded) (0.18f + accelSquat + bumpJitter).coerceIn(0.05f, 0.95f) else 0.02f
        val targetFrontComp = if (frontGrounded) (0.18f + brakeDive - accelSquat * 0.5f + bumpJitter).coerceIn(0.02f, 0.98f) else 0.02f
        rearSuspComp += (targetRearComp - rearSuspComp) * (dt * 12f).coerceAtMost(1f)
        frontSuspComp += (targetFrontComp - frontSuspComp) * (dt * 14f).coerceAtMost(1f)

        // Pitch (Wheelie & Stoppie Rotational Dynamics)
        val momentOfInertia = totalMass * (spec.comHeightM * spec.comHeightM + 0.30f)
        val dynamicComX = (spec.comOffsetFromRearM + inputs.leanInput * 0.20f)
            .coerceIn(0.20f, spec.wheelbaseM * 0.78f)
        val comH = spec.comHeightM + 0.18f

        val drivePitchTorque = driveForce * comH * 1.18f
        val clutchPopTorque = if (!inputs.clutchHeld && clutchDumpBoost > 0.25f && rearGrounded) {
            clutchDumpBoost * 460f
        } else 0f
        val gravityTorque = -totalMass * g * (dynamicComX * cos(pitchRad) - comH * sin(pitchRad))
        val rearBrakePitchTorque = if (rearGrounded && pitchRad > 0.05f) {
            -inputs.rearBrake * stats.rearBrakeTorqueNm * 1.25f
        } else 0f
        val frontBrakePitchTorque = if (frontGrounded && forwardSpeed > 4.5f) {
            -inputs.frontBrake * stats.frontBrakeTorqueNm * 0.72f * (1f + inputs.leanInput.coerceAtLeast(0f) * 0.45f)
        } else 0f
        val riderLeanTorque = -inputs.leanInput * 340f

        val pitchDegNow = pitchRad * 180f / PI.toFloat()
        val assistDamping = if (wheelieAssist && pitchDegNow in 35f..78f) {
            -pitchVel * 220f + (58f - pitchDegNow) * 3.5f
        } else {
            -pitchVel * 32f
        }

        val totalPitchTorque = drivePitchTorque + clutchPopTorque + gravityTorque +
            rearBrakePitchTorque + frontBrakePitchTorque + riderLeanTorque + assistDamping

        val pitchAccel = totalPitchTorque / momentOfInertia
        pitchVel += pitchAccel * dt
        pitchRad += pitchVel * dt

        val minPitch = slope - 0.01f
        if (rearGrounded && frontGrounded && pitchRad < minPitch && inputs.frontBrake < 0.25f) {
            pitchRad = minPitch
            if (pitchVel < 0f) pitchVel = 0f
        }

        if (pitchRad < -0.1f && frontGrounded) {
            if (pitchRad < -1.12f) {
                crashed = true
                crashMessage = "¡Saliste por encima del manillar! (RL pasado)"
            }
        } else if (pitchRad < minPitch && forwardSpeed < 4.5f) {
            pitchRad = minPitch
            if (pitchVel < 0f) pitchVel = 0f
        }

        // Tail scrape & Loop-out crash
        val deg = pitchRad * 180f / PI.toFloat()
        if (deg in 81f..95f && rearGrounded) {
            forwardSpeed = (forwardSpeed - 2.4f * dt).coerceAtLeast(0f)
            if (pitchVel > 0f) pitchVel *= 0.90f
            if (forwardSpeed > 3.5f && Random.nextFloat() < 0.65f) {
                spawnAsphaltSpark()
            }
        }
        if (deg > 97f) {
            crashed = true
            crashMessage = "¡Te pasaste de ángulo y diste la vuelta! (Virou)"
        }

        // Update Stunt Combo & Telemetry Bests
        val isWheelie = rearGrounded && !frontGrounded && deg > 14f && kmh > 6f
        val isStoppie = frontGrounded && !rearGrounded && deg < -10f && kmh > 10f
        val isAir = !rearGrounded && !frontGrounded && (y - rearGroundY) > 0.28f

        val skillBonusMult = if (gameMode == GameMode.STUNT_SKILL) 1.45f else 1.0f
        if (isWheelie) {
            wheelieMeters += forwardSpeed * dt
            if (wheelieMeters > maxWheelieMeters) maxWheelieMeters = wheelieMeters
            if (deg > maxAngleDeg) maxAngleDeg = deg
            val angleBonus = when {
                deg >= 81f -> 3.2f
                deg in 52f..76f -> 2.1f
                else -> 1.2f
            }
            val speedBonus = (1f + kmh / 95f)
            comboPoints += (forwardSpeed * dt * 28f * angleBonus * speedBonus * skillBonusMult)
            comboMultiplier = (1 + (wheelieMeters / 35f).toInt()).coerceIn(1, 8)
            comboGraceTimer = 1.15f
        } else if (isStoppie) {
            stoppieSeconds += dt
            comboPoints += (forwardSpeed * dt * 36f * skillBonusMult)
            comboMultiplier = comboMultiplier.coerceAtLeast(2)
            comboGraceTimer = 1.0f
        } else if (isAir) {
            airSeconds += dt
            comboPoints += dt * 220f * skillBonusMult
            comboGraceTimer = 1.0f
        } else {
            wheelieMeters = 0f
            if (comboGraceTimer > 0f) {
                comboGraceTimer -= dt
            } else if (comboPoints > 0f) {
                totalScore += (comboPoints * comboMultiplier).toLong()
                comboPoints = 0f
                comboMultiplier = 1
            }
        }

        // High-speed Cafe Racer traffic bonus points
        if (trafficDensity != TrafficDensity.NONE && kmh > 110f && !crashed) {
            totalScore += ((kmh - 105f) * dt * 0.4f).toLong().coerceAtLeast(0L)
        }

        if (hasFuel && effectiveThrottle > 0.6f && Random.nextFloat() < 0.22f) {
            spawnExhaustSmoke()
        }
    }

    private fun spawnExhaustFlame() {
        val tailX = x - 0.55f * cos(pitchRad) * cos(yawRad)
        val tailZ = z - 0.55f * cos(pitchRad) * sin(yawRad)
        val tailY = y + 0.35f - 0.55f * sin(pitchRad)
        particles.add(
            Particle(
                x = tailX, y = tailY, z = tailZ,
                vx = cos(yawRad) * (forwardSpeed - 3.5f),
                vy = -2.2f * sin(pitchRad) + (Random.nextFloat() - 0.5f),
                vz = sin(yawRad) * (forwardSpeed - 3.5f),
                life = 0.14f, maxLife = 0.14f, size = 11f, kind = ParticleKind.EXHAUST_FLAME
            )
        )
    }

    private fun spawnExhaustSmoke() {
        val tailX = x - 0.55f * cos(pitchRad) * cos(yawRad)
        val tailZ = z - 0.55f * cos(pitchRad) * sin(yawRad)
        val tailY = y + 0.30f - 0.55f * sin(pitchRad)
        particles.add(
            Particle(
                x = tailX, y = tailY, z = tailZ,
                vx = cos(yawRad) * (forwardSpeed - 2.0f),
                vy = 0.6f + Random.nextFloat() * 0.5f,
                vz = sin(yawRad) * (forwardSpeed - 2.0f),
                life = 0.40f, maxLife = 0.40f, size = 8f, kind = ParticleKind.EXHAUST_SMOKE
            )
        )
    }

    private fun spawnAsphaltSpark() {
        val tailX = x - 0.70f * cos(pitchRad) * cos(yawRad)
        val tailZ = z - 0.70f * cos(pitchRad) * sin(yawRad)
        val tailY = terrainHeightAt(tailX, tailZ) + 0.04f
        particles.add(
            Particle(
                x = tailX, y = tailY, z = tailZ,
                vx = cos(yawRad) * (forwardSpeed * 0.25f - 4f) + (Random.nextFloat() - 0.5f) * 2f,
                vy = 1.4f + Random.nextFloat() * 3.0f,
                vz = sin(yawRad) * (forwardSpeed * 0.25f - 4f) + (Random.nextFloat() - 0.5f) * 2f,
                life = 0.30f, maxLife = 0.35f, size = 4f, kind = ParticleKind.ASPHALT_SPARK
            )
        )
    }

    private fun spawnFootpegSpark(sideSign: Float) {
        val rightX = -sin(yawRad)
        val rightZ = cos(yawRad)
        val pegX = x + cos(yawRad) * 0.42f + rightX * (0.28f * sideSign)
        val pegZ = z + sin(yawRad) * 0.42f + rightZ * (0.28f * sideSign)
        val pegY = terrainHeightAt(pegX, pegZ) + 0.04f
        particles.add(
            Particle(
                x = pegX, y = pegY, z = pegZ,
                vx = cos(yawRad) * (forwardSpeed * 0.3f - 3f) + (Random.nextFloat() - 0.5f) * 1.8f,
                vy = 1.1f + Random.nextFloat() * 2.4f,
                vz = sin(yawRad) * (forwardSpeed * 0.3f - 3f) + (Random.nextFloat() - 0.5f) * 1.8f,
                life = 0.26f, maxLife = 0.30f, size = 3.5f, kind = ParticleKind.ASPHALT_SPARK
            )
        )
    }

    private fun spawnSurfaceParticle(surface: RoadSurface) {
        val kind = if (surface == RoadSurface.DIRT_GRAVEL || surface == RoadSurface.GRASS_SHOULDER) {
            ParticleKind.DIRT_DUST
        } else {
            ParticleKind.TIRE_SMOKE
        }
        particles.add(
            Particle(
                x = x, y = y - stats.spec.rearWheelRadiusM + 0.06f, z = z,
                vx = -cos(yawRad) * 2.5f + (Random.nextFloat() - 0.5f) * 1.6f,
                vy = 0.9f + Random.nextFloat() * 0.9f,
                vz = -sin(yawRad) * 2.5f + (Random.nextFloat() - 0.5f) * 1.6f,
                life = 0.42f, maxLife = 0.42f, size = 9f, kind = kind
            )
        )
    }

    private fun updateParticles(dt: Float) {
        val iter = particles.iterator()
        while (iter.hasNext()) {
            val p = iter.next()
            p.life -= dt
            if (p.life <= 0f) {
                iter.remove()
            } else {
                p.x += p.vx * dt
                p.y += p.vy * dt
                p.z += p.vz * dt
                if (p.kind == ParticleKind.ASPHALT_SPARK) {
                    p.vy -= 9.81f * dt
                }
            }
        }
        if (particles.size > 90) {
            particles.subList(0, particles.size - 90).clear()
        }
    }

    fun bankCurrentCombo() {
        if (comboPoints > 0f && !crashed) {
            totalScore += (comboPoints * comboMultiplier).toLong()
            comboPoints = 0f
            comboMultiplier = 1
        }
    }
}
