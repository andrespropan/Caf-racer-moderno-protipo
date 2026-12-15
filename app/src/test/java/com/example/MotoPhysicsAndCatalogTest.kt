package com.example

import com.example.audio.EngineCombustionProfile
import com.example.audio.EngineSoundCharacter
import com.example.render3d.MotorcycleVisualProfile
import com.example.data.model.BikeCategory
import com.example.data.model.CamProfile
import com.example.data.model.ClutchPackType
import com.example.data.model.ExhaustCatalog
import com.example.data.model.EngineType
import com.example.data.model.FuelSystemType
import com.example.data.model.GameMode
import com.example.data.model.MotorcycleCatalog
import com.example.data.model.MotorcycleTechSpecs
import com.example.data.model.RoadSurface
import com.example.data.model.SpecSourceStatus
import com.example.data.model.SprocketRatio
import com.example.data.model.TireCompound
import com.example.data.model.TrafficDensity
import com.example.physics.ControlInputs
import com.example.physics.MotoPhysicsEngine
import com.example.physics.RoadTrackGeometry
import com.example.physics.TrafficInteractionResult
import com.example.physics.TrafficManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MotoPhysicsAndCatalogTest {

    @Test
    fun catalogContainsOver100RealCostaRicaAndGlobalBikes() {
        val bikes = MotorcycleCatalog.bikes
        assertTrue("Expected >100 bikes, got ${bikes.size}", bikes.size >= 105)
        assertEquals("Expected the complete 115-bike catalog", 115, bikes.size)
        assertEquals("Expected all bike IDs to be unique", bikes.size, bikes.map { it.id }.toSet().size)
        assertTrue(bikes.any { it.category == BikeCategory.SCOOTER })
        assertTrue(bikes.any { it.category == BikeCategory.COMMUTER })
        assertTrue(bikes.any { it.category == BikeCategory.DIRT_BIKE })
        assertTrue(bikes.any { it.category == BikeCategory.STREET })
        assertTrue(bikes.any { it.category == BikeCategory.SUPERBIKE })
        assertTrue(bikes.count { it.popularInCostaRica } >= 40)
        assertTrue("Expected 4 starter bikes", bikes.count { it.starterUnlocked } == 4)
    }

    @Test
    fun realExhaustAndPerformanceUpgradesIncreaseTorqueWeightAndAudioProfile() {
        val spec = MotorcycleCatalog.findBike("cg_160_titan")
        val stock = MotorcycleCatalog.defaultConfigFor(spec)
        val tuned = stock.copy(
            engineLevel = 5L,
            exhaustLevel = 5L,
            ecuLevel = 5L,
            brakesLevel = 5L,
            exhaustBrandId = "AKRAPOVIC_TI_FULL",
            tireCompound = TireCompound.RACING_SLICK.name,
            sprocketSetup = SprocketRatio.SHORT_STUNT.name
        )

        val stockStats = MotorcycleCatalog.computeEffectiveStats(spec, stock)
        val tunedStats = MotorcycleCatalog.computeEffectiveStats(spec, tuned)

        assertTrue(tunedStats.maxTorqueNm > stockStats.maxTorqueNm)
        assertTrue(tunedStats.redlineRpm > stockStats.redlineRpm)
        assertTrue(tunedStats.massKg < stockStats.massKg)
        assertTrue(tunedStats.brakingScore > stockStats.brakingScore)
        assertTrue(ExhaustCatalog.exhausts.size >= 10)
        assertTrue(ExhaustCatalog.find("SC_PROJECT_CRT").decelPopProb > ExhaustCatalog.find("STOCK").decelPopProb)
    }

    @Test
    fun everyCatalogBikeHasAnIndividualSheetAndThreeReferencePaths() {
        val bikes = MotorcycleCatalog.bikes
        val sheets = bikes.map { it to MotorcycleTechSpecs.forSpec(it) }

        assertEquals(115, sheets.size)
        assertEquals(115, sheets.map { it.first.id }.toSet().size)
        assertTrue(
            "No catalog motorcycle should silently fall through to a generic class sheet",
            sheets.none { it.second.sourceStatus == SpecSourceStatus.ESTIMATED_BY_CLASS }
        )
        sheets.forEach { (bike, sheet) ->
            assertNotNull("Missing technical reference path for ${bike.id}", sheet.technicalReferenceUrl)
            assertNotNull("Missing visual reference path for ${bike.id}", sheet.visualReferenceUrl)
            assertNotNull("Missing sound reference path for ${bike.id}", sheet.soundReferenceUrl)
            assertEquals("Every provisional or researched torque curve must contain 7 points", 7, sheet.torqueCurve.size)
        }

        val researchInProgress = sheets.count { it.second.sourceStatus == SpecSourceStatus.RESEARCH_IN_PROGRESS }
        assertEquals("Every catalog motorcycle now has an individual sheet; unverified facts stay explicitly marked", 0, researchInProgress)

        val verified = MotorcycleTechSpecs.forSpec(MotorcycleCatalog.findBike("mt_09_sp"))
        assertEquals(SpecSourceStatus.VERIFIED_OEM, verified.sourceStatus)
        assertNotNull(verified.boreMm)
        assertNotNull(verified.strokeMm)
        assertTrue(MotorcycleTechSpecs.sampleTorqueCurve(verified.torqueCurve, 0.70f) > 0.9f)
    }

    @Test
    fun localMotorcycleEngineCorrectionsMatchSuppliedSpecifications() {
        val adv = MotorcycleCatalog.findBike("honda_adv_160")
        val advSheet = MotorcycleTechSpecs.forSpec(adv)
        assertEquals(157, adv.displacementCc)
        assertEquals(EngineType.CVT_SCOOTER, adv.engineType)
        assertTrue(advSheet.valvetrain.contains("4 válvulas"))
        assertEquals(SpecSourceStatus.OEM_MARKET_VARIANT_CONFLICT, advSheet.sourceStatus)

        val gn = MotorcycleTechSpecs.forSpec(MotorcycleCatalog.findBike("suzuki_gn125h"))
        assertTrue(gn.valvetrain.contains("OHC"))
        assertEquals(SpecSourceStatus.OEM_PARTIAL, gn.sourceStatus)
        assertEquals(null, gn.maxPowerHp)
        assertEquals(null, gn.maxPowerRpm)

        val rx1 = MotorcycleCatalog.findBike("freedom_rx1_200")
        assertEquals(204, rx1.displacementCc)
        assertEquals(6, rx1.gearRatios.size)
        assertFalse(rx1.isCvt)
        assertEquals(156f, rx1.dryMassKg, 0.01f)
        val rx1Sheet = MotorcycleTechSpecs.forSpec(rx1)
        assertEquals(SpecSourceStatus.OEM_PARTIAL, rx1Sheet.sourceStatus)
        assertEquals(14.75f, rx1Sheet.maxPowerHp!!, 0.01f)
        assertEquals(null, rx1Sheet.maxPowerRpm)
        assertEquals(null, rx1Sheet.rakeDeg)

        val cr1 = MotorcycleCatalog.findBike("katana_cr1_200")
        assertEquals(150, cr1.displacementCc)
        assertEquals(5, cr1.gearRatios.size)
        val cr1Sheet = MotorcycleTechSpecs.forSpec(cr1)
        assertTrue(cr1Sheet.valvetrain.contains("2 válvulas"))
        assertEquals(null, cr1Sheet.maxPowerHp)
        assertEquals(null, cr1Sheet.trailMm)

        val scorpion = MotorcycleCatalog.findBike("serpento_scorpion_200")
        val scorpionSheet = MotorcycleTechSpecs.forSpec(scorpion)
        assertTrue(scorpionSheet.valvetrain.contains("OHV"))
        assertEquals(null, scorpionSheet.maxPowerHp)
        val terra = MotorcycleCatalog.findBike("formula_terra_200")
        val terraSheet = MotorcycleTechSpecs.forSpec(terra)
        assertTrue(terraSheet.valvetrain.contains("OHV"))
        assertEquals(null, terraSheet.rakeDeg)

        val formula = MotorcycleCatalog.findBike("formula_150_scooter")
        assertEquals(EngineType.SINGLE_4T, formula.engineType)
        assertEquals(BikeCategory.COMMUTER, formula.category)
        assertFalse(formula.isCvt)
        assertEquals(5, formula.gearRatios.size)
        assertEquals(null, MotorcycleTechSpecs.forSpec(formula).maxPowerHp)

        val katanaSport = MotorcycleCatalog.findBike("katana_scooter_150")
        assertEquals(EngineType.SINGLE_4T, katanaSport.engineType)
        assertEquals(BikeCategory.COMMUTER, katanaSport.category)
        assertFalse(katanaSport.isCvt)
        assertEquals(5, katanaSport.gearRatios.size)
        assertEquals(null, MotorcycleTechSpecs.forSpec(katanaSport).maxPowerHp)
    }

    @Test
    fun combustionProfilesUseDistinctFiringIntervalsForEngineArchitectures() {
        EngineType.entries.forEach { type ->
            val profile = EngineCombustionProfile.forEngine(type)
            assertTrue("Cycle must be positive for $type", profile.cycleDegrees > 0f)
            assertTrue("Firing angles must be inside the cycle for $type",
                profile.firingAnglesDegrees.all { it >= 0f && it < profile.cycleDegrees })
            assertEquals(profile.cycleDegrees, profile.firingIntervalsDegrees().sum(), 0.001f)
            assertTrue("Pulse envelope must be finite for $type",
                profile.pulseEnvelope(0.0, 3000.0).isFinite())
            assertTrue("Ignition should create a pulse for $type",
                profile.pulseEnvelope(0.0, 3000.0) > 0.99)
        }
        assertEquals(listOf(270f, 450f),
            EngineCombustionProfile.forEngine(EngineType.PARALLEL_TWIN_270).firingIntervalsDegrees())
        assertEquals(listOf(270f, 180f, 90f, 180f),
            EngineCombustionProfile.forEngine(EngineType.INLINE_4_CROSSPLANE).firingIntervalsDegrees())
    }


    @Test
    fun everyCatalogMotorcycleHasAnIndividualVisualProfile() {
        val bikes = MotorcycleCatalog.bikes
        assertEquals(115, MotorcycleVisualProfile.mappedModelCount())
        val profiles = bikes.map { bike ->
            MotorcycleVisualProfile.forBike(bike, MotorcycleTechSpecs.forSpec(bike))
        }
        assertEquals(115, profiles.size)
        assertTrue("All 115 catalog IDs must resolve to an individual visual profile",
            profiles.all { it.isModelSpecific })
        assertTrue(profiles.map { it.family }.distinct().size >= 15)
        assertTrue(profiles.any { it.fullFairing })
        assertTrue(profiles.any { it.vTwinLayout })
    }

    @Test
    fun engineSoundProfileUsesTechnicalSheetAndHonorsTwoModelExceptions() {
        val gnSpec = MotorcycleCatalog.findBike("suzuki_gn125h")
        val gnProfile = EngineCombustionProfile.forMotorcycle(gnSpec, MotorcycleTechSpecs.forSpec(gnSpec))
        val mt09Spec = MotorcycleCatalog.findBike("mt_09_sp")
        val mt09Profile = EngineCombustionProfile.forMotorcycle(mt09Spec, MotorcycleTechSpecs.forSpec(mt09Spec))
        assertTrue(gnProfile.modelSpecific)
        assertTrue(mt09Profile.modelSpecific)
        assertEquals(1.5, mt09Profile.firingFrequencyMultiplier, 0.001)
        assertTrue(gnProfile.pulseGain != mt09Profile.pulseGain)
        assertTrue(gnProfile.boreStrokeRatio != mt09Profile.boreStrokeRatio)

        val zsSpec = MotorcycleCatalog.findBike("freedom_zs_150")
        val zsProfile = EngineCombustionProfile.forMotorcycle(zsSpec, MotorcycleTechSpecs.forSpec(zsSpec))
        assertFalse(zsProfile.modelSpecific)
        assertTrue(EngineCombustionProfile.isSoundPersonalizationException("freedom_zs_150"))
        assertTrue(EngineCombustionProfile.isSoundPersonalizationException("nano_200"))
    }

    @Test
    fun everyActiveBikeGetsTechnicalSheetDrivenSpectralTuningExceptTheTwoRequestedExceptions() {
        val profiles = MotorcycleCatalog.bikes.associate { bike ->
            bike.id to EngineCombustionProfile.forMotorcycle(
                bike,
                MotorcycleTechSpecs.forSpec(bike)
            )
        }

        assertEquals(115, profiles.size)
        assertTrue(profiles.values.all { it.lowBodyGain in 0.88..1.14 })
        assertTrue(profiles.values.all { it.midHarmonicGain in 0.86..1.15 })
        assertTrue(profiles.values.all { it.highHarmonicGain in 0.84..1.18 })
        assertTrue(profiles.values.all { it.pulseSharpness in 0.82..1.18 })

        // The active ZS150 and the reserved Nano 200 exception keep the family sound.
        val zs150 = profiles.getValue("freedom_zs_150")
        val legacy = EngineCombustionProfile.forEngine(MotorcycleCatalog.findBike("freedom_zs_150").engineType)
        assertFalse(zs150.modelSpecific)
        assertEquals(legacy.lowBodyGain, zs150.lowBodyGain, 0.0001)
        assertEquals(legacy.midHarmonicGain, zs150.midHarmonicGain, 0.0001)
        assertEquals(legacy.highHarmonicGain, zs150.highHarmonicGain, 0.0001)
        assertTrue(EngineCombustionProfile.isSoundPersonalizationException("nano_200"))

        val signatures = profiles.values
            .filter { it.modelSpecific }
            .map { listOf(it.lowBodyGain, it.midHarmonicGain, it.highHarmonicGain, it.pulseSharpness) }
            .toSet()
        assertTrue("Expected many distinct model-derived spectral signatures", signatures.size > 20)
    }

    @Test
    fun modelSpecificVtwinAndCrossplaneProfilesDoNotUseParallelTwinEvenFiring() {
        val ktmSpec = MotorcycleCatalog.findBike("ktm_duke_1290")
        val ktm = EngineCombustionProfile.forMotorcycle(ktmSpec, MotorcycleTechSpecs.forSpec(ktmSpec))
        assertEquals(listOf(285f, 435f), ktm.firingIntervalsDegrees())
        assertEquals(EngineSoundCharacter.V_TWIN_75, ktm.soundCharacter)
        val ktmVisual = MotorcycleVisualProfile.forBike(ktmSpec, MotorcycleTechSpecs.forSpec(ktmSpec))
        assertEquals(75f, ktmVisual.vTwinBankAngleDeg, 0.001f)

        val svSpec = MotorcycleCatalog.findBike("suzuki_sv650")
        val sv = EngineCombustionProfile.forMotorcycle(svSpec, MotorcycleTechSpecs.forSpec(svSpec))
        assertEquals(EngineSoundCharacter.V_TWIN_90, sv.soundCharacter)
        val svVisual = MotorcycleVisualProfile.forBike(svSpec, MotorcycleTechSpecs.forSpec(svSpec))
        assertEquals(90f, svVisual.vTwinBankAngleDeg, 0.001f)

        val monsterSpec = MotorcycleCatalog.findBike("ducati_monster_937")
        val monster = EngineCombustionProfile.forMotorcycle(monsterSpec, MotorcycleTechSpecs.forSpec(monsterSpec))
        assertEquals(EngineSoundCharacter.V_TWIN_90, monster.soundCharacter)
        val monsterVisual = MotorcycleVisualProfile.forBike(monsterSpec, MotorcycleTechSpecs.forSpec(monsterSpec))
        assertEquals(90f, monsterVisual.vTwinBankAngleDeg, 0.001f)

        val r1Spec = MotorcycleCatalog.findBike("yamaha_r1m")
        val r1 = EngineCombustionProfile.forMotorcycle(r1Spec, MotorcycleTechSpecs.forSpec(r1Spec))
        assertEquals(listOf(270f, 180f, 90f, 180f), r1.firingIntervalsDegrees())
        assertEquals(EngineSoundCharacter.INLINE_4_CROSSPLANE, r1.soundCharacter)
    }

    @Test
    fun mechanicalUpgradesExposeRealisticTradeOffs() {
        val spec = MotorcycleCatalog.findBike("yamaha_mt07")
        val stockCfg = MotorcycleCatalog.defaultConfigFor(spec)
        val stockStats = MotorcycleCatalog.computeEffectiveStats(spec, stockCfg)

        val raceCfg = stockCfg.copy(
            compressionStage = 3L,
            camProfileId = CamProfile.RACE_HIGH_LIFT.name,
            fuelSystemId = FuelSystemType.RACE_RAM_AIR_MAP.name,
            clutchPackId = ClutchPackType.SLIPPER_RACING.name
        )
        val raceStats = MotorcycleCatalog.computeEffectiveStats(spec, raceCfg)

        assertTrue(raceStats.redlineRpm > stockStats.redlineRpm)
        assertTrue(raceStats.topEndTorqueMult > stockStats.topEndTorqueMult)
        assertTrue("Race cam should trade off low-end torque", raceStats.lowEndTorqueMult < stockStats.lowEndTorqueMult)
        assertTrue("High compression + race cam should raise thermal load", raceStats.thermalHeatMultiplier > stockStats.thermalHeatMultiplier)
        assertTrue("Race fuel system should consume more fuel", raceStats.fuelBurnMultiplier > stockStats.fuelBurnMultiplier)
        assertTrue("Slipper clutch should reduce engine braking chatter", raceStats.clutchSlipperFactor < stockStats.clutchSlipperFactor)
    }

    @Test
    fun openMapSurfaceGripAndConsumablesRespondPhysically() {
        val spec = MotorcycleCatalog.findBike("honda_navi_110")
        val cfg = MotorcycleCatalog.defaultConfigFor(spec).copy(tireCompound = TireCompound.RACING_SLICK.name)
        val stats = MotorcycleCatalog.computeEffectiveStats(spec, cfg)
        val track = MotorcycleCatalog.findTrack("pista_abierta_cr")
        val engine = MotoPhysicsEngine(stats, track, initialFuelLiters = spec.fuelCapacityLiters)
        engine.reset(preserveConsumables = true)

        assertEquals(RoadSurface.ASPHALT_DRY, engine.surfaceAt(0f, 0f))
        assertEquals(RoadSurface.CONCRETE_STUNT, engine.surfaceAt(30f, 35f))
        assertEquals(RoadSurface.ASPHALT_WET, engine.surfaceAt(120f, 0f))
        assertEquals(RoadSurface.DIRT_GRAVEL, engine.surfaceAt(20f, 90f))

        val initialTel = engine.step(0.016f, ControlInputs())
        assertTrue(initialTel.fuelLiters > 0f)

        var lastTel = initialTel
        repeat(180) {
            lastTel = engine.step(0.016f, ControlInputs(throttle = 1f))
        }
        assertTrue("Fuel should burn during throttle", lastTel.fuelLiters < initialTel.fuelLiters)
        assertTrue("Engine temperature should warm up under load", lastTel.engineTempC > initialTel.engineTempC)
        assertTrue("Odometer should advance", lastTel.sessionDistanceKm > 0f)
    }

    @Test
    fun physicsEnginePopsWheelieOnThrottleAndClutchDump() {
        val spec = MotorcycleCatalog.findBike("mt_09_sp")
        val cfg = MotorcycleCatalog.defaultConfigFor(spec)
        val stats = MotorcycleCatalog.computeEffectiveStats(spec, cfg)
        val track = MotorcycleCatalog.findTrack("pista_abierta_cr")
        val engine = MotoPhysicsEngine(stats, track)
        engine.reset()

        // Rev with clutch held
        repeat(25) {
            engine.step(0.016f, ControlInputs(throttle = 1f, clutchHeld = true, leanInput = -1f))
        }
        // Dump clutch on throttle
        var maxPitch = 0f
        repeat(90) {
            val t = engine.step(0.016f, ControlInputs(throttle = 1f, clutchHeld = false, leanInput = -1f))
            if (t.pitchDeg > maxPitch) maxPitch = t.pitchDeg
        }
        assertTrue("Expected bike to lift front wheel into a wheelie, got maxPitch=$maxPitch", maxPitch > 15f)
    }

    @Test
    fun dragModeMeasuresZeroToHundredAndQuarterMile() {
        val spec = MotorcycleCatalog.findBike("mt_09_sp")
        val cfg = MotorcycleCatalog.defaultConfigFor(spec)
        val stats = MotorcycleCatalog.computeEffectiveStats(spec, cfg)
        val track = MotorcycleCatalog.findTrack("desierto_pacifico")
        val engine = MotoPhysicsEngine(
            stats = stats,
            track = track,
            autoShift = true,
            gameMode = GameMode.DRAG_ACCEL,
            trafficDensity = TrafficDensity.NONE,
            twoWayTraffic = false
        )

        var tel = engine.step(0.016f, ControlInputs(throttle = 1f, leanInput = 1f))
        repeat(900) {
            tel = engine.step(0.016f, ControlInputs(throttle = 1f, leanInput = 1f))
            if (tel.modeCompleted) return@repeat
        }
        assertTrue("Expected 0-100 km/h split to be recorded", tel.zeroToHundredSec > 0.5f)
        assertTrue("Expected 400m split to be recorded", tel.quarterMileSec > tel.zeroToHundredSec)
        assertTrue("Expected drag mode completion", tel.modeCompleted)
    }

    @Test
    fun curvedCorridorTrackAndTrafficNearMissVsCrashWork() {
        val track = MotorcycleCatalog.findTrack("ruta_27_nocturna")
        assertTrue(RoadTrackGeometry.isCorridorTrack(track))
        assertTrue(RoadTrackGeometry.centerZAt(track, 220f) != 0f)

        val mgr = TrafficManager(track, TrafficDensity.MEDIUM, twoWay = true)
        assertEquals(TrafficDensity.MEDIUM.targetVehicles, mgr.vehicles.size)

        val target = mgr.vehicles.first()
        // Near miss beside vehicle
        val nearResult = mgr.evaluateInteraction(
            bikeX = target.worldX,
            bikeZ = target.worldZ + target.kind.widthM * 0.5f + 0.85f,
            bikeSpeedMs = 34f,
            bikeGrounded = true
        )
        assertTrue("Expected NearMiss bonus when skimming past vehicle", nearResult is TrafficInteractionResult.NearMiss)

        // Direct collision inside vehicle box
        val crashResult = mgr.evaluateInteraction(
            bikeX = target.worldX,
            bikeZ = target.worldZ,
            bikeSpeedMs = 45f,
            bikeGrounded = true
        )
        assertTrue("Expected HardCrash on direct impact", crashResult is TrafficInteractionResult.HardCrash)
    }
}

