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
            val tireW = if (spec.category == BikeCategory.SUPERBIKE) 0.18f else if (spec.category == BikeCategory.DIRT_BIKE) 0.12f else 0.14f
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
            drawWheel3D(ctx, worldFork, 0f, -0.45f, frontR, 0.12f, tel.wheelRotationRad, isFront = true)
        }

        // Fork stanchions & outer tubes (USD Gold on Sport/Motard, Chrome/Black on Commuter)
        val forkColor = when {
            spec.category == BikeCategory.SUPERBIKE || spec.id.contains("motard") -> floatArrayOf(0.86f, 0.68f, 0.20f)
            spec.category == BikeCategory.DIRT_BIKE -> floatArrayOf(0.75f, 0.78f, 0.82f)
            else -> floatArrayOf(0.68f, 0.72f, 0.76f)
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
            HandlebarStyle.STOCK -> if (spec.category == BikeCategory.DIRT_BIKE) 0.76f else 0.64f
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
            HeadlightStyle.STOCK -> {
                if (spec.category == BikeCategory.STREET && spec.id.contains("cg")) {
                    ctx.drawCylinderXOn(worldFork, 0.09f, 0.09f, 0f, 0.11f, 0.18f, 0.16f, 0.17f, 0.20f, spec = 0.7f)
                    ctx.drawCylinderXOn(worldFork, 0.145f, 0.09f, 0f, 0.02f, 0.155f, headlightRgb[0], headlightRgb[1], headlightRgb[2], emissive = 0.92f)
                } else {
                    ctx.drawBoxOn(worldFork, 0.08f, 0.08f, 0f, 0.12f, 0.14f, 0.18f, headlightRgb[0], headlightRgb[1], headlightRgb[2], emissive = 0.90f)
                }
            }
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
            ctx.drawBoxOn(worldBike, wb * 0.45f, 0.12f + suspRearOffset, 0f, wb * 0.48f, 0.12f, 0.36f, accentRgb[0], accentRgb[1], accentRgb[2], spec = finishSpec)
            ctx.drawBoxOn(worldBike, wb * 0.22f, 0.36f + suspRearOffset, 0f, 0.65f, 0.30f, 0.40f, primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = finishSpec)
            ctx.drawBoxOn(worldBike, wb * 0.78f, 0.34f + suspFrontOffset, 0f, 0.24f, 0.46f, 0.38f, primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = finishSpec)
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
                if (spec.category == BikeCategory.DIRT_BIKE) {
                    ctx.drawTankOn(worldBike, wb * 0.50f, tankY + 0.07f, 0f, 0.48f, 0.18f, 0.24f, primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = finishSpec)
                } else {
                    ctx.drawTankOn(worldBike, wb * 0.55f, tankY + 0.03f, 0f, 0.52f, 0.24f, 0.34f, primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = finishSpec)
                }
            }
        }

        // Side Fairings for Superbikes (unless Stripped Naked)
        if (spec.category == BikeCategory.SUPERBIKE && fairingStyle != FairingStyle.NAKED_STRIPPED) {
            ctx.drawBoxOn(worldBike, wb * 0.68f, 0.24f + suspRearOffset, 0f, 0.58f, 0.36f, 0.38f, primaryRgb[0], primaryRgb[1], primaryRgb[2], spec = finishSpec)
            ctx.drawBoxOn(worldBike, wb * 0.66f, 0.22f + suspRearOffset, 0f, 0.44f, 0.10f, 0.40f, accentRgb[0], accentRgb[1], accentRgb[2], spec = finishSpec)
        } else if (fairingStyle == FairingStyle.NAKED_STRIPPED) {
            // Exposed tubular trellis frame
            ctx.drawCylinderXOn(worldBike, wb * 0.52f, 0.32f + suspRearOffset, -0.14f, 0.48f, 0.035f, accentRgb[0], accentRgb[1], accentRgb[2], spec = 0.7f, rotZDeg = 18f)
            ctx.drawCylinderXOn(worldBike, wb * 0.52f, 0.32f + suspRearOffset, 0.14f, 0.48f, 0.035f, accentRgb[0], accentRgb[1], accentRgb[2], spec = 0.7f, rotZDeg = 18f)
        }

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
                    ctx.drawBoxOn(worldBike, wb * 0.26f, tankY + 0.02f, 0f, 0.62f, 0.12f, 0.20f, accentRgb[0], accentRgb[1], accentRgb[2], spec = 0.1f)
                } else {
                    ctx.drawBoxOn(worldBike, wb * 0.24f, tankY - 0.02f, 0f, 0.54f, 0.14f, 0.26f, 0.12f, 0.12f, 0.14f, spec = 0.15f)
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
            val zOffset = (cylinder - (cylinderCount - 1) * 0.5f) * (bankWidth / cylinderCount)
            val v4OffsetX = if (spec.engineType == EngineType.V4_DESMO && cylinder >= 2) -0.075f else 0f
            val v4OffsetY = if (spec.engineType == EngineType.V4_DESMO && cylinder >= 2) -0.035f else 0f
            ctx.drawBoxOn(
                worldBike,
                wb * 0.48f + v4OffsetX,
                0.30f + suspRearOffset + v4OffsetY,
                zOffset,
                0.20f,
                0.18f,
                barrelWidth,
                0.30f,
                0.32f,
                0.36f,
                spec = 0.5f,
                rotZDeg = -14f
            )
            // Cooling fins are visible on each barrel instead of one oversized generic cylinder block.
            if (spec.engineType == EngineType.SINGLE_4T || spec.engineType == EngineType.TWO_STROKE) {
                for (fin in 0..2) {
                    ctx.drawBoxOn(
                        worldBike,
                        wb * 0.48f + v4OffsetX,
                        0.265f + suspRearOffset + v4OffsetY + fin * 0.035f,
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
        val exZ = 0.20f
        val exY = if (spec.category == BikeCategory.DIRT_BIKE) tankY - 0.04f else 0.14f + suspRearOffset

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

        // Wire-spoke wheels for commuter/off-road classes; five broad alloy spokes for street/sport.
        val wireSpoked = spec.category == BikeCategory.DIRT_BIKE || spec.category == BikeCategory.COMMUTER
        val spokeCount = if (wireSpoked) 12 else 5
        val spokeLength = if (wireSpoked) radius * 1.04f else radius * 1.12f
        val spokeThickness = if (wireSpoked) 0.014f else 0.032f
        for (spoke in 0 until spokeCount) {
            ctx.drawBoxOn(
                world, 0f, 0f, 0f,
                spokeLength, spokeThickness, width + 0.012f,
                rimRgb[0], rimRgb[1], rimRgb[2], spec = 0.78f,
                rotZDeg = spoke * (360f / spokeCount)
            )
        }
        // Central hub; no solid disc hides the spokes.
        ctx.drawCylinderZOn(world, 0f, 0f, 0f, radius * 0.34f, width + 0.025f,
            rimRgb[0], rimRgb[1], rimRgb[2], spec = 0.86f)
        // Brake Disc Rotor (front right & rear right)
        val discZ = width * 0.56f
        ctx.drawCylinderZOn(world, 0f, 0f, discZ, radius * 1.12f, 0.014f, 0.72f, 0.74f, 0.78f, spec = 0.9f)
        if (isFront && spec.category == BikeCategory.SUPERBIKE) {
            ctx.drawCylinderZOn(world, 0f, 0f, -discZ, radius * 1.12f, 0.014f, 0.72f, 0.74f, 0.78f, spec = 0.9f)
        }
        // Spokes
        ctx.drawBoxOn(world, 0f, 0f, 0f, radius * 1.32f, 0.04f, width + 0.02f, 0.16f, 0.17f, 0.20f)
        ctx.drawBoxOn(world, 0f, 0f, 0f, 0.04f, radius * 1.32f, width + 0.02f, 0.16f, 0.17f, 0.20f)
        // Static Brake Caliper attached to parent fork/swingarm
        ctx.drawBoxOn(parent, x - radius * 0.42f, y + radius * 0.20f, discZ + 0.015f, 0.08f, 0.10f, 0.04f, 0.85f, 0.18f, 0.14f, spec = 0.7f)
    }
}
