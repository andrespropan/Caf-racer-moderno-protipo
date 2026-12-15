package com.example.data.model

import androidx.compose.ui.graphics.Color
import kotlin.math.roundToInt

object MotorcycleCatalog {

    val bikes: List<MotorcycleSpec> =
        CatalogScooterAndCommuter.bikes +
            CatalogDirtAndMotard.bikes +
            CatalogStreetAndSport.bikes

    val tracks: List<TrackSpec> = listOf(
        TrackSpec(
            id = "pista_abierta_cr",
            name = "Circuito Abierto Valle Central",
            subtitle = "Mapa libre 3D: Autopista, zona mojada, rotonda stunt, lastre y Gasolinera Pit",
            surfaceLabel = "Mixto 3D • Asfalto + Mojado + Lastre",
            difficulty = "Libre",
            rewardMultiplier = 1.25f,
            gripFactor = 1.08f,
            bumpAmplitudeM = 0.025f,
            hasRamps = true,
            skyTopColor = Color(0xFF0A1428),
            skyBottomColor = Color(0xFF28486B),
            roadColor = Color(0xFF1E242E),
            accentColor = Color(0xFFFF5500),
            environmentType = "OPEN_VALLEY",
            laneCount = 3,
            curveAmplitude = 0f,
            hillAmplitude = 0f
        ),
        TrackSpec(
            id = "ruta_27_nocturna",
            name = "Autopista Ruta 27 Nocturna",
            subtitle = "Autopista de 3 carriles con curvas rápidas, tráfico fluido y alta velocidad",
            surfaceLabel = "Asfalto Seco • 3 Carriles + Curvas",
            difficulty = "Media",
            rewardMultiplier = 1.15f,
            gripFactor = 1.12f,
            bumpAmplitudeM = 0.015f,
            hasRamps = false,
            skyTopColor = Color(0xFF060A17),
            skyBottomColor = Color(0xFF271B3D),
            roadColor = Color(0xFF1A1F29),
            accentColor = Color(0xFF00E5FF),
            environmentType = "HIGHWAY_NIGHT",
            laneCount = 3,
            curveAmplitude = 18f,
            hillAmplitude = 2.4f
        ),
        TrackSpec(
            id = "camino_rural_cafetal",
            name = "Cerro de la Muerte & Bosque CR",
            subtitle = "Carretera rural de montaña con curvas cerradas, bosque húmedo y elevaciones",
            surfaceLabel = "Asfalto / Húmedo • Curvas Técnicas",
            difficulty = "Alta",
            rewardMultiplier = 1.55f,
            gripFactor = 0.98f,
            bumpAmplitudeM = 0.03f,
            hasRamps = false,
            skyTopColor = Color(0xFF0D2129),
            skyBottomColor = Color(0xFF396163),
            roadColor = Color(0xFF21262D),
            accentColor = Color(0xFF10B981),
            environmentType = "MOUNTAIN_FOREST",
            laneCount = 2,
            curveAmplitude = 36f,
            hillAmplitude = 6.5f
        ),
        TrackSpec(
            id = "ciudad_san_jose",
            name = "Circuito Urbano San José",
            subtitle = "Avenidas entre edificios iluminados, intersecciones y tráfico urbano denso",
            surfaceLabel = "Ciudad • Asfalto Urbano",
            difficulty = "Media",
            rewardMultiplier = 1.40f,
            gripFactor = 1.09f,
            bumpAmplitudeM = 0.02f,
            hasRamps = false,
            skyTopColor = Color(0xFF080D1B),
            skyBottomColor = Color(0xFF2A2444),
            roadColor = Color(0xFF1C212A),
            accentColor = Color(0xFFFACC15),
            environmentType = "CITY_NIGHT",
            laneCount = 3,
            curveAmplitude = 10f,
            hillAmplitude = 0.8f
        ),
        TrackSpec(
            id = "desierto_pacifico",
            name = "Carretera Costera del Pacífico",
            subtitle = "Recta desértica amplia ideal para pruebas 0-100, 400m y velocidad punta",
            surfaceLabel = "Asfalto Seco • Recta Rápida",
            difficulty = "Fácil",
            rewardMultiplier = 1.10f,
            gripFactor = 1.14f,
            bumpAmplitudeM = 0.012f,
            hasRamps = false,
            skyTopColor = Color(0xFF1D2F4E),
            skyBottomColor = Color(0xFFD97736),
            roadColor = Color(0xFF262629),
            accentColor = Color(0xFFFFB300),
            environmentType = "DESERT",
            laneCount = 3,
            curveAmplitude = 7f,
            hillAmplitude = 1.2f
        ),
        TrackSpec(
            id = "pista_stunt",
            name = "Explanada Stunt Arena",
            subtitle = "Concreto de máximo grip con rampas de salto 3D y zona de raspão",
            surfaceLabel = "Concreto Stunt • Rampas 3D",
            difficulty = "Media",
            rewardMultiplier = 1.45f,
            gripFactor = 1.18f,
            bumpAmplitudeM = 0.01f,
            hasRamps = true,
            skyTopColor = Color(0xFF0E1726),
            skyBottomColor = Color(0xFF1D3B58),
            roadColor = Color(0xFF242A36),
            accentColor = Color(0xFFFFB300),
            environmentType = "STUNT_ARENA",
            laneCount = 2,
            curveAmplitude = 0f,
            hillAmplitude = 0f
        ),
        TrackSpec(
            id = "sierra_enduro",
            name = "Cerro & Lastre Tico",
            subtitle = "Camino de montaña en lastre/tierra con baches reales, curvas y saltos",
            surfaceLabel = "Lastre / Tierra • Grip Variable",
            difficulty = "Experto",
            rewardMultiplier = 1.75f,
            gripFactor = 0.86f,
            bumpAmplitudeM = 0.14f,
            hasRamps = true,
            skyTopColor = Color(0xFF11201B),
            skyBottomColor = Color(0xFF3E563A),
            roadColor = Color(0xFF3D3024),
            accentColor = Color(0xFF10B981),
            environmentType = "DIRT_TRAIL",
            laneCount = 2,
            curveAmplitude = 26f,
            hillAmplitude = 5.0f
        )
    )

    val paintSwatches: List<Pair<String, String>> = listOf(
        "Naranja Grau" to "#FF5500",
        "Rojo Racing" to "#EF4444",
        "Azul Yamaha" to "#2563EB",
        "Cian Neón" to "#00E5FF",
        "Verde Hyper" to "#10B981",
        "Amarillo Volt" to "#FACC15",
        "Blanco Perla" to "#F8FAFC",
        "Negro Carbón" to "#18181B",
        "Violeta Kandy" to "#9333EA",
        "Gris Titanio" to "#64748B",
        "Café Clásico" to "#78350F",
        "Verde Inglés" to "#065F46"
    )

    val rimSwatches: List<Pair<String, String>> = listOf(
        "Dorado" to "#FFB300",
        "Naranja" to "#FF5500",
        "Cian" to "#00E5FF",
        "Blanco" to "#F8FAFC",
        "Rojo" to "#EF4444",
        "Verde" to "#10B981",
        "Aluminio" to "#94A3B8",
        "Negro" to "#1E293B"
    )

    val underglowSwatches: List<Pair<String, String>> = listOf(
        "Apagado" to "NONE",
        "Cian Neón" to "#00E5FF",
        "Naranja" to "#FF5500",
        "Verde" to "#10B981",
        "Violeta" to "#A855F7",
        "Rojo" to "#EF4444"
    )

    fun findBike(id: String): MotorcycleSpec =
        bikes.firstOrNull { it.id == id } ?: bikes.first { it.id == "cg_160_titan" }

    fun findTrack(id: String): TrackSpec =
        tracks.firstOrNull { it.id == id } ?: tracks.first()

    fun upgradeCost(currentLevel: Int, baseBikePrice: Long): Long {
        val tierBase = (baseBikePrice.coerceAtLeast(1500L) * 0.18f).roundToInt().toLong()
        return tierBase * currentLevel
    }

    fun computeEffectiveStats(spec: MotorcycleSpec, config: GarageBikeConfig): EffectiveBikeStats {
        val techSheet = MotorcycleTechSpecs.forSpec(spec)
        val exhaust = ExhaustCatalog.find(config.exhaustBrandId)
        val tires = TireCompound.fromRaw(config.tireCompound)
        val sprocket = SprocketRatio.fromRaw(config.sprocketSetup)
        val cam = CamProfile.fromRaw(config.camProfileId)
        val fuelSys = FuelSystemType.fromRaw(config.fuelSystemId)
        val clutch = ClutchPackType.fromRaw(config.clutchPackId)
        val compStage = config.compressionStage.toInt().coerceIn(1, 3)

        val fairing = FairingStyle.fromRaw(config.fairingStyle)
        val fender = FenderStyle.fromRaw(config.fenderStyle)
        val handlebar = HandlebarStyle.fromRaw(config.handlebarStyle)
        val mirror = MirrorStyle.fromRaw(config.mirrorStyle)

        // Mechanical health factor from oil, spark plug, and chain (0.60 .. 1.0)
        val oilH = config.oilHealthPct.coerceIn(0L, 100L) / 100f
        val sparkH = config.sparkPlugHealthPct.coerceIn(0L, 100L) / 100f
        val chainH = config.chainHealthPct.coerceIn(0L, 100L) / 100f
        val healthFactor = (0.60f + 0.40f * (oilH * 0.45f + sparkH * 0.30f + chainH * 0.25f)).coerceIn(0.60f, 1.0f)

        // Stage upgrades + real mechanical trade-offs
        val boreFactor = 1f + (config.engineLevel - 1) * 0.08f
        val valveFactor = 1f + (config.exhaustLevel - 1) * 0.05f
        val intakeFactor = 1f + (config.ecuLevel - 1) * 0.045f
        val compTorqueMult = 1f + (compStage - 1) * 0.055f
        val compHeatMult = 1f + (compStage - 1) * 0.11f

        val suspFactor = 1f + (config.suspensionLevel - 1) * 0.11f
        val brakeFactor = 1f + (config.brakesLevel - 1) * 0.13f
        val sprocketLevelFactor = 1f + (config.sprocketLevel - 1) * 0.03f

        val visualWeightSavings =
            (if (config.tailTidy) 1.5f else 0f) +
                (if (fairing == FairingStyle.NAKED_STRIPPED) 3.0f else 0f) +
                (if (fender == FenderStyle.DELETE) 1.2f else 0f) +
                (if (mirror == MirrorStyle.CIRCUIT_DELETE) 0.7f else 0f)

        val massReduction = exhaust.weightSavingsKg + visualWeightSavings
        val effectiveMass = (spec.dryMassKg - massReduction).coerceAtLeast(74f)

        val effectiveTorque = spec.maxTorqueNm *
            boreFactor * valveFactor * intakeFactor * compTorqueMult *
            fuelSys.torqueMult * (1f + exhaust.torqueGainPct) * healthFactor

        val effectiveRedline = (spec.redlineRpm +
            (config.engineLevel - 1) * 240f +
            (config.ecuLevel - 1) * 200f +
            exhaust.redlineGainRpm +
            cam.redlineBonusRpm)
            .coerceAtLeast(spec.idleRpm + 2500f)

        val effectivePeakRatio = (spec.peakTorqueRpmRatio + cam.peakShiftRatio).coerceIn(0.44f, 0.90f)
        val effectiveFinalDrive = spec.finalDriveRatio * sprocket.ratioMultiplier * sprocketLevelFactor

        val effectiveDrag = (spec.dragCoeffArea + fairing.dragDelta - handlebar.riderTuckBonus * 0.06f)
            .coerceIn(0.28f, 0.72f)

        val topGear = spec.gearRatios.last()
        val maxWheelRadPerSec = (effectiveRedline * 2f * Math.PI.toFloat() / 60f) / (topGear * effectiveFinalDrive)
        val aeroPenalty = (effectiveDrag / spec.dragCoeffArea).coerceIn(0.88f, 1.12f)
        val theoreticalTopSpeedKmh = ((maxWheelRadPerSec * spec.rearWheelRadiusM * 3.6f * 0.93f) / Math.pow(aeroPenalty.toDouble(), 0.25).toFloat())
            .coerceIn(90f, 380f).roundToInt()

        val torqueToWeight = (effectiveTorque * effectiveFinalDrive) / effectiveMass
        val peakPowerHp = ((effectiveTorque * (effectiveRedline * 0.88f)) / 7023f) *
            ((cam.topEndTorqueMult + 1f) * 0.5f)

        val powerScore = (peakPowerHp * 0.85f).coerceIn(16f, 100f).roundToInt()
        val wheelieEase = (torqueToWeight * 21f * clutch.launchGripMult + (1.55f - spec.wheelbaseM) * 44f + config.suspensionLevel * 2f)
            .coerceIn(24f, 100f).roundToInt()
        val handlingScore = ((180f - effectiveMass) * 0.42f + (spec.frontTravelM * 130f) + tires.asphaltGrip * 14f + config.suspensionLevel * 4f)
            .coerceIn(28f, 100f).roundToInt()
        val brakingScore = ((spec.frontBrakeTorqueNm * brakeFactor * tires.asphaltGrip) / effectiveMass * 7.8f)
            .coerceIn(25f, 100f).roundToInt()

        val gyroInertia = ((spec.frontWheelRadiusM + spec.rearWheelRadiusM) * 1.6f *
            (0.85f + effectiveMass / 220f)).coerceIn(0.7f, 1.85f)

        return EffectiveBikeStats(
            spec = spec,
            techSheet = techSheet,
            exhaust = exhaust,
            tires = tires,
            sprocket = sprocket,
            camProfile = cam,
            fuelSystem = fuelSys,
            clutchPack = clutch,
            compressionStage = compStage,
            massKg = effectiveMass,
            maxTorqueNm = effectiveTorque,
            lowEndTorqueMult = cam.lowEndTorqueMult,
            topEndTorqueMult = cam.topEndTorqueMult,
            peakTorqueRpmRatio = effectivePeakRatio,
            redlineRpm = effectiveRedline,
            finalDriveRatio = effectiveFinalDrive,
            frontSpringK = spec.frontSpringK * suspFactor,
            rearSpringK = spec.rearSpringK * suspFactor,
            frontBrakeTorqueNm = spec.frontBrakeTorqueNm * brakeFactor,
            rearBrakeTorqueNm = spec.rearBrakeTorqueNm * brakeFactor,
            dragCoeffArea = effectiveDrag,
            throttleResponseRate = fuelSys.throttleResponseRate,
            engineBrakingFactor = fuelSys.engineBrakeMult * clutch.downshiftSlipperFactor,
            fuelBurnMultiplier = fuelSys.fuelBurnMult * (1f + (compStage - 1) * 0.08f),
            thermalHeatMultiplier = cam.heatMult * compHeatMult,
            clutchLaunchMultiplier = clutch.launchGripMult,
            clutchSlipperFactor = clutch.downshiftSlipperFactor,
            // Fallback de clase para la simulación cuando la ficha no publica geometría; no es una medida OEM.
            rakeDeg = techSheet.rakeDeg ?: when (spec.category) {
                BikeCategory.SCOOTER -> 26.8f
                BikeCategory.COMMUTER -> 26.2f
                BikeCategory.DIRT_BIKE -> 27.2f
                BikeCategory.STREET -> 24.8f
                BikeCategory.SUPERBIKE -> 24.0f
            },
            trailMm = techSheet.trailMm ?: when (spec.category) {
                BikeCategory.SCOOTER -> 86f
                BikeCategory.COMMUTER -> 96f
                BikeCategory.DIRT_BIKE -> 112f
                BikeCategory.STREET -> 98f
                BikeCategory.SUPERBIKE -> 101f
            },
            gyroInertiaFactor = gyroInertia,
            mechanicalHealthFactor = healthFactor,
            peakPowerHp = (peakPowerHp * 10f).roundToInt() / 10f,
            estimatedTopSpeedKmh = theoreticalTopSpeedKmh,
            wheelieEaseScore = wheelieEase,
            powerScore = powerScore,
            handlingScore = handlingScore,
            brakingScore = brakingScore
        )
    }

    fun defaultConfigFor(spec: MotorcycleSpec): GarageBikeConfig {
        val defaultTires = if (spec.category == BikeCategory.DIRT_BIKE && spec.frontWheelRadiusM > 0.31f) {
            TireCompound.ENDURO_KNOBBY.name
        } else if (spec.category == BikeCategory.SUPERBIKE) {
            TireCompound.SPORT_STREET.name
        } else {
            TireCompound.COMMUTER.name
        }
        return GarageBikeConfig(
            id = spec.id,
            bikeId = spec.id,
            unlocked = spec.starterUnlocked,
            engineLevel = 1L,
            exhaustLevel = 1L,
            ecuLevel = 1L,
            suspensionLevel = 1L,
            brakesLevel = 1L,
            sprocketLevel = 1L,
            compressionStage = 1L,
            exhaustBrandId = "STOCK",
            tireCompound = defaultTires,
            sprocketSetup = SprocketRatio.STANDARD.name,
            camProfileId = CamProfile.STOCK.name,
            fuelSystemId = FuelSystemType.STOCK.name,
            clutchPackId = ClutchPackType.STOCK.name,
            fuelLiters = spec.fuelCapacityLiters.toDouble(),
            oilHealthPct = 100L,
            tireHealthPct = 100L,
            chainHealthPct = 100L,
            sparkPlugHealthPct = 100L,
            odometerKm = 0.0,
            primaryColorHex = spec.defaultPrimaryHex,
            accentColorHex = spec.defaultAccentHex,
            rimColorHex = spec.defaultRimHex,
            finishType = spec.defaultFinish.name,
            underglowHex = "NONE",
            tailTidy = false,
            headlightTint = HeadlightTint.CLEAR.name,
            customNumber = when (spec.id) {
                "cg_160_titan" -> "24"
                "honda_navi_110" -> "07"
                "honda_xr150l" -> "46"
                "suzuki_gn125h" -> "12"
                else -> "01"
            },
            // Model-family stock silhouette defaults; cosmetic tuning remains user-editable.
            tankStyle = when {
                spec.id in setOf("honda_xr190l", "honda_xre300", "honda_crf300l", "yamaha_xtz250", "yamaha_wr250f") -> TankStyle.RALLY_ADV.name
                else -> TankStyle.STOCK.name
            },
            seatStyle = when (spec.category) {
                BikeCategory.DIRT_BIKE -> SeatStyle.FLAT_SCRAMBLER.name
                BikeCategory.SUPERBIKE -> SeatStyle.SPORT_MONOPOSTO.name
                else -> SeatStyle.STOCK.name
            },
            fairingStyle = FairingStyle.STOCK.name,
            fenderStyle = if (spec.category == BikeCategory.DIRT_BIKE) FenderStyle.HIGH_ENDURO.name else FenderStyle.STOCK.name,
            handlebarStyle = when (spec.category) {
                BikeCategory.DIRT_BIKE -> HandlebarStyle.HIGH_MX.name
                BikeCategory.SUPERBIKE -> HandlebarStyle.CLIP_ON.name
                else -> HandlebarStyle.STOCK.name
            },
            headlightStyle = when {
                spec.category == BikeCategory.DIRT_BIKE -> HeadlightStyle.LED_BAR.name
                spec.category == BikeCategory.SUPERBIKE -> HeadlightStyle.DUAL_PROJECTOR.name
                spec.id in setOf("suzuki_gn125h", "suzuki_ax100", "bajaj_boxer_bm150", "honda_cgl_125", "yamaha_ybr125") -> HeadlightStyle.ROUND_CAFE.name
                spec.category == BikeCategory.STREET && spec.displacementCc >= 600 -> HeadlightStyle.DUAL_PROJECTOR.name
                else -> HeadlightStyle.STOCK.name
            },
            mirrorStyle = MirrorStyle.STOCK.name
        )
    }
}
