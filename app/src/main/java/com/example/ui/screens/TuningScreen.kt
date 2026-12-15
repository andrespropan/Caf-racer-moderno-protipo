package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.EngineAudioEngine
import com.example.data.firebase.MaintenanceServiceType
import com.example.data.model.BikeCategory
import com.example.data.model.CamProfile
import com.example.data.model.ClutchPackType
import com.example.data.model.EngineType
import com.example.data.model.ExhaustCatalog
import com.example.data.model.FairingStyle
import com.example.data.model.FenderStyle
import com.example.data.model.FinishType
import com.example.data.model.FuelSystemType
import com.example.data.model.GarageBikeConfig
import com.example.data.model.HandlebarStyle
import com.example.data.model.HeadlightStyle
import com.example.data.model.HeadlightTint
import com.example.data.model.MirrorStyle
import com.example.data.model.MotorcycleCatalog
import com.example.data.model.RealExhaustSpec
import com.example.data.model.SeatStyle
import com.example.data.model.SprocketRatio
import com.example.data.model.TankStyle
import com.example.data.model.TireCompound
import com.example.ui.components.BikeShowcaseCanvas
import com.example.ui.components.parseHexColor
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
import com.example.ui.viewmodel.GarageDashboardState
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun TuningScreen(
    state: GarageDashboardState,
    isMutating: Boolean,
    soundEnabled: Boolean,
    onBack: () -> Unit,
    onUpgradePart: (GarageBikeConfig, String, Long, Long, String) -> Unit,
    onSelectExhaustBrand: (GarageBikeConfig, String) -> Unit,
    onSelectTireCompound: (GarageBikeConfig, TireCompound) -> Unit,
    onSelectSprocket: (GarageBikeConfig, SprocketRatio) -> Unit,
    onSelectCamProfile: (GarageBikeConfig, CamProfile) -> Unit = { _, _ -> },
    onSelectFuelSystem: (GarageBikeConfig, FuelSystemType) -> Unit = { _, _ -> },
    onSelectClutchPack: (GarageBikeConfig, ClutchPackType) -> Unit = { _, _ -> },
    onPerformMaintenance: (GarageBikeConfig, MaintenanceServiceType) -> Unit,
    onSaveVisuals: (GarageBikeConfig, Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = state.selectedSpec
    val savedConfig = state.selectedConfig

    var draftConfig by remember(savedConfig) { mutableStateOf(savedConfig) }
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Motor & Escape, 1 = Mantenimiento, 2 = Estética
    var previewingExhaustId by remember(savedConfig.exhaustBrandId) { mutableStateOf(savedConfig.exhaustBrandId) }
    var isTestingAudio by remember { mutableStateOf(false) }

    val previewConfig = remember(draftConfig, previewingExhaustId) {
        draftConfig.copy(exhaustBrandId = previewingExhaustId)
    }
    val stats = remember(spec, previewConfig) {
        MotorcycleCatalog.computeEffectiveStats(spec, previewConfig)
    }
    val previewExhaust = remember(previewingExhaustId) {
        ExhaustCatalog.find(previewingExhaustId)
    }

    val audioEngine = remember { EngineAudioEngine() }
    DisposableEffect(Unit) {
        onDispose {
            audioEngine.stop()
        }
    }

    LaunchedEffect(spec.id, stats.redlineRpm, previewExhaust.id, soundEnabled, isTestingAudio) {
        if (!isTestingAudio) {
            audioEngine.stop()
        } else {
            audioEngine.setEnabled(soundEnabled)
            audioEngine.configureBike(
                type = spec.engineType,
                maxRpm = stats.redlineRpm,
                exhLevel = savedConfig.exhaustLevel.toInt(),
                exhaust = previewExhaust,
                intakeBoost = stats.fuelSystem.torqueMult
            )
            audioEngine.start()
            val idle = spec.idleRpm
            val redline = stats.redlineRpm
            var tick = 0
            while (isTestingAudio) {
                val phase = tick % 64
                val (rpm, thr, limiter, backfire) = when {
                    phase < 24 -> {
                        val t = phase / 24f
                        Quad(idle + (redline - idle) * (t * t), 1f, false, false)
                    }
                    phase < 36 -> {
                        Quad(redline * (0.96f + (phase % 2) * 0.03f), 1f, true, phase % 3 == 0)
                    }
                    phase < 46 -> {
                        val t = (phase - 36) / 10f
                        Quad(redline - (redline - idle * 1.4f) * t, 0f, false, phase in 37..40)
                    }
                    else -> {
                        Quad(idle * 1.05f, 0.05f, false, false)
                    }
                }
                audioEngine.updateState(
                    rpm = rpm,
                    throttleInput = thr,
                    isRevLimiter = limiter,
                    isScraping = false,
                    isBackfire = backfire
                )
                delay(45L)
                tick++
            }
            audioEngine.stop()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AsphaltBlack)
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        isTestingAudio = false
                        onBack()
                    },
                    modifier = Modifier.testTag("tuning_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = TextPrimary)
                }
                Column {
                    Text(
                        text = "TALLER PRO",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = spec.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = RacingOrange
                    )
                }
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(GripGreen.copy(alpha = 0.16f))
                    .border(1.dp, GripGreen.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "$${state.profile.cash}",
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = GripGreen
                )
            }
        }

        // Live Bike Preview Stage with Exhaust Sound Test Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(CarbonSurface)
                .border(1.dp, CarbonBorder, RoundedCornerShape(18.dp))
        ) {
            BikeShowcaseCanvas(
                spec = spec,
                config = previewConfig,
                isRevving = isTestingAudio,
                previewWheelie = false,
                modifier = Modifier.fillMaxSize()
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "${stats.estimatedTopSpeedKmh} KM/H • ${stats.maxTorqueNm.toInt()} Nm",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = NeonCyan
                    )
                    Text(
                        text = "Escape: ${previewExhaust.brand} • Salud ${(stats.mechanicalHealthFactor * 100f).roundToInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = RacingAmber
                    )
                }

                Button(
                    onClick = { isTestingAudio = !isTestingAudio },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isTestingAudio) RedlineCrimson else RacingOrange,
                        contentColor = AsphaltBlack
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("test_exhaust_audio_button")
                ) {
                    Icon(
                        imageVector = if (isTestingAudio) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isTestingAudio) "Detener" else "Probar Escape",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 3 Tabs: Motor & Escape / Mantenimiento / Estética
        TabRow(
            selectedTabIndex = activeTab,
            containerColor = CarbonSurface,
            contentColor = RacingOrange
        ) {
            Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                text = { Text("MOTOR Y ESCAPE", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)) },
                modifier = Modifier.testTag("tab_performance")
            )
            Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                text = { Text("MANTENIMIENTO", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)) },
                modifier = Modifier.testTag("tab_maintenance")
            )
            Tab(
                selected = activeTab == 2,
                onClick = { activeTab = 2 },
                text = { Text("ESTÉTICA", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)) },
                modifier = Modifier.testTag("tab_visuals")
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (activeTab) {
                0 -> {
                    // 1. Real-world Exhaust Brand Selector
                    Text(
                        text = "SISTEMA DE ESCAPE REAL (CON AUDIO Y LLAMAS)",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonCyan
                    )
                    Text(
                        text = "Toca una tarjeta para previsualizar y escuchar su acústica real arriba.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(ExhaustCatalog.exhausts, key = { it.id }) { ex ->
                            val isInstalled = savedConfig.exhaustBrandId == ex.id
                            val isPreviewed = previewingExhaustId == ex.id
                            ExhaustOptionCard(
                                exhaust = ex,
                                isInstalled = isInstalled,
                                isPreviewed = isPreviewed,
                                isTwoStrokeBike = spec.engineType == EngineType.TWO_STROKE,
                                cash = state.profile.cash,
                                isMutating = isMutating,
                                onPreview = { previewingExhaustId = ex.id },
                                onInstall = { onSelectExhaustBrand(savedConfig, ex.id) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "COMPUESTO DE NEUMÁTICOS (AGARRE POR SUPERFICIE)",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonCyan
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(TireCompound.entries) { tire ->
                            val isInstalled = savedConfig.tireCompound == tire.name
                            val canAfford = state.profile.cash >= tire.priceCash
                            Surface(
                                color = if (isInstalled) CarbonSurfaceElevated else CarbonSurface,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .width(215.dp)
                                    .border(
                                        width = if (isInstalled) 2.dp else 1.dp,
                                        color = if (isInstalled) GripGreen else CarbonBorder,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(tire.label, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text(
                                        text = "Asfalto: ${(tire.asphaltGrip * 100).roundToInt()}% • Lastre: ${(tire.dirtGrip * 100).roundToInt()}%",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = RacingAmber
                                    )
                                    Button(
                                        onClick = { onSelectTireCompound(savedConfig, tire) },
                                        enabled = !isInstalled && canAfford && !isMutating,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isInstalled) CarbonSurfaceElevated else NeonCyan,
                                            contentColor = AsphaltBlack
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("install_tire_${tire.name}")
                                    ) {
                                        Text(
                                            text = if (isInstalled) "MONTADAS" else if (tire.priceCash == 0L) "INSTALAR GRATIS" else "MONTAR $${tire.priceCash}",
                                            color = if (isInstalled) GripGreen else AsphaltBlack,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "RELACIÓN DE PIÑÓN Y CORONA (TRANSMISIÓN)",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonCyan
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SprocketRatio.entries.forEach { ratio ->
                            val isInstalled = savedConfig.sprocketSetup == ratio.name
                            val canAfford = state.profile.cash >= ratio.priceCash
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isInstalled) CarbonSurfaceElevated else CarbonSurface)
                                    .border(1.dp, if (isInstalled) RacingOrange else CarbonBorder, RoundedCornerShape(14.dp))
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                    Text(ratio.label, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text(ratio.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                Button(
                                    onClick = { onSelectSprocket(savedConfig, ratio) },
                                    enabled = !isInstalled && canAfford && !isMutating,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isInstalled) CarbonSurfaceElevated else RacingAmber,
                                        contentColor = AsphaltBlack
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("install_sprocket_${ratio.name}")
                                ) {
                                    Text(
                                        text = if (isInstalled) "ACTIVO" else if (ratio.priceCash == 0L) "Gratis" else "$${ratio.priceCash}",
                                        color = if (isInstalled) RacingOrange else AsphaltBlack
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "PREPARACIÓN MECÁNICA POR FASES",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonCyan
                    )
                    UpgradeCard(
                        title = "Pistón, Cilindro & Big Bore",
                        subtitle = "+8.5% par motor real y +260 RPM por fase",
                        field = "engineLevel",
                        currentLevel = savedConfig.engineLevel.toInt(),
                        basePrice = spec.priceCash,
                        cash = state.profile.cash,
                        isMutating = isMutating,
                        onUpgrade = { next, cost ->
                            onUpgradePart(savedConfig, "engineLevel", next, cost, "Pistón / Cilindro")
                        }
                    )
                    UpgradeCard(
                        title = "Árbol de Levas y Culata Porteada",
                        subtitle = "+5.5% empuje en altas revoluciones y respuesta al corte",
                        field = "exhaustLevel",
                        currentLevel = savedConfig.exhaustLevel.toInt(),
                        basePrice = spec.priceCash,
                        cash = state.profile.cash,
                        isMutating = isMutating,
                        onUpgrade = { next, cost ->
                            onUpgradePart(savedConfig, "exhaustLevel", next, cost, "Levas / Culata")
                        }
                    )
                    UpgradeCard(
                        title = "Centralita ECU & Filtro Alto Flujo",
                        subtitle = "+4.5% mapa de inyección y +220 RPM de corte",
                        field = "ecuLevel",
                        currentLevel = savedConfig.ecuLevel.toInt(),
                        basePrice = spec.priceCash,
                        cash = state.profile.cash,
                        isMutating = isMutating,
                        onUpgrade = { next, cost ->
                            onUpgradePart(savedConfig, "ecuLevel", next, cost, "ECU / Filtro")
                        }
                    )
                    UpgradeCard(
                        title = "Suspensión Invertida y Amortiguador",
                        subtitle = "Absorción progresiva en saltos, lastre y recepciones",
                        field = "suspensionLevel",
                        currentLevel = savedConfig.suspensionLevel.toInt(),
                        basePrice = spec.priceCash,
                        cash = state.profile.cash,
                        isMutating = isMutating,
                        onUpgrade = { next, cost ->
                            onUpgradePart(savedConfig, "suspensionLevel", next, cost, "Suspensión")
                        }
                    )
                    UpgradeCard(
                        title = "Frenos Radiales Brembo y Latiguillos",
                        subtitle = "Tacto fino del freno trasero en el grau y máxima potencia en RL",
                        field = "brakesLevel",
                        currentLevel = savedConfig.brakesLevel.toInt(),
                        basePrice = spec.priceCash,
                        cash = state.profile.cash,
                        isMutating = isMutating,
                        onUpgrade = { next, cost ->
                            onUpgradePart(savedConfig, "brakesLevel", next, cost, "Frenos")
                        }
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "RELACIÓN DE COMPRESIÓN (CON COMPROMISO TÉRMICO)",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonCyan
                    )
                    CompressionStageCard(
                        currentStage = savedConfig.compressionStage.toInt().coerceIn(1, 3),
                        basePrice = spec.priceCash,
                        cash = state.profile.cash,
                        isMutating = isMutating,
                        onUpgrade = { next, cost ->
                            onUpgradePart(savedConfig, "compressionStage", next, cost, "Compresión")
                        }
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "ÁRBOL DE LEVAS (CURVA DE PAR)",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonCyan
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(CamProfile.entries) { cam ->
                            MechanicalOptionCard(
                                title = cam.label,
                                description = cam.prosConsDesc,
                                priceCash = cam.priceCash,
                                isInstalled = savedConfig.camProfileId == cam.name,
                                cash = state.profile.cash,
                                isMutating = isMutating,
                                accent = RacingOrange,
                                testTag = "install_cam_${cam.name}",
                                onInstall = { onSelectCamProfile(savedConfig, cam) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "CARBURACIÓN / INYECCIÓN / ADMISIÓN",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonCyan
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(FuelSystemType.entries) { fuelSys ->
                            MechanicalOptionCard(
                                title = fuelSys.label,
                                description = fuelSys.prosConsDesc,
                                priceCash = fuelSys.priceCash,
                                isInstalled = savedConfig.fuelSystemId == fuelSys.name,
                                cash = state.profile.cash,
                                isMutating = isMutating,
                                accent = NeonCyan,
                                testTag = "install_fuel_${fuelSys.name}",
                                onInstall = { onSelectFuelSystem(savedConfig, fuelSys) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "EMBRAGUE Y ANTIRREBOTE",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonCyan
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(ClutchPackType.entries) { clutch ->
                            MechanicalOptionCard(
                                title = clutch.label,
                                description = clutch.prosConsDesc,
                                priceCash = clutch.priceCash,
                                isInstalled = savedConfig.clutchPackId == clutch.name,
                                cash = state.profile.cash,
                                isMutating = isMutating,
                                accent = RacingAmber,
                                testTag = "install_clutch_${clutch.name}",
                                onInstall = { onSelectClutchPack(savedConfig, clutch) }
                            )
                        }
                    }
                }

                1 -> {
                    // 2. Detailed Engine Maintenance & Fuel Tab
                    Surface(
                        color = CarbonSurface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CarbonBorder, RoundedCornerShape(16.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("ODÓMETRO DE LA MOTO", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    Text(
                                        text = "${String.format("%.1f", savedConfig.odometerKm)} km recorridos",
                                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = TextPrimary
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("RENDIMIENTO MOTOR", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    Text(
                                        text = "${(stats.mechanicalHealthFactor * 100f).roundToInt()}%",
                                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = if (stats.mechanicalHealthFactor > 0.85f) GripGreen else RacingAmber
                                    )
                                }
                            }
                            Text(
                                text = "El aceite sucio acelera el sobrecalentamiento; las llantas gastadas reducen agarre; la cadena y bujía bajan la entrega de par.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    val fuelPct = ((savedConfig.fuelLiters / spec.fuelCapacityLiters.coerceAtLeast(1f)) * 100.0)
                        .roundToInt().coerceIn(0, 100)
                    MaintenanceRowCard(
                        title = "Gasolina Súper 95",
                        statusText = "${String.format("%.1f", savedConfig.fuelLiters)} / ${spec.fuelCapacityLiters} L ($fuelPct%)",
                        progress = (fuelPct / 100f),
                        service = MaintenanceServiceType.REFUEL_FULL,
                        needsService = fuelPct < 95,
                        cash = state.profile.cash,
                        isMutating = isMutating,
                        onService = { onPerformMaintenance(savedConfig, MaintenanceServiceType.REFUEL_FULL) }
                    )
                    MaintenanceRowCard(
                        title = "Aceite de Motor Sintético 10W-40",
                        statusText = "${savedConfig.oilHealthPct}% de vida útil",
                        progress = savedConfig.oilHealthPct / 100f,
                        service = MaintenanceServiceType.OIL_CHANGE,
                        needsService = savedConfig.oilHealthPct < 95L,
                        cash = state.profile.cash,
                        isMutating = isMutating,
                        onService = { onPerformMaintenance(savedConfig, MaintenanceServiceType.OIL_CHANGE) }
                    )
                    MaintenanceRowCard(
                        title = "Desgaste de Neumáticos",
                        statusText = "${savedConfig.tireHealthPct}% de banda",
                        progress = savedConfig.tireHealthPct / 100f,
                        service = MaintenanceServiceType.TIRE_REPLACE,
                        needsService = savedConfig.tireHealthPct < 95L,
                        cash = state.profile.cash,
                        isMutating = isMutating,
                        onService = { onPerformMaintenance(savedConfig, MaintenanceServiceType.TIRE_REPLACE) }
                    )
                    MaintenanceRowCard(
                        title = "Cadena, Tensión y Kit de Arrastre",
                        statusText = "${savedConfig.chainHealthPct}% estado",
                        progress = savedConfig.chainHealthPct / 100f,
                        service = MaintenanceServiceType.CHAIN_SERVICE,
                        needsService = savedConfig.chainHealthPct < 95L,
                        cash = state.profile.cash,
                        isMutating = isMutating,
                        onService = { onPerformMaintenance(savedConfig, MaintenanceServiceType.CHAIN_SERVICE) }
                    )
                    MaintenanceRowCard(
                        title = "Bujía Iridium y Filtro de Aire",
                        statusText = "${savedConfig.sparkPlugHealthPct}% limpieza",
                        progress = savedConfig.sparkPlugHealthPct / 100f,
                        service = MaintenanceServiceType.SPARK_FILTER,
                        needsService = savedConfig.sparkPlugHealthPct < 95L,
                        cash = state.profile.cash,
                        isMutating = isMutating,
                        onService = { onPerformMaintenance(savedConfig, MaintenanceServiceType.SPARK_FILTER) }
                    )

                    val overhaul = MaintenanceServiceType.FULL_OVERHAUL
                    Button(
                        onClick = { onPerformMaintenance(savedConfig, overhaul) },
                        enabled = state.profile.cash >= overhaul.baseCost && !isMutating,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RacingOrange,
                            contentColor = AsphaltBlack
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("service_full_overhaul")
                    ) {
                        Icon(Icons.Filled.Build, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${overhaul.label} ($${overhaul.baseCost})",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                else -> {
                    // 3. Visual Tuning Studio
                    ColorSwatchPicker(
                        title = "Pintura Principal",
                        swatches = MotorcycleCatalog.paintSwatches,
                        selectedHex = draftConfig.primaryColorHex,
                        onSelect = { draftConfig = draftConfig.copy(primaryColorHex = it) }
                    )

                    ColorSwatchPicker(
                        title = "Color Secundario / Gráficos",
                        swatches = MotorcycleCatalog.paintSwatches,
                        selectedHex = draftConfig.accentColorHex,
                        onSelect = { draftConfig = draftConfig.copy(accentColorHex = it) }
                    )

                    ColorSwatchPicker(
                        title = "Color de Llantas",
                        swatches = MotorcycleCatalog.rimSwatches,
                        selectedHex = draftConfig.rimColorHex,
                        onSelect = { draftConfig = draftConfig.copy(rimColorHex = it) }
                    )

                    Text("Acabado de Pintura", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(FinishType.entries) { finish ->
                            FilterChip(
                                selected = draftConfig.finishType == finish.name,
                                onClick = { draftConfig = draftConfig.copy(finishType = finish.name) },
                                label = { Text(finish.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RacingOrange,
                                    selectedLabelColor = AsphaltBlack
                                )
                            )
                        }
                    }

                    Text("Tinte de Faro", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(HeadlightTint.entries) { tint ->
                            FilterChip(
                                selected = draftConfig.headlightTint == tint.name,
                                onClick = { draftConfig = draftConfig.copy(headlightTint = tint.name) },
                                label = { Text(tint.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonCyan,
                                    selectedLabelColor = AsphaltBlack
                                )
                            )
                        }
                    }

                    ColorSwatchPicker(
                        title = "Neón Inferior (Underglow)",
                        swatches = MotorcycleCatalog.underglowSwatches,
                        selectedHex = draftConfig.underglowHex,
                        onSelect = { draftConfig = draftConfig.copy(underglowHex = it) }
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(CarbonSurface)
                            .border(1.dp, CarbonBorder, RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Eliminar Guardabarros Trasero", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Look Stunt / Tail Tidy limpio para raspão (-1.5 kg)", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                        Switch(
                            checked = draftConfig.tailTidy,
                            onCheckedChange = { draftConfig = draftConfig.copy(tailTidy = it) }
                        )
                    }

                    OutlinedTextField(
                        value = draftConfig.customNumber,
                        onValueChange = { input ->
                            val cleaned = input.filter { it.isDigit() || it.isLetter() }.take(3).uppercase()
                            draftConfig = draftConfig.copy(customNumber = cleaned)
                        },
                        label = { Text("Dorsal / Número en Carenado (máx. 3)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_number_input")
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "PIEZAS MODULARES 3D (REFLEJADAS EN LA MOTO REAL)",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonCyan
                    )

                    ModularPartPicker(
                        title = "Depósito de Combustible",
                        items = TankStyle.entries,
                        selectedName = draftConfig.tankStyle,
                        itemName = { it.name },
                        itemLabel = { it.label },
                        isCompatible = { spec.category in it.compatibleWith },
                        onSelect = { draftConfig = draftConfig.copy(tankStyle = it.name) }
                    )
                    ModularPartPicker(
                        title = "Asiento y Colín",
                        items = SeatStyle.entries,
                        selectedName = draftConfig.seatStyle,
                        itemName = { it.name },
                        itemLabel = { it.label },
                        isCompatible = { spec.category in it.compatibleWith },
                        onSelect = { draftConfig = draftConfig.copy(seatStyle = it.name) }
                    )
                    ModularPartPicker(
                        title = "Carenado / Cúpula",
                        items = FairingStyle.entries,
                        selectedName = draftConfig.fairingStyle,
                        itemName = { it.name },
                        itemLabel = { it.label },
                        isCompatible = { spec.category in it.compatibleWith },
                        onSelect = { draftConfig = draftConfig.copy(fairingStyle = it.name) }
                    )
                    ModularPartPicker(
                        title = "Guardabarros Delantero",
                        items = FenderStyle.entries,
                        selectedName = draftConfig.fenderStyle,
                        itemName = { it.name },
                        itemLabel = { it.label },
                        isCompatible = { spec.category in it.compatibleWith },
                        onSelect = { draftConfig = draftConfig.copy(fenderStyle = it.name) }
                    )
                    ModularPartPicker(
                        title = "Manillar y Postura de Piloto",
                        items = HandlebarStyle.entries,
                        selectedName = draftConfig.handlebarStyle,
                        itemName = { it.name },
                        itemLabel = { it.label },
                        isCompatible = { spec.category in it.compatibleWith },
                        onSelect = { draftConfig = draftConfig.copy(handlebarStyle = it.name) }
                    )
                    ModularPartPicker(
                        title = "Óptica / Faro Delantero",
                        items = HeadlightStyle.entries,
                        selectedName = draftConfig.headlightStyle,
                        itemName = { it.name },
                        itemLabel = { it.label },
                        isCompatible = { spec.category in it.compatibleWith },
                        onSelect = { draftConfig = draftConfig.copy(headlightStyle = it.name) }
                    )
                    ModularPartPicker(
                        title = "Espejos Retrovisores en Vivo",
                        items = MirrorStyle.entries,
                        selectedName = draftConfig.mirrorStyle,
                        itemName = { it.name },
                        itemLabel = { it.label },
                        isCompatible = { true },
                        onSelect = { draftConfig = draftConfig.copy(mirrorStyle = it.name) }
                    )

                    val visualChanged = draftConfig != savedConfig
                    Button(
                        onClick = { onSaveVisuals(draftConfig, 0L) },
                        enabled = visualChanged && !isMutating,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GripGreen,
                            contentColor = AsphaltBlack
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("save_visual_tuning_button")
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Guardar Diseño (Gratis)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
private fun ExhaustOptionCard(
    exhaust: RealExhaustSpec,
    isInstalled: Boolean,
    isPreviewed: Boolean,
    isTwoStrokeBike: Boolean,
    cash: Long,
    isMutating: Boolean,
    onPreview: () -> Unit,
    onInstall: () -> Unit
) {
    val canAfford = cash >= exhaust.priceCash
    val borderColor = when {
        isInstalled -> GripGreen
        isPreviewed -> RacingOrange
        else -> CarbonBorder
    }

    Surface(
        color = if (isPreviewed) CarbonSurfaceElevated else CarbonSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .width(248.dp)
            .border(if (isInstalled || isPreviewed) 2.dp else 1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onPreview)
            .testTag("exhaust_card_${exhaust.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = exhaust.brand.uppercase(),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = RacingOrange
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(parseHexColor(exhaust.canisterColorHex))
                            .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(parseHexColor(exhaust.tipColorHex))
                            .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                    )
                }
            }
            Text(exhaust.modelName, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1)
            Text(exhaust.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 2)

            if (exhaust.twoStrokeOnly && !isTwoStrokeBike) {
                Text(
                    text = "Acústica 2T racing (más aguda en 4T)",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = RacingAmber
                )
            }

            Text(
                text = "+${(exhaust.torqueGainPct * 100).roundToInt()}% Par • +${exhaust.redlineGainRpm.roundToInt()} RPM • -${exhaust.weightSavingsKg}kg",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp),
                color = NeonCyan
            )
            Text(
                text = "Graves ${(exhaust.bassGain * 100).roundToInt()} • Petardeo ${(exhaust.decelPopProb * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = TextSecondary
            )

            Button(
                onClick = onInstall,
                enabled = !isInstalled && canAfford && !isMutating,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isInstalled) CarbonSurface else RacingOrange,
                    contentColor = AsphaltBlack
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("install_exhaust_${exhaust.id}")
            ) {
                Text(
                    text = if (isInstalled) {
                        "INSTALADO"
                    } else if (exhaust.priceCash == 0L) {
                        "INSTALAR ORIGINAL"
                    } else {
                        "MONTAR ($${exhaust.priceCash})"
                    },
                    color = if (isInstalled) GripGreen else AsphaltBlack,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun MaintenanceRowCard(
    title: String,
    statusText: String,
    progress: Float,
    service: MaintenanceServiceType,
    needsService: Boolean,
    cash: Long,
    isMutating: Boolean,
    onService: () -> Unit
) {
    val barColor = when {
        progress < 0.25f -> RedlineCrimson
        progress < 0.55f -> RacingAmber
        else -> GripGreen
    }
    val canAfford = cash >= service.baseCost

    Surface(
        color = CarbonSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, if (progress < 0.25f) RedlineCrimson else CarbonBorder, RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(statusText, style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = barColor)
                }
                OutlinedButton(
                    onClick = onService,
                    enabled = needsService && canAfford && !isMutating,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("service_${service.name.lowercase()}")
                ) {
                    if (service == MaintenanceServiceType.REFUEL_FULL) {
                        Icon(Icons.Filled.LocalGasStation, contentDescription = null, modifier = Modifier.size(16.dp), tint = barColor)
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Text(
                        text = if (!needsService) "ÓPTIMO" else "$${service.baseCost}",
                        color = if (!needsService) GripGreen else if (canAfford) NeonCyan else TextSecondary
                    )
                }
            }
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                color = barColor,
                trackColor = CarbonSurfaceElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
        }
    }
}

@Composable
private fun UpgradeCard(
    title: String,
    subtitle: String,
    field: String,
    currentLevel: Int,
    basePrice: Long,
    cash: Long,
    isMutating: Boolean,
    onUpgrade: (Long, Long) -> Unit
) {
    val isMax = currentLevel >= 5
    val cost = if (isMax) 0L else MotorcycleCatalog.upgradeCost(currentLevel, basePrice)
    val canAfford = cash >= cost

    Surface(
        color = CarbonSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CarbonBorder, RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
                Text(
                    text = "FASE $currentLevel/5",
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = if (isMax) GripGreen else RacingOrange
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (step in 1..5) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (step <= currentLevel) RacingOrange else CarbonSurfaceElevated)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Button(
                    onClick = { onUpgrade((currentLevel + 1).toLong(), cost) },
                    enabled = !isMax && canAfford && !isMutating,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isMax) CarbonSurfaceElevated else if (canAfford) NeonCyan else CarbonSurfaceElevated,
                        contentColor = AsphaltBlack
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("upgrade_$field")
                ) {
                    if (isMax) {
                        Text("MAX", color = GripGreen, style = MaterialTheme.typography.labelLarge)
                    } else {
                        Icon(Icons.Filled.Upgrade, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("$$cost", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorSwatchPicker(
    title: String,
    swatches: List<Pair<String, String>>,
    selectedHex: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(swatches) { (label, hex) ->
                val isSelected = selectedHex.equals(hex, ignoreCase = true)
                val color = if (hex == "NONE") Color(0xFF1F2937) else parseHexColor(hex)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelect(hex) }
                        .padding(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) Color.White else CarbonBorder,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = label,
                                tint = if (hex == "#F8FAFC" || hex == "#FACC15") AsphaltBlack else Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) TextPrimary else TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun CompressionStageCard(
    currentStage: Int,
    basePrice: Long,
    cash: Long,
    isMutating: Boolean,
    onUpgrade: (Long, Long) -> Unit
) {
    val isMax = currentStage >= 3
    val cost = if (isMax) 0L else ((basePrice.coerceAtLeast(1500L) * 0.22f) * currentStage).roundToInt().toLong()
    val canAfford = cash >= cost
    val stageDesc = when (currentStage) {
        1 -> "Fase 1/3 OEM • Sin estrés térmico extra"
        2 -> "Fase 2/3 Junta Fina • +5.5% par real, +11% calor y +8% octanaje/consumo"
        else -> "Fase 3/3 Pistón Alta Compresión • +11% par real, +22% calor"
    }

    Surface(
        color = CarbonSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CarbonBorder, RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Pistón y Compresión de Cámara", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(stageDesc, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                Text(
                    text = "FASE $currentStage/3",
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = if (isMax) GripGreen else RacingOrange
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (step in 1..3) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (step <= currentStage) RacingOrange else CarbonSurfaceElevated)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Button(
                    onClick = { onUpgrade((currentStage + 1).toLong(), cost) },
                    enabled = !isMax && canAfford && !isMutating,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isMax) CarbonSurfaceElevated else if (canAfford) NeonCyan else CarbonSurfaceElevated,
                        contentColor = AsphaltBlack
                    ),
                    modifier = Modifier.height(48.dp).testTag("upgrade_compressionStage")
                ) {
                    Text(
                        text = if (isMax) "MAX" else "$$cost",
                        color = if (isMax) GripGreen else AsphaltBlack,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun MechanicalOptionCard(
    title: String,
    description: String,
    priceCash: Long,
    isInstalled: Boolean,
    cash: Long,
    isMutating: Boolean,
    accent: Color,
    testTag: String,
    onInstall: () -> Unit
) {
    val canAfford = cash >= priceCash
    Surface(
        color = if (isInstalled) CarbonSurfaceElevated else CarbonSurface,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .width(238.dp)
            .border(
                width = if (isInstalled) 2.dp else 1.dp,
                color = if (isInstalled) GripGreen else CarbonBorder,
                shape = RoundedCornerShape(14.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1)
            Text(description, style = MaterialTheme.typography.bodySmall, color = TextSecondary, minLines = 2, maxLines = 3)
            Button(
                onClick = onInstall,
                enabled = !isInstalled && canAfford && !isMutating,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isInstalled) CarbonSurfaceElevated else accent,
                    contentColor = AsphaltBlack
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag(testTag)
            ) {
                Text(
                    text = if (isInstalled) "INSTALADO" else if (priceCash == 0L) "INSTALAR OEM" else "MONTAR $$priceCash",
                    color = if (isInstalled) GripGreen else AsphaltBlack,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun <T> ModularPartPicker(
    title: String,
    items: List<T>,
    selectedName: String,
    itemName: (T) -> String,
    itemLabel: (T) -> String,
    isCompatible: (T) -> Boolean,
    onSelect: (T) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text = title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(items) { item ->
                val name = itemName(item)
                val selected = selectedName == name
                val compat = isCompatible(item)
                FilterChip(
                    selected = selected,
                    onClick = { onSelect(item) },
                    label = {
                        Text(
                            text = if (compat) itemLabel(item) else "${itemLabel(item)} (Adapt.)",
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = if (compat) RacingOrange else RacingAmber,
                        selectedLabelColor = AsphaltBlack
                    ),
                    modifier = Modifier.height(48.dp)
                )
            }
        }
    }
}
