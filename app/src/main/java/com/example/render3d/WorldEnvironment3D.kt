package com.example.render3d

import android.opengl.Matrix
import com.example.data.model.TrackSpec
import com.example.physics.RideTelemetry
import com.example.physics.RoadTrackGeometry
import com.example.physics.TrafficVehicleKind
import com.example.physics.TrafficVehicleState
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal object WorldEnvironment3D {

    fun drawPhotoStudioStage(ctx: DrawContext3D) {
        // Dark studio ground + illuminated rotating-style turntable disc
        ctx.drawBox(0f, -0.35f, 0f, 80f, 0.5f, 80f, 0.05f, 0.06f, 0.09f, spec = 0.08f)
        val stageBase = FloatArray(16)
        Matrix.setIdentityM(stageBase, 0)
        Matrix.rotateM(stageBase, 0, 90f, 1f, 0f, 0f)
        ctx.drawCylinderZOn(stageBase, 0f, 0f, 0.04f, 4.4f, 0.08f, 0.14f, 0.16f, 0.21f, spec = 0.72f)
        ctx.drawCylinderZOn(stageBase, 0f, 0f, 0.045f, 4.55f, 0.025f, 0.0f, 0.85f, 1.0f, spec = 0.9f, emissive = 0.65f)
    }

    fun drawWorld(
        ctx: DrawContext3D,
        track: TrackSpec,
        tel: RideTelemetry,
        twoWayTraffic: Boolean,
        trafficVehicles: List<TrafficVehicleState>,
        animClockSec: Float
    ) {
        if (!RoadTrackGeometry.isCorridorTrack(track)) {
            drawOpenArenaMap(ctx, track, tel)
        } else {
            drawCorridorRoadAndScenery(ctx, track, tel, twoWayTraffic)
        }
        drawTrafficVehicles(ctx, trafficVehicles, animClockSec)
    }

    private fun drawOpenArenaMap(ctx: DrawContext3D, track: TrackSpec, tel: RideTelemetry) {
        val grassColor = if (track.id == "sierra_enduro") {
            floatArrayOf(0.24f, 0.21f, 0.16f)
        } else {
            floatArrayOf(0.10f, 0.24f, 0.13f)
        }
        ctx.drawBox(0f, -0.52f, 0f, 1100f, 1.0f, 1100f, grassColor[0], grassColor[1], grassColor[2], spec = 0.02f)

        // Dirt / Lastre CR strips
        ctx.drawBox(20f, -0.02f, 95f, 400f, 0.04f, 54f, 0.40f, 0.30f, 0.21f, spec = 0.04f)
        ctx.drawBox(20f, -0.025f, -95f, 360f, 0.04f, 42f, 0.38f, 0.28f, 0.20f, spec = 0.04f)

        // Stunt Concrete Arena Pad
        ctx.drawBox(0f, -0.012f, 0f, 124f, 0.03f, 124f, 0.22f, 0.25f, 0.29f, spec = 0.12f)

        // Main East-West Asphalt Highway & Boulevard
        ctx.drawBox(0f, -0.008f, 0f, 840f, 0.03f, 28f, 0.11f, 0.12f, 0.15f, spec = 0.22f)
        ctx.drawBox(0f, -0.009f, 0f, 24f, 0.03f, 680f, 0.11f, 0.12f, 0.15f, spec = 0.22f)

        if (track.id == "pista_abierta_cr") {
            // Wet Asphalt Grip Test Strip
            ctx.drawBox(157.5f, 0.01f, 0f, 145f, 0.015f, 24f, 0.08f, 0.13f, 0.18f, spec = 0.85f)
            ctx.drawBox(157.5f, 0.02f, 12.3f, 145f, 0.03f, 0.5f, 0.0f, 0.72f, 0.95f, emissive = 0.2f)
            ctx.drawBox(157.5f, 0.02f, -12.3f, 145f, 0.03f, 0.5f, 0.0f, 0.72f, 0.95f, emissive = 0.2f)
        }

        val baseX = ((tel.xMeters / 16f).toInt() * 16f)
        for (i in -10..12) {
            val dx = baseX + i * 16f
            if (abs(dx) < 410f) {
                ctx.drawBox(dx, 0.016f, 0f, 6.5f, 0.02f, 0.35f, 0.96f, 0.76f, 0.12f, emissive = 0.12f)
                if ((i and 1) == 0) {
                    drawLampPost(ctx, dx, 0f, -15.5f, 1f)
                    drawLampPost(ctx, dx, 0f, 15.5f, -1f)
                }
            }
        }

        if (track.hasRamps) {
            for (cycleIdx in 0..2) {
                val rampStartX = 42f + cycleIdx * 150f
                ctx.drawRamp(rampStartX + 6.5f, 0.74f, 0f, 13f, 1.48f, 11f)
            }
        }

        drawGasStationPit(ctx, tel.inPitZone)

        // Distant Mountains & Roadside Trees
        val peaks = listOf(
            floatArrayOf(0f, -290f, 140f, 75f),
            floatArrayOf(180f, -310f, 180f, 92f),
            floatArrayOf(-200f, -300f, 160f, 80f),
            floatArrayOf(220f, 300f, 170f, 88f),
            floatArrayOf(-180f, 290f, 150f, 74f)
        )
        for (p in peaks) {
            ctx.drawCone(p[0], p[3] * 0.46f, p[1], p[2], p[3], p[2], 0.08f, 0.18f, 0.16f)
        }
        for (idx in -6..6) {
            val tx = idx * 48f + 18f
            drawTree(ctx, tx, 0f, -34f)
            drawTree(ctx, tx + 12f, 0f, 36f)
        }
    }

    private fun drawCorridorRoadAndScenery(
        ctx: DrawContext3D,
        track: TrackSpec,
        tel: RideTelemetry,
        twoWayTraffic: Boolean
    ) {
        val env = track.environmentType
        val groundColor = when (env) {
            "DESERT" -> floatArrayOf(0.56f, 0.42f, 0.25f)
            "MOUNTAIN_FOREST" -> floatArrayOf(0.08f, 0.20f, 0.12f)
            "DIRT_TRAIL" -> floatArrayOf(0.24f, 0.20f, 0.14f)
            "CITY_NIGHT" -> floatArrayOf(0.07f, 0.08f, 0.11f)
            else -> floatArrayOf(0.06f, 0.13f, 0.09f)
        }
        val baseS = (tel.xMeters / 10f).toInt() * 10f
        // Ground plane tracking player horizontally
        ctx.drawBox(
            baseS + 80f, -6.5f, RoadTrackGeometry.centerZAt(track, tel.xMeters),
            540f, 1.0f, 440f,
            groundColor[0], groundColor[1], groundColor[2], spec = 0.02f
        )

        val roadHalfW = RoadTrackGeometry.roadHalfWidth(track, twoWayTraffic)
        val totalLanes = RoadTrackGeometry.totalLanes(track, twoWayTraffic)
        val segLen = 10.5f

        val roadRgb = when (env) {
            "DIRT_TRAIL" -> floatArrayOf(0.37f, 0.27f, 0.18f)
            "DESERT" -> floatArrayOf(0.16f, 0.16f, 0.18f)
            else -> floatArrayOf(0.11f, 0.12f, 0.15f)
        }
        val roadSpec = if (env == "MOUNTAIN_FOREST") 0.36f else if (env == "DIRT_TRAIL") 0.05f else 0.24f

        for (i in -5..22) {
            val s = baseS + i * 10f
            val cz = RoadTrackGeometry.centerZAt(track, s)
            val ey = RoadTrackGeometry.elevationAt(track, s)
            val yawDeg = -RoadTrackGeometry.tangentYawAt(track, s) * 180f / PI.toFloat()

            // Shoulder bed
            ctx.drawBox(
                s, ey - 0.16f, cz,
                segLen + 0.6f, 0.28f, (roadHalfW + 3.6f) * 2f,
                groundColor[0] * 0.85f, groundColor[1] * 0.85f, groundColor[2] * 0.85f,
                spec = 0.03f, yawDeg = yawDeg
            )
            // Main road deck
            val wetPatch = env == "MOUNTAIN_FOREST" && sin(s * 0.018f) > 0.72f
            ctx.drawBox(
                s, ey - 0.01f, cz,
                segLen + 0.5f, 0.14f, roadHalfW * 2f,
                if (wetPatch) 0.08f else roadRgb[0],
                if (wetPatch) 0.11f else roadRgb[1],
                if (wetPatch) 0.16f else roadRgb[2],
                spec = if (wetPatch) 0.85f else roadSpec,
                yawDeg = yawDeg
            )

            // Guardrails & Curbs
            val (lx, _, lz) = RoadTrackGeometry.worldPosFromTrack(track, s, -roadHalfW - 0.6f)
            val (rx, _, rz) = RoadTrackGeometry.worldPosFromTrack(track, s, roadHalfW + 0.6f)
            if (env == "HIGHWAY_NIGHT" || env == "CITY_NIGHT") {
                ctx.drawBox(lx, ey + 0.42f, lz, segLen + 0.4f, 0.28f, 0.22f, 0.68f, 0.72f, 0.78f, spec = 0.5f, yawDeg = yawDeg)
                ctx.drawBox(rx, ey + 0.42f, rz, segLen + 0.4f, 0.28f, 0.22f, 0.68f, 0.72f, 0.78f, spec = 0.5f, yawDeg = yawDeg)
            }

            // Lane markings
            if (env != "DIRT_TRAIL") {
                if (twoWayTraffic) {
                    ctx.drawBox(s, ey + 0.07f, cz, segLen, 0.02f, 0.26f, 0.96f, 0.74f, 0.10f, emissive = 0.16f, yawDeg = yawDeg)
                }
                for (laneIdx in 1 until totalLanes) {
                    if (twoWayTraffic && laneIdx == totalLanes / 2) continue
                    val divLat = (laneIdx - totalLanes * 0.5f) * RoadTrackGeometry.LANE_WIDTH_M
                    if ((i and 1) == 0) {
                        val (dx, _, dz) = RoadTrackGeometry.worldPosFromTrack(track, s, divLat)
                        ctx.drawBox(dx, ey + 0.07f, dz, 4.6f, 0.02f, 0.18f, 0.90f, 0.92f, 0.96f, emissive = 0.10f, yawDeg = yawDeg)
                    }
                }
            }

            // Roadside Scenery Props every 20m or 30m
            val slot = (s / 10f).toInt()
            when (env) {
                "CITY_NIGHT" -> {
                    if (slot % 2 == 0) {
                        val (bxL, _, bzL) = RoadTrackGeometry.worldPosFromTrack(track, s, -roadHalfW - 11f)
                        val (bxR, _, bzR) = RoadTrackGeometry.worldPosFromTrack(track, s, roadHalfW + 11f)
                        val hL = 14f + ((abs(slot * 7) % 5) * 4.5f)
                        val hR = 16f + ((abs(slot * 11) % 4) * 5.0f)
                        drawCityBuilding(ctx, bxL, ey, bzL, 12f, hL, 11f, slot)
                        drawCityBuilding(ctx, bxR, ey, bzR, 12f, hR, 11f, slot + 3)
                        drawLampPost(ctx, lx, ey, lz, 1f)
                        drawLampPost(ctx, rx, ey, rz, -1f)
                    }
                }
                "HIGHWAY_NIGHT" -> {
                    if (slot % 3 == 0) {
                        drawLampPost(ctx, lx, ey, lz, 1f)
                        drawLampPost(ctx, rx, ey, rz, -1f)
                    }
                    if (slot % 9 == 0) {
                        // Overhead highway gantry sign
                        ctx.drawBox(lx, ey + 3.4f, lz, 0.35f, 6.8f, 0.35f, 0.55f, 0.58f, 0.64f)
                        ctx.drawBox(rx, ey + 3.4f, rz, 0.35f, 6.8f, 0.35f, 0.55f, 0.58f, 0.64f)
                        ctx.drawBox(s, ey + 6.4f, cz, 0.45f, 1.35f, (roadHalfW + 1f) * 2f, 0.08f, 0.42f, 0.24f, emissive = 0.22f, yawDeg = yawDeg)
                    }
                }
                "MOUNTAIN_FOREST", "DIRT_TRAIL" -> {
                    if (slot % 2 == 0) {
                        val (txL, _, tzL) = RoadTrackGeometry.worldPosFromTrack(track, s, -roadHalfW - 6.5f - (abs(slot) % 3) * 3f)
                        val (txR, _, tzR) = RoadTrackGeometry.worldPosFromTrack(track, s, roadHalfW + 6.5f + (abs(slot + 1) % 3) * 3f)
                        drawTree(ctx, txL, ey, tzL)
                        drawTree(ctx, txR, ey, tzR)
                    }
                    if (slot % 6 == 0) {
                        val (mx, _, mz) = RoadTrackGeometry.worldPosFromTrack(track, s, -roadHalfW - 44f)
                        ctx.drawCone(mx, ey + 24f, mz, 58f, 52f, 58f, 0.08f, 0.20f, 0.15f)
                    }
                }
                "DESERT" -> {
                    if (slot % 3 == 0) {
                        val (cxL, _, czL) = RoadTrackGeometry.worldPosFromTrack(track, s, -roadHalfW - 7f)
                        val (cxR, _, czR) = RoadTrackGeometry.worldPosFromTrack(track, s, roadHalfW + 9f)
                        drawCactus(ctx, cxL, ey, czL)
                        if (slot % 6 == 0) {
                            ctx.drawCone(cxR + 18f, ey + 11f, czR + 22f, 34f, 24f, 34f, 0.66f, 0.36f, 0.18f)
                        }
                    }
                }
            }
        }
    }

    private fun drawTrafficVehicles(
        ctx: DrawContext3D,
        vehicles: List<TrafficVehicleState>,
        animClockSec: Float
    ) {
        val blinkOn = ((animClockSec * 3.8f).toInt() and 1) == 0
        val carMat = FloatArray(16)
        for (v in vehicles) {
            Matrix.setIdentityM(carMat, 0)
            Matrix.translateM(carMat, 0, v.worldX, v.worldY, v.worldZ)
            Matrix.rotateM(carMat, 0, -v.yawRad * 180f / PI.toFloat(), 0f, 1f, 0f)

            val l = v.kind.lengthM
            val w = v.kind.widthM
            val h = v.kind.heightM
            val r = v.colorR
            val g = v.colorG
            val b = v.colorB

            // 4 Wheels
            val wheelR = if (v.kind == TrafficVehicleKind.BUS_TRUCK) 0.46f else 0.34f
            val wx = l * 0.32f
            val wz = w * 0.46f
            ctx.drawCylinderZOn(carMat, wx, wheelR, wz, wheelR * 2f, 0.22f, 0.08f, 0.08f, 0.09f, spec = 0.1f)
            ctx.drawCylinderZOn(carMat, wx, wheelR, -wz, wheelR * 2f, 0.22f, 0.08f, 0.08f, 0.09f, spec = 0.1f)
            ctx.drawCylinderZOn(carMat, -wx, wheelR, wz, wheelR * 2f, 0.22f, 0.08f, 0.08f, 0.09f, spec = 0.1f)
            ctx.drawCylinderZOn(carMat, -wx, wheelR, -wz, wheelR * 2f, 0.22f, 0.08f, 0.08f, 0.09f, spec = 0.1f)

            when (v.kind) {
                TrafficVehicleKind.BUS_TRUCK -> {
                    ctx.drawBoxOn(carMat, 0f, h * 0.52f + 0.18f, 0f, l, h * 0.86f, w, r, g, b, spec = 0.25f)
                    ctx.drawBoxOn(carMat, l * 0.42f, h * 0.66f, 0f, 0.25f, h * 0.34f, w * 0.88f, 0.10f, 0.15f, 0.22f, spec = 0.8f)
                }
                TrafficVehicleKind.PICKUP -> {
                    ctx.drawBoxOn(carMat, 0f, 0.62f, 0f, l, 0.62f, w, r, g, b, spec = 0.5f)
                    ctx.drawBoxOn(carMat, l * 0.14f, 1.24f, 0f, l * 0.40f, 0.64f, w * 0.88f, 0.12f, 0.16f, 0.22f, spec = 0.8f)
                }
                TrafficVehicleKind.SPORT_CAR -> {
                    ctx.drawBoxOn(carMat, 0f, 0.50f, 0f, l, 0.48f, w, r, g, b, spec = 0.78f)
                    ctx.drawBoxOn(carMat, -l * 0.04f, 0.92f, 0f, l * 0.48f, 0.42f, w * 0.82f, 0.10f, 0.13f, 0.18f, spec = 0.9f)
                    ctx.drawBoxOn(carMat, -l * 0.45f, 0.88f, 0f, 0.22f, 0.06f, w * 0.88f, 0.10f, 0.10f, 0.12f, spec = 0.6f)
                }
                TrafficVehicleKind.SUV -> {
                    ctx.drawBoxOn(carMat, 0f, 0.64f, 0f, l, 0.64f, w, r, g, b, spec = 0.55f)
                    ctx.drawBoxOn(carMat, -l * 0.08f, 1.26f, 0f, l * 0.68f, 0.62f, w * 0.88f, 0.11f, 0.15f, 0.22f, spec = 0.82f)
                }
                TrafficVehicleKind.SEDAN -> {
                    ctx.drawBoxOn(carMat, 0f, 0.55f, 0f, l, 0.54f, w, r, g, b, spec = 0.62f)
                    ctx.drawBoxOn(carMat, -l * 0.04f, 1.06f, 0f, l * 0.52f, 0.52f, w * 0.84f, 0.11f, 0.15f, 0.21f, spec = 0.85f)
                }
            }

            // Headlights (+X)
            val lightY = if (v.kind == TrafficVehicleKind.BUS_TRUCK) 0.82f else 0.58f
            val lightZ = w * 0.36f
            ctx.drawBoxOn(carMat, l * 0.50f, lightY, lightZ, 0.06f, 0.16f, 0.28f, 1f, 0.96f, 0.82f, emissive = 0.95f)
            ctx.drawBoxOn(carMat, l * 0.50f, lightY, -lightZ, 0.06f, 0.16f, 0.28f, 1f, 0.96f, 0.82f, emissive = 0.95f)

            // Taillights & Braking boost (-X)
            val brakeGlow = if (v.isBraking) 1.0f else 0.62f
            val tailR = if (v.isBraking) 1.0f else 0.82f
            ctx.drawBoxOn(carMat, -l * 0.50f, lightY + 0.05f, lightZ, 0.06f, 0.16f, 0.30f, tailR, 0.08f, 0.08f, emissive = brakeGlow)
            ctx.drawBoxOn(carMat, -l * 0.50f, lightY + 0.05f, -lightZ, 0.06f, 0.16f, 0.30f, tailR, 0.08f, 0.08f, emissive = brakeGlow)

            // Blinking Turn Signals when preparing/executing lane change!
            if (v.blinkerDir != 0 && blinkOn) {
                val bSideZ = if (v.blinkerDir > 0) w * 0.47f else -w * 0.47f
                ctx.drawBoxOn(carMat, -l * 0.49f, lightY + 0.06f, bSideZ, 0.09f, 0.14f, 0.14f, 1f, 0.68f, 0.05f, emissive = 1.0f)
                ctx.drawBoxOn(carMat, l * 0.49f, lightY, bSideZ, 0.09f, 0.14f, 0.14f, 1f, 0.68f, 0.05f, emissive = 1.0f)
            }
        }
    }

    private fun drawCityBuilding(
        ctx: DrawContext3D,
        x: Float, ey: Float, z: Float,
        w: Float, h: Float, d: Float,
        seed: Int
    ) {
        val tone = 0.12f + (abs(seed) % 4) * 0.03f
        ctx.drawBox(x, ey + h * 0.5f, z, w, h, d, tone, tone + 0.01f, tone + 0.04f, spec = 0.25f)
        // Lit window bands
        val winColor = if ((seed and 1) == 0) floatArrayOf(0.96f, 0.84f, 0.48f) else floatArrayOf(0.45f, 0.82f, 0.98f)
        ctx.drawBox(x, ey + h * 0.65f, z, w + 0.08f, 1.1f, d + 0.08f, winColor[0], winColor[1], winColor[2], emissive = 0.72f)
        ctx.drawBox(x, ey + h * 0.35f, z, w + 0.08f, 1.1f, d + 0.08f, winColor[0], winColor[1], winColor[2], emissive = 0.68f)
    }

    private fun drawLampPost(ctx: DrawContext3D, x: Float, ey: Float, z: Float, armDirZ: Float) {
        ctx.drawBox(x, ey + 3.2f, z, 0.18f, 6.4f, 0.18f, 0.35f, 0.38f, 0.44f)
        ctx.drawBox(x, ey + 6.3f, z + armDirZ * 1.1f, 0.14f, 0.14f, 2.2f, 0.40f, 0.44f, 0.50f)
        ctx.drawBox(x, ey + 6.18f, z + armDirZ * 2.0f, 0.45f, 0.12f, 0.65f, 1.0f, 0.88f, 0.55f, emissive = 0.75f)
    }

    private fun drawGasStationPit(ctx: DrawContext3D, active: Boolean) {
        val px = -20f
        val pz = -23f
        val padG = if (active) 0.90f else 0.55f
        ctx.drawBox(px, 0.015f, pz, 24f, 0.03f, 22f, 0.08f, padG, 0.35f, emissive = if (active) 0.35f else 0.10f)
        ctx.drawBox(px - 8f, 2.5f, pz - 7f, 0.5f, 5.0f, 0.5f, 0.85f, 0.85f, 0.88f)
        ctx.drawBox(px + 8f, 2.5f, pz - 7f, 0.5f, 5.0f, 0.5f, 0.85f, 0.85f, 0.88f)
        ctx.drawBox(px - 8f, 2.5f, pz + 7f, 0.5f, 5.0f, 0.5f, 0.85f, 0.85f, 0.88f)
        ctx.drawBox(px + 8f, 2.5f, pz + 7f, 0.5f, 5.0f, 0.5f, 0.85f, 0.85f, 0.88f)
        ctx.drawBox(px, 5.2f, pz, 20f, 0.6f, 17f, 0.15f, 0.18f, 0.24f)
        ctx.drawBox(px, 5.25f, pz + 8.6f, 20.2f, 0.45f, 0.2f, 1.0f, 0.35f, 0.0f, emissive = 0.65f)
        ctx.drawBox(px - 3.5f, 1.0f, pz - 4f, 1.1f, 2.0f, 0.8f, 0.92f, 0.22f, 0.18f)
        ctx.drawBox(px + 3.5f, 1.0f, pz - 4f, 1.1f, 2.0f, 0.8f, 0.15f, 0.65f, 0.92f)
    }

    private fun drawTree(ctx: DrawContext3D, x: Float, ey: Float, z: Float) {
        ctx.drawBox(x, ey + 1.9f, z, 0.35f, 3.8f, 0.35f, 0.34f, 0.22f, 0.13f)
        ctx.drawCone(x, ey + 4.6f, z, 2.8f, 3.4f, 2.8f, 0.09f, 0.34f, 0.15f)
    }

    private fun drawCactus(ctx: DrawContext3D, x: Float, ey: Float, z: Float) {
        ctx.drawBox(x, ey + 1.4f, z, 0.28f, 2.8f, 0.28f, 0.18f, 0.48f, 0.20f)
        ctx.drawBox(x, ey + 1.8f, z + 0.45f, 0.20f, 0.20f, 0.70f, 0.18f, 0.48f, 0.20f)
        ctx.drawBox(x, ey + 2.2f, z + 0.75f, 0.20f, 0.85f, 0.20f, 0.18f, 0.48f, 0.20f)
    }
}
