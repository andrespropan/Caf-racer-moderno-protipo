package com.example.data.model

import kotlin.math.roundToInt

/**
 * Provides model-specific technical data where available. Each sheet declares its evidence status
 * and leaves unpublished values null. Models without an individual sheet use a class-based gameplay
 * fallback marked ESTIMATED_BY_CLASS; its geometry and torque curve are not OEM measurements.
 */
object MotorcycleTechSpecs {

    private val individualSheets: Map<String, MotorcycleTechSheet> = mapOf(
        "honda_navi_110" to MotorcycleTechSheet(
            modelYear = 2024,
            engineLayout = "1 cil. 4T SOHC, refrigeración por aire (HET)",
            boreMm = 50.0f, strokeMm = 55.6f, compressionRatio = "9.5:1",
            valvetrain = "SOHC 2 válvulas, carburador", cooling = "Aire forzado",
            maxPowerHp = 7.9f, maxPowerRpm = 7500, maxTorqueRpm = 5500,
            rakeDeg = 27.5f, trailMm = 84f,
            frontTireSize = "90/90-12", rearTireSize = "90/100-10",
            frontSuspension = "Horquilla telescópica invertida 89 mm",
            rearSuspension = "Monoamortiguador lateral 70 mm",
            brakeSystem = "Tambor 130 mm del. / Tambor 130 mm tras. (CBS)",
            seatHeightMm = 765, lengthMm = 1805,
            sourceStatus = SpecSourceStatus.VERIFIED_OEM,
            torqueCurve = curveSingle4T(0.68f)
        ),
        "cg_160_titan" to MotorcycleTechSheet(
            modelYear = 2024,
            engineLayout = "1 cil. 4T OHC, FlexOne inyección PGM-FI",
            boreMm = 57.3f, strokeMm = 63.0f, compressionRatio = "9.5:1",
            valvetrain = "SOHC 2 válvulas", cooling = "Aire",
            maxPowerHp = 15.1f, maxPowerRpm = 8000, maxTorqueRpm = 7000,
            rakeDeg = 26.0f, trailMm = 94f,
            frontTireSize = "80/100-18", rearTireSize = "100/80-18",
            frontSuspension = "Horquilla telescópica 135 mm",
            rearSuspension = "Doble amortiguador trasero 106 mm",
            brakeSystem = "Disco 240 mm del. / Tambor 130 mm tras. (CBS)",
            seatHeightMm = 790, lengthMm = 2032,
            sourceStatus = SpecSourceStatus.VERIFIED_OEM,
            torqueCurve = curveSingle4T(0.72f)
        ),
        "suzuki_gn125h" to MotorcycleTechSheet(
            modelYear = null,
            engineLayout = "1 cil. 4T OHC, aire, carburador Mikuni BS26SS",
            boreMm = 57.0f, strokeMm = 48.8f, compressionRatio = "9.5:1",
            valvetrain = "OHC; la ficha del distribuidor no especifica número de válvulas",
            cooling = "Aire",
            maxPowerHp = null, maxPowerRpm = null, maxTorqueRpm = null,
            rakeDeg = null, trailMm = null,
            frontTireSize = "2.75-18", rearTireSize = "3.50-16",
            frontSuspension = "Horquilla telescópica hidráulica",
            rearSuspension = "Doble amortiguador ajustable en 5 posiciones",
            brakeSystem = "Disco delantero / tambor trasero",
            seatHeightMm = 745, lengthMm = 1945,
            sourceStatus = SpecSourceStatus.OEM_PARTIAL,
            torqueCurve = curveSingle4T(0.70f)
        ),
        // Global eSP+ specification selected for the game's 2024+ ADV160.
        // Honda's US spec sheets have shown conflicting 2V/4V details by publication;
        // the 4V figures below follow Honda's 2024 ADV160 brochure and owner-manual data.
        "honda_adv_160" to MotorcycleTechSheet(
            modelYear = 2025,
            engineLayout = "1 cil. 4T eSP+ SOHC, PGM-FI 28 mm, CVT V-Matic",
            boreMm = 60.0f, strokeMm = 55.5f, compressionRatio = "12.0:1",
            valvetrain = "SOHC 4 válvulas", cooling = "Líquida",
            maxPowerHp = 15.8f, maxPowerRpm = 8500, maxTorqueRpm = 6500,
            rakeDeg = 26.5f, trailMm = 85f,
            frontTireSize = "110/80-14", rearTireSize = "130/70-13",
            frontSuspension = "Horquilla Showa 31 mm, 130 mm",
            rearSuspension = "Doble amortiguador Showa, 104 mm",
            brakeSystem = "Disco 240 mm ABS del. / Tambor 131 mm tras.",
            seatHeightMm = 765, lengthMm = 1951,
            sourceStatus = SpecSourceStatus.OEM_MARKET_VARIANT_CONFLICT,
            torqueCurve = curveSingle4T(0.70f),
            technicalReferenceUrl = "https://powersports.honda.com/api/custom/downloads/specs?category=scooter&segment=motorcycle&trim=ADV160AS&year=2025",
            visualReferenceUrl = "https://assets.ctfassets.net/p4ab844it03t/14YbdrZCiipIjgJeyuOyUF/08ea85f466d3afb9ef88eb8ed0f1378a/ADV160_ABS_Brochure.pdf",
            soundReferenceUrl = "https://www.youtube.com/watch?v=XSjDA59n1y8",
            researchNote = "Técnica: ficha Honda Powersports ADV160A 2025 USA (157 cc, 60×55,5 mm, 12:1, SOHC 4V, PGM-FI 28 mm, CVT, Showa 31 mm, disco ABS delantero y tambor trasero). Visual: folleto oficial Honda Philippines ADV160 2026, que muestra varias libreas y una unidad de estilo RoadSync; sus frenos/neumáticos/equipamiento varían respecto a USA y no se mezclan con la ficha técnica. Audio: vídeo comparativo Honda ADV160 que incluye escape original y aftermarket; usar solo segmento de serie y no como fuente de potencia.",
            variantLabel = "2025 • Honda Powersports USA"
        ),
        "freedom_rx1_200" to MotorcycleTechSheet(
            modelYear = null,
            engineLayout = "1 cil. 4T, 204 cc, carburador (ficha técnica Freedom)",
            boreMm = null, strokeMm = null, compressionRatio = "No publicada en ficha del fabricante",
            valvetrain = "Distribución y número de válvulas no especificados por fabricante",
            cooling = "Aire",
            maxPowerHp = 14.75f, maxPowerRpm = null, maxTorqueRpm = null,
            rakeDeg = null, trailMm = null,
            frontTireSize = "100/80-17", rearTireSize = "120/80-17",
            frontSuspension = "Horquilla invertida",
            rearSuspension = "Monoamortiguador",
            brakeSystem = "Disco delantero / disco trasero",
            seatHeightMm = null, lengthMm = 2090,
            sourceStatus = SpecSourceStatus.OEM_PARTIAL,
            torqueCurve = curveSingle4T(0.66f)
        ),
        "katana_cr1_200" to MotorcycleTechSheet(
            modelYear = null,
            engineLayout = "1 cil. 4T, 149–150 cc local, carburador de émbolo",
            boreMm = null, strokeMm = null, compressionRatio = "No publicada",
            valvetrain = "2 válvulas; OHV/OHC según variante, por confirmar",
            cooling = "Aire",
            maxPowerHp = null, maxPowerRpm = null, maxTorqueRpm = null,
            rakeDeg = null, trailMm = null,
            frontTireSize = "Por confirmar", rearTireSize = "Por confirmar",
            frontSuspension = "Por confirmar para la variante CR1 local",
            rearSuspension = "Por confirmar para la variante CR1 local",
            brakeSystem = "Disco delantero / tambor trasero (dato local, confirmar variante)",
            seatHeightMm = null, lengthMm = null,
            sourceStatus = SpecSourceStatus.USER_SUPPLIED_PARTIAL,
            torqueCurve = curveSingle4T(0.67f)
        ),
        "serpento_scorpion_200" to MotorcycleTechSheet(
            modelYear = null,
            engineLayout = "1 cil. 4T, 196–197 cc declarados; código 164FML/163FML aportado, por cotejar con Scorpion",
            boreMm = 63.5f, strokeMm = 62.2f, compressionRatio = "Por confirmar para Scorpion",
            valvetrain = "OHV por varillas, 2 válvulas (dato aportado; falta ficha exacta del modelo)",
            cooling = "Aire",
            maxPowerHp = null, maxPowerRpm = null, maxTorqueRpm = null,
            rakeDeg = null, trailMm = null,
            frontTireSize = "Por confirmar", rearTireSize = "Por confirmar",
            frontSuspension = "Por confirmar para Scorpion local",
            rearSuspension = "Por confirmar para Scorpion local",
            brakeSystem = "Por confirmar para Scorpion local",
            seatHeightMm = null, lengthMm = null,
            sourceStatus = SpecSourceStatus.USER_SUPPLIED_PARTIAL,
            torqueCurve = curveSingle4T(0.66f)
        ),
        "formula_terra_200" to MotorcycleTechSheet(
            modelYear = null,
            engineLayout = "1 cil. 4T, 197–200 cc declarados, OHV/CG (variante exacta por confirmar)",
            boreMm = null, strokeMm = null, compressionRatio = "No publicada",
            valvetrain = "OHV por varillas, 2 válvulas (dato aportado; confirmar código de motor)",
            cooling = "Aire",
            maxPowerHp = null, maxPowerRpm = null, maxTorqueRpm = null,
            rakeDeg = null, trailMm = null,
            frontTireSize = "Por confirmar", rearTireSize = "Por confirmar",
            frontSuspension = "Por confirmar para la versión moto",
            rearSuspension = "Por confirmar para la versión moto",
            brakeSystem = "No confirmado; hay versiones moto y cuatrimoto",
            seatHeightMm = null, lengthMm = null,
            sourceStatus = SpecSourceStatus.USER_SUPPLIED_PARTIAL,
            torqueCurve = curveSingle4T(0.66f)
        ),
        "formula_150_scooter" to MotorcycleTechSheet(
            modelYear = null,
            engineLayout = "1 cil. 4T, ~150 cc, carburador, caja manual (dato aportado)",
            boreMm = null, strokeMm = null, compressionRatio = "No publicada",
            valvetrain = "2 válvulas; OHV/SOHC pendiente de confirmar",
            cooling = "Aire",
            maxPowerHp = null, maxPowerRpm = null, maxTorqueRpm = null,
            rakeDeg = null, trailMm = null,
            frontTireSize = "Por confirmar", rearTireSize = "Por confirmar",
            frontSuspension = "Por confirmar para la LX 150 exacta",
            rearSuspension = "Por confirmar para la LX 150 exacta",
            brakeSystem = "Por confirmar para la variante manual",
            seatHeightMm = null, lengthMm = null,
            sourceStatus = SpecSourceStatus.USER_SUPPLIED_PARTIAL,
            torqueCurve = curveSingle4T(0.67f)
        ),
        "katana_scooter_150" to MotorcycleTechSheet(
            modelYear = null,
            engineLayout = "1 cil. 4T, ~150 cc CG, carburador de émbolo, caja manual (dato aportado)",
            boreMm = null, strokeMm = null, compressionRatio = "No publicada",
            valvetrain = "2 válvulas; OHV/CG por confirmar",
            cooling = "Aire",
            maxPowerHp = null, maxPowerRpm = null, maxTorqueRpm = null,
            rakeDeg = null, trailMm = null,
            frontTireSize = "Por confirmar", rearTireSize = "Por confirmar",
            frontSuspension = "Por confirmar para Katana Sport 150 exacta",
            rearSuspension = "Por confirmar para Katana Sport 150 exacta",
            brakeSystem = "Por confirmar para Katana Sport 150 exacta",
            seatHeightMm = null, lengthMm = null,
            sourceStatus = SpecSourceStatus.USER_SUPPLIED_PARTIAL,
            torqueCurve = curveSingle4T(0.67f)
        ),
        "honda_xr150l" to MotorcycleTechSheet(
            modelYear = 2024,
            engineLayout = "1 cil. 4T OHC, carburador con aire secundario",
            boreMm = 57.3f, strokeMm = 57.8f, compressionRatio = "9.5:1",
            valvetrain = "SOHC 2 válvulas", cooling = "Aire",
            maxPowerHp = 12.2f, maxPowerRpm = 7750, maxTorqueRpm = 6000,
            rakeDeg = 27.5f, trailMm = 107f,
            frontTireSize = "90/90-19", rearTireSize = "110/90-17",
            frontSuspension = "Horquilla telescópica 180 mm",
            rearSuspension = "Monoamortiguador Pro-Link 150 mm",
            brakeSystem = "Disco 240 mm del. / Tambor 110 mm tras.",
            seatHeightMm = 825, lengthMm = 2091,
            sourceStatus = SpecSourceStatus.VERIFIED_OEM,
            torqueCurve = curveSingle4T(0.65f)
        ),
        "honda_xr250_tornado" to MotorcycleTechSheet(
            modelYear = 2023,
            engineLayout = "1 cil. 4T DOHC, 4 válvulas, 6 marchas",
            boreMm = 73.0f, strokeMm = 59.5f, compressionRatio = "9.3:1",
            valvetrain = "DOHC 4 válvulas", cooling = "Aire + radiador aceite",
            maxPowerHp = 23.3f, maxPowerRpm = 7500, maxTorqueRpm = 6000,
            rakeDeg = 27.0f, trailMm = 110f,
            frontTireSize = "90/90-21", rearTireSize = "120/80-18",
            frontSuspension = "Horquilla telescópica 245 mm",
            rearSuspension = "Pro-Link ajustable 242 mm",
            brakeSystem = "Disco 240 mm del. / Tambor 130 mm tras.",
            seatHeightMm = 840, lengthMm = 2147,
            sourceStatus = SpecSourceStatus.VERIFIED_OEM,
            torqueCurve = curveSingle4T(0.65f)
        ),
        "yamaha_yz250" to MotorcycleTechSheet(
            modelYear = 2024,
            engineLayout = "1 cil. 2 Tiempos con válvula YPVS, Keihin PWK38S",
            boreMm = 66.4f, strokeMm = 72.0f, compressionRatio = "8.9:1 - 10.6:1",
            valvetrain = "Láminas en cárter + YPVS", cooling = "Líquida",
            maxPowerHp = 49.0f, maxPowerRpm = 8500, maxTorqueRpm = 7750,
            rakeDeg = 27.7f, trailMm = 122f,
            frontTireSize = "80/100-21", rearTireSize = "110/90-19",
            frontSuspension = "KYB invertida SSS 48 mm, 300 mm",
            rearSuspension = "KYB Monocross totalmente ajustable, 315 mm",
            brakeSystem = "Disco 270 mm del. / Disco 240 mm tras.",
            seatHeightMm = 975, lengthMm = 2185,
            sourceStatus = SpecSourceStatus.VERIFIED_OEM,
            torqueCurve = curveTwoStroke()
        ),
        "suzuki_drz400sm" to MotorcycleTechSheet(
            modelYear = 2024,
            engineLayout = "1 cil. 4T DOHC, Mikuni BSR36",
            boreMm = 90.0f, strokeMm = 62.6f, compressionRatio = "11.3:1",
            valvetrain = "DOHC 4 válvulas", cooling = "Líquida",
            maxPowerHp = 39.0f, maxPowerRpm = 8400, maxTorqueRpm = 6600,
            rakeDeg = 26.3f, trailMm = 94f,
            frontTireSize = "120/70R17", rearTireSize = "140/70R17",
            frontSuspension = "Showa invertida 49 mm, 260 mm",
            rearSuspension = "Monoamortiguador link 276 mm",
            brakeSystem = "Disco flotante 310 mm del. / 240 mm tras.",
            seatHeightMm = 890, lengthMm = 2225,
            sourceStatus = SpecSourceStatus.VERIFIED_OEM,
            torqueCurve = curveSingle4T(0.67f)
        ),
        "ktm_duke_390" to MotorcycleTechSheet(
            modelYear = 2024,
            engineLayout = "1 cil. 4T DOHC Ride-by-Wire, embrague PASC",
            boreMm = 89.0f, strokeMm = 60.0f, compressionRatio = "12.6:1",
            valvetrain = "DOHC 4 válvulas", cooling = "Líquida",
            maxPowerHp = 44.0f, maxPowerRpm = 8500, maxTorqueRpm = 7000,
            rakeDeg = 24.0f, trailMm = 95f,
            frontTireSize = "110/70ZR17", rearTireSize = "150/60ZR17",
            frontSuspension = "WP Apex invertida 43 mm, 150 mm",
            rearSuspension = "WP Apex monoshock lateral, 150 mm",
            brakeSystem = "ByBre radial 4 pist. 320 mm del. / 240 mm tras.",
            seatHeightMm = 820, lengthMm = 2072,
            sourceStatus = SpecSourceStatus.VERIFIED_OEM,
            torqueCurve = curveSingle4T(0.74f)
        ),
        "yamaha_mt07" to MotorcycleTechSheet(
            modelYear = 2024,
            engineLayout = "2 cil. en línea CP2 cigüeñal 270°",
            boreMm = 80.0f, strokeMm = 68.6f, compressionRatio = "11.5:1",
            valvetrain = "DOHC 8 válvulas", cooling = "Líquida",
            maxPowerHp = 73.4f, maxPowerRpm = 8750, maxTorqueRpm = 6500,
            rakeDeg = 24.8f, trailMm = 90f,
            frontTireSize = "120/70ZR17", rearTireSize = "180/55ZR17",
            frontSuspension = "Horquilla telescópica KYB 41 mm, 130 mm",
            rearSuspension = "Monocross ajustable 130 mm",
            brakeSystem = "Doble disco 298 mm 4 pist. / Disco 245 mm tras.",
            seatHeightMm = 805, lengthMm = 2085,
            sourceStatus = SpecSourceStatus.VERIFIED_OEM,
            torqueCurve = curveTwin270()
        ),
        "mt_09_sp" to MotorcycleTechSheet(
            modelYear = 2024,
            engineLayout = "3 cil. en línea CP3 cigüeñal 120°",
            boreMm = 78.0f, strokeMm = 62.1f, compressionRatio = "11.5:1",
            valvetrain = "DOHC 12 válvulas", cooling = "Líquida",
            maxPowerHp = 119.0f, maxPowerRpm = 10000, maxTorqueRpm = 7000,
            rakeDeg = 24.7f, trailMm = 108f,
            frontTireSize = "120/70ZR17", rearTireSize = "180/55ZR17",
            frontSuspension = "KYB invertida DLC 41 mm totalmente ajustable",
            rearSuspension = "Öhlins monoshock con depósito separado",
            brakeSystem = "Brembo Stylema doble disco 298 mm / 245 mm tras.",
            seatHeightMm = 825, lengthMm = 2090,
            sourceStatus = SpecSourceStatus.VERIFIED_OEM,
            torqueCurve = curveInline3()
        ),
        "kawasaki_ninja_400" to MotorcycleTechSheet(
            modelYear = 2023,
            engineLayout = "2 cil. paralelos 180°, embrague asistido",
            boreMm = 70.0f, strokeMm = 51.8f, compressionRatio = "11.5:1",
            valvetrain = "DOHC 8 válvulas", cooling = "Líquida",
            maxPowerHp = 45.0f, maxPowerRpm = 10000, maxTorqueRpm = 8000,
            rakeDeg = 24.7f, trailMm = 92f,
            frontTireSize = "110/70R17", rearTireSize = "150/60R17",
            frontSuspension = "Horquilla telescópica 41 mm, 120 mm",
            rearSuspension = "Uni-Trak Bottom-Link 130 mm",
            brakeSystem = "Disco semiflotante 310 mm / Disco 220 mm tras.",
            seatHeightMm = 785, lengthMm = 1990,
            sourceStatus = SpecSourceStatus.VERIFIED_OEM,
            torqueCurve = curveInline4OrTwinHigh()
        ),
        "yamaha_r1m" to MotorcycleTechSheet(
            modelYear = 2024,
            engineLayout = "4 cil. en línea CP4 Crossplane (bielas titanio)",
            boreMm = 79.0f, strokeMm = 50.9f, compressionRatio = "13.0:1",
            valvetrain = "DOHC 16 válvulas titanio", cooling = "Líquida",
            maxPowerHp = 200.0f, maxPowerRpm = 13500, maxTorqueRpm = 11500,
            rakeDeg = 24.0f, trailMm = 102f,
            frontTireSize = "120/70ZR17", rearTireSize = "200/55ZR17",
            frontSuspension = "Öhlins NPX electrónica ERS 43 mm",
            rearSuspension = "Öhlins TTX electrónica Smart EC 2.0",
            brakeSystem = "Doble disco 320 mm pinzas radiales / 220 mm tras.",
            seatHeightMm = 860, lengthMm = 2055,
            sourceStatus = SpecSourceStatus.VERIFIED_OEM,
            torqueCurve = curveCrossplane()
        ),
        "ducati_panigale_v4s" to MotorcycleTechSheet(
            modelYear = 2024,
            engineLayout = "V4 a 90° Desmosedici Stradale, cigüeñal contrarrotante",
            boreMm = 81.0f, strokeMm = 53.5f, compressionRatio = "14.0:1",
            valvetrain = "Distribución Desmodrómica 16 válvulas", cooling = "Líquida",
            maxPowerHp = 215.5f, maxPowerRpm = 13000, maxTorqueRpm = 9500,
            rakeDeg = 24.5f, trailMm = 100f,
            frontTireSize = "120/70ZR17", rearTireSize = "200/60ZR17",
            frontSuspension = "Öhlins NPX 25/30 Smart EC 2.0 43 mm",
            rearSuspension = "Öhlins TTX36 electrónica",
            brakeSystem = "Brembo Stylema R 330 mm / 245 mm tras.",
            seatHeightMm = 850, lengthMm = 2070,
            sourceStatus = SpecSourceStatus.VERIFIED_OEM,
            torqueCurve = curveV4()
        ),
        "kawasaki_zx10r" to MotorcycleTechSheet(
            modelYear = 2024,
            engineLayout = "4 cil. en línea DOHC, taqués por dedo",
            boreMm = 76.0f, strokeMm = 55.0f, compressionRatio = "13.0:1",
            valvetrain = "DOHC 16 válvulas", cooling = "Líquida + radiador aceite",
            maxPowerHp = 203.0f, maxPowerRpm = 13200, maxTorqueRpm = 11400,
            rakeDeg = 25.0f, trailMm = 105f,
            frontTireSize = "120/70ZR17", rearTireSize = "190/55ZR17",
            frontSuspension = "Showa BFF Balance Free 43 mm",
            rearSuspension = "Showa BFRC lite horizontal Back-Link",
            brakeSystem = "Brembo M50 doble disco 330 mm / 220 mm tras.",
            seatHeightMm = 835, lengthMm = 2085,
            sourceStatus = SpecSourceStatus.VERIFIED_OEM,
            torqueCurve = curveInline4OrTwinHigh()
        ),
        "bmw_s1000rr" to MotorcycleTechSheet(
            modelYear = 2024,
            engineLayout = "4 cil. en línea ShiftCam distribución variable",
            boreMm = 80.0f, strokeMm = 49.7f, compressionRatio = "13.3:1",
            valvetrain = "DOHC 16 válvulas titanio ShiftCam", cooling = "Líquida / aceite",
            maxPowerHp = 210.0f, maxPowerRpm = 13750, maxTorqueRpm = 11000,
            rakeDeg = 23.6f, trailMm = 99.8f,
            frontTireSize = "120/70ZR17", rearTireSize = "190/55ZR17",
            frontSuspension = "Marzocchi invertida 45 mm DDC electrónica",
            rearSuspension = "Full Floater Pro DDC ajustable",
            brakeSystem = "Doble disco 320 mm pinzas radiales M / 220 mm tras.",
            seatHeightMm = 824, lengthMm = 2073,
            sourceStatus = SpecSourceStatus.VERIFIED_OEM,
            torqueCurve = curveInline4OrTwinHigh()
        ),
        "kawasaki_h2r" to MotorcycleTechSheet(
            modelYear = 2024,
            engineLayout = "4 cil. en línea con Compresor Centrífugo Kawasaki",
            boreMm = 76.0f, strokeMm = 55.0f, compressionRatio = "8.3:1",
            valvetrain = "DOHC 16 válvulas", cooling = "Líquida + aceite",
            maxPowerHp = 310.0f, maxPowerRpm = 14000, maxTorqueRpm = 12500,
            rakeDeg = 25.1f, trailMm = 108f,
            frontTireSize = "120/600R17 Slick", rearTireSize = "190/650R17 Slick",
            frontSuspension = "KYB AOS-II Racing 43 mm",
            rearSuspension = "Öhlins TTX36 Uni-Trak",
            brakeSystem = "Brembo Stylema 330 mm / 250 mm tras.",
            seatHeightMm = 830, lengthMm = 2070,
            sourceStatus = SpecSourceStatus.VERIFIED_OEM,
            torqueCurve = curveSupercharged()
        )
    )

    fun forSpec(spec: MotorcycleSpec): MotorcycleTechSheet {
        individualSheets[spec.id]?.let { return MotorcycleResearchIndex.attachReferences(spec, it) }
        MotorcycleResearchIndex.sheetFor(spec)?.let { return it }

        val hpEstimate = ((spec.maxTorqueNm * (spec.redlineRpm * 0.84f)) / 7023f)
            .coerceAtLeast(4.5f)
        val powerRpm = (spec.redlineRpm * 0.86f).roundToInt()
        val torqueRpm = (spec.idleRpm + (spec.redlineRpm - spec.idleRpm) * spec.peakTorqueRpmRatio).roundToInt()

        val (rake, trail) = when (spec.category) {
            BikeCategory.SCOOTER -> 26.8f to 86f
            BikeCategory.COMMUTER -> 26.2f to 96f
            BikeCategory.DIRT_BIKE -> 27.2f to 112f
            BikeCategory.STREET -> 24.8f to 98f
            BikeCategory.SUPERBIKE -> 24.0f to 101f
        }
        val (fTire, rTire) = when (spec.category) {
            BikeCategory.SCOOTER -> "90/90-12" to "100/90-10"
            BikeCategory.COMMUTER -> "80/100-18" to "110/80-17"
            BikeCategory.DIRT_BIKE -> if (spec.frontWheelRadiusM > 0.31f) "90/90-21" to "120/80-18" else "120/70-17" to "150/60-17"
            BikeCategory.STREET -> if (spec.displacementCc >= 600) "120/70ZR17" to "180/55ZR17" else "110/70R17" to "140/70R17"
            BikeCategory.SUPERBIKE -> if (spec.displacementCc >= 750) "120/70ZR17" to "190/55ZR17" else "110/70R17" to "150/60R17"
        }

        val curve = when (spec.engineType) {
            EngineType.TWO_STROKE -> curveTwoStroke()
            EngineType.PARALLEL_TWIN_270 -> curveTwin270()
            EngineType.INLINE_3 -> curveInline3()
            EngineType.INLINE_4_CROSSPLANE -> curveCrossplane()
            EngineType.V4_DESMO -> curveV4()
            EngineType.SUPERCHARGED_4 -> curveSupercharged()
            EngineType.INLINE_4_SCREAMER, EngineType.PARALLEL_TWIN_180 -> curveInline4OrTwinHigh()
            EngineType.SINGLE_4T, EngineType.CVT_SCOOTER -> curveSingle4T(spec.peakTorqueRpmRatio)
        }

        val cooling = when {
            spec.engineType == EngineType.TWO_STROKE && spec.displacementCc >= 125 -> "Líquida"
            spec.displacementCc >= 300 || spec.category == BikeCategory.SUPERBIKE -> "Líquida"
            spec.displacementCc >= 200 -> "Aire / Aceite"
            else -> "Aire"
        }

        return MotorcycleTechSheet(
            modelYear = null,
            engineLayout = "${spec.displacementCc} cc ${spec.engineType.label} (estimado por clase)",
            boreMm = null,
            strokeMm = null,
            compressionRatio = if (spec.engineType == EngineType.TWO_STROKE) "~9.2:1 (est.)" else if (spec.category == BikeCategory.SUPERBIKE) "~12.5:1 (est.)" else "~9.8:1 (est.)",
            valvetrain = if (spec.engineType == EngineType.TWO_STROKE) "Láminas 2T" else if (spec.displacementCc >= 250) "DOHC 4V por cil. (est.)" else "SOHC 2V (est.)",
            cooling = cooling,
            maxPowerHp = (hpEstimate * 10f).roundToInt() / 10f,
            maxPowerRpm = powerRpm,
            maxTorqueRpm = torqueRpm,
            rakeDeg = rake,
            trailMm = trail,
            frontTireSize = fTire,
            rearTireSize = rTire,
            frontSuspension = if (spec.frontTravelM >= 0.17f) "Horquilla largo recorrido ${(spec.frontTravelM * 1000).roundToInt()} mm" else "Horquilla hidráulica ${(spec.frontTravelM * 1000).roundToInt()} mm",
            rearSuspension = if (spec.category == BikeCategory.COMMUTER && spec.displacementCc <= 160) "Doble amortiguador ${(spec.rearTravelM * 1000).roundToInt()} mm" else "Monoamortiguador ${(spec.rearTravelM * 1000).roundToInt()} mm",
            brakeSystem = "Del. ${spec.frontBrakeTorqueNm.roundToInt()} Nm / Tras. ${spec.rearBrakeTorqueNm.roundToInt()} Nm",
            seatHeightMm = if (spec.category == BikeCategory.DIRT_BIKE) 865 else if (spec.category == BikeCategory.SCOOTER) 765 else 805,
            lengthMm = (spec.wheelbaseM * 1000f + 680f).roundToInt(),
            sourceStatus = SpecSourceStatus.ESTIMATED_BY_CLASS,
            torqueCurve = curve
        )
    }

    /** Interpolates normalized torque factor [0.35..1.05] along a 7-point curve */
    fun sampleTorqueCurve(curve: List<Pair<Float, Float>>, rpmNorm: Float): Float {
        if (curve.isEmpty()) return 0.8f
        val x = rpmNorm.coerceIn(0f, 1.05f)
        if (x <= curve.first().first) return curve.first().second
        for (i in 0 until curve.lastIndex) {
            val (x0, y0) = curve[i]
            val (x1, y1) = curve[i + 1]
            if (x <= x1) {
                val t = ((x - x0) / (x1 - x0).coerceAtLeast(0.001f)).coerceIn(0f, 1f)
                return y0 + (y1 - y0) * t
            }
        }
        return curve.last().second
    }

    private fun curveSingle4T(peakPos: Float): List<Pair<Float, Float>> {
        val p = peakPos.coerceIn(0.45f, 0.80f)
        return listOf(
            0.00f to 0.56f,
            0.18f to 0.72f,
            0.38f to 0.88f,
            p to 1.00f,
            (p + 0.14f).coerceAtMost(0.95f) to 0.90f,
            0.96f to 0.72f,
            1.04f to 0.56f
        )
    }

    private fun curveTwoStroke(): List<Pair<Float, Float>> = listOf(
        0.00f to 0.34f,
        0.25f to 0.44f,
        0.48f to 0.62f,
        0.65f to 0.94f, // Powerband hit!
        0.78f to 1.00f,
        0.92f to 0.84f,
        1.04f to 0.52f
    )

    private fun curveTwin270(): List<Pair<Float, Float>> = listOf(
        0.00f to 0.62f,
        0.22f to 0.82f,
        0.45f to 0.94f,
        0.64f to 1.00f,
        0.82f to 0.91f,
        0.95f to 0.76f,
        1.04f to 0.62f
    )

    private fun curveInline3(): List<Pair<Float, Float>> = listOf(
        0.00f to 0.55f,
        0.22f to 0.76f,
        0.48f to 0.91f,
        0.70f to 1.00f,
        0.86f to 0.95f,
        0.97f to 0.84f,
        1.04f to 0.68f
    )

    private fun curveInline4OrTwinHigh(): List<Pair<Float, Float>> = listOf(
        0.00f to 0.42f,
        0.25f to 0.58f,
        0.50f to 0.76f,
        0.72f to 0.93f,
        0.84f to 1.00f,
        0.96f to 0.91f,
        1.04f to 0.74f
    )

    private fun curveCrossplane(): List<Pair<Float, Float>> = listOf(
        0.00f to 0.50f,
        0.25f to 0.70f,
        0.50f to 0.86f,
        0.76f to 1.00f,
        0.90f to 0.96f,
        0.98f to 0.88f,
        1.04f to 0.75f
    )

    private fun curveV4(): List<Pair<Float, Float>> = listOf(
        0.00f to 0.48f,
        0.25f to 0.68f,
        0.52f to 0.86f,
        0.75f to 1.00f,
        0.90f to 0.97f,
        0.98f to 0.90f,
        1.04f to 0.76f
    )

    private fun curveSupercharged(): List<Pair<Float, Float>> = listOf(
        0.00f to 0.45f,
        0.25f to 0.64f,
        0.50f to 0.82f,
        0.72f to 0.95f,
        0.88f to 1.00f,
        0.98f to 0.98f,
        1.04f to 0.85f
    )
}
