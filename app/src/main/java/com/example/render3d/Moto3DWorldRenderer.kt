package com.example.render3d

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.data.model.GarageBikeConfig
import com.example.data.model.MirrorStyle
import com.example.data.model.MotorcycleSpec
import com.example.data.model.TrackSpec
import com.example.data.preferences.GraphicsQuality
import com.example.physics.Particle
import com.example.physics.ParticleKind
import com.example.physics.RideTelemetry
import com.example.physics.TrafficVehicleState
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class CameraMode3D(val label: String) {
    FIRST_PERSON("1ª Persona"),
    CHASE_3D("3ª Persona"),
    STUNT_SIDE("Cámara Stunt")
}

enum class StudioLightingPreset(
    val label: String,
    val lightDir: FloatArray,
    val ambientTint: FloatArray,
    val bgRgb: FloatArray
) {
    SUNSET("Atardecer", floatArrayOf(0.85f, 0.35f, 0.40f), floatArrayOf(1.12f, 0.92f, 0.78f), floatArrayOf(0.16f, 0.10f, 0.14f)),
    STUDIO("Estudio Pro", floatArrayOf(0.45f, 0.88f, 0.35f), floatArrayOf(1.04f, 1.04f, 1.08f), floatArrayOf(0.06f, 0.07f, 0.11f)),
    NEON("Neón Nocturno", floatArrayOf(-0.40f, 0.75f, 0.55f), floatArrayOf(0.78f, 0.96f, 1.15f), floatArrayOf(0.04f, 0.05f, 0.12f)),
    NOON("Mediodía Solar", floatArrayOf(0.25f, 0.96f, 0.20f), floatArrayOf(1.10f, 1.08f, 1.02f), floatArrayOf(0.14f, 0.22f, 0.34f))
}

enum class StudioColorFilter(val label: String, val shaderMode: Float) {
    NORMAL("Original", 0f),
    CINEMA("Cine", 1f),
    HIGH_CONTRAST("Alto Contraste", 2f),
    RETRO("Retro", 3f),
    COOL_NEON("Frío Neón", 4f)
}

class Moto3DWorldRenderer(
    private val spec: MotorcycleSpec,
    @Volatile var config: GarageBikeConfig,
    private val track: TrackSpec,
    val isPhotoStudioMode: Boolean = false
) : GLSurfaceView.Renderer {

    @Volatile var telemetry: RideTelemetry = RideTelemetry()
    @Volatile var cameraMode: CameraMode3D = CameraMode3D.FIRST_PERSON
    @Volatile var particlesSnapshot: List<Particle> = emptyList()
    @Volatile var trafficSnapshot: List<TrafficVehicleState> = emptyList()
    @Volatile var twoWayTraffic: Boolean = false
    @Volatile var graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH

    // Photo Studio interactive controls
    @Volatile var studioOrbitYawDeg: Float = 38f
    @Volatile var studioOrbitPitchDeg: Float = 16f
    @Volatile var studioZoom: Float = 3.1f
    @Volatile var studioLighting: StudioLightingPreset = StudioLightingPreset.STUDIO
    @Volatile var studioFilter: StudioColorFilter = StudioColorFilter.NORMAL

    private lateinit var ctx: DrawContext3D
    private lateinit var bikeMesh: MotorcycleMesh3D
    private var lastConfigHash: Int = config.hashCode()

    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)

    // Smooth camera state
    private var camPosX = -5f
    private var camPosY = 2.0f
    private var camPosZ = 0f
    private var camYaw = 0f

    // FBO resources for live rear-view mirrors
    private var mirrorFbo = 0
    private var mirrorTexId = 0
    private var mirrorDepthRb = 0
    private var mirrorFboW = 0
    private var mirrorFboH = 0
    private var viewportW = 1
    private var viewportH = 1
    private var frameIndex = 0
    private var animClockSec = 0f

    private val fogColor = floatArrayOf(
        track.skyBottomColor.red,
        track.skyBottomColor.green,
        track.skyBottomColor.blue
    )

    override fun onSurfaceCreated(gl: GL10?, eglConfig: EGLConfig?) {
        // EGL may recreate the context; old FBO/texture IDs are no longer valid.
        mirrorFbo = 0
        mirrorTexId = 0
        mirrorDepthRb = 0
        mirrorFboW = 0
        mirrorFboH = 0
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glDisable(GLES20.GL_CULL_FACE)
        val shader = ShaderProgram3D()
        ctx = DrawContext3D(
            shader = shader,
            boxMesh = Geometry3D.createBox(),
            cylZMesh = Geometry3D.createCylinderZ(18),
            cylXMesh = Geometry3D.createCylinderX(16),
            tankMesh = Geometry3D.createSculptedTank(),
            rampMesh = Geometry3D.createRampX(),
            coneMesh = Geometry3D.createConeY(12),
            mirrorQuadMesh = Geometry3D.createMirrorQuad()
        )
        bikeMesh = MotorcycleMesh3D(spec, config)
        lastConfigHash = config.hashCode()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        viewportW = width.coerceAtLeast(1)
        viewportH = height.coerceAtLeast(1)
        GLES20.glViewport(0, 0, viewportW, viewportH)
    }

    override fun onDrawFrame(gl: GL10?) {
        frameIndex++
        animClockSec += 0.016f
        if (config.hashCode() != lastConfigHash) {
            bikeMesh = MotorcycleMesh3D(spec, config)
            lastConfigHash = config.hashCode()
        }

        ctx.shader.use()

        if (isPhotoStudioMode) {
            renderPhotoStudioFrame()
            return
        }

        val tel = telemetry
        val mirrorStyle = MirrorStyle.fromRaw(config.mirrorStyle)
        val allowLiveMirror = cameraMode == CameraMode3D.FIRST_PERSON &&
            mirrorStyle != MirrorStyle.CIRCUIT_DELETE
        val mirrorResolution = when (graphicsQuality) {
            GraphicsQuality.LOW -> 96
            GraphicsQuality.MEDIUM -> 192
            GraphicsQuality.HIGH -> 256
        }
        val mirrorUpdateInterval = when (graphicsQuality) {
            GraphicsQuality.LOW -> 4
            GraphicsQuality.MEDIUM -> 2
            GraphicsQuality.HIGH -> 1
        }

        if (allowLiveMirror) {
            ensureMirrorFbo(mirrorResolution, mirrorResolution / 2)
            val interval = mirrorUpdateInterval
            if (mirrorFbo != 0 && frameIndex % interval == 0) {
                renderRearMirrorPass(tel)
            }
        }

        // Main screen pass
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0)
        GLES20.glViewport(0, 0, viewportW, viewportH)
        GLES20.glClearColor(
            track.skyTopColor.red * 0.7f + fogColor[0] * 0.3f,
            track.skyTopColor.green * 0.7f + fogColor[1] * 0.3f,
            track.skyTopColor.blue * 0.7f + fogColor[2] * 0.3f,
            1f
        )
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        val aspect = viewportW.toFloat() / viewportH.coerceAtLeast(1).toFloat()
        val fov = if (cameraMode == CameraMode3D.FIRST_PERSON) 74f else 62f
        Matrix.perspectiveM(projMatrix, 0, fov, aspect, 0.08f, 520f)

        setupRideCamera(tel)
        Matrix.multiplyMM(ctx.vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

        GLES20.glUniform3f(ctx.shader.uLightDir, 0.45f, 0.82f, 0.35f)
        GLES20.glUniform3f(ctx.shader.uCameraPos, camPosX, camPosY, camPosZ)
        GLES20.glUniform3fv(ctx.shader.uFogColor, 1, fogColor, 0)
        GLES20.glUniform1f(ctx.shader.uFogNear, 65f)
        GLES20.glUniform1f(ctx.shader.uFogFar, 340f)
        GLES20.glUniform1f(ctx.shader.uColorFilterMode, 0f)
        GLES20.glUniform3f(ctx.shader.uAmbientTint, 1f, 1f, 1f)

        WorldEnvironment3D.drawWorld(ctx, track, tel, twoWayTraffic, trafficSnapshot, animClockSec)
        bikeMesh.drawMotorcycle(
            ctx = ctx,
            tel = tel,
            isFirstPerson = cameraMode == CameraMode3D.FIRST_PERSON,
            mirrorTexId = if (allowLiveMirror) mirrorTexId else 0
        )
        drawParticles3D(particlesSnapshot)
    }

    private fun renderRearMirrorPass(tel: RideTelemetry) {
        if (mirrorFbo == 0) return
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, mirrorFbo)
        GLES20.glViewport(0, 0, mirrorFboW, mirrorFboH)
        GLES20.glClearColor(
            track.skyTopColor.red * 0.7f + fogColor[0] * 0.3f,
            track.skyTopColor.green * 0.7f + fogColor[1] * 0.3f,
            track.skyTopColor.blue * 0.7f + fogColor[2] * 0.3f,
            1f
        )
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        val mirrorProj = FloatArray(16)
        Matrix.perspectiveM(mirrorProj, 0, 58f, mirrorFboW.toFloat() / mirrorFboH.coerceAtLeast(1), 0.25f, 280f)

        val dirX = cos(tel.yawRad)
        val dirZ = sin(tel.yawRad)
        val eyeX = tel.xMeters + dirX * (spec.wheelbaseM * 0.35f)
        val eyeY = tel.yMeters + 1.05f
        val eyeZ = tel.zMeters + dirZ * (spec.wheelbaseM * 0.35f)

        val mirrorView = FloatArray(16)
        Matrix.setLookAtM(
            mirrorView, 0,
            eyeX, eyeY, eyeZ,
            eyeX - dirX * 22f, eyeY + 0.15f, eyeZ - dirZ * 22f,
            0f, 1f, 0f
        )
        Matrix.multiplyMM(ctx.vpMatrix, 0, mirrorProj, 0, mirrorView, 0)

        GLES20.glUniform3f(ctx.shader.uLightDir, 0.45f, 0.82f, 0.35f)
        GLES20.glUniform3f(ctx.shader.uCameraPos, eyeX, eyeY, eyeZ)
        GLES20.glUniform3fv(ctx.shader.uFogColor, 1, fogColor, 0)
        GLES20.glUniform1f(ctx.shader.uFogNear, 45f)
        GLES20.glUniform1f(ctx.shader.uFogFar, 250f)
        GLES20.glUniform1f(ctx.shader.uColorFilterMode, 0f)
        GLES20.glUniform3f(ctx.shader.uAmbientTint, 1f, 1f, 1f)

        WorldEnvironment3D.drawWorld(ctx, track, tel, twoWayTraffic, trafficSnapshot, animClockSec)
        drawParticles3D(particlesSnapshot)
    }

    private fun renderPhotoStudioFrame() {
        val preset = studioLighting
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0)
        GLES20.glViewport(0, 0, viewportW, viewportH)
        GLES20.glClearColor(preset.bgRgb[0], preset.bgRgb[1], preset.bgRgb[2], 1f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        val aspect = viewportW.toFloat() / viewportH.coerceAtLeast(1).toFloat()
        Matrix.perspectiveM(projMatrix, 0, 50f, aspect, 0.08f, 120f)

        val centerX = spec.wheelbaseM * 0.48f
        val centerY = 0.56f
        val yawRad = studioOrbitYawDeg * PI.toFloat() / 180f
        val pitchRad = studioOrbitPitchDeg.coerceIn(4f, 65f) * PI.toFloat() / 180f
        val dist = studioZoom.coerceIn(1.9f, 5.2f)

        camPosX = centerX + dist * cos(pitchRad) * cos(yawRad)
        camPosY = centerY + dist * sin(pitchRad)
        camPosZ = dist * cos(pitchRad) * sin(yawRad)

        Matrix.setLookAtM(viewMatrix, 0, camPosX, camPosY, camPosZ, centerX, centerY, 0f, 0f, 1f, 0f)
        Matrix.multiplyMM(ctx.vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

        GLES20.glUniform3fv(ctx.shader.uLightDir, 1, preset.lightDir, 0)
        GLES20.glUniform3f(ctx.shader.uCameraPos, camPosX, camPosY, camPosZ)
        GLES20.glUniform3fv(ctx.shader.uFogColor, 1, preset.bgRgb, 0)
        GLES20.glUniform1f(ctx.shader.uFogNear, 18f)
        GLES20.glUniform1f(ctx.shader.uFogFar, 65f)
        GLES20.glUniform1f(ctx.shader.uColorFilterMode, studioFilter.shaderMode)
        GLES20.glUniform3fv(ctx.shader.uAmbientTint, 1, preset.ambientTint, 0)

        WorldEnvironment3D.drawPhotoStudioStage(ctx)
        val studioTel = RideTelemetry(
            xMeters = 0f,
            yMeters = spec.rearWheelRadiusM,
            zMeters = 0f,
            steerAngleDeg = 10f,
            rpm = spec.idleRpm * 1.4f,
            redlineRpm = spec.redlineRpm
        )
        bikeMesh.drawMotorcycle(
            ctx = ctx,
            tel = studioTel,
            isFirstPerson = false,
            mirrorTexId = 0,
            hideRider = true
        )
    }

    private fun setupRideCamera(tel: RideTelemetry) {
        val dirX = cos(tel.yawRad)
        val dirZ = sin(tel.yawRad)
        val rightX = -sin(tel.yawRad)
        val rightZ = cos(tel.yawRad)
        val pitchRad = tel.pitchDeg * PI.toFloat() / 180f
        val rollRad = tel.rollDeg * PI.toFloat() / 180f

        when (cameraMode) {
            CameraMode3D.FIRST_PERSON -> {
                val forwardOffset = spec.wheelbaseM * 0.44f - tel.leanInput * 0.14f
                val headHeight = 1.05f + sin(pitchRad) * 0.35f
                camPosX = tel.xMeters + dirX * forwardOffset - rightX * sin(rollRad) * 0.25f
                camPosY = tel.yMeters + headHeight * cos(rollRad)
                camPosZ = tel.zMeters + dirZ * forwardOffset - rightZ * sin(rollRad) * 0.25f

                val lookAhead = 14f
                val lookPitch = pitchRad * 0.72f - 0.08f
                val targetX = camPosX + dirX * lookAhead * cos(lookPitch)
                val targetY = camPosY + lookAhead * sin(lookPitch)
                val targetZ = camPosZ + dirZ * lookAhead * cos(lookPitch)

                val upX = -rightX * sin(rollRad * 0.75f)
                val upY = cos(rollRad * 0.75f)
                val upZ = -rightZ * sin(rollRad * 0.75f)
                Matrix.setLookAtM(viewMatrix, 0, camPosX, camPosY, camPosZ, targetX, targetY, targetZ, upX, upY, upZ)
            }
            CameraMode3D.CHASE_3D -> {
                camYaw += (tel.yawRad - camYaw) * 0.14f
                val cDirX = cos(camYaw)
                val cDirZ = sin(camYaw)
                val dist = 3.9f + (tel.speedKmh / 220f) * 0.9f
                val targetCamX = tel.xMeters - cDirX * dist
                val targetCamY = tel.yMeters + 1.55f + (pitchRad * 0.4f).coerceAtLeast(0f)
                val targetCamZ = tel.zMeters - cDirZ * dist
                camPosX += (targetCamX - camPosX) * 0.25f
                camPosY += (targetCamY - camPosY) * 0.25f
                camPosZ += (targetCamZ - camPosZ) * 0.25f

                Matrix.setLookAtM(
                    viewMatrix, 0,
                    camPosX, camPosY, camPosZ,
                    tel.xMeters + cDirX * 3.5f, tel.yMeters + 0.70f, tel.zMeters + cDirZ * 3.5f,
                    0f, 1f, 0f
                )
            }
            CameraMode3D.STUNT_SIDE -> {
                val dist = 4.2f
                camPosX = tel.xMeters - dirX * 1.4f + rightX * dist
                camPosY = tel.yMeters + 1.25f
                camPosZ = tel.zMeters - dirZ * 1.4f + rightZ * dist
                Matrix.setLookAtM(
                    viewMatrix, 0,
                    camPosX, camPosY, camPosZ,
                    tel.xMeters + dirX * 0.8f, tel.yMeters + 0.65f, tel.zMeters + dirZ * 0.8f,
                    0f, 1f, 0f
                )
            }
        }
    }

    private fun drawParticles3D(particles: List<Particle>) {
        for (p in particles) {
            val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
            when (p.kind) {
                ParticleKind.EXHAUST_FLAME ->
                    ctx.drawBox(p.x, p.y, p.z, 0.20f, 0.20f, 0.20f, 1.0f, 0.45f, 0.08f, alpha = alpha, emissive = 1.0f)
                ParticleKind.ASPHALT_SPARK ->
                    ctx.drawBox(p.x, p.y, p.z, 0.09f, 0.09f, 0.09f, 1.0f, 0.85f, 0.25f, alpha = alpha, emissive = 1.0f)
                ParticleKind.DIRT_DUST ->
                    ctx.drawBox(p.x, p.y, p.z, 0.28f, 0.24f, 0.28f, 0.55f, 0.44f, 0.30f, alpha = alpha * 0.6f)
                ParticleKind.TIRE_SMOKE, ParticleKind.EXHAUST_SMOKE ->
                    ctx.drawBox(p.x, p.y, p.z, 0.26f, 0.26f, 0.26f, 0.78f, 0.80f, 0.85f, alpha = alpha * 0.5f)
            }
        }
    }

    private fun ensureMirrorFbo(w: Int, h: Int) {
        if (w <= 0 || h <= 0) return
        if (mirrorFbo != 0 && mirrorFboW == w && mirrorFboH == h) return
        if (mirrorFbo != 0) {
            GLES20.glDeleteFramebuffers(1, intArrayOf(mirrorFbo), 0)
            GLES20.glDeleteTextures(1, intArrayOf(mirrorTexId), 0)
            GLES20.glDeleteRenderbuffers(1, intArrayOf(mirrorDepthRb), 0)
            mirrorFbo = 0
            mirrorTexId = 0
            mirrorDepthRb = 0
        }

        val tex = IntArray(1)
        GLES20.glGenTextures(1, tex, 0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, tex[0])
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 0, GLES20.GL_RGBA, w, h, 0, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, null)

        val rb = IntArray(1)
        GLES20.glGenRenderbuffers(1, rb, 0)
        GLES20.glBindRenderbuffer(GLES20.GL_RENDERBUFFER, rb[0])
        GLES20.glRenderbufferStorage(GLES20.GL_RENDERBUFFER, GLES20.GL_DEPTH_COMPONENT16, w, h)

        val fbo = IntArray(1)
        GLES20.glGenFramebuffers(1, fbo, 0)
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, fbo[0])
        GLES20.glFramebufferTexture2D(GLES20.GL_FRAMEBUFFER, GLES20.GL_COLOR_ATTACHMENT0, GLES20.GL_TEXTURE_2D, tex[0], 0)
        GLES20.glFramebufferRenderbuffer(GLES20.GL_FRAMEBUFFER, GLES20.GL_DEPTH_ATTACHMENT, GLES20.GL_RENDERBUFFER, rb[0])

        val status = GLES20.glCheckFramebufferStatus(GLES20.GL_FRAMEBUFFER)
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0)
        if (status == GLES20.GL_FRAMEBUFFER_COMPLETE) {
            mirrorFbo = fbo[0]
            mirrorTexId = tex[0]
            mirrorDepthRb = rb[0]
            mirrorFboW = w
            mirrorFboH = h
        } else {
            GLES20.glDeleteFramebuffers(1, fbo, 0)
            GLES20.glDeleteTextures(1, tex, 0)
            GLES20.glDeleteRenderbuffers(1, rb, 0)
        }
    }
}
