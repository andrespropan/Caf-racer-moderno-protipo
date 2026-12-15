package com.example.physics

import com.example.data.model.TrackSpec
import com.example.data.model.TrafficDensity
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class TrafficVehicleKind(
    val label: String,
    val lengthM: Float,
    val widthM: Float,
    val heightM: Float,
    val baseSpeedMs: Float
) {
    SEDAN("Sedán", 4.45f, 1.82f, 1.44f, 24.5f),
    PICKUP("Pick-Up 4x4", 5.15f, 1.94f, 1.76f, 22.8f),
    SUV("SUV", 4.72f, 1.92f, 1.70f, 24.0f),
    BUS_TRUCK("Camión / Bus", 7.60f, 2.34f, 2.90f, 17.5f),
    SPORT_CAR("Coupé Sport", 4.32f, 1.88f, 1.28f, 29.5f)
}

data class TrafficVehicleState(
    val id: Int,
    var kind: TrafficVehicleKind,
    var sMeters: Float,
    var laneIndex: Int,
    var targetLaneIndex: Int,
    var lateralOffsetM: Float,
    var speedMs: Float,
    var targetSpeedMs: Float,
    var blinkerDir: Int, // -1 = left, 0 = off, +1 = right
    var blinkerLeadTimer: Float,
    var isBraking: Boolean,
    var twoWayOpposite: Boolean,
    var colorR: Float,
    var colorG: Float,
    var colorB: Float,
    var worldX: Float = 0f,
    var worldY: Float = 0f,
    var worldZ: Float = 0f,
    var yawRad: Float = 0f,
    var nearMissAwarded: Boolean = false
)

sealed interface TrafficInteractionResult {
    data object None : TrafficInteractionResult
    data class NearMiss(val bonusPoints: Int, val speedKmh: Float, val wasOncoming: Boolean) : TrafficInteractionResult
    data class SideBrush(val lateralImpulseMs: Float, val speedPenaltyFactor: Float) : TrafficInteractionResult
    data class HardCrash(val vehicleLabel: String) : TrafficInteractionResult
}

class TrafficManager(
    private var track: TrackSpec,
    private var density: TrafficDensity,
    private var twoWay: Boolean
) {
    val vehicles = mutableListOf<TrafficVehicleState>()
    private var rng = Random(4207)

    private val palette = listOf(
        floatArrayOf(0.82f, 0.85f, 0.89f), // Silver
        floatArrayOf(0.14f, 0.17f, 0.22f), // Charcoal
        floatArrayOf(0.78f, 0.16f, 0.16f), // Red
        floatArrayOf(0.14f, 0.36f, 0.72f), // Blue
        floatArrayOf(0.92f, 0.94f, 0.96f), // White
        floatArrayOf(0.84f, 0.62f, 0.14f), // Taxi/Amber
        floatArrayOf(0.16f, 0.44f, 0.34f)  // Forest Green
    )

    init {
        reset(playerS = 0f)
    }

    fun configure(newTrack: TrackSpec, newDensity: TrafficDensity, newTwoWay: Boolean) {
        track = newTrack
        density = newDensity
        twoWay = newTwoWay
        reset(playerS = 0f)
    }

    fun reset(playerS: Float = 0f) {
        vehicles.clear()
        val count = density.targetVehicles
        if (count <= 0) return

        val totalLanes = RoadTrackGeometry.totalLanes(track, twoWay)
        for (i in 0 until count) {
            val lane = i % totalLanes
            val oncoming = RoadTrackGeometry.isOncomingLane(track, lane, twoWay)
            val kind = pickVehicleKind(oncoming)
            val sOffset = if (oncoming) {
                75f + i * 24f + rng.nextFloat() * 14f
            } else {
                34f + i * 21f + rng.nextFloat() * 14f
            }
            val lat = RoadTrackGeometry.laneCenterOffset(track, lane, twoWay)
            val color = palette[rng.nextInt(palette.size)]
            val spd = kind.baseSpeedMs * (0.90f + rng.nextFloat() * 0.24f)
            val v = TrafficVehicleState(
                id = i,
                kind = kind,
                sMeters = playerS + sOffset,
                laneIndex = lane,
                targetLaneIndex = lane,
                lateralOffsetM = lat,
                speedMs = spd,
                targetSpeedMs = spd,
                blinkerDir = 0,
                blinkerLeadTimer = 0f,
                isBraking = false,
                twoWayOpposite = oncoming,
                colorR = color[0],
                colorG = color[1],
                colorB = color[2]
            )
            syncWorldTransform(v)
            vehicles.add(v)
        }
    }

    fun step(dt: Float, playerS: Float, bikeSpeedMs: Float) {
        if (vehicles.isEmpty()) return
        val totalLanes = RoadTrackGeometry.totalLanes(track, twoWay)
        val corridor = RoadTrackGeometry.isCorridorTrack(track)

        for (i in vehicles.indices) {
            val v = vehicles[i]
            val dirSign = if (v.twoWayOpposite) -1f else 1f

            // Scan ahead in the same lane to maintain safe distance or trigger lane change
            var closestGap = 999f
            var leadSpeed = v.targetSpeedMs
            for (j in vehicles.indices) {
                if (i == j) continue
                val other = vehicles[j]
                if (other.twoWayOpposite != v.twoWayOpposite) continue
                if (abs(other.lateralOffsetM - v.lateralOffsetM) > 1.85f) continue
                val signedDelta = (other.sMeters - v.sMeters) * dirSign
                if (signedDelta > 0f && signedDelta < closestGap) {
                    closestGap = signedDelta
                    leadSpeed = other.speedMs
                }
            }

            val safeDistance = v.kind.lengthM + 10f
            if (closestGap < safeDistance) {
                v.isBraking = true
                val desired = (leadSpeed * 0.92f).coerceAtLeast(8f)
                v.speedMs += (desired - v.speedMs) * (dt * 3.8f).coerceAtMost(1f)

                // Try passing into an adjacent same-direction lane
                if (v.laneIndex == v.targetLaneIndex && v.blinkerLeadTimer <= 0f && rng.nextFloat() < dt * 0.8f) {
                    val candidates = listOf(v.laneIndex - 1, v.laneIndex + 1).filter { cand ->
                        cand in 0 until totalLanes &&
                            RoadTrackGeometry.isOncomingLane(track, cand, twoWay) == v.twoWayOpposite &&
                            isLaneClear(v.sMeters, cand, i)
                    }
                    if (candidates.isNotEmpty()) {
                        val nextLane = candidates.first()
                        v.targetLaneIndex = nextLane
                        v.blinkerDir = if (nextLane > v.laneIndex) 1 else -1
                        v.blinkerLeadTimer = 1.05f
                    }
                }
            } else {
                v.isBraking = false
                v.speedMs += (v.targetSpeedMs - v.speedMs) * (dt * 1.4f).coerceAtMost(1f)
            }

            // Lane change execution after blinker lead timer
            if (v.blinkerLeadTimer > 0f) {
                v.blinkerLeadTimer -= dt
                if (v.blinkerLeadTimer <= 0f) {
                    v.blinkerLeadTimer = 0f
                }
            } else if (v.laneIndex != v.targetLaneIndex) {
                val targetLat = RoadTrackGeometry.laneCenterOffset(track, v.targetLaneIndex, twoWay)
                val diff = targetLat - v.lateralOffsetM
                if (abs(diff) < 0.08f) {
                    v.lateralOffsetM = targetLat
                    v.laneIndex = v.targetLaneIndex
                    v.blinkerDir = 0
                } else {
                    v.lateralOffsetM += diff.coerceIn(-2.3f * dt, 2.3f * dt)
                }
            }

            // Move along road
            v.sMeters += dirSign * v.speedMs * dt

            // Recycle vehicles that are out of window relative to player
            if (!corridor) {
                if (v.sMeters > 380f) {
                    respawnVehicle(v, -360f, totalLanes)
                } else if (v.sMeters < -380f) {
                    respawnVehicle(v, 360f, totalLanes)
                }
            } else {
                val rel = v.sMeters - playerS
                if (v.twoWayOpposite) {
                    if (rel < -65f) {
                        respawnVehicle(v, playerS + 205f + rng.nextFloat() * 75f, totalLanes)
                    }
                } else {
                    if (rel < -85f && bikeSpeedMs >= v.speedMs * 0.7f) {
                        respawnVehicle(v, playerS + 185f + rng.nextFloat() * 90f, totalLanes)
                    } else if (rel > 290f) {
                        respawnVehicle(v, playerS - 45f - rng.nextFloat() * 25f, totalLanes)
                    }
                }
            }

            syncWorldTransform(v)
        }
    }

    fun evaluateInteraction(
        bikeX: Float,
        bikeZ: Float,
        bikeSpeedMs: Float,
        bikeGrounded: Boolean
    ): TrafficInteractionResult {
        if (vehicles.isEmpty()) return TrafficInteractionResult.None

        for (v in vehicles) {
            val dx = bikeX - v.worldX
            val dz = bikeZ - v.worldZ
            // Quick coarse check
            if (abs(dx) > 10f || abs(dz) > 6f) continue

            val cosY = cos(-v.yawRad)
            val sinY = sin(-v.yawRad)
            val localLong = dx * cosY - dz * sinY
            val localLat = dx * sinY + dz * cosY

            val halfL = v.kind.lengthM * 0.5f + 0.52f
            val halfW = v.kind.widthM * 0.5f + 0.34f

            if (abs(localLong) < halfL && abs(localLat) < halfW && bikeGrounded) {
                val relSpeed = abs(bikeSpeedMs - if (v.twoWayOpposite) -v.speedMs else v.speedMs)
                val isSideBrush = abs(localLat) > (halfW - 0.28f) && relSpeed < 9.5f && !v.twoWayOpposite
                return if (isSideBrush) {
                    val pushDir = if (localLat >= 0f) 1f else -1f
                    TrafficInteractionResult.SideBrush(
                        lateralImpulseMs = pushDir * 3.2f,
                        speedPenaltyFactor = 0.76f
                    )
                } else {
                    TrafficInteractionResult.HardCrash(v.kind.label)
                }
            }

            if (!v.nearMissAwarded && bikeSpeedMs > 15.5f) {
                val nearL = halfL + 1.45f
                val nearW = halfW + 1.38f
                if (abs(localLong) < nearL && abs(localLat) < nearW) {
                    v.nearMissAwarded = true
                    val speedKmh = bikeSpeedMs * 3.6f
                    val basePts = (160 + (speedKmh * 1.8f).toInt()).coerceIn(160, 520)
                    val totalPts = if (v.twoWayOpposite) (basePts * 1.55f).toInt() else basePts
                    return TrafficInteractionResult.NearMiss(
                        bonusPoints = totalPts,
                        speedKmh = speedKmh,
                        wasOncoming = v.twoWayOpposite
                    )
                }
            }
        }
        return TrafficInteractionResult.None
    }

    private fun isLaneClear(sMeters: Float, candidateLane: Int, selfIndex: Int): Boolean {
        val candLat = RoadTrackGeometry.laneCenterOffset(track, candidateLane, twoWay)
        for (j in vehicles.indices) {
            if (j == selfIndex) continue
            val other = vehicles[j]
            if (abs(other.lateralOffsetM - candLat) < 1.9f && abs(other.sMeters - sMeters) < 19f) {
                return false
            }
        }
        return true
    }

    private fun respawnVehicle(v: TrafficVehicleState, newS: Float, totalLanes: Int) {
        val candidateLanes = (0 until totalLanes).filter {
            RoadTrackGeometry.isOncomingLane(track, it, twoWay) == v.twoWayOpposite
        }
        val lane = if (candidateLanes.isNotEmpty()) {
            candidateLanes[rng.nextInt(candidateLanes.size)]
        } else {
            rng.nextInt(totalLanes)
        }
        val kind = pickVehicleKind(v.twoWayOpposite)
        val color = palette[rng.nextInt(palette.size)]
        v.kind = kind
        v.sMeters = newS
        v.laneIndex = lane
        v.targetLaneIndex = lane
        v.lateralOffsetM = RoadTrackGeometry.laneCenterOffset(track, lane, twoWay)
        v.targetSpeedMs = kind.baseSpeedMs * (0.90f + rng.nextFloat() * 0.22f)
        v.speedMs = v.targetSpeedMs
        v.blinkerDir = 0
        v.blinkerLeadTimer = 0f
        v.isBraking = false
        v.colorR = color[0]
        v.colorG = color[1]
        v.colorB = color[2]
        v.nearMissAwarded = false
    }

    private fun pickVehicleKind(oncoming: Boolean): TrafficVehicleKind {
        val r = rng.nextFloat()
        return when {
            r < 0.38f -> TrafficVehicleKind.SEDAN
            r < 0.58f -> TrafficVehicleKind.SUV
            r < 0.76f -> TrafficVehicleKind.PICKUP
            r < 0.90f || oncoming -> TrafficVehicleKind.BUS_TRUCK
            else -> TrafficVehicleKind.SPORT_CAR
        }
    }

    private fun syncWorldTransform(v: TrafficVehicleState) {
        val (wx, wy, wz) = RoadTrackGeometry.worldPosFromTrack(track, v.sMeters, v.lateralOffsetM)
        val tangentYaw = RoadTrackGeometry.tangentYawAt(track, v.sMeters)
        v.worldX = wx
        v.worldY = wy
        v.worldZ = wz
        v.yawRad = if (v.twoWayOpposite) tangentYaw + Math.PI.toFloat() else tangentYaw
    }
}
