package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.EngineAudioEngine
import com.example.data.model.ExhaustCatalog
import com.example.data.model.MotorcycleCatalog
import com.example.data.model.TireCompound
import com.example.ui.components.BikeShowcaseCanvas
import com.example.ui.components.TechSheetDialog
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
fun GarageScreen(
    state: GarageDashboardState,
    soundEnabled: Boolean,
    onSelectBike: (String) -> Unit,
    onNavigateToCatalog: () -> Unit,
    onNavigateToTuning: () -> Unit,
    onNavigateToTracks: () -> Unit,
    onNavigateToPhotoStudio: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val stats = remember(state.selectedSpec, state.selectedConfig) {
        MotorcycleCatalog.computeEffectiveStats(state.selectedSpec, state.selectedConfig)
    }
    val exhaustSpec = remember(state.selectedConfig.exhaustBrandId) {
        ExhaustCatalog.find(state.selectedConfig.exhaustBrandId)
    }
    val tireSpec = remember(state.selectedConfig.tireCompound) {
        TireCompound.fromRaw(state.selectedConfig.tireCompound)
    }

    var previewWheelie by remember { mutableStateOf(false) }
    var isRevving by remember { mutableStateOf(false) }
    var showTechSheet by remember { mutableStateOf(false) }

    val audioEngine = remember { EngineAudioEngine() }
    DisposableEffect(Unit) {
        onDispose { audioEngine.stop() }
    }

    LaunchedEffect(state.selectedSpec.id, stats.redlineRpm, exhaustSpec.id, soundEnabled, isRevving) {
        if (!isRevving) {
            audioEngine.stop()
        } else {
            audioEngine.setEnabled(soundEnabled)
            audioEngine.configureBike(
                type = state.selectedSpec.engineType,
                maxRpm = stats.redlineRpm,
                exhLevel = state.selectedConfig.exhaustLevel.toInt(),
                exhaust = exhaustSpec
            )
            audioEngine.start()
            val idle = state.selectedSpec.idleRpm
            val redline = stats.redlineRpm
            var tick = 0
            while (isRevving) {
                val p = tick % 24
                val (rpm, thr, lim, pop) = when {
                    p < 8 -> TripleOr(idle + (redline - idle) * (p / 8f), 1f, false, false)
                    p < 16 -> TripleOr(redline * (0.96f + (p % 2) * 0.03f), 1f, true, p % 2 == 0)
                    else -> TripleOr(redline - (redline - idle * 1.5f) * ((p - 16) / 8f), 0f, false, p == 17 || p == 19)
                }
                audioEngine.updateState(rpm, thr, lim, isScraping = false, isBackfire = pop)
                delay(45L)
                tick++
            }
            audioEngine.stop()
        }
    }

    val unlockedBikes = remember(state.garageByBikeId) {
        MotorcycleCatalog.bikes.filter { spec ->
            state.garageByBikeId[spec.id]?.unlocked == true || spec.starterUnlocked
        }
    }

    val fuelPct = ((state.selectedConfig.fuelLiters / state.selectedSpec.fuelCapacityLiters.coerceAtLeast(1f)) * 100.0)
        .roundToInt().coerceIn(0, 100)
    val healthPct = (stats.mechanicalHealthFactor * 100f).roundToInt()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AsphaltBlack)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 16.dp)
    ) {
        // Top Rider Wallet & Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = state.profile.riderName.uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Text(
                    text = "REP ${state.profile.reputation} • RÉCORD ${state.profile.bestWheelieMeters.roundToInt()}m • ${String.format("%.1f", state.selectedConfig.odometerKm)} km",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonCyan
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(GripGreen.copy(alpha = 0.16f))
                    .border(1.dp, GripGreen.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "$${state.profile.cash}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = GripGreen
                )
            }
        }

        // Interactive Motorcycle Garage Stage
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp)
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(22.dp))
                .border(1.dp, CarbonBorder, RoundedCornerShape(22.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_garage_hero_1797283654882),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                AsphaltBlack.copy(alpha = 0.35f),
                                AsphaltBlack.copy(alpha = 0.72f),
                                CarbonSurface
                            )
                        )
                    )
            )

            BikeShowcaseCanvas(
                spec = state.selectedSpec,
                config = state.selectedConfig,
                isRevving = isRevving,
                previewWheelie = previewWheelie,
                modifier = Modifier.fillMaxSize()
            )

            // Category & CC Badge
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(RacingOrange)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "${state.selectedSpec.category.badge} • ${state.selectedSpec.displacementCc}CC",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = AsphaltBlack
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = state.selectedSpec.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "${state.selectedSpec.engineType.label} • ${exhaustSpec.brand}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }

                // Interactive Stage Preview Toggles
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StageChipButton(
                        label = if (previewWheelie) "Bajar" else "Grau",
                        active = previewWheelie,
                        onClick = { previewWheelie = !previewWheelie },
                        testTag = "preview_wheelie_button"
                    )
                    StageChipButton(
                        label = if (isRevving) "Cortando" else "Corte",
                        active = isRevving,
                        onClick = { isRevving = !isRevving },
                        testTag = "preview_rev_button"
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Fuel, Exhaust, Tires & Health Strip
        Surface(
            color = CarbonSurface,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .border(1.dp, CarbonBorder, RoundedCornerShape(16.dp))
                .clickable(onClick = onNavigateToTuning)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${exhaustSpec.brand} ${exhaustSpec.modelName}",
                        style = MaterialTheme.typography.labelLarge,
                        color = RacingAmber,
                        maxLines = 1
                    )
                    Text(
                        text = tireSpec.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(
                            Icons.Filled.LocalGasStation,
                            contentDescription = null,
                            tint = if (fuelPct < 20) RedlineCrimson else GripGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "$fuelPct%",
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = if (fuelPct < 20) RedlineCrimson else GripGreen
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(
                            Icons.Filled.Build,
                            contentDescription = null,
                            tint = if (healthPct < 75) RacingAmber else NeonCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "$healthPct%",
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = if (healthPct < 75) RacingAmber else NeonCyan
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Live Performance Telemetry Bars
        Surface(
            color = CarbonSurface,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .border(1.dp, CarbonBorder, RoundedCornerShape(18.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "TELEMETRÍA DE MOTO",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary
                    )
                    Text(
                        text = "${stats.estimatedTopSpeedKmh} KM/H • ${stats.massKg.roundToInt()} KG",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonCyan
                    )
                }

                StatProgressRow("Potencia / Par", stats.powerScore, RacingOrange)
                StatProgressRow("Facilidad de Grau", stats.wheelieEaseScore, GripGreen)
                StatProgressRow("Suspensión y Chasis", stats.handlingScore, NeonCyan)
                StatProgressRow("Frenada / RL", stats.brakingScore, RacingAmber)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Primary Action Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = {
                    isRevving = false
                    onNavigateToTuning()
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .testTag("open_tuning_button")
            ) {
                Icon(Icons.Filled.Build, contentDescription = null, tint = NeonCyan)
                Spacer(modifier = Modifier.width(8.dp))
                Text("TALLER", color = TextPrimary, style = MaterialTheme.typography.titleMedium)
            }

            Button(
                onClick = {
                    isRevving = false
                    onNavigateToTracks()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = RacingOrange,
                    contentColor = AsphaltBlack
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1.35f)
                    .height(54.dp)
                    .testTag("ride_now_button")
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    "PILOTAR 3D",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = {
                    isRevving = false
                    onNavigateToPhotoStudio()
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("open_photo_studio_button")
            ) {
                Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = RacingAmber, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("FOTO 3D", color = RacingAmber, style = MaterialTheme.typography.labelLarge)
            }

            OutlinedButton(
                onClick = { showTechSheet = true },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("garage_tech_sheet_button")
            ) {
                Icon(Icons.Filled.Info, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("FICHA OEM", color = NeonCyan, style = MaterialTheme.typography.labelLarge)
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Quick Switcher of Unlocked Garage Bikes
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "TUS MOTOS (${unlockedBikes.size}/${MotorcycleCatalog.bikes.size})",
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary
            )
            Text(
                text = "Ver ${MotorcycleCatalog.bikes.size} Motos →",
                style = MaterialTheme.typography.labelLarge,
                color = RacingOrange,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = {
                        isRevving = false
                        onNavigateToCatalog()
                    })
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .testTag("see_full_catalog_link")
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(unlockedBikes, key = { it.id }) { bike ->
                val isSelected = bike.id == state.selectedSpec.id
                val cfg = state.garageByBikeId[bike.id] ?: MotorcycleCatalog.defaultConfigFor(bike)
                val swatch = parseHexColor(cfg.primaryColorHex)

                Column(
                    modifier = Modifier
                        .width(154.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) CarbonSurfaceElevated else CarbonSurface)
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) RacingOrange else CarbonBorder,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { onSelectBike(bike.id) }
                        .padding(12.dp)
                        .testTag("garage_bike_${bike.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(swatch)
                        )
                        Text(
                            text = "${bike.displacementCc}cc",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = bike.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1
                    )
                    Text(
                        text = bike.category.displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isSelected) RacingOrange else TextSecondary,
                        maxLines = 1
                    )
                }
            }
        }
    }

    if (showTechSheet) {
        TechSheetDialog(
            spec = state.selectedSpec,
            effectiveStats = stats,
            onDismiss = { showTechSheet = false }
        )
    }
}

private data class TripleOr<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
private fun StageChipButton(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) RacingOrange else CarbonSurfaceElevated.copy(alpha = 0.85f))
            .border(1.dp, if (active) RacingOrange else CarbonBorder, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (active) AsphaltBlack else TextPrimary
        )
    }
}

@Composable
fun StatProgressRow(
    label: String,
    value: Int,
    color: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            Text(
                text = "$value/100",
                style = MaterialTheme.typography.labelSmall,
                color = color
            )
        }
        LinearProgressIndicator(
            progress = { (value / 100f).coerceIn(0f, 1f) },
            color = color,
            trackColor = CarbonSurfaceElevated,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
        )
    }
}
