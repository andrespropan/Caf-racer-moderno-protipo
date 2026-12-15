package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class BikeCategory(val displayName: String, val badge: String) {
    SCOOTER("Scooters & Cub", "SCOOTER"),
    COMMUTER("Trabajo & Calle CR", "CALLE CR"),
    DIRT_BIKE("Cross / Enduro / Motard", "OFF-ROAD"),
    STREET("Street / Naked", "NAKED"),
    SUPERBIKE("Superbikes & Sport", "SPORT")
}

enum class EngineType(val label: String) {
    CVT_SCOOTER("Monocilíndrico CVT"),
    TWO_STROKE("2 Tiempos"),
    SINGLE_4T("Monocilíndrico 4T"),
    PARALLEL_TWIN_180("Bicilíndrico 180°"),
    PARALLEL_TWIN_270("Bicilíndrico 270° CP2"),
    INLINE_3("Tricilíndrico CP3"),
    INLINE_4_SCREAMER("4 Cilindros en Línea"),
    INLINE_4_CROSSPLANE("4 Cil. Crossplane CP4"),
    V4_DESMO("V4 Desmodrómico / Racing"),
    SUPERCHARGED_4("4 Cil. Supercargado")
}

enum class SpecSourceStatus(val label: String) {
    VERIFIED_OEM("Ficha OEM Verificada"),
    OEM_PARTIAL("Ficha OEM parcial; faltan datos no publicados"),
    OEM_MARKET_VARIANT_CONFLICT("Fuentes OEM difieren según mercado"),
    USER_SUPPLIED_PARTIAL("Datos aportados; ficha incompleta"),
    RESEARCH_IN_PROGRESS("Ficha individual; referencias por validar"),
    VERIFIED_INDEPENDENT_PARTIAL("Fuente técnica independiente; ficha parcial"),
    ESTIMATED_BY_CLASS("Base Real + Geometría Estimada por Clase")
}

data class MotorcycleTechSheet(
    val modelYear: Int?,
    val engineLayout: String,
    val boreMm: Float?,
    val strokeMm: Float?,
    val compressionRatio: String,
    val valvetrain: String,
    val cooling: String,
    val maxPowerHp: Float?,
    val maxPowerRpm: Int?,
    val maxTorqueRpm: Int?,
    val rakeDeg: Float?,
    val trailMm: Float?,
    val frontTireSize: String,
    val rearTireSize: String,
    val frontSuspension: String,
    val rearSuspension: String,
    val brakeSystem: String,
    val seatHeightMm: Int?,
    val lengthMm: Int?,
    val sourceStatus: SpecSourceStatus,
    // 7 normalized points (rpmFraction 0..1 -> torqueFraction 0..1)
    val torqueCurve: List<Pair<Float, Float>>,
    val technicalReferenceUrl: String? = null,
    val visualReferenceUrl: String? = null,
    val soundReferenceUrl: String? = null,
    val researchNote: String? = null,
    val oemMaxTorqueNm: Float? = null,
    val fuelSystemLabel: String? = null,
    val transmissionLabel: String? = null,
    val oemGearCount: Int? = null,
    val variantLabel: String? = null
)

enum class FinishType(val label: String) {
    GLOSS("Brillante"),
    MATTE("Mate"),
    METALLIC("Metálico"),
    CARBON("Fibra Carbono");

    companion object {
        fun fromRaw(raw: String): FinishType =
            entries.firstOrNull { it.name == raw } ?: GLOSS
    }
}

enum class HeadlightTint(val label: String, val tintColor: Color) {
    CLEAR("Halógeno / LED", Color(0xFFF8FAFC)),
    AMBER("Ámbar Rally", Color(0xFFFFB300)),
    SMOKE("Ahumado Oscuro", Color(0xFF64748B)),
    NEON_BLUE("Xenón 8000K", Color(0xFF00E5FF));

    companion object {
        fun fromRaw(raw: String): HeadlightTint =
            entries.firstOrNull { it.name == raw } ?: CLEAR
    }
}

enum class TireCompound(
    val label: String,
    val asphaltGrip: Float,
    val dirtGrip: Float,
    val wearRate: Float,
    val priceCash: Long
) {
    COMMUTER("Urbano Duradero (Pirelli City)", 0.96f, 0.72f, 0.70f, 0L),
    SPORT_STREET("Sport Calle (Diablo Rosso IV)", 1.14f, 0.56f, 1.05f, 480L),
    RACING_SLICK("Slick Circuito (Supercorsa)", 1.26f, 0.42f, 1.45f, 950L),
    ENDURO_KNOBBY("Tacos Enduro / Cross (MX33)", 0.84f, 1.24f, 0.95f, 520L);

    companion object {
        fun fromRaw(raw: String): TireCompound =
            entries.firstOrNull { it.name == raw } ?: COMMUTER
    }
}

enum class SprocketRatio(
    val label: String,
    val ratioMultiplier: Float,
    val description: String,
    val priceCash: Long
) {
    SHORT_STUNT("Corto Stunt (+Torque / Grau)", 1.16f, "Aceleración explosiva y caballitos fáciles, menor punta", 320L),
    STANDARD("Original Mixto", 1.00f, "Equilibrio de fábrica entre salida y velocidad final", 0L),
    LONG_HIGHWAY("Largo Autopista (+Velocidad Punta)", 0.87f, "Más velocidad máxima en recta, menor par abajo", 380L);

    companion object {
        fun fromRaw(raw: String): SprocketRatio =
            entries.firstOrNull { it.name == raw } ?: STANDARD
    }
}

enum class CamProfile(
    val label: String,
    val prosConsDesc: String,
    val lowEndTorqueMult: Float,
    val topEndTorqueMult: Float,
    val peakShiftRatio: Float,
    val redlineBonusRpm: Float,
    val heatMult: Float,
    val priceCash: Long
) {
    STOCK(
        label = "Levas Originales OEM",
        prosConsDesc = "Ralentí estable y par lineal en bajas; limita empuje en zona roja.",
        lowEndTorqueMult = 1.00f, topEndTorqueMult = 1.00f, peakShiftRatio = 0.00f,
        redlineBonusRpm = 0f, heatMult = 1.00f, priceCash = 0L
    ),
    TORQUE_ENDURO(
        label = "Levas Par Bajo / Trail",
        prosConsDesc = "+12% empuje en bajas/medias para grau y lomas; -300 RPM de punta.",
        lowEndTorqueMult = 1.12f, topEndTorqueMult = 0.96f, peakShiftRatio = -0.07f,
        redlineBonusRpm = -250f, heatMult = 1.03f, priceCash = 540L
    ),
    STAGE2_STREET(
        label = "Árbol de Levas Stage 2",
        prosConsDesc = "+9% par medio-alto y +450 RPM; ralentí levemente nervioso.",
        lowEndTorqueMult = 0.97f, topEndTorqueMult = 1.10f, peakShiftRatio = 0.05f,
        redlineBonusRpm = 450f, heatMult = 1.08f, priceCash = 860L
    ),
    RACE_HIGH_LIFT(
        label = "Levas Racing Alto Alzado",
        prosConsDesc = "+16% arriba y +900 RPM; pierde 10% en bajas y calienta más.",
        lowEndTorqueMult = 0.90f, topEndTorqueMult = 1.16f, peakShiftRatio = 0.11f,
        redlineBonusRpm = 900f, heatMult = 1.18f, priceCash = 1380L
    );

    companion object {
        fun fromRaw(raw: String): CamProfile =
            entries.firstOrNull { it.name == raw } ?: STOCK
    }
}

enum class FuelSystemType(
    val label: String,
    val prosConsDesc: String,
    val torqueMult: Float,
    val throttleResponseRate: Float,
    val engineBrakeMult: Float,
    val fuelBurnMult: Float,
    val priceCash: Long
) {
    STOCK(
        label = "Admisión / Carburador OEM",
        prosConsDesc = "Mezcla equilibrada, mínimo consumo y respuesta suave.",
        torqueMult = 1.00f, throttleResponseRate = 8.5f, engineBrakeMult = 1.00f,
        fuelBurnMult = 1.00f, priceCash = 0L
    ),
    CARB_FLATSLIDE(
        label = "Carburador Cortina Plana (PWK/FCR)",
        prosConsDesc = "Respuesta instantánea del acelerador (+14%), +6% par, +18% consumo.",
        torqueMult = 1.06f, throttleResponseRate = 13.5f, engineBrakeMult = 1.12f,
        fuelBurnMult = 1.18f, priceCash = 590L
    ),
    BIG_THROTTLE_EFI(
        label = "Cuerpo Aceleración Mayor + Inyectores",
        prosConsDesc = "+9% flujo de aire en altas, mezcla precisa y freno motor firme.",
        torqueMult = 1.09f, throttleResponseRate = 12.0f, engineBrakeMult = 1.08f,
        fuelBurnMult = 1.12f, priceCash = 940L
    ),
    RACE_RAM_AIR_MAP(
        label = "Admisión Directa + Mapa Racing",
        prosConsDesc = "+13% potencia máxima, respuesta agresiva, +26% consumo y mayor calor.",
        torqueMult = 1.13f, throttleResponseRate = 15.0f, engineBrakeMult = 1.18f,
        fuelBurnMult = 1.26f, priceCash = 1420L
    );

    companion object {
        fun fromRaw(raw: String): FuelSystemType =
            entries.firstOrNull { it.name == raw } ?: STOCK
    }
}

enum class ClutchPackType(
    val label: String,
    val prosConsDesc: String,
    val launchGripMult: Float,
    val downshiftSlipperFactor: Float,
    val wearRateMult: Float,
    val priceCash: Long
) {
    STOCK(
        label = "Embrague de Fábrica",
        prosConsDesc = "Enganche progresivo y freno motor sin amortiguación en reducciones bruscas.",
        launchGripMult = 1.00f, downshiftSlipperFactor = 1.00f, wearRateMult = 1.00f, priceCash = 0L
    ),
    HEAVY_DUTY_SPRINGS(
        label = "Discos Kevlar + Resortes Duros",
        prosConsDesc = "+18% mordida en patada de embrague para levantar grau; tacto más seco.",
        launchGripMult = 1.18f, downshiftSlipperFactor = 1.08f, wearRateMult = 0.78f, priceCash = 460L
    ),
    SLIPPER_RACING(
        label = "Embrague Antirrebote Racing",
        prosConsDesc = "Evita bloqueos traseros al bajar marchas fuerte en curva + salida limpia.",
        launchGripMult = 1.12f, downshiftSlipperFactor = 0.62f, wearRateMult = 0.72f, priceCash = 980L
    );

    companion object {
        fun fromRaw(raw: String): ClutchPackType =
            entries.firstOrNull { it.name == raw } ?: STOCK
    }
}

// Modular 3D Visual Customization Parts with Bike Compatibility
enum class TankStyle(val label: String, val compatibleWith: Set<BikeCategory>, val priceCash: Long) {
    STOCK("Tanque Original", BikeCategory.entries.toSet(), 0L),
    CAFE_RACER("Tanque Cafe Racer Alargado", setOf(BikeCategory.COMMUTER, BikeCategory.STREET, BikeCategory.SUPERBIKE), 420L),
    STUNT_COMPACT("Tanque Stunt Hundido", setOf(BikeCategory.COMMUTER, BikeCategory.STREET, BikeCategory.SUPERBIKE, BikeCategory.DIRT_BIKE), 360L),
    RALLY_ADV("Tanque Rally Dakar", setOf(BikeCategory.DIRT_BIKE, BikeCategory.COMMUTER), 480L);

    companion object {
        fun fromRaw(raw: String): TankStyle = entries.firstOrNull { it.name == raw } ?: STOCK
    }
}

enum class SeatStyle(val label: String, val compatibleWith: Set<BikeCategory>, val priceCash: Long) {
    STOCK("Asiento Original", BikeCategory.entries.toSet(), 0L),
    CAFE_COWL("Colín Cafe Racer Monoplaza", setOf(BikeCategory.COMMUTER, BikeCategory.STREET, BikeCategory.SUPERBIKE), 380L),
    FLAT_SCRAMBLER("Asiento Plano Scrambler", setOf(BikeCategory.COMMUTER, BikeCategory.DIRT_BIKE, BikeCategory.STREET), 290L),
    SPORT_MONOPOSTO("Tapa Colín Sport", setOf(BikeCategory.STREET, BikeCategory.SUPERBIKE), 410L);

    companion object {
        fun fromRaw(raw: String): SeatStyle = entries.firstOrNull { it.name == raw } ?: STOCK
    }
}

enum class FairingStyle(val label: String, val compatibleWith: Set<BikeCategory>, val dragDelta: Float, val priceCash: Long) {
    STOCK("Carenado Original", BikeCategory.entries.toSet(), 0.00f, 0L),
    CAFE_BULLET("Cúpula Cafe Racer Clásica", setOf(BikeCategory.COMMUTER, BikeCategory.STREET, BikeCategory.SUPERBIKE), -0.04f, 450L),
    STREETFIGHTER("Careta Streetfighter", setOf(BikeCategory.COMMUTER, BikeCategory.STREET, BikeCategory.DIRT_BIKE), 0.02f, 340L),
    NAKED_STRIPPED("Desnuda Sin Carenado (-3 kg)", setOf(BikeCategory.STREET, BikeCategory.SUPERBIKE, BikeCategory.COMMUTER), 0.05f, 180L);

    companion object {
        fun fromRaw(raw: String): FairingStyle = entries.firstOrNull { it.name == raw } ?: STOCK
    }
}

enum class FenderStyle(val label: String, val compatibleWith: Set<BikeCategory>, val priceCash: Long) {
    STOCK("Guardabarros Original", BikeCategory.entries.toSet(), 0L),
    SHORT_CARBON("Guardabarros Corto Racing", BikeCategory.entries.toSet(), 220L),
    HIGH_ENDURO("Guardabarros Alto Cross", setOf(BikeCategory.DIRT_BIKE, BikeCategory.COMMUTER, BikeCategory.STREET), 250L),
    DELETE("Sin Guardabarros (-1.2 kg)", BikeCategory.entries.toSet(), 90L);

    companion object {
        fun fromRaw(raw: String): FenderStyle = entries.firstOrNull { it.name == raw } ?: STOCK
    }
}

enum class HandlebarStyle(val label: String, val compatibleWith: Set<BikeCategory>, val riderTuckBonus: Float, val priceCash: Long) {
    STOCK("Manillar Original", BikeCategory.entries.toSet(), 0.0f, 0L),
    CLIP_ON("Semimanillares Bajos Clip-On", setOf(BikeCategory.COMMUTER, BikeCategory.STREET, BikeCategory.SUPERBIKE), 0.35f, 340L),
    CLUBMAN_CAFE("Manillar Clubman Cafe Racer", setOf(BikeCategory.COMMUTER, BikeCategory.STREET), 0.25f, 280L),
    HIGH_MX("Manillar Ancho Stunt / MX", setOf(BikeCategory.DIRT_BIKE, BikeCategory.COMMUTER, BikeCategory.STREET, BikeCategory.SCOOTER), -0.15f, 260L);

    companion object {
        fun fromRaw(raw: String): HandlebarStyle = entries.firstOrNull { it.name == raw } ?: STOCK
    }
}

enum class HeadlightStyle(val label: String, val compatibleWith: Set<BikeCategory>, val priceCash: Long) {
    STOCK("Faro Original", BikeCategory.entries.toSet(), 0L),
    ROUND_CAFE("Faro Redondo Clásico Cafe", BikeCategory.entries.toSet(), 260L),
    DUAL_PROJECTOR("Doble Lupa Proyector LED", setOf(BikeCategory.STREET, BikeCategory.SUPERBIKE, BikeCategory.SCOOTER), 380L),
    LED_BAR("Placa Portanúmeros + Barra LED", setOf(BikeCategory.DIRT_BIKE, BikeCategory.COMMUTER), 310L);

    companion object {
        fun fromRaw(raw: String): HeadlightStyle = entries.firstOrNull { it.name == raw } ?: STOCK
    }
}

enum class MirrorStyle(val label: String, val priceCash: Long) {
    STOCK("Espejos Originales", 0L),
    BAR_END_CAFE("Retrovisores Bar-End Cafe", 240L),
    CIRCUIT_DELETE("Sin Espejos (Track Day)", 50L);

    companion object {
        fun fromRaw(raw: String): MirrorStyle = entries.firstOrNull { it.name == raw } ?: STOCK
    }
}

enum class RoadSurface(
    val label: String,
    val gripMultiplier: Float,
    val rollingResistance: Float,
    val bumpRoughness: Float
) {
    ASPHALT_DRY("Asfalto Seco", 1.12f, 0.014f, 0.015f),
    ASPHALT_WET("Asfalto Húmedo", 0.74f, 0.019f, 0.015f),
    CONCRETE_STUNT("Concreto Pista Stunt", 1.20f, 0.013f, 0.008f),
    DIRT_GRAVEL("Lastre / Tierra CR", 0.65f, 0.038f, 0.14f),
    GRASS_SHOULDER("Zacate / Hombro", 0.46f, 0.058f, 0.22f)
}

enum class TrafficDensity(val label: String, val targetVehicles: Int) {
    NONE("Sin Tráfico", 0),
    LOW("Tráfico Ligero", 8),
    MEDIUM("Tráfico Medio", 14),
    HIGH("Tráfico Denso", 20)
}

enum class GameMode(
    val label: String,
    val subtitle: String,
    val defaultTraffic: TrafficDensity,
    val twoWayTraffic: Boolean,
    val targetDistanceMeters: Float? = null,
    val rewardBonusMult: Float = 1.0f
) {
    FREE_RIDE("Conducción Libre", "Explora el mapa sin límites, cambia de superficie y pasa por pits", TrafficDensity.LOW, false, null, 1.0f),
    ENDLESS_TRAFFIC("Modo Sin Fin (Tráfico)", "Rebasa entre carriles estilo Cafe Racer sumando puntos por rozones y velocidad", TrafficDensity.HIGH, false, null, 1.35f),
    TWO_WAY_CHALLENGE("Tráfico Doble Sentido", "Carril contrario de frente con adelantamientos de alto riesgo", TrafficDensity.HIGH, true, null, 1.65f),
    TIME_TRIAL("Contrarreloj (2.0 km)", "Completa 2,000 m en el menor tiempo posible con tráfico medio", TrafficDensity.MEDIUM, false, 2000f, 1.45f),
    DRAG_ACCEL("Prueba 0-100 & 400m", "Mide tu tiempo real de 0 a 100 km/h y cuarto de milla (400 m)", TrafficDensity.NONE, false, 420f, 1.25f),
    TOP_SPEED_RUN("Velocidad Máxima", "Recta despejada para exprimir desarrollo y aerodinámica", TrafficDensity.LOW, false, null, 1.20f),
    STUNT_SKILL("Desafío Stunt & Grau", "Puntuación multiplicada por wheelies, stoppies, rozones y raspão", TrafficDensity.LOW, false, null, 1.50f)
}

data class RealExhaustSpec(
    val id: String,
    val brand: String,
    val modelName: String,
    val description: String,
    val priceCash: Long,
    val torqueGainPct: Float,
    val redlineGainRpm: Float,
    val weightSavingsKg: Float,
    val bassGain: Float,
    val midRaspGain: Float,
    val highPresenceGain: Float,
    val decelPopProb: Float,
    val volumeDbFactor: Float,
    val canisterLengthFactor: Float,
    val canisterColorHex: String,
    val tipColorHex: String,
    val twoStrokeOnly: Boolean = false
)

data class MotorcycleSpec(
    val id: String,
    val name: String,
    val brand: String,
    val subtitle: String,
    val category: BikeCategory,
    val engineType: EngineType,
    val displacementCc: Int,
    val popularInCostaRica: Boolean,
    val description: String,
    val priceCash: Long,
    val starterUnlocked: Boolean,
    // Real physical properties
    val dryMassKg: Float,
    val wheelbaseM: Float,
    val comHeightM: Float,
    val comOffsetFromRearM: Float,
    val frontWheelRadiusM: Float,
    val rearWheelRadiusM: Float,
    val maxTorqueNm: Float,
    val peakTorqueRpmRatio: Float,
    val redlineRpm: Float,
    val idleRpm: Float,
    val gearRatios: List<Float>,
    val finalDriveRatio: Float,
    val isCvt: Boolean = false,
    val frontSpringK: Float,
    val rearSpringK: Float,
    val frontTravelM: Float,
    val rearTravelM: Float,
    val frontBrakeTorqueNm: Float,
    val rearBrakeTorqueNm: Float,
    val dragCoeffArea: Float,
    val fuelCapacityLiters: Float,
    // Default visual livery
    val defaultPrimaryHex: String,
    val defaultAccentHex: String,
    val defaultRimHex: String,
    val defaultFinish: FinishType = FinishType.GLOSS
)

data class EffectiveBikeStats(
    val spec: MotorcycleSpec,
    val techSheet: MotorcycleTechSheet,
    val exhaust: RealExhaustSpec,
    val tires: TireCompound,
    val sprocket: SprocketRatio,
    val camProfile: CamProfile,
    val fuelSystem: FuelSystemType,
    val clutchPack: ClutchPackType,
    val compressionStage: Int,
    val massKg: Float,
    val maxTorqueNm: Float,
    val lowEndTorqueMult: Float,
    val topEndTorqueMult: Float,
    val peakTorqueRpmRatio: Float,
    val redlineRpm: Float,
    val finalDriveRatio: Float,
    val frontSpringK: Float,
    val rearSpringK: Float,
    val frontBrakeTorqueNm: Float,
    val rearBrakeTorqueNm: Float,
    val dragCoeffArea: Float,
    val throttleResponseRate: Float,
    val engineBrakingFactor: Float,
    val fuelBurnMultiplier: Float,
    val thermalHeatMultiplier: Float,
    val clutchLaunchMultiplier: Float,
    val clutchSlipperFactor: Float,
    val rakeDeg: Float,
    val trailMm: Float,
    val gyroInertiaFactor: Float,
    val mechanicalHealthFactor: Float,
    val peakPowerHp: Float,
    val estimatedTopSpeedKmh: Int,
    val wheelieEaseScore: Int,
    val powerScore: Int,
    val handlingScore: Int,
    val brakingScore: Int
)

data class TrackSpec(
    val id: String,
    val name: String,
    val subtitle: String,
    val surfaceLabel: String,
    val difficulty: String,
    val rewardMultiplier: Float,
    val gripFactor: Float,
    val bumpAmplitudeM: Float,
    val hasRamps: Boolean,
    val skyTopColor: Color,
    val skyBottomColor: Color,
    val roadColor: Color,
    val accentColor: Color,
    val environmentType: String = "OPEN_VALLEY",
    val laneCount: Int = 3,
    val curveAmplitude: Float = 0f,
    val hillAmplitude: Float = 0f
)
