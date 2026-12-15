package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.data.model.EngineType
import com.example.data.model.MotorcycleSpec
import com.example.data.model.MotorcycleTechSheet
import com.example.data.model.ExhaustCatalog
import com.example.data.model.RealExhaustSpec
import com.example.render3d.CameraMode3D
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tanh
import kotlin.random.Random

class EngineAudioEngine {

    @Volatile private var running = false
    @Volatile private var enabled = true
    @Volatile private var currentRpm = 1400f
    @Volatile private var redlineRpm = 10000f
    @Volatile private var throttle = 0f
    @Volatile private var engineLoad = 0f
    @Volatile private var revLimiter = false
    @Volatile private var scrapeActive = false
    @Volatile private var backfireActive = false
    @Volatile private var isEngineBraking = false
    @Volatile private var shiftTransientActive = false
    @Volatile private var intakeBoostFactor = 1.0f
    @Volatile private var cameraPerspective = CameraMode3D.FIRST_PERSON
    @Volatile private var combustionProfile = EngineCombustionProfile.forEngine(EngineType.SINGLE_4T)
    @Volatile private var displacementCc = 150
    @Volatile private var bikeModelId = "unknown"
    @Volatile private var exhaustLevel = 1
    @Volatile private var exhaustSpec: RealExhaustSpec = ExhaustCatalog.find("STOCK")

    private var audioThread: Thread? = null

    fun setEnabled(isEnabled: Boolean) {
        enabled = isEnabled
    }

    fun configureBike(
        type: EngineType,
        maxRpm: Float,
        exhLevel: Int,
        exhaust: RealExhaustSpec = ExhaustCatalog.find("STOCK"),
        intakeBoost: Float = 1.0f,
        bikeId: String = "unknown",
        displacement: Int = 150,
        bikeSpec: MotorcycleSpec? = null,
        techSheet: MotorcycleTechSheet? = null
    ) {
        combustionProfile = if (bikeSpec != null && techSheet != null) {
            EngineCombustionProfile.forMotorcycle(bikeSpec, techSheet)
        } else {
            EngineCombustionProfile.forEngine(type)
        }
        redlineRpm = maxRpm
        exhaustLevel = exhLevel
        exhaustSpec = exhaust
        intakeBoostFactor = intakeBoost.coerceIn(0.85f, 1.45f)
        bikeModelId = bikeId
        displacementCc = displacement.coerceIn(50, 2500)
    }

    fun updateState(
        rpm: Float,
        throttleInput: Float,
        isRevLimiter: Boolean,
        isScraping: Boolean,
        isBackfire: Boolean = false,
        load: Float = throttleInput,
        engineBraking: Boolean = false,
        shiftTransient: Boolean = false,
        perspective: CameraMode3D = CameraMode3D.FIRST_PERSON
    ) {
        currentRpm = rpm
        throttle = throttleInput
        engineLoad = load
        revLimiter = isRevLimiter
        scrapeActive = isScraping
        backfireActive = isBackfire
        isEngineBraking = engineBraking
        shiftTransientActive = shiftTransient
        cameraPerspective = perspective
    }

    fun start() {
        if (running) return
        running = true
        audioThread = Thread {
            val sampleRate = 22050
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(1024)

            var track: AudioTrack? = null
            try {
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                track.play()
                val chunk = ShortArray(512)
                var phase1 = 0.0
                var phase2 = 0.0
                var phaseSub = 0.0
                var phaseSuper = 0.0
                var cyclePhase = 0.0
                var smoothRpm = currentRpm.toDouble()
                var limiterCounter = 0
                var prevLp = 0.0

                while (running) {
                    if (!enabled || currentRpm < 150f) {
                        chunk.fill(0)
                        track.write(chunk, 0, chunk.size)
                        Thread.sleep(20)
                        continue
                    }

                    val targetRpm = currentRpm.toDouble().coerceIn(700.0, 17500.0)
                    val ex = exhaustSpec
                    val profile = combustionProfile
                    // Derive average firing frequency from the actual combustion-cycle event count.
                    // Uneven intervals still shape the pulse envelope below.
                    val firingFactor = profile.firingFrequencyMultiplier
                    val cycleRadians = profile.cycleDegrees.toDouble() * PI / 180.0
                    // Displacement affects low-frequency body and upper-harmonic damping.
                    // This is a procedural approximation, not a replacement for a licensed OEM recording.
                    val displacementTone = sqrt(displacementCc / 150.0).coerceIn(0.58, 2.45)
                    val sizeBody = (0.84 + displacementTone * 0.16).coerceIn(0.90, 1.28)
                    val sizeHighDamping = (1.10 / displacementTone).coerceIn(0.48, 1.55)
                    val persp = cameraPerspective
                    val bassPersp = when (persp) {
                        CameraMode3D.FIRST_PERSON -> 0.88
                        CameraMode3D.CHASE_3D -> 1.12
                        CameraMode3D.STUNT_SIDE -> 0.96
                    }
                    val distanceAtten = when (persp) {
                        CameraMode3D.FIRST_PERSON -> 1.00
                        CameraMode3D.CHASE_3D -> 0.94
                        CameraMode3D.STUNT_SIDE -> 0.82
                    }
                    val bassW = ex.bassGain.toDouble() * bassPersp
                    val midW = ex.midRaspGain.toDouble()
                    val highW = ex.highPresenceGain.toDouble()
                    val intakeGrowl = if (persp == CameraMode3D.FIRST_PERSON) {
                        engineLoad.toDouble() * 0.22 * intakeBoostFactor * profile.intakeResonance
                    } else {
                        engineLoad.toDouble() * 0.08 * intakeBoostFactor * profile.intakeResonance
                    }
                    val exhGain = (0.19 + (exhaustLevel - 1) * 0.02 + throttle * 0.24) *
                        ex.volumeDbFactor.toDouble() * distanceAtten

                    for (i in chunk.indices) {
                        smoothRpm += (targetRpm - smoothRpm) * 0.0085
                        cyclePhase += 2.0 * PI * smoothRpm / (60.0 * sampleRate)
                        if (cyclePhase >= cycleRadians) cyclePhase -= cycleRadians
                        val combustionPulse = profile.pulseEnvelope(cyclePhase, smoothRpm)
                        val baseFreq = (smoothRpm / 60.0) * firingFactor
                        phase1 += 2.0 * PI * baseFreq / sampleRate
                        phase2 += 2.0 * PI * (baseFreq * 2.0) / sampleRate
                        phaseSub += 2.0 * PI * (baseFreq * 0.5) / sampleRate
                        if (phase1 > 2.0 * PI) phase1 -= 2.0 * PI
                        if (phase2 > 2.0 * PI) phase2 -= 2.0 * PI
                        if (phaseSub > 2.0 * PI) phaseSub -= 2.0 * PI

                        val fundamental = sin(phase1)
                        val harmonic2 = sin(phase2)
                        val subHarmonic = sin(phaseSub)
                        val harmonic3 = sin(phase1 * 3.0)
                        val harmonic4 = sin(phase2 * 2.0)

                        val rawEngineCore = when (profile.soundCharacter) {
                            EngineSoundCharacter.TWO_STROKE -> {
                                0.45 * fundamental + 0.42 * harmonic2 + 0.34 * harmonic3 + 0.16 * harmonic4
                            }
                            EngineSoundCharacter.CVT_SCOOTER -> {
                                phaseSuper += 2.0 * PI * (smoothRpm * 0.07) / sampleRate
                                if (phaseSuper > 2.0 * PI) phaseSuper -= 2.0 * PI
                                (0.65 * fundamental + 0.35 * harmonic2 + 0.28 * subHarmonic) * 0.62 +
                                    0.07 * sin(phaseSuper)
                            }
                            EngineSoundCharacter.SINGLE_4T -> {
                                val thump = 0.72 * fundamental + 0.45 * subHarmonic + 0.38 * harmonic2 + 0.22 * harmonic3
                                tanh(thump * (1.1 + midW * 0.35))
                            }
                            EngineSoundCharacter.PARALLEL_TWIN_180 -> {
                                0.60 * fundamental + 0.38 * harmonic2 + 0.22 * harmonic3
                            }
                            EngineSoundCharacter.PARALLEL_TWIN_270 -> {
                                0.62 * fundamental + 0.48 * sin(phase1 * 1.5 + 0.7) + 0.36 * subHarmonic + 0.24 * harmonic2
                            }
                            EngineSoundCharacter.V_TWIN_75 -> {
                                val lc8Throb = 0.66 * fundamental + 0.54 * subHarmonic +
                                    0.34 * sin(phase1 * 1.5 + 0.52) + 0.20 * harmonic2
                                tanh(lc8Throb * (1.12 + midW * 0.30))
                            }
                            EngineSoundCharacter.V_TWIN_90 -> {
                                val ninetyDegreeThrob = 0.70 * fundamental + 0.43 * subHarmonic +
                                    0.32 * sin(phase1 * 1.25 + 0.82) + 0.24 * harmonic2 + 0.10 * harmonic3
                                tanh(ninetyDegreeThrob * (1.08 + midW * 0.28))
                            }
                            EngineSoundCharacter.INLINE_3 -> {
                                0.56 * fundamental + 0.40 * harmonic2 + 0.32 * sin(phase1 * 1.5) + 0.24 * harmonic3
                            }
                            EngineSoundCharacter.INLINE_4_SCREAMER -> {
                                0.62 * fundamental + 0.34 * harmonic2 + 0.22 * harmonic3 + 0.12 * harmonic4
                            }
                            EngineSoundCharacter.INLINE_4_CROSSPLANE -> {
                                0.55 * fundamental + 0.45 * sin(phase1 * 0.75) + 0.36 * sin(phase1 * 1.25) + 0.25 * harmonic2
                            }
                            EngineSoundCharacter.V4_DESMO -> {
                                0.58 * fundamental + 0.46 * sin(phase1 * 0.75 + 0.4) + 0.35 * harmonic2 + 0.28 * harmonic3
                            }
                            EngineSoundCharacter.SUPERCHARGED_4 -> {
                                phaseSuper += 2.0 * PI * (smoothRpm * 0.22) / sampleRate
                                if (phaseSuper > 2.0 * PI) phaseSuper -= 2.0 * PI
                                0.54 * fundamental + 0.28 * harmonic2 + 0.16 * (0.3 + throttle) * sin(phaseSuper)
                            }
                        }

                        // Shape the oscillator with combustion events from the engine cycle.
                        val firingTransient = sin(phase1 * 2.6 + phase2 * 0.17) *
                            combustionPulse * profile.pulseGain * profile.pulseSharpness
                        val rawEngine = rawEngineCore * (0.72 + 0.28 * combustionPulse) + firingTransient * 0.22
                        val combustionRattle = sin(phase2 * 3.1 + phase1 * 0.31) *
                            combustionPulse * profile.mechanicalRattle
                        val bassColored = rawEngine * 0.55 * sizeBody * profile.lowBodyGain +
                            subHarmonic * (0.28 * bassW * displacementTone) +
                            (harmonic2 * 0.4 + subHarmonic * 0.6) * intakeGrowl + combustionRattle
                        val raspDrive = tanh(
                            bassColored * (1.0 + midW * 0.75) * profile.midHarmonicGain
                        )
                        val airPresence = (harmonic3 * 0.12 + harmonic4 * 0.08) * highW *
                            sizeHighDamping * profile.highHarmonicGain *
                            (0.72 + profile.powerBandRatio * 0.42)

                        var sample = bassColored * 0.50 + raspDrive * 0.45 + airPresence
                        val helmetMuffle = if (persp == CameraMode3D.FIRST_PERSON) 0.85 else 1.0
                        val lpCoeff = ((0.38 + (1.0 - ex.canisterLengthFactor) * 0.42) * helmetMuffle).coerceIn(0.22, 0.88)
                        prevLp += (sample - prevLp) * lpCoeff
                        sample = prevLp

                        // Quickshifter / shift cut pulse
                        if (shiftTransientActive) {
                            sample *= 0.28
                        }

                        // Engine-braking overrun burble
                        if (isEngineBraking && smoothRpm > 3600.0 && Random.nextDouble() < (0.04 + ex.decelPopProb * 0.08)) {
                            sample += (Random.nextDouble() - 0.5) * 0.22 * ex.bassGain
                        }

                        if (revLimiter) {
                            limiterCounter = (limiterCounter + 1) % 1320
                            if (limiterCounter < 580) {
                                sample *= 0.10
                            } else {
                                sample += (Random.nextDouble() - 0.5) * (0.28 + 0.20 * ex.decelPopProb)
                            }
                        }

                        if (backfireActive) {
                            sample += (Random.nextDouble() - 0.5) * (0.55 * ex.volumeDbFactor)
                        }

                        if (scrapeActive) {
                            sample += (Random.nextDouble() - 0.5) * 0.45
                        }

                        val finalSample = (sample * exhGain).coerceIn(-0.95, 0.95)
                        chunk[i] = (finalSample * Short.MAX_VALUE).toInt().toShort()
                    }
                    track.write(chunk, 0, chunk.size)
                }
            } catch (_: Throwable) {
                // Gracefully ignore if AudioTrack is unavailable on headless/test environment
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Throwable) {
                }
            }
        }.apply {
            isDaemon = true
            name = "GrauEngineAudio-$bikeModelId"
            start()
        }
    }

    fun stop() {
        running = false
        audioThread?.interrupt()
        audioThread = null
    }
}
