package com.example.render3d

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

internal class Mesh3D(verticesWithNormalsAndUv: FloatArray) {
    private val vertexCount = verticesWithNormalsAndUv.size / 8
    private val buffer: FloatBuffer = ByteBuffer
        .allocateDirect(verticesWithNormalsAndUv.size * 4)
        .order(ByteOrder.nativeOrder())
        .asFloatBuffer()
        .apply {
            put(verticesWithNormalsAndUv)
            position(0)
        }

    fun draw(shader: ShaderProgram3D) {
        val stride = 8 * 4
        buffer.position(0)
        GLES20.glEnableVertexAttribArray(shader.aPosition)
        GLES20.glVertexAttribPointer(shader.aPosition, 3, GLES20.GL_FLOAT, false, stride, buffer)

        buffer.position(3)
        GLES20.glEnableVertexAttribArray(shader.aNormal)
        GLES20.glVertexAttribPointer(shader.aNormal, 3, GLES20.GL_FLOAT, false, stride, buffer)

        if (shader.aTexCoord >= 0) {
            buffer.position(6)
            GLES20.glEnableVertexAttribArray(shader.aTexCoord)
            GLES20.glVertexAttribPointer(shader.aTexCoord, 2, GLES20.GL_FLOAT, false, stride, buffer)
        }

        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, vertexCount)
    }
}

internal object Geometry3D {

    private fun pushVert(
        list: MutableList<Float>,
        x: Float, y: Float, z: Float,
        nx: Float, ny: Float, nz: Float,
        u: Float = 0f, v: Float = 0f
    ) {
        list.add(x); list.add(y); list.add(z)
        list.add(nx); list.add(ny); list.add(nz)
        list.add(u); list.add(v)
    }

    fun createBox(): Mesh3D {
        val h = 0.5f
        val list = ArrayList<Float>(36 * 8)
        fun quad(
            x0: Float, y0: Float, z0: Float,
            x1: Float, y1: Float, z1: Float,
            x2: Float, y2: Float, z2: Float,
            x3: Float, y3: Float, z3: Float,
            nx: Float, ny: Float, nz: Float
        ) {
            pushVert(list, x0, y0, z0, nx, ny, nz, 0f, 0f)
            pushVert(list, x1, y1, z1, nx, ny, nz, 1f, 0f)
            pushVert(list, x2, y2, z2, nx, ny, nz, 1f, 1f)
            pushVert(list, x0, y0, z0, nx, ny, nz, 0f, 0f)
            pushVert(list, x2, y2, z2, nx, ny, nz, 1f, 1f)
            pushVert(list, x3, y3, z3, nx, ny, nz, 0f, 1f)
        }
        quad(-h, -h, h, h, -h, h, h, h, h, -h, h, h, 0f, 0f, 1f)
        quad(h, -h, -h, -h, -h, -h, -h, h, -h, h, h, -h, 0f, 0f, -1f)
        quad(h, -h, h, h, -h, -h, h, h, -h, h, h, h, 1f, 0f, 0f)
        quad(-h, -h, -h, -h, -h, h, -h, h, h, -h, h, -h, -1f, 0f, 0f)
        quad(-h, h, h, h, h, h, h, h, -h, -h, h, -h, 0f, 1f, 0f)
        quad(-h, -h, -h, h, -h, -h, h, -h, h, -h, -h, h, 0f, -1f, 0f)
        return Mesh3D(list.toFloatArray())
    }

    /** Textured quad facing -X (toward the rider in cockpit) for live FBO rear-view mirrors */
    fun createMirrorQuad(): Mesh3D {
        val list = ArrayList<Float>(6 * 8)
        // Looking along +X: left is -Z, right is +Z, top is +Y
        pushVert(list, 0f, -0.5f, -0.5f, -1f, 0f, 0f, 0f, 0f)
        pushVert(list, 0f, -0.5f, 0.5f, -1f, 0f, 0f, 1f, 0f)
        pushVert(list, 0f, 0.5f, 0.5f, -1f, 0f, 0f, 1f, 1f)

        pushVert(list, 0f, -0.5f, -0.5f, -1f, 0f, 0f, 0f, 0f)
        pushVert(list, 0f, 0.5f, 0.5f, -1f, 0f, 0f, 1f, 1f)
        pushVert(list, 0f, 0.5f, -0.5f, -1f, 0f, 0f, 0f, 1f)
        return Mesh3D(list.toFloatArray())
    }

    /** Unit cylinder aligned along Z axis (for wheels, tires, round headlights) */
    fun createCylinderZ(segments: Int = 20): Mesh3D {
        val list = ArrayList<Float>(segments * 12 * 8)
        val r = 0.5f
        val hz = 0.5f
        for (i in 0 until segments) {
            val a0 = (i.toFloat() / segments) * 2f * PI.toFloat()
            val a1 = ((i + 1).toFloat() / segments) * 2f * PI.toFloat()
            val c0 = cos(a0); val s0 = sin(a0)
            val c1 = cos(a1); val s1 = sin(a1)
            val x0 = r * c0; val y0 = r * s0
            val x1 = r * c1; val y1 = r * s1

            pushVert(list, x0, y0, -hz, c0, s0, 0f)
            pushVert(list, x1, y1, -hz, c1, s1, 0f)
            pushVert(list, x1, y1, hz, c1, s1, 0f)
            pushVert(list, x0, y0, -hz, c0, s0, 0f)
            pushVert(list, x1, y1, hz, c1, s1, 0f)
            pushVert(list, x0, y0, hz, c0, s0, 0f)

            pushVert(list, 0f, 0f, hz, 0f, 0f, 1f)
            pushVert(list, x0, y0, hz, 0f, 0f, 1f)
            pushVert(list, x1, y1, hz, 0f, 0f, 1f)

            pushVert(list, 0f, 0f, -hz, 0f, 0f, -1f)
            pushVert(list, x1, y1, -hz, 0f, 0f, -1f)
            pushVert(list, x0, y0, -hz, 0f, 0f, -1f)
        }
        return Mesh3D(list.toFloatArray())
    }

    /** Unit cylinder aligned along X axis (for exhaust canisters, headers, handlebars) */
    fun createCylinderX(segments: Int = 16): Mesh3D {
        val list = ArrayList<Float>(segments * 12 * 8)
        val r = 0.5f
        val hx = 0.5f
        for (i in 0 until segments) {
            val a0 = (i.toFloat() / segments) * 2f * PI.toFloat()
            val a1 = ((i + 1).toFloat() / segments) * 2f * PI.toFloat()
            val c0 = cos(a0); val s0 = sin(a0)
            val c1 = cos(a1); val s1 = sin(a1)
            val y0 = r * c0; val z0 = r * s0
            val y1 = r * c1; val z1 = r * s1

            pushVert(list, -hx, y0, z0, 0f, c0, s0)
            pushVert(list, hx, y0, z0, 0f, c0, s0)
            pushVert(list, hx, y1, z1, 0f, c1, s1)
            pushVert(list, -hx, y0, z0, 0f, c0, s0)
            pushVert(list, hx, y1, z1, 0f, c1, s1)
            pushVert(list, -hx, y1, z1, 0f, c1, s1)

            pushVert(list, hx, 0f, 0f, 1f, 0f, 0f)
            pushVert(list, hx, y0, z0, 1f, 0f, 0f)
            pushVert(list, hx, y1, z1, 1f, 0f, 0f)

            pushVert(list, -hx, 0f, 0f, -1f, 0f, 0f)
            pushVert(list, -hx, y1, z1, -1f, 0f, 0f)
            pushVert(list, -hx, y0, z0, -1f, 0f, 0f)
        }
        return Mesh3D(list.toFloatArray())
    }

    /** Sculpted teardrop/sport fuel tank mesh (wider front shoulders, tapered rider knee cutout) */
    fun createSculptedTank(): Mesh3D {
        val list = ArrayList<Float>()
        // 4 longitudinal stations from rear (-0.5) to front (+0.5)
        data class Station(val x: Float, val w: Float, val hTop: Float, val hBot: Float)
        val stations = listOf(
            Station(-0.50f, 0.24f, 0.16f, -0.35f),
            Station(-0.18f, 0.40f, 0.44f, -0.45f),
            Station(0.22f, 0.50f, 0.50f, -0.42f),
            Station(0.50f, 0.34f, 0.32f, -0.26f)
        )
        fun ringPts(s: Station): List<FloatArray> {
            val hw = s.w
            val ym = (s.hTop + s.hBot) * 0.5f
            return listOf(
                floatArrayOf(s.x, s.hTop, 0f),         // 0 top center
                floatArrayOf(s.x, s.hTop * 0.72f, hw * 0.75f), // 1 top right
                floatArrayOf(s.x, ym, hw),             // 2 mid right
                floatArrayOf(s.x, s.hBot, hw * 0.60f), // 3 bot right
                floatArrayOf(s.x, s.hBot, -hw * 0.60f),// 4 bot left
                floatArrayOf(s.x, ym, -hw),            // 5 mid left
                floatArrayOf(s.x, s.hTop * 0.72f, -hw * 0.75f) // 6 top left
            )
        }
        fun addTri(a: FloatArray, b: FloatArray, c: FloatArray) {
            val ux = b[0] - a[0]; val uy = b[1] - a[1]; val uz = b[2] - a[2]
            val vx = c[0] - a[0]; val vy = c[1] - a[1]; val vz = c[2] - a[2]
            var nx = uy * vz - uz * vy
            var ny = uz * vx - ux * vz
            var nz = ux * vy - uy * vx
            val len = sqrt(nx * nx + ny * ny + nz * nz).coerceAtLeast(1e-5f)
            nx /= len; ny /= len; nz /= len
            pushVert(list, a[0], a[1], a[2], nx, ny, nz)
            pushVert(list, b[0], b[1], b[2], nx, ny, nz)
            pushVert(list, c[0], c[1], c[2], nx, ny, nz)
        }
        for (i in 0 until stations.size - 1) {
            val r0 = ringPts(stations[i])
            val r1 = ringPts(stations[i + 1])
            val n = r0.size
            for (k in 0 until n) {
                val next = (k + 1) % n
                addTri(r0[k], r1[k], r1[next])
                addTri(r0[k], r1[next], r0[next])
            }
        }
        // Cap ends
        val front = ringPts(stations.last())
        val fCenter = floatArrayOf(stations.last().x, 0.04f, 0f)
        for (k in front.indices) addTri(fCenter, front[k], front[(k + 1) % front.size])

        val rear = ringPts(stations.first())
        val rCenter = floatArrayOf(stations.first().x, -0.08f, 0f)
        for (k in rear.indices) addTri(rCenter, rear[(k + 1) % rear.size], rear[k])

        return Mesh3D(list.toFloatArray())
    }

    /** Unit wedge ramp from x=-0.5 (y=-0.5) rising to x=+0.5 (y=+0.5) */
    fun createRampX(): Mesh3D {
        val list = ArrayList<Float>()
        fun tri(
            x0: Float, y0: Float, z0: Float,
            x1: Float, y1: Float, z1: Float,
            x2: Float, y2: Float, z2: Float,
            nx: Float, ny: Float, nz: Float
        ) {
            pushVert(list, x0, y0, z0, nx, ny, nz)
            pushVert(list, x1, y1, z1, nx, ny, nz)
            pushVert(list, x2, y2, z2, nx, ny, nz)
        }
        val h = 0.5f
        val len = sqrt(2f)
        val snx = -1f / len
        val sny = 1f / len
        tri(-h, -h, h, h, h, h, h, h, -h, snx, sny, 0f)
        tri(-h, -h, h, h, h, -h, -h, -h, -h, snx, sny, 0f)
        tri(h, -h, h, h, -h, -h, h, h, -h, 1f, 0f, 0f)
        tri(h, -h, h, h, h, -h, h, h, h, 1f, 0f, 0f)
        tri(-h, -h, h, h, -h, h, h, h, h, 0f, 0f, 1f)
        tri(-h, -h, -h, h, h, -h, h, -h, -h, 0f, 0f, -1f)
        return Mesh3D(list.toFloatArray())
    }

    /** Unit cone pointing +Y (for mountain peaks, trees, exhaust cones) */
    fun createConeY(segments: Int = 12): Mesh3D {
        val list = ArrayList<Float>(segments * 6 * 8)
        val r = 0.5f
        for (i in 0 until segments) {
            val a0 = (i.toFloat() / segments) * 2f * PI.toFloat()
            val a1 = ((i + 1).toFloat() / segments) * 2f * PI.toFloat()
            val c0 = cos(a0); val s0 = sin(a0)
            val c1 = cos(a1); val s1 = sin(a1)
            pushVert(list, 0f, 0.5f, 0f, (c0 + c1) * 0.5f, 0.5f, (s0 + s1) * 0.5f)
            pushVert(list, r * c0, -0.5f, r * s0, c0, 0.35f, s0)
            pushVert(list, r * c1, -0.5f, r * s1, c1, 0.35f, s1)
        }
        return Mesh3D(list.toFloatArray())
    }
}
