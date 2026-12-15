package com.example.ui.screens

import android.content.Context
import android.content.res.Configuration
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.opengl.GLSurfaceView
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.audio.EngineAudioEngine
import com.example.data.model.ExhaustCatalog
import com.example.data.model.GameMode
import com.example.data.model.GarageBikeConfig
import com.example.data.model.MotorcycleCatalog
import com.example.data.model.MotorcycleSpec
import com.example.data.model.TrackSpec
import com.example.data.model.TrafficDensity
import com.example.data.preferences.ControlSteeringMode
import com.example.data.preferences.GameSettings
import com.example.physics.ControlInputs
import com.example.physics.MotoPhysicsEngine
import com.example.physics.RideTelemetry
import com.example.render3d.CameraMode3D
import com.example.render3d.Moto3DWorldRenderer
import com.example.ui.components.ModeTelemetryBadge
import com.example.ui.components.SurfaceAndGripPill
import com.example.ui.components.TachometerCluster
import com.example.ui.components.WheelieInclinometerBadge
import com.example.ui.theme.AsphaltBlack
import com.example.ui.theme.CarbonBorder
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CarbonSurfaceElevated
import com.example.ui.theme.GripGreen
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.RacingAmber
import com.example.ui.theme.RacingOrange
import com.example.ui.theme.RedlineCrimson
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong

@Composable
fun RideScreen(
    spec: MotorcycleSpec,
    config: GarageBikeConfig,
    track: TrackSpec,
    settings: GameSettings,
    gameMode: GameMode = GameMode.FREE_RIDE,
    trafficDensity: TrafficDensity = gameMode.defaultTraffic,
    twoWayTraffic: Boolean = gameMode.twoWayTraffic,
    isTestRide: Boolean = false,
    onToggleSound: (Boolean) -> Unit,
    onFinishRun: (
        score: Long,
        maxWheelieM: Double,
        maxAngleDeg: Double,
        topSpeedKmh: Double,
        distanceKm: Double,
        remainingFuelLiters: Double,
        oilHealthPct: Long,
        tireHealthPct: Long,
        chainHealthPct: Long,
        sparkPlugHealthPct: Long,
        zeroToHundredSec: Double,
        quarterMileSec: Double,
        onRewardSaved: (Long) -> Unit
    ) -> Unit,
    onExitToGarage: () -> Unit
) {
    val context = LocalContext.current
    val stats = remember(spec, config) {
        MotorcycleCatalog.computeEffectiveStats(spec, config)
    }
    val exhaustSpec = remember(config.exhaustBrandId) {
        ExhaustCatalog.find(config.exhaustBrandId)
    }
    val physics = remember(stats, track, isTestRide, gameMode, trafficDensity, twoWayTraffic) {
        MotoPhysicsEngine(
            stats = stats,
            track = track,
            autoShift = settings.autoShiftEnabled,
            wheelieAssist = settings.wheelieAssistEnabled,
            initialFuelLiters = if (isTestRide) spec.fuelCapacityLiters else config.fuelLiters.toFloat(),
            initialOilHealth = if (isTestRide) 100f else config.oilHealthPct.toFloat(),
            initialTireHealth = if (isTestRide) 100f else config.tireHealthPct.toFloat(),
            initialChainHealth = if (isTestRide) 100f else config.chainHealthPct.toFloat(),
            initialSparkHealth = if (isTestRide) 100f else config.sparkPlugHealthPct.toFloat(),
            gameMode = gameMode,
            trafficDensity = trafficDensity,
            twoWayTraffic = twoWayTraffic
        )
    }
    val renderer = remember(spec.id, config, track.id) {
        Moto3DWorldRenderer(spec, config, track).apply {
            this.twoWayTraffic = twoWayTraffic
            this.graphicsQuality = settings.graphicsQuality
        }
    }
    val audioEngine = remember { EngineAudioEngine() }
    val haptics = LocalHapticFeedback.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var glViewRef by remember { mutableStateOf<GLSurfaceView?>(null) }
    var cameraMode by remember { mutableStateOf(CameraMode3D.FIRST_PERSON) }

    var throttleHeld by remember { mutableStateOf(false) }
    var rearBrakeHeld by remember { mutableStateOf(false) }
    var frontBrakeHeld by remember { mutableStateOf(false) }
    var clutchHeld by remember { mutableStateOf(false) }
    var leanBackHeld by remember { mutableStateOf(false) }
    var leanForwardHeld by remember { mutableStateOf(false) }
    var steerLeftHeld by remember { mutableStateOf(false) }
    var steerRightHeld by remember { mutableStateOf(false) }
    var tiltSteerValue by remember { mutableFloatStateOf(0f) }

    var isPaused by remember { mutableStateOf(false) }
    var runEnded by remember { mutableStateOf(false) }
    var savedCashEarned by remember { mutableLongStateOf(-1L) }
    var telemetry by remember { mutableStateOf(RideTelemetry(gameMode = gameMode)) }

    LaunchedEffect(settings) {
        physics.updateSettings(settings.autoShiftEnabled, settings.wheelieAssistEnabled)
        audioEngine.setEnabled(settings.soundEnabled)
        renderer.graphicsQuality = settings.graphicsQuality
    }

    LaunchedEffect(twoWayTraffic) {
        renderer.twoWayTraffic = twoWayTraffic
    }

    LaunchedEffect(cameraMode) {
        renderer.cameraMode = cameraMode
    }

    // Optional accelerometer tilt steering
    DisposableEffect(settings.steeringMode, isPaused, runEnded) {
        if (settings.steeringMode != ControlSteeringMode.TILT || isPaused || runEnded) {
            tiltSteerValue = 0f
            onDispose { }
        } else {
            val sensorMgr = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            val accel = sensorMgr?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            if (sensorMgr == null || accel == null) {
                onDispose { }
            } else {
                val listener = object : SensorEventListener {
                    override fun onSensorChanged(event: SensorEvent) {
                        val isLandscape = context.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
                        val rawAxis = if (isLandscape) event.values[1] else -event.values[0]
                        val norm = (rawAxis / 5.2f).coerceIn(-1f, 1f)
                        val deadzoned = if (abs(norm) < 0.06f) 0f else norm
                        tiltSteerValue = tiltSteerValue * 0.72f + deadzoned * 0.28f
                    }
                    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
                }
                sensorMgr.registerListener(listener, accel, SensorManager.SENSOR_DELAY_GAME)
                onDispose {
                    sensorMgr.unregisterListener(listener)
                    tiltSteerValue = 0f
                }
            }
        }
    }

    DisposableEffect(lifecycleOwner, glViewRef) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> glViewRef?.onResume()
                Lifecycle.Event.ON_PAUSE -> glViewRef?.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    DisposableEffect(spec, stats, config, exhaustSpec) {
        audioEngine.configureBike(
            type = spec.engineType,
            maxRpm = stats.redlineRpm,
            exhLevel = config.exhaustLevel.toInt(),
            exhaust = exhaustSpec,
            intakeBoost = stats.fuelSystem.torqueMult,
            bikeId = spec.id,
            displacement = spec.displacementCc,
            bikeSpec = spec,
            techSheet = stats.techSheet
        )
        audioEngine.start()
        onDispose {
            audioEngine.stop()
        }
    }

    fun dispatchFinish(snap: RideTelemetry) {
        onFinishRun(
            snap.totalScore,
            snap.maxWheelieMeters.toDouble(),
            snap.maxAngleDeg.toDouble(),
            snap.topSpeedKmh.toDouble(),
            snap.sessionDistanceKm.toDouble(),
            snap.fuelLiters.toDouble(),
            snap.oilHealthPct.roundToLong().coerceIn(0L, 100L),
            snap.tireHealthPct.roundToLong().coerceIn(0L, 100L),
            snap.chainHealthPct.roundToLong().coerceIn(0L, 100L),
            snap.sparkPlugHealthPct.roundToLong().coerceIn(0L, 100L),
            snap.zeroToHundredSec.toDouble(),
            snap.quarterMileSec.toDouble()
        ) { cash ->
            savedCashEarned = cash
        }
    }

    // Fixed-frame 3D physics + audio + GL renderer sync loop
    LaunchedEffect(physics, isPaused, runEnded) {
        var lastTimeNanos = 0L
        var prevLimiter = false
        var smoothThrottle = 0f
        var smoothRearBrake = 0f
        var smoothFrontBrake = 0f
        while (!runEnded) {
            withFrameNanos { frameNanos ->
                if (lastTimeNanos == 0L) {
                    lastTimeNanos = frameNanos
                    return@withFrameNanos
                }
                val dt = ((frameNanos - lastTimeNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastTimeNanos = frameNanos

                if (!isPaused) {
                    val thrTarget = if (throttleHeld) 1f else 0f
                    val rbTarget = if (rearBrakeHeld) 1f else 0f
                    val fbTarget = if (frontBrakeHeld) 1f else 0f
                    smoothThrottle = if (thrTarget > smoothThrottle) {
                        (smoothThrottle + dt * 3.8f * settings.throttleSensitivity).coerceAtMost(1f)
                    } else {
                        (smoothThrottle - dt * 9f).coerceAtLeast(0f)
                    }
                    smoothRearBrake = if (rbTarget > smoothRearBrake) {
                        (smoothRearBrake + dt * 4.2f * settings.brakeSensitivity).coerceAtMost(1f)
                    } else {
                        (smoothRearBrake - dt * 10f).coerceAtLeast(0f)
                    }
                    smoothFrontBrake = if (fbTarget > smoothFrontBrake) {
                        (smoothFrontBrake + dt * 4.2f * settings.brakeSensitivity).coerceAtMost(1f)
                    } else {
                        (smoothFrontBrake - dt * 10f).coerceAtLeast(0f)
                    }

                    val lean = when {
                        leanBackHeld && !leanForwardHeld -> -1f
                        leanForwardHeld && !leanBackHeld -> 1f
                        else -> 0f
                    }
                    val buttonSteer = when {
                        steerLeftHeld && !steerRightHeld -> -1f
                        steerRightHeld && !steerLeftHeld -> 1f
                        else -> 0f
                    }
                    val combinedSteer = if (buttonSteer != 0f) {
                        (buttonSteer * settings.steerSensitivity).coerceIn(-1f, 1f)
                    } else if (settings.steeringMode == ControlSteeringMode.TILT) {
                        (tiltSteerValue * settings.steerSensitivity).coerceIn(-1f, 1f)
                    } else {
                        0f
                    }
                    val inputs = ControlInputs(
                        throttle = smoothThrottle,
                        rearBrake = smoothRearBrake,
                        frontBrake = smoothFrontBrake,
                        clutchHeld = clutchHeld,
                        leanInput = lean,
                        steerInput = combinedSteer
                    )
                    val nextTelemetry = physics.step(dt, inputs)
                    telemetry = nextTelemetry
                    renderer.telemetry = nextTelemetry
                    renderer.particlesSnapshot = physics.particles.toList()
                    renderer.trafficSnapshot = physics.trafficManager.vehicles.toList()

                    audioEngine.updateState(
                        rpm = nextTelemetry.rpm,
                        throttleInput = inputs.throttle,
                        isRevLimiter = nextTelemetry.revLimiterActive,
                        isScraping = nextTelemetry.scrapeActive || nextTelemetry.pegScrapeActive,
                        isBackfire = nextTelemetry.backfireTimer > 0f,
                        load = nextTelemetry.engineLoad,
                        engineBraking = nextTelemetry.isEngineBraking,
                        shiftTransient = nextTelemetry.shiftTransientTimer > 0f,
                        perspective = cameraMode
                    )

                    if (settings.hapticsEnabled && nextTelemetry.revLimiterActive && !prevLimiter) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    prevLimiter = nextTelemetry.revLimiterActive

                    if (nextTelemetry.crashed) {
                        audioEngine.updateState(spec.idleRpm, 0f, false, false, false)
                        runEnded = true
                        dispatchFinish(nextTelemetry)
                    }
                }
            }
        }
    }

    fun endAndBankSession() {
        if (runEnded) return
        physics.bankCurrentCombo()
        val snap = physics.step(0.001f, ControlInputs())
        telemetry = snap
        runEnded = true
        audioEngine.updateState(spec.idleRpm, 0f, false, false, false)
        dispatchFinish(snap)
    }

    BackHandler {
        if (runEnded) {
            onExitToGarage()
        } else {
            isPaused = !isPaused
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(AsphaltBlack)) {
        // 1. Live 3D OpenGL ES World & First-Person Cockpit / Chase View
        AndroidView(
            factory = { ctx ->
                GLSurfaceView(ctx).apply {
                    setEGLContextClientVersion(2)
                    setRenderer(renderer)
                    renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
                    glViewRef = this
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .testTag("moto_3d_gl_view")
        )

        // 2. Top Motorsport Telemetry HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Left HUD: Score, Angle & Road Surface / Grip
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (isTestRide) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(NeonCyan.copy(alpha = 0.90f))
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "PRUEBA LIBRE • ${spec.name}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = AsphaltBlack
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(CarbonSurface.copy(alpha = 0.85f))
                                .border(1.dp, CarbonBorder, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Column {
                                Text(
                                    text = "PUNTOS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                                Text(
                                    text = "${telemetry.totalScore}",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = JetBrainsMonoFontFamily
                                    ),
                                    color = RacingAmber
                                )
                            }
                        }

                        if (telemetry.activeComboPoints > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(RacingOrange.copy(alpha = 0.92f))
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = "+${telemetry.activeComboPoints} x${telemetry.comboMultiplier}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = AsphaltBlack
                                )
                            }
                        }
                    }

                    WheelieInclinometerBadge(
                        pitchDeg = telemetry.pitchDeg,
                        wheelieMeters = telemetry.currentWheelieMeters
                    )

                    SurfaceAndGripPill(telemetry = telemetry)

                    ModeTelemetryBadge(telemetry = telemetry)
                }

                // Right HUD: Camera Switcher, Audio, Pause + Functional Tachometer
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(CarbonSurface.copy(alpha = 0.88f))
                                .border(1.dp, NeonCyan.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                .clickable {
                                    val modes = CameraMode3D.entries
                                    cameraMode = modes[(modes.indexOf(cameraMode) + 1) % modes.size]
                                }
                                .padding(horizontal = 10.dp)
                                .testTag("ride_camera_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Videocam,
                                    contentDescription = "Cambiar cámara 3D",
                                    tint = NeonCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = cameraMode.label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                            }
                        }

                        IconButton(
                            onClick = { onToggleSound(!settings.soundEnabled) },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(CarbonSurface.copy(alpha = 0.86f))
                                .border(1.dp, CarbonBorder, RoundedCornerShape(12.dp))
                                .testTag("ride_mute_button")
                        ) {
                            Icon(
                                imageVector = if (settings.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                contentDescription = "Audio",
                                tint = if (settings.soundEnabled) NeonCyan else TextSecondary
                            )
                        }
                        IconButton(
                            onClick = { isPaused = !isPaused },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(CarbonSurface.copy(alpha = 0.86f))
                                .border(1.dp, CarbonBorder, RoundedCornerShape(12.dp))
                                .testTag("ride_pause_button")
                        ) {
                            Icon(Icons.Filled.Pause, contentDescription = "Pausa", tint = TextPrimary)
                        }
                    }

                    TachometerCluster(
                        telemetry = telemetry,
                        isCvt = spec.isCvt
                    )
                }
            }

            // Live Stunt / Alert Banner
            AnimatedVisibility(
                visible = telemetry.activeStuntLabel.isNotBlank() && !runEnded,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            when {
                                telemetry.outOfFuel || telemetry.overheating || telemetry.scrapeActive || telemetry.revLimiterActive ->
                                    RedlineCrimson.copy(alpha = 0.92f)
                                telemetry.stoppieActive -> NeonCyan.copy(alpha = 0.92f)
                                else -> GripGreen.copy(alpha = 0.92f)
                            }
                        )
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = telemetry.activeStuntLabel,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = AsphaltBlack
                    )
                }
            }

            // Near-miss ("Rosón") Bonus Banner
            AnimatedVisibility(
                visible = telemetry.nearMissBannerTimer > 0f && !runEnded,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(RacingAmber.copy(alpha = 0.94f))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "¡ROSÓN! +${telemetry.lastNearMissBonus} PTS",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                        color = AsphaltBlack
                    )
                }
            }

            // Mode Completed Banner (Drag 400m or Time Trial 2km)
            AnimatedVisibility(
                visible = telemetry.modeCompleted && !runEnded && !isPaused,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Button(
                    onClick = { endAndBankSession() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GripGreen,
                        contentColor = AsphaltBlack
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .height(48.dp)
                        .testTag("mode_completed_finish_button")
                ) {
                    Text(
                        text = "¡META COMPLETADA! VER RESUMEN Y COBRAR",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            // Interactive Pit Stop / Refuel Action when in Pit Zone or Out of Fuel
            AnimatedVisibility(
                visible = ((telemetry.inPitZone && telemetry.speedKmh < 14f) || telemetry.outOfFuel) && !runEnded && !isPaused,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Button(
                    onClick = { physics.refuelAndServiceAtPit() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (telemetry.outOfFuel) RacingAmber else GripGreen,
                        contentColor = AsphaltBlack
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .height(48.dp)
                        .testTag("pit_service_button")
                ) {
                    Icon(Icons.Filled.LocalGasStation, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (telemetry.outOfFuel) {
                            "ASISTENCIA EN RUTA: LLENAR TANQUE"
                        } else {
                            "GASOLINERA PIT: TANQUE + ACEITE 100%"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        // 3. Ergonomic Multi-Touch Ride Controls (Bottom: Steer + Wheelie + Brakes + Throttle)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            // Left Cluster: Steering + Pitch + Dual Brakes
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HoldControlPad(
                        label = "◀",
                        subLabel = "Izq",
                        active = steerLeftHeld,
                        accent = NeonCyan,
                        onPressedChange = { steerLeftHeld = it },
                        modifier = Modifier.width(74.dp).height(48.dp),
                        testTag = "ctrl_steer_left"
                    )
                    HoldControlPad(
                        label = "▶",
                        subLabel = "Der",
                        active = steerRightHeld,
                        accent = NeonCyan,
                        onPressedChange = { steerRightHeld = it },
                        modifier = Modifier.width(74.dp).height(48.dp),
                        testTag = "ctrl_steer_right"
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HoldControlPad(
                        label = "EMPINA",
                        subLabel = "Atrás",
                        active = leanBackHeld,
                        accent = RacingAmber,
                        onPressedChange = { leanBackHeld = it },
                        modifier = Modifier.width(74.dp).height(50.dp),
                        testTag = "ctrl_lean_back"
                    )
                    HoldControlPad(
                        label = "ABAJA",
                        subLabel = "Adelante",
                        active = leanForwardHeld,
                        accent = NeonCyan,
                        onPressedChange = { leanForwardHeld = it },
                        modifier = Modifier.width(74.dp).height(50.dp),
                        testTag = "ctrl_lean_forward"
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HoldControlPad(
                        label = "FR. TRAS",
                        subLabel = "Salvar Grau",
                        active = rearBrakeHeld,
                        accent = RedlineCrimson,
                        onPressedChange = { rearBrakeHeld = it },
                        modifier = Modifier.width(74.dp).height(60.dp),
                        testTag = "ctrl_rear_brake"
                    )
                    HoldControlPad(
                        label = "FR. DIANT",
                        subLabel = "RL / Stoppie",
                        active = frontBrakeHeld,
                        accent = NeonCyan,
                        onPressedChange = { frontBrakeHeld = it },
                        modifier = Modifier.width(74.dp).height(60.dp),
                        testTag = "ctrl_front_brake"
                    )
                }
            }

            // Right Cluster: Gear Shift + Clutch Kick + Throttle
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.End
            ) {
                if (!spec.isCvt && !settings.autoShiftEnabled) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .size(width = 64.dp, height = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(CarbonSurface.copy(alpha = 0.88f))
                                .border(1.dp, CarbonBorder, RoundedCornerShape(12.dp))
                                .clickable { physics.shiftDown() }
                                .testTag("ctrl_gear_down"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("M-", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }
                        Box(
                            modifier = Modifier
                                .size(width = 64.dp, height = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(CarbonSurface.copy(alpha = 0.88f))
                                .border(1.dp, CarbonBorder, RoundedCornerShape(12.dp))
                                .clickable { physics.shiftUp() }
                                .testTag("ctrl_gear_up"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("M+", style = MaterialTheme.typography.titleMedium, color = RacingAmber)
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HoldControlPad(
                        label = "EMBR.",
                        subLabel = "Patada",
                        active = clutchHeld,
                        accent = RacingAmber,
                        onPressedChange = { clutchHeld = it },
                        modifier = Modifier.width(66.dp).height(76.dp),
                        testTag = "ctrl_clutch"
                    )
                    HoldControlPad(
                        label = "GAS",
                        subLabel = "Acelerar",
                        active = throttleHeld,
                        accent = GripGreen,
                        onPressedChange = { throttleHeld = it },
                        modifier = Modifier.width(86.dp).height(88.dp),
                        testTag = "ctrl_throttle"
                    )
                }
            }
        }

        // 4. Pause Overlay
        if (isPaused && !runEnded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AsphaltBlack.copy(alpha = 0.78f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = CarbonSurface,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(28.dp)
                        .border(1.dp, CarbonBorder, RoundedCornerShape(22.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("PAUSA", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                        Text(
                            text = "${spec.name} • ${track.name}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = { isPaused = false },
                            colors = ButtonDefaults.buttonColors(containerColor = RacingOrange, contentColor = AsphaltBlack),
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("resume_ride_button")
                        ) {
                            Text("CONTINUAR", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        }
                        OutlinedButton(
                            onClick = {
                                physics.reset(
                                    newStats = stats,
                                    newTrack = track,
                                    preserveConsumables = false,
                                    newGameMode = gameMode,
                                    newTrafficDensity = trafficDensity,
                                    newTwoWayTraffic = twoWayTraffic
                                )
                                isPaused = false
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("restart_ride_button")
                        ) {
                            Text("REINICIAR (TANQUE LLENO)")
                        }
                        OutlinedButton(
                            onClick = { endAndBankSession() },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("finish_and_save_button")
                        ) {
                            Text("TERMINAR Y COBRAR PUNTOS", color = GripGreen)
                        }
                    }
                }
            }
        }

        // 5. Run Summary / Crash Modal
        if (runEnded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AsphaltBlack.copy(alpha = 0.84f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = CarbonSurface,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .border(1.5.dp, if (telemetry.crashed) RedlineCrimson else GripGreen, RoundedCornerShape(24.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (telemetry.crashed) "¡CAÍDA EN PISTA!" else "SESIÓN COMPLETADA",
                            style = MaterialTheme.typography.headlineMedium,
                            color = if (telemetry.crashed) RedlineCrimson else GripGreen
                        )
                        if (telemetry.crashed && telemetry.crashMessage.isNotBlank()) {
                            Text(
                                text = telemetry.crashMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        SummaryStatLine("Puntuación Total", "${telemetry.totalScore} pts", RacingAmber)
                        SummaryStatLine("Grau Más Largo", "${telemetry.maxWheelieMeters.roundToInt()} m", NeonCyan)
                        SummaryStatLine("Ángulo Máximo", "${telemetry.maxAngleDeg.roundToInt()}°", RacingOrange)
                        SummaryStatLine("Velocidad Punta", "${telemetry.topSpeedKmh.roundToInt()} km/h", TextPrimary)
                        SummaryStatLine("Distancia Recorrida", "${String.format("%.2f", telemetry.sessionDistanceKm)} km", TextPrimary)
                        if (telemetry.zeroToHundredSec > 0f) {
                            SummaryStatLine("0 - 100 km/h", "${String.format("%.2f", telemetry.zeroToHundredSec)} s", GripGreen)
                        }
                        if (telemetry.quarterMileSec > 0f) {
                            SummaryStatLine("Cuarto de Milla (400m)", "${String.format("%.2f", telemetry.quarterMileSec)} s", NeonCyan)
                        }
                        if (telemetry.nearMissCount > 0) {
                            SummaryStatLine("Rosones al Tráfico", "${telemetry.nearMissCount}", RacingAmber)
                        }
                        SummaryStatLine(
                            "Recompensa",
                            if (savedCashEarned >= 0L) "+$$savedCashEarned" else "Guardando...",
                            GripGreen
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                physics.reset(
                                    newStats = stats,
                                    newTrack = track,
                                    preserveConsumables = true,
                                    newGameMode = gameMode,
                                    newTrafficDensity = trafficDensity,
                                    newTwoWayTraffic = twoWayTraffic
                                )
                                savedCashEarned = -1L
                                runEnded = false
                                isPaused = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RacingOrange, contentColor = AsphaltBlack),
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("retry_ride_button")
                        ) {
                            Icon(Icons.Filled.Replay, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("RODAR DE NUEVO", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        }
                        OutlinedButton(
                            onClick = onExitToGarage,
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("exit_to_garage_button")
                        ) {
                            Text("VOLVER AL GARAJE")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HoldControlPad(
    label: String,
    subLabel: String,
    active: Boolean,
    accent: Color,
    onPressedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (active) accent.copy(alpha = 0.88f)
                else CarbonSurface.copy(alpha = 0.82f)
            )
            .border(
                width = if (active) 2.dp else 1.2.dp,
                color = if (active) Color.White else accent.copy(alpha = 0.65f),
                shape = RoundedCornerShape(14.dp)
            )
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    onPressedChange(true)
                    waitForUpOrCancellation()
                    onPressedChange(false)
                }
            }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp, fontWeight = FontWeight.ExtraBold),
                color = if (active) AsphaltBlack else TextPrimary
            )
            Text(
                text = subLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = if (active) AsphaltBlack.copy(alpha = 0.8f) else TextSecondary
            )
        }
    }
}

@Composable
private fun SummaryStatLine(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(CarbonSurfaceElevated)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
            color = valueColor
        )
    }
}
