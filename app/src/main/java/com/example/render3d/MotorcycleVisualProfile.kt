package com.example.render3d

import com.example.data.model.BikeCategory
import com.example.data.model.MotorcycleSpec
import com.example.data.model.MotorcycleTechSheet

/** Visual construction profile. It selects the silhouette, frame, front mask and wheel family
 * for an individual catalog model; dimensions are then scaled using that bike's real geometry. */
internal enum class MotorcycleBodyFamily {
    MINI_MOTO, CITY_SCOOTER, SPORT_SCOOTER, PREMIUM_SCOOTER, MAXI_SCOOTER, SPORT_MAXI, RETRO_SCOOTER,
    CLASSIC_COMMUTER, SPORT_COMMUTER, DUAL_SPORT, MOTOCROSS, SUPERMOTO,
    NAKED_TRELLIS, NAKED_COMPACT_TWIN, NAKED_PARALLEL_TWIN, NAKED_TRIPLE,
    NAKED_INLINE_FOUR, NAKED_V_TWIN, NAKED_SUPERCHARGED, STREETFIGHTER_V4,
    SPORT_SINGLE, SPORT_PARALLEL_TWIN, SPORT_INLINE_FOUR, SPORT_CROSSPLANE,
    SPORT_V4, HYPERSPORT, SUPERCHARGED_SPORT
}

internal enum class MotorcycleFrontDesign {
    ROUND, SCOOTER_APRON, SPORT_SCOOTER, PREMIUM_TWIN_LED, MAXI_WIDE_LED, RETRO_ROUND,
    COMMUTER_ROUND, COMMUTER_ANGULAR, DUALSPORT_STACKED, MOTOCROSS_PLATE, SUPERMOTO_MASK,
    DUKE_SPLIT_LED, COMPACT_NAKED_LED, WIDE_NAKED_LED, TRIPLE_LED, V_TWIN_ROUND,
    SUPERCHARGED_NAKED, STREETFIGHTER_SHARP, SPORT_SINGLE, SPORT_TWIN,
    SPORT_INLINE4, CROSSPLANE_RACE, SPORT_V4, HYPERSPORT, SUPERCHARGED_RACE
}

internal enum class MotorcycleWheelDesign { SCOOTER_CAST, CLASSIC_CAST, SPORT_CAST, FORGED, WIRE_18, MOTARD_CAST }
internal enum class MotorcycleFrameDesign { SCOOTER_UNDERBONE, UNDERBONE, CRADLE, DIAMOND, TRELLIS, PERIMETER, TWIN_SPAR, OFFROAD_CRADLE }

internal data class MotorcycleVisualProfile(
    val family: MotorcycleBodyFamily,
    val frontDesign: MotorcycleFrontDesign,
    val wheelDesign: MotorcycleWheelDesign,
    val frameDesign: MotorcycleFrameDesign,
    val tankLengthScale: Float,
    val tankHeightScale: Float,
    val tankWidthScale: Float,
    val seatLengthScale: Float,
    val tailRise: Float,
    val handlebarWidth: Float,
    val radiatorVisible: Boolean,
    val upsideDownFork: Boolean,
    val vTwinLayout: Boolean,
    val vTwinBankAngleDeg: Float,
    val fullFairing: Boolean,
    val isModelSpecific: Boolean
) {
    companion object {
        private val familyById: Map<String, MotorcycleBodyFamily> =
            mutableMapOf<String, MotorcycleBodyFamily>().apply {
                fun register(family: MotorcycleBodyFamily, vararg ids: String) {
                    ids.forEach { put(it, family) }
                }

                register(MotorcycleBodyFamily.MINI_MOTO, "honda_navi_110")
                register(MotorcycleBodyFamily.CITY_SCOOTER, "honda_dio_110", "hero_dash_125", "freedom_zs_150")
                register(MotorcycleBodyFamily.SPORT_SCOOTER, "kymco_agility_125", "yamaha_bws_125")
                register(MotorcycleBodyFamily.PREMIUM_SCOOTER, "honda_pcx_160", "honda_adv_160", "yamaha_nmax_155")
                register(MotorcycleBodyFamily.MAXI_SCOOTER, "yamaha_xmax_300", "suzuki_burgman_400")
                register(MotorcycleBodyFamily.SPORT_MAXI, "yamaha_tmax_560")
                register(MotorcycleBodyFamily.RETRO_SCOOTER, "vespa_primavera_150", "vespa_gts_300")

                register(MotorcycleBodyFamily.CLASSIC_COMMUTER,
                    "formula_150_scooter", "katana_scooter_150", "suzuki_gn125h", "suzuki_ax100",
                    "bajaj_boxer_bm150", "honda_cgl_125", "honda_cb125f", "honda_glh_150",
                    "cg_160_titan", "yamaha_ybr125", "bajaj_discover_125", "katana_cr1_200")
                register(MotorcycleBodyFamily.SPORT_COMMUTER,
                    "honda_cb190r", "honda_cb250_twister", "yamaha_fz150", "yamaha_fz25",
                    "suzuki_gixxer_150", "suzuki_gixxer_250", "bajaj_pulsar_ns125",
                    "bajaj_pulsar_ns160", "bajaj_pulsar_ns200", "bajaj_dominar_400",
                    "hero_hunk_160r", "freedom_rx1_200", "tvs_apache_rtr160", "tvs_apache_rtr200")

                register(MotorcycleBodyFamily.DUAL_SPORT,
                    "honda_xr150l", "honda_xr190l", "honda_xr250_tornado", "honda_xre300",
                    "honda_crf300l", "yamaha_xtz125", "yamaha_xtz150", "yamaha_xtz250",
                    "suzuki_dr650se", "kawasaki_klx150", "formula_terra_200")
                register(MotorcycleBodyFamily.MOTOCROSS,
                    "honda_crf250f", "honda_crf450r", "yamaha_wr250f", "yamaha_yz125",
                    "yamaha_yz250_2t", "yamaha_yz450f", "suzuki_rmz450", "kawasaki_kx250",
                    "kawasaki_kx450", "ktm_300_exc")
                register(MotorcycleBodyFamily.SUPERMOTO,
                    "honda_crf450_motard", "suzuki_drz400sm", "kawasaki_klx300sm",
                    "ktm_450_smr", "ktm_690_smc_r", "husqvarna_701_sm",
                    "serpento_scorpion_200", "freedom_fire_200")

                register(MotorcycleBodyFamily.NAKED_TRELLIS, "ktm_duke_200", "ktm_duke_250", "ktm_duke_390")
                register(MotorcycleBodyFamily.NAKED_PARALLEL_TWIN,
                    "ktm_duke_790", "mt_03", "yamaha_mt07", "kawasaki_z400", "kawasaki_z650",
                    "honda_cb500f", "cfmoto_800nk")
                register(MotorcycleBodyFamily.NAKED_V_TWIN, "ktm_duke_1290", "suzuki_sv650", "ducati_monster_937")
                register(MotorcycleBodyFamily.NAKED_TRIPLE, "mt_09_sp", "triumph_street_triple_765")
                register(MotorcycleBodyFamily.NAKED_INLINE_FOUR,
                    "yamaha_mt10_sp", "xj6_600", "kawasaki_z900", "honda_cb650r",
                    "honda_cb1000r", "suzuki_gsxs750")
                register(MotorcycleBodyFamily.NAKED_SUPERCHARGED, "kawasaki_zh2")
                register(MotorcycleBodyFamily.STREETFIGHTER_V4, "ducati_streetfighter_v4")

                register(MotorcycleBodyFamily.SPORT_SINGLE, "yamaha_r15_v4")
                register(MotorcycleBodyFamily.SPORT_PARALLEL_TWIN,
                    "yamaha_r3", "yamaha_r7", "kawasaki_ninja_400", "kawasaki_ninja_500",
                    "honda_cbr250rr", "honda_cbr500r", "aprilia_rs660", "cfmoto_450sr")
                register(MotorcycleBodyFamily.SPORT_INLINE_FOUR,
                    "r6_race", "kawasaki_zx4rr", "kawasaki_zx6r", "kawasaki_zx10r",
                    "honda_cbr600rr", "honda_cbr1000rrr", "suzuki_gsxr600",
                    "suzuki_gsxr1000r", "s1000rr")
                register(MotorcycleBodyFamily.SPORT_CROSSPLANE, "yamaha_r1m")
                register(MotorcycleBodyFamily.SPORT_V4, "ducati_panigale_v4r", "aprilia_rsv4_factory")
                register(MotorcycleBodyFamily.HYPERSPORT, "suzuki_hayabusa")
                register(MotorcycleBodyFamily.SUPERCHARGED_SPORT, "h2_carbon")
            }.toMap()

        private val vTwinIds = setOf("ktm_duke_1290", "suzuki_sv650", "ducati_monster_937")
        private val wireWheelIds = setOf(
            "suzuki_gn125h", "suzuki_ax100", "bajaj_boxer_bm150", "honda_cgl_125",
            "honda_cb125f", "yamaha_ybr125", "bajaj_discover_125",
            "honda_xr150l", "honda_xr190l", "honda_xr250_tornado", "honda_xre300",
            "honda_crf250f", "honda_crf300l", "honda_crf450r", "honda_crf450_motard",
            "yamaha_xtz125", "yamaha_xtz150", "yamaha_xtz250", "yamaha_wr250f",
            "yamaha_yz125", "yamaha_yz250_2t", "yamaha_yz450f", "suzuki_dr650se",
            "suzuki_drz400sm", "suzuki_rmz450", "kawasaki_klx150", "kawasaki_klx300sm",
            "kawasaki_kx250", "kawasaki_kx450", "ktm_300_exc", "ktm_450_smr",
            "ktm_690_smc_r", "husqvarna_701_sm", "formula_terra_200", "freedom_fire_200"
        )

        fun mappedModelCount(): Int = familyById.size

        fun forBike(spec: MotorcycleSpec, sheet: MotorcycleTechSheet): MotorcycleVisualProfile {
            val family = familyById[spec.id] ?: when (spec.category) {
                BikeCategory.SCOOTER -> MotorcycleBodyFamily.CITY_SCOOTER
                BikeCategory.COMMUTER -> MotorcycleBodyFamily.CLASSIC_COMMUTER
                BikeCategory.DIRT_BIKE -> MotorcycleBodyFamily.DUAL_SPORT
                BikeCategory.STREET -> MotorcycleBodyFamily.NAKED_PARALLEL_TWIN
                BikeCategory.SUPERBIKE -> MotorcycleBodyFamily.SPORT_INLINE_FOUR
            }

            val front = when (family) {
                MotorcycleBodyFamily.MINI_MOTO -> MotorcycleFrontDesign.ROUND
                MotorcycleBodyFamily.CITY_SCOOTER -> MotorcycleFrontDesign.SCOOTER_APRON
                MotorcycleBodyFamily.SPORT_SCOOTER -> MotorcycleFrontDesign.SPORT_SCOOTER
                MotorcycleBodyFamily.PREMIUM_SCOOTER -> MotorcycleFrontDesign.PREMIUM_TWIN_LED
                MotorcycleBodyFamily.MAXI_SCOOTER, MotorcycleBodyFamily.SPORT_MAXI -> MotorcycleFrontDesign.MAXI_WIDE_LED
                MotorcycleBodyFamily.RETRO_SCOOTER -> MotorcycleFrontDesign.RETRO_ROUND
                MotorcycleBodyFamily.CLASSIC_COMMUTER -> MotorcycleFrontDesign.COMMUTER_ROUND
                MotorcycleBodyFamily.SPORT_COMMUTER -> MotorcycleFrontDesign.COMMUTER_ANGULAR
                MotorcycleBodyFamily.DUAL_SPORT -> MotorcycleFrontDesign.DUALSPORT_STACKED
                MotorcycleBodyFamily.MOTOCROSS -> MotorcycleFrontDesign.MOTOCROSS_PLATE
                MotorcycleBodyFamily.SUPERMOTO -> MotorcycleFrontDesign.SUPERMOTO_MASK
                MotorcycleBodyFamily.NAKED_TRELLIS -> MotorcycleFrontDesign.DUKE_SPLIT_LED
                MotorcycleBodyFamily.NAKED_COMPACT_TWIN -> MotorcycleFrontDesign.COMPACT_NAKED_LED
                MotorcycleBodyFamily.NAKED_PARALLEL_TWIN -> MotorcycleFrontDesign.WIDE_NAKED_LED
                MotorcycleBodyFamily.NAKED_TRIPLE -> MotorcycleFrontDesign.TRIPLE_LED
                MotorcycleBodyFamily.NAKED_INLINE_FOUR -> MotorcycleFrontDesign.WIDE_NAKED_LED
                MotorcycleBodyFamily.NAKED_V_TWIN -> MotorcycleFrontDesign.V_TWIN_ROUND
                MotorcycleBodyFamily.NAKED_SUPERCHARGED -> MotorcycleFrontDesign.SUPERCHARGED_NAKED
                MotorcycleBodyFamily.STREETFIGHTER_V4 -> MotorcycleFrontDesign.STREETFIGHTER_SHARP
                MotorcycleBodyFamily.SPORT_SINGLE -> MotorcycleFrontDesign.SPORT_SINGLE
                MotorcycleBodyFamily.SPORT_PARALLEL_TWIN -> MotorcycleFrontDesign.SPORT_TWIN
                MotorcycleBodyFamily.SPORT_INLINE_FOUR -> MotorcycleFrontDesign.SPORT_INLINE4
                MotorcycleBodyFamily.SPORT_CROSSPLANE -> MotorcycleFrontDesign.CROSSPLANE_RACE
                MotorcycleBodyFamily.SPORT_V4 -> MotorcycleFrontDesign.SPORT_V4
                MotorcycleBodyFamily.HYPERSPORT -> MotorcycleFrontDesign.HYPERSPORT
                MotorcycleBodyFamily.SUPERCHARGED_SPORT -> MotorcycleFrontDesign.SUPERCHARGED_RACE
            }

            val wheel = when {
                family.name.contains("SCOOTER") || family == MotorcycleBodyFamily.MINI_MOTO -> MotorcycleWheelDesign.SCOOTER_CAST
                family == MotorcycleBodyFamily.MOTOCROSS || family == MotorcycleBodyFamily.DUAL_SPORT -> MotorcycleWheelDesign.WIRE_18
                family == MotorcycleBodyFamily.SUPERMOTO -> if (spec.id in wireWheelIds) MotorcycleWheelDesign.WIRE_18 else MotorcycleWheelDesign.MOTARD_CAST
                spec.id in wireWheelIds -> MotorcycleWheelDesign.WIRE_18
                family == MotorcycleBodyFamily.CLASSIC_COMMUTER -> MotorcycleWheelDesign.CLASSIC_CAST
                spec.id == "h2_carbon" || spec.id == "yamaha_r1m" || spec.id == "ducati_panigale_v4r" -> MotorcycleWheelDesign.FORGED
                else -> MotorcycleWheelDesign.SPORT_CAST
            }

            val frame = when (family) {
                MotorcycleBodyFamily.MINI_MOTO, MotorcycleBodyFamily.CITY_SCOOTER,
                MotorcycleBodyFamily.SPORT_SCOOTER, MotorcycleBodyFamily.PREMIUM_SCOOTER,
                MotorcycleBodyFamily.MAXI_SCOOTER, MotorcycleBodyFamily.SPORT_MAXI,
                MotorcycleBodyFamily.RETRO_SCOOTER -> MotorcycleFrameDesign.SCOOTER_UNDERBONE
                MotorcycleBodyFamily.CLASSIC_COMMUTER -> MotorcycleFrameDesign.DIAMOND
                MotorcycleBodyFamily.SPORT_COMMUTER -> MotorcycleFrameDesign.CRADLE
                MotorcycleBodyFamily.DUAL_SPORT, MotorcycleBodyFamily.MOTOCROSS,
                MotorcycleBodyFamily.SUPERMOTO -> MotorcycleFrameDesign.OFFROAD_CRADLE
                MotorcycleBodyFamily.NAKED_TRELLIS -> MotorcycleFrameDesign.TRELLIS
                MotorcycleBodyFamily.NAKED_COMPACT_TWIN, MotorcycleBodyFamily.NAKED_V_TWIN,
                MotorcycleBodyFamily.STREETFIGHTER_V4 -> MotorcycleFrameDesign.TRELLIS
                MotorcycleBodyFamily.NAKED_PARALLEL_TWIN, MotorcycleBodyFamily.NAKED_TRIPLE,
                MotorcycleBodyFamily.NAKED_INLINE_FOUR, MotorcycleBodyFamily.NAKED_SUPERCHARGED,
                MotorcycleBodyFamily.SPORT_SINGLE, MotorcycleBodyFamily.SPORT_PARALLEL_TWIN,
                MotorcycleBodyFamily.SPORT_INLINE_FOUR, MotorcycleBodyFamily.SPORT_CROSSPLANE,
                MotorcycleBodyFamily.SPORT_V4, MotorcycleBodyFamily.HYPERSPORT,
                MotorcycleBodyFamily.SUPERCHARGED_SPORT -> MotorcycleFrameDesign.TWIN_SPAR
            }

            val isSport = family in setOf(
                MotorcycleBodyFamily.SPORT_SINGLE, MotorcycleBodyFamily.SPORT_PARALLEL_TWIN,
                MotorcycleBodyFamily.SPORT_INLINE_FOUR, MotorcycleBodyFamily.SPORT_CROSSPLANE,
                MotorcycleBodyFamily.SPORT_V4, MotorcycleBodyFamily.HYPERSPORT,
                MotorcycleBodyFamily.SUPERCHARGED_SPORT
            )
            val isScooter = family.name.contains("SCOOTER") || family == MotorcycleBodyFamily.MINI_MOTO
            val baseTankLength = when (family) {
                MotorcycleBodyFamily.MINI_MOTO -> 0.78f
                MotorcycleBodyFamily.CITY_SCOOTER, MotorcycleBodyFamily.RETRO_SCOOTER -> 0.82f
                MotorcycleBodyFamily.SPORT_SCOOTER, MotorcycleBodyFamily.PREMIUM_SCOOTER -> 0.94f
                MotorcycleBodyFamily.MAXI_SCOOTER, MotorcycleBodyFamily.SPORT_MAXI -> 1.12f
                MotorcycleBodyFamily.CLASSIC_COMMUTER -> 0.88f
                MotorcycleBodyFamily.SPORT_COMMUTER -> 1.02f
                MotorcycleBodyFamily.DUAL_SPORT, MotorcycleBodyFamily.MOTOCROSS,
                MotorcycleBodyFamily.SUPERMOTO -> 0.78f
                MotorcycleBodyFamily.NAKED_TRELLIS, MotorcycleBodyFamily.NAKED_PARALLEL_TWIN,
                MotorcycleBodyFamily.NAKED_COMPACT_TWIN, MotorcycleBodyFamily.NAKED_V_TWIN -> 1.04f
                MotorcycleBodyFamily.NAKED_TRIPLE, MotorcycleBodyFamily.NAKED_INLINE_FOUR,
                MotorcycleBodyFamily.NAKED_SUPERCHARGED, MotorcycleBodyFamily.STREETFIGHTER_V4 -> 1.12f
                MotorcycleBodyFamily.SPORT_SINGLE, MotorcycleBodyFamily.SPORT_PARALLEL_TWIN -> 0.98f
                MotorcycleBodyFamily.SPORT_INLINE_FOUR, MotorcycleBodyFamily.SPORT_CROSSPLANE,
                MotorcycleBodyFamily.SPORT_V4, MotorcycleBodyFamily.HYPERSPORT,
                MotorcycleBodyFamily.SUPERCHARGED_SPORT -> 1.16f
            }
            val displacementScale = (0.96f + spec.displacementCc / 2600f).coerceIn(0.98f, 1.36f)
            val forkText = sheet.frontSuspension.lowercase()
            val usdFork = forkText.contains("invertida") || forkText.contains("upside") || forkText.contains("usd")
            val coolingText = sheet.cooling.lowercase()
            val liquidCooling = coolingText.contains("líquida") || coolingText.contains("liquida") || coolingText.contains("liquid")

            return MotorcycleVisualProfile(
                family = family,
                frontDesign = front,
                wheelDesign = wheel,
                frameDesign = frame,
                tankLengthScale = (baseTankLength * displacementScale).coerceIn(0.72f, 1.42f),
                tankHeightScale = when {
                    isScooter -> 0.82f
                    family == MotorcycleBodyFamily.DUAL_SPORT || family == MotorcycleBodyFamily.MOTOCROSS -> 0.78f
                    isSport -> 1.02f
                    else -> 0.96f
                },
                tankWidthScale = when {
                    isScooter -> 1.18f
                    family == MotorcycleBodyFamily.MOTOCROSS -> 0.72f
                    family == MotorcycleBodyFamily.DUAL_SPORT -> 0.82f
                    isSport -> 1.08f
                    else -> 1.0f
                },
                seatLengthScale = when {
                    family == MotorcycleBodyFamily.MOTOCROSS || family == MotorcycleBodyFamily.DUAL_SPORT -> 1.18f
                    isScooter -> 1.12f
                    isSport -> 0.82f
                    else -> 1.0f
                },
                tailRise = when {
                    isSport || family == MotorcycleBodyFamily.SUPERMOTO -> 0.12f
                    family == MotorcycleBodyFamily.MOTOCROSS -> 0.16f
                    isScooter -> -0.02f
                    else -> 0.02f
                },
                handlebarWidth = when {
                    isSport -> 0.56f
                    family == MotorcycleBodyFamily.DUAL_SPORT || family == MotorcycleBodyFamily.MOTOCROSS ||
                        family == MotorcycleBodyFamily.SUPERMOTO -> 0.78f
                    isScooter -> 0.70f
                    else -> 0.66f
                },
                radiatorVisible = liquidCooling,
                upsideDownFork = usdFork,
                vTwinLayout = spec.id in vTwinIds,
                vTwinBankAngleDeg = when (spec.id) {
                    "ktm_duke_1290" -> 75f
                    "suzuki_sv650", "ducati_monster_937" -> 90f
                    else -> 0f
                },
                fullFairing = isSport,
                isModelSpecific = spec.id in familyById
            )
        }
    }
}
