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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.GameMode
import com.example.data.model.MotorcycleCatalog
import com.example.data.model.TrackSpec
import com.example.data.model.TrafficDensity
import com.example.data.preferences.GameSettings
import com.example.ui.theme.AsphaltBlack
import com.example.ui.theme.CarbonBorder
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.GripGreen
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.RacingAmber
import com.example.ui.theme.RacingOrange
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun TrackSelectScreen(
    selectedBikeName: String,
    isTestRide: Boolean = false,
    settings: GameSettings,
    onToggleAutoShift: (Boolean) -> Unit,
    onToggleWheelieAssist: (Boolean) -> Unit,
    onStartTrack: (TrackSpec, GameMode, TrafficDensity, Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedMode by remember { mutableStateOf(GameMode.FREE_RIDE) }
    var selectedTraffic by remember { mutableStateOf(selectedMode.defaultTraffic) }
    var twoWayTraffic by remember { mutableStateOf(selectedMode.twoWayTraffic) }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AsphaltBlack)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("tracks_back_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = TextPrimary)
            }
            Column {
                Text(
                    text = "SELECCIONAR MAPA 3D",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Text(
                    text = if (isTestRide) "Prueba libre: $selectedBikeName" else "Moto lista: $selectedBikeName",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isTestRide) NeonCyan else RacingOrange
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Quick Assist & Gearbox Options Card
            item {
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
                        Text(
                            text = "ASISTENCIAS DE CONDUCCIÓN",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonCyan
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Cambio Automático", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text("Desactiva para cambiar marchas manualmente (M+/M-)", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            }
                            Switch(
                                checked = settings.autoShiftEnabled,
                                onCheckedChange = onToggleAutoShift,
                                modifier = Modifier.testTag("switch_auto_shift")
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Asistencia en Punto de Equilibrio", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text("Amortigua suavemente el cabeceo cerca de los 58°", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            }
                            Switch(
                                checked = settings.wheelieAssistEnabled,
                                onCheckedChange = onToggleWheelieAssist,
                                modifier = Modifier.testTag("switch_wheelie_assist")
                            )
                        }
                    }
                }
            }

            // Game Mode & Traffic Config Card
            item {
                Surface(
                    color = CarbonSurface,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CarbonBorder, RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "MODO DE JUEGO",
                                style = MaterialTheme.typography.labelLarge,
                                color = RacingOrange
                            )
                            Text(
                                text = "PREMIO x${selectedMode.rewardBonusMult}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = GripGreen
                            )
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(GameMode.entries) { mode ->
                                FilterChip(
                                    selected = selectedMode == mode,
                                    onClick = {
                                        selectedMode = mode
                                        selectedTraffic = mode.defaultTraffic
                                        twoWayTraffic = mode.twoWayTraffic
                                    },
                                    label = { Text(mode.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = RacingOrange,
                                        selectedLabelColor = AsphaltBlack
                                    ),
                                    modifier = Modifier.height(48.dp).testTag("mode_chip_${mode.name}")
                                )
                            }
                        }
                        Text(
                            text = selectedMode.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )

                        Text(
                            text = "TRÁFICO IA EN RUTA",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonCyan
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(TrafficDensity.entries) { density ->
                                FilterChip(
                                    selected = selectedTraffic == density,
                                    onClick = { selectedTraffic = density },
                                    label = { Text(density.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NeonCyan,
                                        selectedLabelColor = AsphaltBlack
                                    ),
                                    modifier = Modifier.height(48.dp).testTag("traffic_chip_${density.name}")
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Carril en Sentido Contrario", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text("Mayor adrenalina y bonificación por rozones", style = MaterialTheme.typography.bodySmall, color = RacingAmber)
                            }
                            Switch(
                                checked = twoWayTraffic,
                                onCheckedChange = { twoWayTraffic = it },
                                enabled = selectedTraffic != TrafficDensity.NONE,
                                modifier = Modifier.testTag("switch_two_way_traffic")
                            )
                        }
                    }
                }
            }

            // Track Cards
            items(MotorcycleCatalog.tracks, key = { it.id }) { track ->
                Surface(
                    color = CarbonSurface,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CarbonBorder, RoundedCornerShape(20.dp))
                        .clickable { onStartTrack(track, selectedMode, selectedTraffic, twoWayTraffic) }
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(106.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_city_skyline_1797283654714),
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
                                                track.skyTopColor.copy(alpha = 0.45f),
                                                CarbonSurface
                                            )
                                        )
                                    )
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(track.accentColor)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = track.difficulty.uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = AsphaltBlack
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(GripGreen.copy(alpha = 0.22f))
                                        .border(1.dp, GripGreen, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "PREMIO x${track.rewardMultiplier}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = GripGreen
                                    )
                                }
                            }
                        }

                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = track.name, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            Text(text = track.surfaceLabel, style = MaterialTheme.typography.labelSmall, color = track.accentColor)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(text = track.subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { onStartTrack(track, selectedMode, selectedTraffic, twoWayTraffic) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RacingOrange,
                                    contentColor = AsphaltBlack
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("start_track_${track.id}")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("SALIR A PISTA 3D", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }
        }
    }
}
