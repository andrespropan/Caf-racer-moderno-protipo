package com.example.render3d

import android.opengl.Matrix
import com.example.data.model.BikeCategory
import com.example.data.model.EngineType
import com.example.data.model.ExhaustCatalog
import com.example.data.model.FairingStyle
import com.example.data.model.FenderStyle
import com.example.data.model.FinishType
import com.example.data.model.GarageBikeConfig
import com.example.data.model.HandlebarStyle
import com.example.data.model.HeadlightStyle
import com.example.data.model.HeadlightTint
import com.example.data.model.MirrorStyle
import com.example.data.model.MotorcycleSpec
import com.example.data.model.MotorcycleTechSpecs
import com.example.data.model.SeatStyle
import com.example.data.model.TankStyle
import com.example.physics.RideTelemetry
import kotlin.math.PI

internal class MotorcycleMesh3D(
    private val spec: MotorcycleSpec,
    private val config: GarageBikeConfig
) {
    private val techSheet = MotorcycleTechSpecs.forSpec(spec)
    private val visualProfile = MotorcycleVisualProfile.forBike(spec, techSheet)
    private val primaryRgb = DrawContext3D.parseHexRgb(config.primaryColorHex, 1f, 0.35f, 0f)
    private val accentRgb = DrawContext3D.parseHexRgb(config.accentColorHex, 0.95f, 0.95f, 0.95f)
    private val rimRgb = DrawContext3D.parseHexRgb(config.rimColorHex, 1f, 0.7f, 0f)
    private val exhaustSpec = ExhaustCatalog.find(config.exhaustBrandId)
    private val exhaustCanRgb = DrawContext3D.parseHexRgb(exhaustSpec.canisterColorHex, 0.25f, 0.25f, 0.28f)
    private val exhaustTipRgb = DrawContext3D.parseHexRgb(exhaustSpec.tipColorHex, 0.65f, 0.65f, 0.70f)
    private val underglowRgb = if (config.underglowHex != "NONE") DrawContext3D.parseHexRgb(config.underglowHex, 0f, 0.9f, 1f) else null

    private val headlightRgb = when (HeadlightTint.fromRaw(config.headlightTint)) {
        HeadlightTint.CLEAR -> floatArrayOf(1f, 0.98f, 0.90f)
        HeadlightTint.AMBER -> floatArrayOf(1f, 0.72f, 0.10f)
        HeadlightTint.SMOKE -> floatArrayOf(0.55f, 0.60f, 0.68f)
        HeadlightTint.NEON_BLUE -> floatArrayOf(0.25f, 0.88f, 1f)
    }

    private val finishSpec = when (FinishType.fromRaw(config.finishType)) {
        FinishType.GLOSS -> 0.62f
        FinishType.METALLIC -> 0.88f
        FinishType.MATTE -> 0.10f
        FinishType.CARBON -> 0.36f
    }

    private val tankStyle = TankStyle.fromRaw(config.tankStyle)
    private val seatStyle = SeatStyle.fromRaw(config.seatStyle)
    private val fairingStyle = FairingStyle.fromRaw(config.fairingStyle)
    private val fenderStyle = FenderStyle.fromRaw(config.fenderStyle)
    private val handlebarStyle = HandlebarStyle.fromRaw(config.handlebarStyle)
    private val headlightStyle = HeadlightStyle.fromRaw(config.headlightStyle)
    private val mirrorStyle = MirrorStyle.fromRaw(config.mirrorStyle)

    fun drawMotorcycle(
        ctx: DrawContext3D,
        tel: RideTelemetry,
        isFirstPerson: Boolean,
        mirrorTexId: Int,
        hideRider: Boolean = false
    ) {
        val wb = spec.wheelbaseM
        val rearR = spec.rearWheelRadiusM
        val frontR = spec.frontWheelRadiusM
        val suspRearOffset = -tel.rearSuspComp * 0.07f
        val suspFrontOffset = -tel.frontSuspComp * 0.08f

        val base = FloatArray(16)
        Matrix.setIdentityM(base, 0)
        Matrix.translateM(base, 0, tel.xMeters, tel.yMeters, tel.zMeters)
        Matrix.rotateM(base, 0, -tel.yawRad * 180f / PI.toFloat(), 0f, 1f, 0f)
        Matrix.rotateM(base, 0, tel.rollDeg, 1f, 0f, 0f)

        if (underglowRgb != null && !isFirstPerson) {
            ctx.drawBoxOn(
                base, wb * 0.5f, -rearR + 0.03f, 0f, 1.55f, 0.02f, 0.85f,
                underglowRgb[0], underglowRgb[1], underglowRgb[2], emissive = 0.85f
            )
        }

        val bikeFrame = FloatArray(16)
        Matrix.setIdentityM(bikeFrame, 0)
        Matrix.rotateM(bikeFrame, 0, tel.pitchDeg, 0f, 0f, 1f)
        val worldBike = FloatArray(16)
        Matrix.multiplyMM(worldBike, 0, base, 0, bikeFrame, 0)

        if (!isFirstPerson) {
            val tireW = when (visualProfile.wheelDesign) {
                MotorcycleWheelDesign.SCOOTER_CAST -> 0.11f
                MotorcycleWheelDesign.CLASSIC_CAST -> 0.13f
                MotorcycleWheelDesign.SPORT_CAST -> 0.16f
                MotorcycleWheelDesign.FORGED -> 0.18f
                MotorcycleWheelDesign.WIRE_18 -> 0.12f
                MotorcycleWheelDesign.MOTARD_CAST -> 0.16f
            }
            drawWheel3D(ctx, worldBike, 0f, 0f, rearR, tireW, tel.wheelRotationRad, isFront = false)
        }

        // Front fork & steering column using real OEM rake angle
        val forkBase = FloatArray(16)
        Matrix.setIdentityM(forkBase, 0)
        Matrix.translateM(forkBase, 0, wb, frontR - rearR + 0.42f + suspFrontOffset, 0f)
        Matrix.rotateM(forkBase, 0, -(techSheet.rakeDeg ?: 27f).coerceIn(20f, 32f), 0f, 0f, 1f)
        Matrix.rotateM(forkBase, 0, -tel.steerAngleDeg, 0f, 1f, 0f)
        val worldFork = FloatArray(16)
        Matrix.multiplyMM(worldFork, 0, worldBike, 0, forkBase, 0)

        if (!isFirstPerson) {
            val frontTireW = when (visualProfile.wheelDesign) {
                MotorcycleWheelDesign.SCOOTER_CAST -> 0.10f
                MotorcycleWheelDesign.CLASSIC_CAST -> 0.11f
                MotorcycleWheelDesign.SPORT_CAST -> 0.14f
                MotorcycleWheelDesign.FORGED -> 0.15f
                MotorcycleWheelDesign.WIRE_18 -> 0.10f
                MotorcycleWheelDesign.MOTARD_CAST -> 0.14f
            }
            drawWheel3D(ctx, worldFork, 0f, -0.45f, frontR, frontTireW, tel.wheelRotationRad, isFront = true)
        }

        // Fork stanchions & outer tubes (USD Gold on Sport/Motard, Chrome/Black on Commuter)
        val forkColor = when {
            visualProfile.upsideDownFork && (spec.brand == "KTM" || spec.brand == "Husqvarna") -> floatArrayOf(0.86f, 0.68f, 0.20f)
            visualProfile.upsideDownFork -> floatArrayOf(0.72f, 0.75f, 0.80f)
            visualProfile.family == MotorcycleBodyFamily.MOTOCROSS || visualProfile.family == MotorcycleBodyFamily.DUAL_SPORT -> floatArrayOf(0.74f, 0.76f, 0.78f)
            else -> floatArrayOf(0.64f, 0.68f, 0.72f)
        }
        ctx.drawBoxOn(worldFork, 0f, -0.14f, -0.11f, 0.052f, 0.68f, 0.052f, forkColor[0], forkColor[1], forkColor[2], spec = 0.75f)
        ctx.drawBoxOn(worldFork, 0f, -0.14f, 0.11f, 0.052f, 0.68f, 0.052f, forkColor[0], forkColor[1], forkColor[2], spec = 0.75f)

        // Front Fender
        when (fenderStyle) {
            FenderStyle.HIGH_ENDURO -> {
                ctx.drawBoxOn(worldFork, 0.19f, 0.02f, 0f, 0.38f, 0.045f, 0.16f, primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = finishSpec, rotZDeg = -6f)
            }
            FenderStyle.SHORT_CARBON -> {
                ctx.drawBoxOn(worldFork, 0.02f, -0.24f, 0f, 0.26f, 0.035f, 0.15f, 0.12f, 0.13f, 0.16f, spec = 0.45f)
            }
            FenderStyle.DELETE -> Unit
            FenderStyle.STOCK -> {
                if (spec.category == BikeCategory.DIRT_BIKE) {
                    ctx.drawBoxOn(worldFork, 0.18f, -0.02f, 0f, 0.36f, 0.04f, 0.16f, primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = finishSpec)
                } else {
                    ctx.drawBoxOn(worldFork, 0.03f, -0.24f, 0f, 0.34f, 0.04f, 0.15f, primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = finishSpec)
                }
            }
        }

        // Triple clamp, Handlebars & Cockpit Controls
        drawCockpitAndFrontEnd(ctx, worldFork, tel, isFirstPerson, mirrorTexId)

        // Frame, Tank, Seat, Engine & Suspension
        val tankY = 0.47f + suspRearOffset
        drawTankAndSeatAndFairing(ctx, worldBike, worldFork, wb, tankY, suspRearOffset, suspFrontOffset)

        if (!isFirstPerson) {
            drawEngineDrivetrainAndExhaust(ctx, worldBike, wb, tankY, suspRearOffset, tel.backfireTimer)
            if (!hideRider) {
                drawAnimatedRider(ctx, worldBike, wb, tankY, tel)
            }
        }
    }

    private fun drawCockpitAndFrontEnd(
        ctx: DrawContext3D,
        worldFork: FloatArray,
        tel: RideTelemetry,
        isFirstPerson: Boolean,
        mirrorTexId: Int
    ) {
        ctx.drawBoxOn(worldFork, 0f, 0.20f, 0f, 0.10f, 0.04f, 0.28f, 0.15f, 0.16f, 0.19f, spec = 0.5f)

        val barWidth = when (handlebarStyle) {
            HandlebarStyle.CLIP_ON -> 0.56f
            HandlebarStyle.CLUBMAN_CAFE -> 0.60f
            HandlebarStyle.HIGH_MX -> 0.78f
            HandlebarStyle.STOCK -> visualProfile.handlebarWidth
        }
        val barDropY = when (handlebarStyle) {
            HandlebarStyle.CLIP_ON -> 0.18f
            HandlebarStyle.CLUBMAN_CAFE -> 0.20f
            HandlebarStyle.HIGH_MX -> 0.28f
            HandlebarStyle.STOCK -> 0.24f
        }

        if (handlebarStyle == HandlebarStyle.CLIP_ON) {
            ctx.drawBoxOn(worldFork, -0.02f, barDropY, -barWidth * 0.28f, 0.03f, 0.03f, barWidth * 0.42f, 0.22f, 0.24f, 0.28f, rotYDeg = 14f)
            ctx.drawBoxOn(worldFork, -0.02f, barDropY, barWidth * 0.28f, 0.03f, 0.03f, barWidth * 0.42f, 0.22f, 0.24f, 0.28f, rotYDeg = -14f)
        } else {
            ctx.drawBoxOn(worldFork, -0.02f, barDropY, 0f, 0.032f, 0.032f, barWidth, 0.18f, 0.20f, 0.24f, spec = 0.6f)
            if (handlebarStyle == HandlebarStyle.HIGH_MX) {
                ctx.drawBoxOn(worldFork, -0.02f, barDropY + 0.05f, 0f, 0.036f, 0.036f, 0.26f, accentRgb[0], accentRgb[1], accentRgb[2], spec = 0.2f)
            }
        }

        // Grips & Brake/Clutch Levers
        ctx.drawBoxOn(worldFork, -0.02f, barDropY, -barWidth * 0.44f, 0.042f, 0.042f, 0.13f, 0.06f, 0.06f, 0.07f, spec = 0.1f)
        ctx.drawBoxOn(worldFork, -0.02f, barDropY, barWidth * 0.44f, 0.042f, 0.042f, 0.13f, 0.06f, 0.06f, 0.07f, spec = 0.1f)
        ctx.drawBoxOn(worldFork, 0.04f, barDropY - 0.01f, -barWidth * 0.36f, 0.015f, 0.02f, 0.12f, 0.78f, 0.80f, 0.84f, spec = 0.8f)
        ctx.drawBoxOn(worldFork, 0.04f, barDropY - 0.01f, barWidth * 0.36f, 0.015f, 0.02f, 0.12f, 0.78f, 0.80f, 0.84f, spec = 0.8f)

        // Functional 3D Mirrors (Live FBO reflection texture when in FPS!)
        val showMirrors = mirrorStyle != MirrorStyle.CIRCUIT_DELETE &&
            !(mirrorStyle == MirrorStyle.STOCK && spec.category == BikeCategory.DIRT_BIKE)
        if (showMirrors) {
            val isBarEnd = mirrorStyle == MirrorStyle.BAR_END_CAFE
            val stalkZ = if (isBarEnd) barWidth * 0.51f else barWidth * 0.38f
            val stalkY = if (isBarEnd) barDropY + 0.08f else barDropY + 0.13f
            val glassY = if (isBarEnd) barDropY + 0.13f else barDropY + 0.18f
            val glassZ = if (isBarEnd) barWidth * 0.52f else barWidth * 0.44f
            val mirrorW = if (isBarEnd) 0.105f else 0.13f
            val mirrorH = if (isBarEnd) 0.085f else 0.080f

            // Stalks
            ctx.drawBoxOn(worldFork, 0.00f, stalkY, -stalkZ, 0.018f, 0.12f, 0.018f, 0.12f, 0.12f, 0.14f)
            ctx.drawBoxOn(worldFork, 0.00f, stalkY, stalkZ, 0.018f, 0.12f, 0.018f, 0.12f, 0.12f, 0.14f)
            // Mirror housings
            ctx.drawBoxOn(worldFork, 0.005f, glassY, -glassZ, 0.025f, mirrorH + 0.016f, mirrorW + 0.016f, 0.14f, 0.15f, 0.18f, spec = 0.6f)
            ctx.drawBoxOn(worldFork, 0.005f, glassY, glassZ, 0.025f, mirrorH + 0.016f, mirrorW + 0.016f, 0.14f, 0.15f, 0.18f, spec = 0.6f)
            // Live mirror glass quads facing rider (-X)
            val tex = if (isFirstPerson) mirrorTexId else 0
            ctx.drawMirrorGlassOn(worldFork, -0.010f, glassY, -glassZ, mirrorH, mirrorW, rotYDeg = -8f, mirrorTexId = tex)
            ctx.drawMirrorGlassOn(worldFork, -0.010f, glassY, glassZ, mirrorH, mirrorW, rotYDeg = 8f, mirrorTexId = tex)
        }

        // Physical Cockpit Gauge & Glowing RPM Strip
        ctx.drawBoxOn(worldFork, 0.06f, 0.22f, 0f, 0.07f, 0.065f, 0.18f, 0.08f, 0.09f, 0.11f)
        val rpmPct = (tel.rpm / tel.redlineRpm).coerceIn(0f, 1f)
        ctx.drawBoxOn(
            worldFork, 0.025f, 0.258f, 0f, 0.012f, 0.018f, 0.14f * rpmPct.coerceAtLeast(0.08f),
            if (rpmPct > 0.88f) 1f else 0.05f, if (rpmPct > 0.88f) 0.15f else 0.85f, 0.95f, emissive = 0.85f
        )

        // Headlight by HeadlightStyle
        when (headlightStyle) {
            HeadlightStyle.ROUND_CAFE -> {
                ctx.drawCylinderXOn(worldFork, 0.09f, 0.09f, 0f, 0.11f, 0.19f, 0.16f, 0.17f, 0.20f, spec = 0.75f)
                ctx.drawCylinderXOn(worldFork, 0.145f, 0.09f, 0f, 0.02f, 0.165f, headlightRgb[0], headlightRgb[1], headlightRgb[2], emissive = 0.95f)
            }
            HeadlightStyle.DUAL_PROJECTOR -> {
                ctx.drawBoxOn(worldFork, 0.08f, 0.09f, 0f, 0.10f, 0.11f, 0.24f, 0.10f, 0.11f, 0.14f)
                ctx.drawCylinderXOn(worldFork, 0.12f, 0.09f, -0.065f, 0.04f, 0.085f, headlightRgb[0], headlightRgb[1], headlightRgb[2], emissive = 0.95f)
                ctx.drawCylinderXOn(worldFork, 0.12f, 0.09f, 0.065f, 0.04f, 0.085f, headlightRgb[0], headlightRgb[1], headlightRgb[2], emissive = 0.95f)
            }
            HeadlightStyle.LED_BAR -> {
                ctx.drawBoxOn(worldFork, 0.08f, 0.10f, 0f, 0.05f, 0.22f, 0.20f, 0.92f, 0.94f, 0.96f, spec = 0.2f)
                ctx.drawBoxOn(worldFork, 0.105f, 0.08f, 0f, 0.03f, 0.055f, 0.16f, headlightRgb[0], headlightRgb[1], headlightRgb[2], emissive = 1.0f)
            }
            HeadlightStyle.STOCK -> drawModelSpecificHeadlight(ctx, worldFork)
        }

        // Fairing / Windscreen Cowl
        when (fairingStyle) {
            FairingStyle.CAFE_BULLET -> {
                ctx.drawTankOn(worldFork, 0.07f, 0.14f, 0f, 0.26f, 0.26f, 0.30f, primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = finishSpec)
                ctx.drawBoxOn(worldFork, 0.07f, 0.31f, 0f, 0.14f, 0.14f, 0.26f, 0.12f, 0.18f, 0.26f, alpha = 0.65f, spec = 0.9f)
            }
            FairingStyle.STREETFIGHTER -> {
                ctx.drawBoxOn(worldFork, 0.08f, 0.16f, 0f, 0.14f, 0.20f, 0.26f, accentRgb[0], accentRgb[1], accentRgb[2], spec = finishSpec, rotZDeg = -18f)
            }
            FairingStyle.NAKED_STRIPPED -> Unit
            FairingStyle.STOCK -> {
                if (spec.category == BikeCategory.SUPERBIKE) {
                    ctx.drawBoxOn(worldFork, 0.10f, 0.34f, 0f, 0.18f, 0.16f, 0.32f, 0.12f, 0.18f, 0.28f, alpha = 0.65f, spec = 0.9f)
                }
            }
        }
    }

    private fun drawModelSpecificHeadlight(ctx: DrawContext3D, worldFork: FloatArray) {
        val bodyR = 0.08f
        val bodyG = 0.09f
        val bodyB = 0.12f
        fun roundLamp(z: Float, diameter: Float) {
            ctx.drawCylinderXOn(worldFork, 0.09f, 0.09f, z, 0.10f, diameter, 0.10f, 0.11f, 0.14f, spec = 0.78f)
            ctx.drawCylinderXOn(worldFork, 0.145f, 0.09f, z, 0.018f, diameter * 0.82f,
                headlightRgb[0], headlightRgb[1], headlightRgb[2], emissive = 0.95f)
        }
        fun led(z: Float, y: Float, width: Float, height: Float) {
            ctx.drawBoxOn(worldFork, 0.125f, y, z, 0.035f, height, width,
                headlightRgb[0], headlightRgb[1], headlightRgb[2], emissive = 0.95f)
        }
        when (visualProfile.frontDesign) {
            MotorcycleFrontDesign.ROUND, MotorcycleFrontDesign.RETRO_ROUND,
            MotorcycleFrontDesign.COMMUTER_ROUND, MotorcycleFrontDesign.V_TWIN_ROUND -> roundLamp(0f, 0.18f)
            MotorcycleFrontDesign.SCOOTER_APRON -> {
                ctx.drawBoxOn(worldFork, 0.08f, 0.08f, 0f, 0.12f, 0.16f, 0.23f, bodyR, bodyG, bodyB, spec = 0.45f)
                led(0f, 0.09f, 0.15f, 0.045f)
                led(-0.085f, 0.04f, 0.035f, 0.04f)
                led(0.085f, 0.04f, 0.035f, 0.04f)
            }
            MotorcycleFrontDesign.SPORT_SCOOTER -> {
                ctx.drawBoxOn(worldFork, 0.08f, 0.08f, 0f, 0.13f, 0.14f, 0.26f, bodyR, bodyG, bodyB, spec = 0.55f)
                led(-0.075f, 0.10f, 0.10f, 0.055f)
                led(0.075f, 0.10f, 0.10f, 0.055f)
            }
            MotorcycleFrontDesign.PREMIUM_TWIN_LED, MotorcycleFrontDesign.MAXI_WIDE_LED -> {
                ctx.drawBoxOn(worldFork, 0.08f, 0.08f, 0f, 0.15f, 0.18f, 0.34f, bodyR, bodyG, bodyB, spec = 0.65f)
                led(-0.105f, 0.09f, 0.14f, 0.075f)
                led(0.105f, 0.09f, 0.14f, 0.075f)
                ctx.drawBoxOn(worldFork, 0.10f, 0.205f, 0f, 0.035f, 0.025f, 0.18f,
                    0.84f, 0.90f, 0.98f, emissive = 0.75f)
            }
            MotorcycleFrontDesign.DUALSPORT_STACKED, MotorcycleFrontDesign.MOTOCROSS_PLATE -> {
                ctx.drawBoxOn(worldFork, 0.08f, 0.11f, 0f, 0.08f, 0.27f, 0.23f,
                    primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = finishSpec)
                led(0f, 0.10f, 0.12f, 0.075f)
                if (visualProfile.frontDesign == MotorcycleFrontDesign.DUALSPORT_STACKED) {
                    led(0f, 0.20f, 0.08f, 0.025f)
                }
            }
            MotorcycleFrontDesign.SUPERMOTO_MASK -> {
                ctx.drawBoxOn(worldFork, 0.08f, 0.10f, 0f, 0.11f, 0.21f, 0.25f,
                    primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = finishSpec, rotZDeg = -8f)
                led(0f, 0.10f, 0.17f, 0.085f)
            }
            MotorcycleFrontDesign.DUKE_SPLIT_LED, MotorcycleFrontDesign.STREETFIGHTER_SHARP,
            MotorcycleFrontDesign.SUPERCHARGED_NAKED -> {
                ctx.drawBoxOn(worldFork, 0.08f, 0.14f, 0f, 0.12f, 0.19f, 0.28f,
                    bodyR, bodyG, bodyB, spec = 0.68f, rotZDeg = -12f)
                led(-0.078f, 0.15f, 0.11f, 0.038f)
                led(0.078f, 0.15f, 0.11f, 0.038f)
                ctx.drawBoxOn(worldFork, 0.13f, 0.065f, 0f, 0.035f, 0.035f, 0.10f,
                    0.04f, 0.05f, 0.07f, spec = 0.9f)
            }
            MotorcycleFrontDesign.COMMUTER_ANGULAR, MotorcycleFrontDesign.COMPACT_NAKED_LED,
            MotorcycleFrontDesign.WIDE_NAKED_LED, MotorcycleFrontDesign.TRIPLE_LED -> {
                ctx.drawBoxOn(worldFork, 0.08f, 0.10f, 0f, 0.12f, 0.16f, 0.26f,
                    bodyR, bodyG, bodyB, spec = 0.58f)
                val lampWidth = if (visualProfile.frontDesign == MotorcycleFrontDesign.TRIPLE_LED) 0.21f else 0.09f
                led(-0.07f, 0.10f, lampWidth, 0.055f)
                led(0.07f, 0.10f, lampWidth, 0.055f)
            }
            MotorcycleFrontDesign.SPORT_SINGLE -> {
                ctx.drawBoxOn(worldFork, 0.09f, 0.12f, 0f, 0.14f, 0.20f, 0.25f, bodyR, bodyG, bodyB, spec = 0.7f)
                led(0f, 0.12f, 0.13f, 0.07f)
            }
            MotorcycleFrontDesign.SPORT_TWIN, MotorcycleFrontDesign.SPORT_INLINE4,
            MotorcycleFrontDesign.CROSSPLANE_RACE, MotorcycleFrontDesign.SPORT_V4,
            MotorcycleFrontDesign.HYPERSPORT, MotorcycleFrontDesign.SUPERCHARGED_RACE -> {
                ctx.drawBoxOn(worldFork, 0.10f, 0.13f, 0f, 0.16f, 0.20f, 0.34f,
                    bodyR, bodyG, bodyB, spec = 0.72f, rotZDeg = -4f)
                led(-0.105f, 0.12f, 0.12f, 0.060f)
                led(0.105f, 0.12f, 0.12f, 0.060f)
                // Central ram-air intake and screen base distinguish fully faired front masks.
                ctx.drawBoxOn(worldFork, 0.145f, 0.055f, 0f, 0.035f, 0.05f, 0.11f,
                    0.025f, 0.03f, 0.045f, spec = 0.9f)
            }
        }
    }

    private fun drawScooterBody(
        ctx: DrawContext3D,
        worldBike: FloatArray,
        wb: Float,
        suspRearOffset: Float,
        suspFrontOffset: Float
    ) {
        val floorWidth = if (visualProfile.family == MotorcycleBodyFamily.MAXI_SCOOTER ||
            visualProfile.family == MotorcycleBodyFamily.SPORT_MAXI) 0.46f else 0.36f
        ctx.drawBoxOn(worldBike, wb * 0.43f, 0.10f + suspRearOffset, 0f,
            wb * 0.58f, 0.11f, floorWidth, 0.12f, 0.13f, 0.16f, spec = 0.25f)
        when (visualProfile.family) {
            MotorcycleBodyFamily.MINI_MOTO -> {
                ctx.drawTankOn(worldBike, wb * 0.56f, 0.40f + suspFrontOffset, 0f,
                    0.38f, 0.20f, 0.26f, primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = finishSpec)
                ctx.drawBoxOn(worldBike, wb * 0.28f, 0.42f + suspRearOffset, 0f,
                    0.42f, 0.10f, 0.24f, 0.10f, 0.11f, 0.13f, spec = 0.2f)
                ctx.drawBoxOn(worldBike, -wb * 0.03f, 0.48f + suspRearOffset, 0f,
                    0.27f, 0.07f, 0.22f, primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = finishSpec)
            }
            MotorcycleBodyFamily.CITY_SCOOTER, MotorcycleBodyFamily.RETRO_SCOOTER -> {
                ctx.drawTankOn(worldBike, wb * 0.77f, 0.35f + suspFrontOffset, 0f,
                    0.34f, 0.48f, 0.34f, primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = finishSpec)
                ctx.drawTankOn(worldBike, wb * 0.17f, 0.30f + suspRearOffset, 0f,
                    0.52f, 0.30f, 0.35f, primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = finishSpec)
                ctx.drawBoxOn(worldBike, wb * 0.48f, 0.16f + suspRearOffset, 0f,
                    0.64f, 0.09f, 0.36f, accentRgb[0], accentRgb[1], accentRgb[2], spec = 0.3f)
            }
            MotorcycleBodyFamily.SPORT_SCOOTER -> {
                ctx.drawTankOn(worldBike, wb * 0.77f, 0.37f + suspFrontOffset, 0f,
                    0.40f, 0.42f, 0.33f, primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = finishSpec, rotZDeg = -5f)
                ctx.drawTankOn(worldBike, wb * 0.22f, 0.30f + suspRearOffset, 0f,
                    0.55f, 0.24f, 0.34f, primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = finishSpec)
                ctx.drawBoxOn(worldBike, wb * 0.69f, 0.15f + suspFrontOffset, 0f,
                    0.44f, 0.08f, 0.38f, accentRgb[0], accentRgb[1], accentRgb[2], spec = finishSpec)
            }
            MotorcycleBodyFamily.PREMIUM_SCOOTER -> {
                ctx.drawTankOn(worldBike, wb * 0.80f, 0.40f + suspFrontOffset, 0f,
                    0.44f, 0.50f, 0.40f, primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = finishSpec)
                ctx.drawTankOn(worldBike, wb * 0.20f, 0.31f + suspRearOffset, 0f,
                    0.62f, 0.28f, 0.40f, primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = finishSpec)
                ctx.drawBoxOn(worldBike, wb * 0.53f, 0.18f + suspRearOffset, 0f,
                    0.70f, 0.10f, 0.40f, accentRgb[0], accentRgb[1], accentRgb[2], spec = 0.28f)
                ctx.drawBoxOn(worldBike, wb * 0.83f, 0.63f + suspFrontOffset, 0f,
                    0.035f, 0.25f, 0.32f, 0.18f, 0.22f, 0.29f, alpha = 0.58f, spec = 0.88f)
            }
            MotorcycleBodyFamily.MAXI_SCOOTER, MotorcycleBodyFamily.SPORT_MAXI -> {
                ctx.drawTankOn(worldBike, wb * 0.82f, 0.41f + suspFrontOffset, 0f,
                    0.48f, 0.54f, 0.45f, primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = finishSpec)
                ctx.drawTankOn(worldBike, wb * 0.22f, 0.34f + suspRearOffset, 0f,
                    0.68f, 0.32f, 0.44f, primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = finishSpec)
                ctx.drawBoxOn(worldBike, wb * 0.54f, 0.17f + suspRearOffset, 0f,
                    0.78f, 0.12f, 0.48f, accentRgb[0], accentRgb[1], accentRgb[2], spec = 0.35f)
                ctx.drawBoxOn(worldBike, wb * 0.85f, 0.68f + suspFrontOffset, 0f,
                    0.035f, 0.32f, 0.40f, 0.16f, 0.21f, 0.28f, alpha = 0.62f, spec = 0.9f)
            }
            else -> Unit
        }
    }

    private fun drawModelSpecificBodywork(
        ctx: DrawContext3D,
        worldBike: FloatArray,
        wb: Float,
        tankY: Float,
        suspRearOffset: Float
    ) {
        // Build a model silhouette with paired side panels, not one category-sized generic box.
        for (side in listOf(-1f, 1f)) {
            when (visualProfile.family) {
                MotorcycleBodyFamily.CLASSIC_COMMUTER -> {
                    ctx.drawTankOn(worldBike, wb * 0.35f, tankY - 0.08f, side * 0.145f,
                        0.38f, 0.18f, 0.055f, accentRgb[0], accentRgb[1], accentRgb[2], spec = 0.28f)
                    ctx.drawBoxOn(worldBike, wb * 0.08f, tankY - 0.09f, side * 0.12f,
                        0.30f, 0.10f, 0.035f, 0.20f, 0.21f, 0.23f, spec = 0.5f)
                }
                MotorcycleBodyFamily.SPORT_COMMUTER -> {
                    ctx.drawTankOn(worldBike, wb * 0.70f, 0.26f + suspRearOffset, side * 0.16f,
                        0.42f, 0.23f, 0.10f, primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = finishSpec, rotZDeg = -10f)
                    ctx.drawBoxOn(worldBike, wb * 0.69f, 0.23f + suspRearOffset, side * 0.205f,
                        0.20f, 0.10f, 0.012f, accentRgb[0], accentRgb[1], accentRgb[2], spec = 0.48f, rotZDeg = -18f)
                }
                MotorcycleBodyFamily.DUAL_SPORT -> {
                    ctx.drawTankOn(worldBike, wb * 0.68f, 0.34f + suspRearOffset, side * 0.15f,
                        0.40f, 0.30f, 0.09f, primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = finishSpec, rotZDeg = -12f)
                    ctx.drawBoxOn(worldBike, wb * 0.70f, 0.20f + suspRearOffset, side * 0.18f,
                        0.27f, 0.18f, 0.025f, accentRgb[0], accentRgb[1], accentRgb[2], spec = 0.36f, rotZDeg = -20f)
                }
                MotorcycleBodyFamily.MOTOCROSS -> {
                    ctx.drawTankOn(worldBike, wb * 0.70f, 0.34f + suspRearOffset, side * 0.13f,
                        0.34f, 0.23f, 0.075f, primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = finishSpec, rotZDeg = -16f)
                    ctx.drawBoxOn(worldBike, wb * 0.69f, 0.19f + suspRearOffset, side * 0.17f,
                        0.21f, 0.19f, 0.02f, accentRgb[0], accentRgb[1], accentRgb[2], spec = 0.3f, rotZDeg = -18f)
                    ctx.drawBoxOn(worldBike, -wb * 0.04f, tankY + 0.13f, side * 0.12f,
                        0.30f, 0.19f, 0.025f, primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = finishSpec, rotZDeg = 18f)
                }
                MotorcycleBodyFamily.SUPERMOTO -> {
                    ctx.drawTankOn(worldBike, wb * 0.68f, 0.29f + suspRearOffset, side * 0.16f,
                        0.38f, 0.24f, 0.085f, primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = finishSpec, rotZDeg = -10f)
                    ctx.drawBoxOn(worldBike, wb * 0.68f, 0.18f + suspRearOffset, side * 0.19f,
                        0.25f, 0.16f, 0.025f, accentRgb[0], accentRgb[1], accentRgb[2], spec = 0.35f)
                }
                MotorcycleBodyFamily.NAKED_TRELLIS, MotorcycleBodyFamily.NAKED_PARALLEL_TWIN,
                MotorcycleBodyFamily.NAKED_COMPACT_TWIN, MotorcycleBodyFamily.NAKED_TRIPLE,
                MotorcycleBodyFamily.NAKED_INLINE_FOUR, MotorcycleBodyFamily.NAKED_V_TWIN,
                MotorcycleBodyFamily.NAKED_SUPERCHARGED, MotorcycleBodyFamily.STREETFIGHTER_V4 -> {
                    if (visualProfile.radiatorVisible) {
                        ctx.drawBoxOn(worldBike, wb * 0.61f, 0.20f + suspRearOffset, side * 0.18f,
                            0.20f, 0.25f, 0.035f, 0.12f, 0.14f, 0.17f, spec = 0.6f)
                        for (fin in 0..4) {
                            ctx.drawBoxOn(worldBike, wb * 0.61f, 0.11f + fin * 0.045f + suspRearOffset, side * 0.202f,
                                0.18f, 0.012f, 0.009f, 0.48f, 0.51f, 0.55f, spec = 0.7f)
                        }
                    }
                    val frameColor = if (visualProfile.frameDesign == MotorcycleFrameDesign.TRELLIS)
                        primaryRgb else floatArrayOf(0.46f, 0.49f, 0.54f)
                    ctx.drawCylinderXOn(worldBike, wb * 0.48f, 0.30f + suspRearOffset, side * 0.13f,
                        0.52f, 0.035f, frameColor[0], frameColor[1], frameColor[2], spec = 0.74f, rotZDeg = 18f)
                    ctx.drawCylinderXOn(worldBike, wb * 0.49f, 0.08f + suspRearOffset, side * 0.13f,
                        0.48f, 0.035f, frameColor[0], frameColor[1], frameColor[2], spec = 0.68f, rotZDeg = -18f)
                    ctx.drawCylinderXOn(worldBike, wb * 0.28f, 0.20f + suspRearOffset, side * 0.14f,
                        0.46f, 0.03f, frameColor[0], frameColor[1], frameColor[2], spec = 0.68f, rotZDeg = -28f)
                }
                MotorcycleBodyFamily.SPORT_SINGLE, MotorcycleBodyFamily.SPORT_PARALLEL_TWIN,
                MotorcycleBodyFamily.SPORT_INLINE_FOUR, MotorcycleBodyFamily.SPORT_CROSSPLANE,
                MotorcycleBodyFamily.SPORT_V4, MotorcycleBodyFamily.HYPERSPORT,
                MotorcycleBodyFamily.SUPERCHARGED_SPORT -> {
                    ctx.drawTankOn(worldBike, wb * 0.68f, 0.22f + suspRearOffset, side * 0.17f,
                        0.62f, 0.25f, 0.13f, primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = finishSpec, rotZDeg = -9f)
                    ctx.drawBoxOn(worldBike, wb * 0.70f, 0.20f + suspRearOffset, side * 0.235f,
                        0.34f, 0.18f, 0.018f, accentRgb[0], accentRgb[1], accentRgb[2], spec = 0.50f, rotZDeg = -12f)
                    ctx.drawBoxOn(worldBike, wb * 0.74f, 0.30f + suspRearOffset, side * 0.246f,
                        0.16f, 0.07f, 0.012f, 0.035f, 0.045f, 0.06f, spec = 0.72f, rotZDeg = 8f)
                }
                else -> Unit
            }
        }

        // Chassis architecture remains visible through the fairings at the lower frame.
        when (visualProfile.frameDesign) {
            MotorcycleFrameDesign.TRELLIS -> {
                for (side in listOf(-1f, 1f)) {
                    ctx.drawCylinderXOn(worldBike, wb * 0.50f, 0.27f + suspRearOffset, side * 0.16f,
                        0.44f, 0.025f, primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = 0.72f, rotZDeg = 28f)
                    ctx.drawCylinderXOn(worldBike, wb * 0.42f, 0.12f + suspRearOffset, side * 0.15f,
                        0.36f, 0.025f, primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = 0.72f, rotZDeg = -24f)
                }
            }
            MotorcycleFrameDesign.TWIN_SPAR, MotorcycleFrameDesign.PERIMETER -> {
                for (side in listOf(-1f, 1f)) {
                    ctx.drawBoxOn(worldBike, wb * 0.49f, 0.23f + suspRearOffset, side * 0.16f,
                        0.62f, 0.075f, 0.04f, 0.48f, 0.51f, 0.56f, spec = 0.82f, rotZDeg = 12f)
                }
            }
            MotorcycleFrameDesign.CRADLE, MotorcycleFrameDesign.OFFROAD_CRADLE,
            MotorcycleFrameDesign.DIAMOND, MotorcycleFrameDesign.UNDERBONE -> {
                for (side in listOf(-1f, 1f)) {
                    ctx.drawCylinderXOn(worldBike, wb * 0.48f, 0.13f + suspRearOffset, side * 0.12f,
                        0.52f, 0.026f, 0.47f, 0.49f, 0.53f, spec = 0.6f, rotZDeg = 12f)
                }
            }
            MotorcycleFrameDesign.SCOOTER_UNDERBONE -> Unit
        }
    }

    private fun drawTankAndSeatAndFairing(
        ctx: DrawContext3D,
        worldBike: FloatArray,
        worldFork: FloatArray,
        wb: Float,
        tankY: Float,
        suspRearOffset: Float,
        suspFrontOffset: Float
    ) {
        if (spec.category == BikeCategory.SCOOTER && tankStyle == TankStyle.STOCK) {
            drawScooterBody(ctx, worldBike, wb, suspRearOffset, suspFrontOffset)
            return
        }

        // Sculpted Tank Geometry by TankStyle
        when (tankStyle) {
            TankStyle.CAFE_RACER -> {
                ctx.drawTankOn(worldBike, wb * 0.55f, tankY + 0.04f, 0f, 0.58f, 0.22f, 0.32f, primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = finishSpec)
                ctx.drawBoxOn(worldBike, wb * 0.55f, tankY + 0.155f, 0f, 0.46f, 0.015f, 0.06f, accentRgb[0], accentRgb[1], accentRgb[2], spec = 0.5f)
            }
            TankStyle.STUNT_COMPACT -> {
                ctx.drawTankOn(worldBike, wb * 0.53f, tankY + 0.01f, 0f, 0.44f, 0.21f, 0.30f, primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = finishSpec, rotZDeg = -6f)
            }
            TankStyle.RALLY_ADV -> {
                ctx.drawTankOn(worldBike, wb * 0.54f, tankY + 0.08f, 0f, 0.56f, 0.28f, 0.38f, primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = finishSpec)
                ctx.drawBoxOn(worldBike, wb * 0.66f, tankY - 0.04f, 0f, 0.26f, 0.24f, 0.40f, accentRgb[0], accentRgb[1], accentRgb[2], spec = finishSpec)
            }
            TankStyle.STOCK -> {
                ctx.drawTankOn(
                    worldBike, wb * 0.55f, tankY + 0.03f, 0f,
                    0.52f * visualProfile.tankLengthScale,
                    0.24f * visualProfile.tankHeightScale,
                    0.34f * visualProfile.tankWidthScale,
                    primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = finishSpec
                )
            }
        }

        // Model-specific fairings, frame members, radiator covers and tail bodywork.
        if (fairingStyle == FairingStyle.NAKED_STRIPPED) {
            ctx.drawCylinderXOn(worldBike, wb * 0.52f, 0.32f + suspRearOffset, -0.14f, 0.48f, 0.035f, accentRgb[0], accentRgb[1], accentRgb[2], spec = 0.7f, rotZDeg = 18f)
            ctx.drawCylinderXOn(worldBike, wb * 0.52f, 0.32f + suspRearOffset, 0.14f, 0.48f, 0.035f, accentRgb[0], accentRgb[1], accentRgb[2], spec = 0.7f, rotZDeg = 18f)
        }
        drawModelSpecificBodywork(ctx, worldBike, wb, tankY, suspRearOffset)

        // Seat & Tail Section by SeatStyle
        when (seatStyle) {
            SeatStyle.CAFE_COWL -> {
                ctx.drawBoxOn(worldBike, wb * 0.24f, tankY - 0.01f, 0f, 0.42f, 0.10f, 0.24f, 0.28f, 0.16f, 0.10f, spec = 0.18f)
                ctx.drawTankOn(worldBike, wb * 0.02f, tankY + 0.04f, 0f, 0.28f, 0.16f, 0.24f, primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = finishSpec)
            }
            SeatStyle.FLAT_SCRAMBLER -> {
                ctx.drawBoxOn(worldBike, wb * 0.22f, tankY + 0.01f, 0f, 0.58f, 0.09f, 0.24f, 0.32f, 0.20f, 0.12f, spec = 0.15f)
            }
            SeatStyle.SPORT_MONOPOSTO -> {
                ctx.drawBoxOn(worldBike, wb * 0.27f, tankY - 0.01f, 0f, 0.34f, 0.10f, 0.24f, 0.10f, 0.10f, 0.12f, spec = 0.15f)
                ctx.drawBoxOn(worldBike, wb * 0.04f, tankY + 0.07f, 0f, 0.34f, 0.12f, 0.26f, accentRgb[0], accentRgb[1], accentRgb[2], spec = finishSpec, rotZDeg = 14f)
            }
            SeatStyle.STOCK -> {
                if (spec.category == BikeCategory.DIRT_BIKE) {
                    ctx.drawBoxOn(worldBike, wb * 0.26f, tankY + visualProfile.tailRise + 0.02f, 0f, 0.62f, 0.12f, 0.20f, accentRgb[0], accentRgb[1], accentRgb[2], spec = 0.1f)
                } else {
                    ctx.drawBoxOn(worldBike, wb * 0.24f, tankY + visualProfile.tailRise - 0.02f, 0f, 0.54f * visualProfile.seatLengthScale, 0.14f, 0.26f, 0.12f, 0.12f, 0.14f, spec = 0.15f)
                }
            }
        }
    }

    private fun drawEngineDrivetrainAndExhaust(
        ctx: DrawContext3D,
        worldBike: FloatArray,
        wb: Float,
        tankY: Float,
        suspRearOffset: Float,
        backfireTimer: Float
    ) {
        // Swingarm
        ctx.drawBoxOn(worldBike, wb * 0.24f, 0.04f, 0f, wb * 0.52f, 0.07f, 0.22f, 0.45f, 0.48f, 0.52f, spec = 0.65f)

        // Rear Suspension: Twin Shocks on classic commuters, Monoshock on sport/dirt/modern street
        val isTwinShock = spec.category == BikeCategory.COMMUTER && spec.displacementCc <= 250
        if (isTwinShock) {
            ctx.drawBoxOn(worldBike, wb * 0.11f, 0.24f + suspRearOffset, -0.14f, 0.045f, 0.34f, 0.045f, 0.85f, 0.72f, 0.20f, spec = 0.7f, rotZDeg = 20f)
            ctx.drawBoxOn(worldBike, wb * 0.11f, 0.24f + suspRearOffset, 0.14f, 0.045f, 0.34f, 0.045f, 0.85f, 0.72f, 0.20f, spec = 0.7f, rotZDeg = 20f)
        } else {
            ctx.drawBoxOn(worldBike, wb * 0.28f, 0.22f + suspRearOffset, 0f, 0.06f, 0.28f, 0.06f, 0.92f, 0.22f, 0.18f, spec = 0.6f, rotZDeg = 32f)
        }

        // Engine block and individual cylinder barrels follow the catalog engine architecture.
        ctx.drawBoxOn(worldBike, wb * 0.44f, 0.16f + suspRearOffset, 0f, 0.32f, 0.20f, 0.26f, 0.22f, 0.24f, 0.28f, spec = 0.6f)
        val cylinderCount = when (spec.engineType) {
            EngineType.PARALLEL_TWIN_180, EngineType.PARALLEL_TWIN_270 -> 2
            EngineType.INLINE_3 -> 3
            EngineType.INLINE_4_SCREAMER, EngineType.INLINE_4_CROSSPLANE,
            EngineType.SUPERCHARGED_4 -> 4
            EngineType.V4_DESMO -> 4
            else -> 1
        }
        val bankWidth = when (cylinderCount) {
            1 -> 0.15f
            2 -> 0.22f
            3 -> 0.29f
            else -> 0.36f
        }
        val barrelWidth = (bankWidth / cylinderCount * 0.78f).coerceAtLeast(0.045f)
        for (cylinder in 0 until cylinderCount) {
            val vTwinFront = visualProfile.vTwinLayout && cylinder == 0
            val vTwinRear = visualProfile.vTwinLayout && cylinder == 1
            val v4FrontBank = spec.engineType == EngineType.V4_DESMO && cylinder % 2 == 0
            val zOffset = when {
                visualProfile.vTwinLayout -> if (vTwinFront) -0.065f else 0.065f
                spec.engineType == EngineType.V4_DESMO -> if (cylinder < 2) -0.09f else 0.09f
                else -> (cylinder - (cylinderCount - 1) * 0.5f) * (bankWidth / cylinderCount)
            }
            val xOffset = when {
                visualProfile.vTwinLayout && vTwinFront -> 0.055f
                visualProfile.vTwinLayout && vTwinRear -> -0.035f
                spec.engineType == EngineType.V4_DESMO && v4FrontBank -> 0.045f
                spec.engineType == EngineType.V4_DESMO -> -0.045f
                else -> 0f
            }
            val yOffset = when {
                visualProfile.vTwinLayout && vTwinFront -> 0.045f
                visualProfile.vTwinLayout && vTwinRear -> -0.025f
                spec.engineType == EngineType.V4_DESMO && v4FrontBank -> 0.025f
                spec.engineType == EngineType.V4_DESMO -> -0.020f
                else -> 0f
            }
            val barrelRotation = when {
                visualProfile.vTwinLayout && vTwinFront -> -visualProfile.vTwinBankAngleDeg * 0.5f
                visualProfile.vTwinLayout && vTwinRear -> visualProfile.vTwinBankAngleDeg * 0.5f
                spec.engineType == EngineType.V4_DESMO && v4FrontBank -> -22f
                spec.engineType == EngineType.V4_DESMO -> 22f
                else -> -14f
            }
            ctx.drawBoxOn(
                worldBike,
                wb * 0.48f + xOffset,
                0.30f + suspRearOffset + yOffset,
                zOffset,
                0.20f,
                0.18f,
                barrelWidth,
                0.30f,
                0.32f,
                0.36f,
                spec = 0.5f,
                rotZDeg = barrelRotation
            )
            if (spec.engineType == EngineType.SINGLE_4T || spec.engineType == EngineType.TWO_STROKE) {
                for (fin in 0..2) {
                    ctx.drawBoxOn(
                        worldBike,
                        wb * 0.48f + xOffset,
                        0.265f + suspRearOffset + yOffset + fin * 0.035f,
                        zOffset,
                        0.205f,
                        0.012f,
                        barrelWidth + 0.012f,
                        0.48f,
                        0.50f,
                        0.54f,
                        spec = 0.62f
                    )
                }
            }
        }

        // Tail & Brake Light
        if (!config.tailTidy) {
            ctx.drawBoxOn(worldBike, -0.14f, tankY + 0.04f, 0f, 0.22f, 0.06f, 0.16f, 0.14f, 0.14f, 0.16f)
        }
        ctx.drawBoxOn(worldBike, -0.18f, tankY + 0.06f, 0f, 0.05f, 0.06f, 0.16f, 1.0f, 0.12f, 0.12f, emissive = 0.9f)

        // Exhaust Header(s) & Real Exhaust Canister
        val exLen = 0.56f * exhaustSpec.canisterLengthFactor
        val exZ = if (visualProfile.vTwinLayout) 0.22f else 0.20f
        val exY = when {
            visualProfile.family == MotorcycleBodyFamily.MOTOCROSS ||
                visualProfile.family == MotorcycleBodyFamily.DUAL_SPORT -> tankY - 0.04f
            visualProfile.vTwinLayout -> 0.12f + suspRearOffset
            else -> 0.14f + suspRearOffset
        }

        val headerCount = when (spec.engineType) {
            EngineType.INLINE_4_SCREAMER, EngineType.INLINE_4_CROSSPLANE, EngineType.SUPERCHARGED_4, EngineType.V4_DESMO -> 4
            EngineType.INLINE_3 -> 3
            EngineType.PARALLEL_TWIN_180, EngineType.PARALLEL_TWIN_270 -> 2
            else -> 1
        }
        for (h in 0 until headerCount) {
            val zOff = if (headerCount == 1) 0f else ((h - (headerCount - 1) * 0.5f) * 0.07f)
            ctx.drawCylinderXOn(worldBike, wb * 0.56f, 0.16f + suspRearOffset, zOff + 0.06f, 0.28f, 0.036f, 0.78f, 0.68f, 0.52f, spec = 0.85f, rotZDeg = 35f)
        }
        ctx.drawCylinderXOn(worldBike, wb * 0.36f, 0.10f + suspRearOffset, exZ, 0.56f, 0.046f, 0.72f, 0.68f, 0.60f, spec = 0.85f)

        if (spec.engineType == EngineType.TWO_STROKE || exhaustSpec.twoStrokeOnly) {
            ctx.drawCylinderZOn(worldBike, wb * 0.44f, 0.18f, exZ + 0.02f, 0.12f, 0.32f, 0.78f, 0.78f, 0.80f, spec = 0.8f)
        }

        // Cylindrical Exhaust Muffler Canister & Tip
        ctx.drawCylinderXOn(worldBike, 0.05f, exY, exZ, exLen, 0.115f, exhaustCanRgb[0], exhaustCanRgb[1], exhaustCanRgb[2], spec = 0.72f, rotZDeg = 8f)
        ctx.drawCylinderXOn(worldBike, 0.05f - exLen * 0.52f, exY - 0.035f, exZ, 0.09f, 0.102f, exhaustTipRgb[0], exhaustTipRgb[1], exhaustTipRgb[2], spec = 0.85f, rotZDeg = 8f)

        if (backfireTimer > 0f) {
            ctx.drawConeOn(worldBike, -exLen * 0.56f - 0.10f, exY - 0.04f, exZ, 0.14f, 0.32f, 0.14f, 1.0f, 0.48f, 0.05f, emissive = 1.0f)
        }
    }

    private fun drawAnimatedRider(
        ctx: DrawContext3D,
        worldBike: FloatArray,
        wb: Float,
        tankY: Float,
        tel: RideTelemetry
    ) {
        val speedTuck = (tel.speedKmh / 180f).coerceIn(0f, 1f) * 0.25f
        val baseTuck = handlebarStyle.riderTuckBonus + speedTuck
        val riderPitchDeg = (tel.leanInput * 18f + baseTuck * 26f - (tel.pitchDeg * 0.18f).coerceAtLeast(0f))
            .coerceIn(-22f, 34f)
        val hangOffZ = (tel.rollDeg / 45f).coerceIn(-1f, 1f) * 0.14f

        val riderMat = FloatArray(16)
        Matrix.setIdentityM(riderMat, 0)
        Matrix.translateM(riderMat, 0, wb * 0.30f, tankY + 0.14f, hangOffZ)
        Matrix.rotateM(riderMat, 0, -riderPitchDeg, 0f, 0f, 1f)
        val worldRider = FloatArray(16)
        Matrix.multiplyMM(worldRider, 0, worldBike, 0, riderMat, 0)

        // Torso & Jacket
        ctx.drawBoxOn(worldRider, 0f, 0.22f, 0f, 0.24f, 0.44f, 0.34f, 0.14f, 0.16f, 0.20f)
        // Racing spine hump
        ctx.drawBoxOn(worldRider, -0.13f, 0.30f, 0f, 0.08f, 0.24f, 0.18f, primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = 0.4f)
        // Helmet & Visor
        ctx.drawBoxOn(worldRider, 0.06f, 0.55f, 0f, 0.24f, 0.23f, 0.22f, accentRgb[0], accentRgb[1], accentRgb[2], spec = 0.72f)
        ctx.drawBoxOn(worldRider, 0.17f, 0.56f, 0f, 0.04f, 0.09f, 0.19f, 0.05f, 0.07f, 0.12f, spec = 0.95f)
        // Knees (stick out slightly on inside of corner!)
        val kneeSign = if (tel.rollDeg > 12f) 0.08f else if (tel.rollDeg < -12f) -0.08f else 0f
        ctx.drawBoxOn(worldBike, wb * 0.36f, tankY - 0.10f, -0.18f + kneeSign.coerceAtMost(0f), 0.18f, 0.22f, 0.09f, 0.12f, 0.13f, 0.16f)
        ctx.drawBoxOn(worldBike, wb * 0.36f, tankY - 0.10f, 0.18f + kneeSign.coerceAtLeast(0f), 0.18f, 0.22f, 0.09f, 0.12f, 0.13f, 0.16f)
    }

    private fun drawWheel3D(
        ctx: DrawContext3D,
        parent: FloatArray,
        x: Float, y: Float,
        radius: Float, width: Float,
        wheelRotRad: Float,
        isFront: Boolean
    ) {
        val m = FloatArray(16)
        Matrix.setIdentityM(m, 0)
        Matrix.translateM(m, 0, x, y, 0f)
        Matrix.rotateM(m, 0, -wheelRotRad * 180f / PI.toFloat(), 0f, 0f, 1f)
        val world = FloatArray(16)
        Matrix.multiplyMM(world, 0, parent, 0, m, 0)

        // Tire & Rim
        ctx.drawCylinderZOn(world, 0f, 0f, 0f, radius * 2f, width, 0.08f, 0.08f, 0.09f, spec = 0.1f)

        // Rim architecture is selected per motorcycle: wire-spoke trail wheels, classic cast,
        // compact scooter cast, five-spoke sport alloy or forged race wheel.
        val spokeCount = when (visualProfile.wheelDesign) {
            MotorcycleWheelDesign.SCOOTER_CAST -> 3
            MotorcycleWheelDesign.CLASSIC_CAST -> 10
            MotorcycleWheelDesign.SPORT_CAST, MotorcycleWheelDesign.MOTARD_CAST -> 5
            MotorcycleWheelDesign.FORGED -> 7
            MotorcycleWheelDesign.WIRE_18 -> 18
        }
        val wireSpoked = visualProfile.wheelDesign == MotorcycleWheelDesign.WIRE_18
        val spokeLength = radius * if (wireSpoked) 1.74f else 1.78f
        val spokeThickness = when (visualProfile.wheelDesign) {
            MotorcycleWheelDesign.SCOOTER_CAST -> 0.060f
            MotorcycleWheelDesign.CLASSIC_CAST -> 0.026f
            MotorcycleWheelDesign.SPORT_CAST, MotorcycleWheelDesign.MOTARD_CAST -> 0.045f
            MotorcycleWheelDesign.FORGED -> 0.052f
            MotorcycleWheelDesign.WIRE_18 -> 0.010f
        }
        for (spoke in 0 until spokeCount) {
            ctx.drawBoxOn(
                world, 0f, 0f, 0f,
                spokeLength, spokeThickness, width + 0.012f,
                rimRgb[0], rimRgb[1], rimRgb[2], spec = 0.78f,
                rotZDeg = spoke * (360f / spokeCount)
            )
        }
        // Central hub; the radial spokes remain exposed outside the brake rotor.
        ctx.drawCylinderZOn(world, 0f, 0f, 0f, radius * 0.34f, width + 0.025f,
            rimRgb[0], rimRgb[1], rimRgb[2], spec = 0.86f)
        // Brake Disc Rotor (front right & rear right)
        val discZ = width * 0.56f
        ctx.drawCylinderZOn(world, 0f, 0f, discZ, radius * 1.12f, 0.014f, 0.72f, 0.74f, 0.78f, spec = 0.9f)
        if (isFront && (visualProfile.fullFairing || spec.displacementCc >= 600)) {
            ctx.drawCylinderZOn(world, 0f, 0f, -discZ, radius * 1.12f, 0.014f, 0.72f, 0.74f, 0.78f, spec = 0.9f)
        }
        // Static Brake Caliper attached to parent fork/swingarm
        ctx.drawBoxOn(parent, x - radius * 0.42f, y + radius * 0.20f, discZ + 0.015f, 0.08f, 0.10f, 0.04f, 0.85f, 0.18f, 0.14f, spec = 0.7f)
    }
}
