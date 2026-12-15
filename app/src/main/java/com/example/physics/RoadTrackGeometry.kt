package com.example.physics

import com.example.data.model.RoadSurface
import com.example.data.model.TrackSpec
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

data class RoadSample(
    val sMeters: Float,
    val centerX: Float,
    val centerZ: Float,
    val elevationY: Float,
    val tangentYawRad: Float,
    val lateralOffsetM: Float,
    val roadHalfWidthM: Float
)

object RoadTrackGeometry {

    const val LANE_WIDTH_M = 3.75f

    fun isCorridorTrack(track: TrackSpec): Boolean =
        track.environmentType != "OPEN_VALLEY" && track.environmentType != "STUNT_ARENA"

    fun totalLanes(track: TrackSpec, twoWay: Boolean): Int {
        val base = track.laneCount.coerceIn(2, 3)
        return if (twoWay) (base * 2).coerceAtMost(4) else base
    }

    fun roadHalfWidth(track: TrackSpec, twoWay: Boolean): Float {
        if (!isCorridorTrack(track)) {
            return if (track.id == "pista_stunt") 110f else 14f
        }
        val lanes = totalLanes(track, twoWay)
        return lanes * LANE_WIDTH_M * 0.5f + 1.6f
    }

    fun laneCenterOffset(track: TrackSpec, laneIndex: Int, twoWay: Boolean): Float {
        val lanes = totalLanes(track, twoWay)
        val clamped = laneIndex.coerceIn(0, lanes - 1)
        return (clamped - (lanes - 1) * 0.5f) * LANE_WIDTH_M
    }

    fun isOncomingLane(track: TrackSpec, laneIndex: Int, twoWay: Boolean): Boolean {
        if (!twoWay) return false
        val lanes = totalLanes(track, true)
        return laneIndex < lanes / 2
    }

    private fun smoothstep(edge0: Float, edge1: Float, x: Float): Float {
        val t = ((x - edge0) / (edge1 - edge0)).coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }

    fun centerZAt(track: TrackSpec, sMeters: Float): Float {
        if (!isCorridorTrack(track) || track.curveAmplitude <= 0.01f) return 0f
        val ramp = smoothstep(0f, 55f, abs(sMeters))
        val amp = track.curveAmplitude
        return ramp * amp * (
            0.64f * sin(sMeters * 0.0082f) +
                0.36f * sin(sMeters * 0.0036f + 0.85f)
            )
    }

    fun elevationAt(track: TrackSpec, sMeters: Float): Float {
        if (!isCorridorTrack(track) || track.hillAmplitude <= 0.01f) return 0f
        val ramp = smoothstep(0f, 60f, abs(sMeters))
        return ramp * track.hillAmplitude * (
            0.58f * sin(sMeters * 0.0105f) +
                0.42f * sin(sMeters * 0.0049f + 1.15f)
            )
    }

    fun tangentYawAt(track: TrackSpec, sMeters: Float): Float {
        if (!isCorridorTrack(track) || track.curveAmplitude <= 0.01f) return 0f
        val eps = 0.5f
        val dz = centerZAt(track, sMeters + eps) - centerZAt(track, sMeters - eps)
        return atan2(dz, 2f * eps)
    }

    fun sampleAtWorld(track: TrackSpec, worldX: Float, worldZ: Float, twoWay: Boolean): RoadSample {
        if (!isCorridorTrack(track)) {
            return RoadSample(
                sMeters = worldX,
                centerX = worldX,
                centerZ = 0f,
                elevationY = 0f,
                tangentYawRad = 0f,
                lateralOffsetM = worldZ,
                roadHalfWidthM = roadHalfWidth(track, twoWay)
            )
        }
        val s = worldX
        val cz = centerZAt(track, s)
        val ey = elevationAt(track, s)
        val yaw = tangentYawAt(track, s)
        val lateral = (worldZ - cz) * cos(yaw)
        return RoadSample(
            sMeters = s,
            centerX = s,
            centerZ = cz,
            elevationY = ey,
            tangentYawRad = yaw,
            lateralOffsetM = lateral,
            roadHalfWidthM = roadHalfWidth(track, twoWay)
        )
    }

    fun worldPosFromTrack(
        track: TrackSpec,
        sMeters: Float,
        lateralOffsetM: Float
    ): Triple<Float, Float, Float> {
        if (!isCorridorTrack(track)) {
            return Triple(sMeters, 0f, lateralOffsetM)
        }
        val cz = centerZAt(track, sMeters)
        val ey = elevationAt(track, sMeters)
        val yaw = tangentYawAt(track, sMeters)
        val rightX = -sin(yaw)
        val rightZ = cos(yaw)
        return Triple(
            sMeters + rightX * lateralOffsetM,
            ey,
            cz + rightZ * lateralOffsetM
        )
    }

    fun surfaceAt(track: TrackSpec, worldX: Float, worldZ: Float, twoWay: Boolean): RoadSurface {
        return when (track.id) {
            "pista_stunt" -> {
                if (abs(worldX) < 130f && abs(worldZ) < 110f) RoadSurface.CONCRETE_STUNT
                else RoadSurface.GRASS_SHOULDER
            }
            "pista_abierta_cr" -> {
                val radius = hypot(worldX, worldZ)
                when {
                    worldX in -36f..-4f && worldZ in -38f..-8f -> RoadSurface.CONCRETE_STUNT
                    worldX in 85f..230f && abs(worldZ) < 12f -> RoadSurface.ASPHALT_WET
                    abs(worldZ) < 14f && abs(worldX) < 420f -> RoadSurface.ASPHALT_DRY
                    abs(worldX) < 12f && abs(worldZ) < 340f -> RoadSurface.ASPHALT_DRY
                    abs(worldX) < 62f && abs(worldZ) < 62f -> RoadSurface.CONCRETE_STUNT
                    radius in 155f..180f -> RoadSurface.ASPHALT_DRY
                    radius in 210f..255f || (worldZ in 68f..122f && worldX in -180f..220f) -> RoadSurface.DIRT_GRAVEL
                    else -> RoadSurface.GRASS_SHOULDER
                }
            }
            "sierra_enduro" -> {
                val sample = sampleAtWorld(track, worldX, worldZ, twoWay)
                val absLat = abs(sample.lateralOffsetM)
                when {
                    worldX < 55f && absLat < sample.roadHalfWidthM -> RoadSurface.ASPHALT_DRY
                    absLat < sample.roadHalfWidthM + 1.8f -> RoadSurface.DIRT_GRAVEL
                    else -> RoadSurface.GRASS_SHOULDER
                }
            }
            "camino_rural_cafetal" -> {
                val sample = sampleAtWorld(track, worldX, worldZ, twoWay)
                val absLat = abs(sample.lateralOffsetM)
                when {
                    absLat > sample.roadHalfWidthM + 0.6f -> RoadSurface.GRASS_SHOULDER
                    absLat > sample.roadHalfWidthM - 0.9f -> RoadSurface.DIRT_GRAVEL
                    // Wet mist patches in mountain forest corners
                    sin(worldX * 0.018f) > 0.72f -> RoadSurface.ASPHALT_WET
                    else -> RoadSurface.ASPHALT_DRY
                }
            }
            else -> {
                val sample = sampleAtWorld(track, worldX, worldZ, twoWay)
                val absLat = abs(sample.lateralOffsetM)
                when {
                    absLat <= sample.roadHalfWidthM -> RoadSurface.ASPHALT_DRY
                    absLat <= sample.roadHalfWidthM + 2.4f -> RoadSurface.DIRT_GRAVEL
                    else -> RoadSurface.GRASS_SHOULDER
                }
            }
        }
    }

    fun terrainHeightAt(track: TrackSpec, worldX: Float, worldZ: Float, twoWay: Boolean): Float {
        if (!isCorridorTrack(track)) {
            val surface = surfaceAt(track, worldX, worldZ, twoWay)
            if (abs(worldX) < 22f && abs(worldZ) < 22f) return 0f

            val surfaceBump = when (surface) {
                RoadSurface.DIRT_GRAVEL -> sin(worldX * 0.19f) * 0.12f + cos(worldZ * 0.23f) * 0.09f
                RoadSurface.GRASS_SHOULDER -> sin(worldX * 0.14f) * 0.16f + cos(worldZ * 0.16f) * 0.14f
                else -> sin(worldX * 0.045f) * track.bumpAmplitudeM + sin(worldX * 0.17f) * (track.bumpAmplitudeM * 0.25f)
            }

            val rampHeight = if (track.hasRamps && abs(worldZ) < 8.5f && worldX > 36f) {
                val cycle = (worldX - 42f) % 150f
                when {
                    cycle in 0f..13f -> {
                        val t = cycle / 13f
                        t * t * 1.48f
                    }
                    cycle in 13f..16f -> {
                        val t = 1f - (cycle - 13f) / 3f
                        t * 1.48f
                    }
                    else -> 0f
                }
            } else 0f

            return (surfaceBump + rampHeight).coerceAtLeast(-0.3f)
        }

        val sample = sampleAtWorld(track, worldX, worldZ, twoWay)
        val surface = surfaceAt(track, worldX, worldZ, twoWay)
        val absLat = abs(sample.lateralOffsetM)
        val bankFactor = if (absLat > sample.roadHalfWidthM) {
            (absLat - sample.roadHalfWidthM).coerceAtMost(8f) * 0.08f
        } else 0f

        val bump = when (surface) {
            RoadSurface.DIRT_GRAVEL -> sin(worldX * 0.19f) * track.bumpAmplitudeM.coerceAtLeast(0.06f)
            RoadSurface.GRASS_SHOULDER -> sin(worldX * 0.15f) * 0.14f
            else -> sin(worldX * 0.07f) * track.bumpAmplitudeM
        }

        val rampHeight = if (track.hasRamps && absLat < 4.5f && worldX > 70f) {
            val cycle = (worldX - 70f) % 190f
            if (cycle in 0f..11f) {
                val t = cycle / 11f
                t * t * 1.15f
            } else 0f
        } else 0f

        return sample.elevationY + bankFactor + bump + rampHeight
    }

    const val RAD_TO_DEG = 180f / PI.toFloat()
}
