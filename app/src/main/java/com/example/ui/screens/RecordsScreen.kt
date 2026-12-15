package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.GameMode
import com.example.data.model.RiderProfile
import com.example.data.model.StuntRunRecord
import com.example.data.model.UiState
import com.example.data.preferences.ControlSteeringMode
import com.example.data.preferences.GameSettings
import com.example.data.preferences.GraphicsQuality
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
import kotlin.math.roundToInt

@Composable
fun RecordsScreen(
    profile: RiderProfile,
    runsState: UiState<List<StuntRunRecord>>,
    settings: GameSettings,
    onUpdateRiderName: (String) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onSetThrottleSensitivity: (Float) -> Unit = {},
    onSetBrakeSensitivity: (Float) -> Unit = {},
    onSetSteerSensitivity: (Float) -> Unit = {},
    onSetSteeringMode: (ControlSteeringMode) -> Unit = {},
    onSetGraphicsQuality: (GraphicsQuality) -> Unit = {},
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditNameDialog by remember { mutableStateOf(false) }
    var draftName by remember(profile.riderName) { mutableStateOf(profile.riderName) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AsphaltBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Profile Header
        item {
            Surface(
                color = CarbonSurface,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CarbonBorder, RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("PERFIL DEL PILOTO", style = MaterialTheme.typography.labelSmall, color = RacingOrange)
                            Text(profile.riderName, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                            Text(
                                text = "Reputación: ${profile.reputation} • Saldo: $${profile.cash}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = GripGreen
                            )
                        }
                        IconButton(
                            onClick = { showEditNameDialog = true },
                            modifier = Modifier.testTag("edit_rider_name_button")
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = "Editar nombre", tint = NeonCyan)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CareerStatBox("Mejor Grau", "${profile.bestWheelieMeters.roundToInt()} m", NeonCyan, Modifier.weight(1f))
                        CareerStatBox("Mejor Combo", "${profile.bestComboScore}", RacingAmber, Modifier.weight(1f))
                        CareerStatBox("Vel. Punta", "${profile.topSpeedKmh.roundToInt()} km/h", RacingOrange, Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CareerStatBox(
                            "0-100 km/h",
                            if (profile.bestZeroToHundredSec > 0.0) "${String.format("%.2f", profile.bestZeroToHundredSec)} s" else "--",
                            GripGreen,
                            Modifier.weight(1f)
                        )
                        CareerStatBox(
                            "400m Drag",
                            if (profile.bestQuarterMileSec > 0.0) "${String.format("%.2f", profile.bestQuarterMileSec)} s" else "--",
                            NeonCyan,
                            Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Settings Card
        item {
            Surface(
                color = CarbonSurface,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CarbonBorder, RoundedCornerShape(18.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("AJUSTES", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Sonido de Motor y Escape", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                        Switch(
                            checked = settings.soundEnabled,
                            onCheckedChange = onToggleSound,
                            modifier = Modifier.testTag("settings_sound_switch")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Vibración en Corte de Giro", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                        Switch(
                            checked = settings.hapticsEnabled,
                            onCheckedChange = onToggleHaptics,
                            modifier = Modifier.testTag("settings_haptics_switch")
                        )
                    }

                    Text("DIRECCIÓN DE CONDUCCIÓN", style = MaterialTheme.typography.labelMedium, color = NeonCyan)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ControlSteeringMode.entries) { mode ->
                            FilterChip(
                                selected = settings.steeringMode == mode,
                                onClick = { onSetSteeringMode(mode) },
                                label = { Text(mode.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RacingOrange,
                                    selectedLabelColor = AsphaltBlack
                                ),
                                modifier = Modifier.height(48.dp)
                            )
                        }
                    }

                    SensitivitySliderRow(
                        label = "Sensibilidad Acelerador",
                        value = settings.throttleSensitivity,
                        onValueChange = onSetThrottleSensitivity,
                        accent = GripGreen
                    )
                    SensitivitySliderRow(
                        label = "Sensibilidad Frenos",
                        value = settings.brakeSensitivity,
                        onValueChange = onSetBrakeSensitivity,
                        accent = RedlineCrimson
                    )
                    SensitivitySliderRow(
                        label = "Sensibilidad Dirección / Giroscopio",
                        value = settings.steerSensitivity,
                        onValueChange = onSetSteerSensitivity,
                        accent = NeonCyan
                    )

                    Text("CALIDAD GRÁFICA 3D & ESPEJOS", style = MaterialTheme.typography.labelMedium, color = RacingAmber)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(GraphicsQuality.entries) { quality ->
                            FilterChip(
                                selected = settings.graphicsQuality == quality,
                                onClick = { onSetGraphicsQuality(quality) },
                                label = { Text(quality.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonCyan,
                                    selectedLabelColor = AsphaltBlack
                                ),
                                modifier = Modifier.height(48.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = onSignOut,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = RedlineCrimson)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Cerrar Sesión", color = RedlineCrimson)
                    }
                }
            }
        }

        // Stunt Run History Header
        item {
            Text(
                text = "HISTORIAL DE SESIONES",
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary
            )
        }

        when (runsState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = RacingOrange)
                    }
                }
            }
            is UiState.Error -> {
                item {
                    Text(
                        text = runsState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = RedlineCrimson
                    )
                }
            }
            is UiState.Success -> {
                val runs = runsState.data
                if (runs.isEmpty()) {
                    item {
                        Surface(
                            color = CarbonSurface,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, CarbonBorder, RoundedCornerShape(16.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = RacingAmber)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Todavía no has guardado ninguna rodada.", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text("¡Sal a la avenida y marca tu primer récord de grau!", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            }
                        }
                    }
                } else {
                    items(runs, key = { it.id }) { run ->
                        Surface(
                            color = CarbonSurface,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, CarbonBorder, RoundedCornerShape(16.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    val modeLabel = GameMode.entries.firstOrNull { it.name == run.gameMode }?.label ?: "Libre"
                                    Text("${run.bikeName} • $modeLabel", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text(
                                        text = "Grau ${run.maxWheelieMeters.roundToInt()}m • ${run.maxAngleDeg.roundToInt()}° • ${run.topSpeedKmh.roundToInt()} km/h" +
                                            if (run.zeroToHundredSec > 0.0) " • 0-100: ${String.format("%.2f", run.zeroToHundredSec)}s" else "",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${run.score} pts",
                                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = RacingAmber
                                    )
                                    Text(
                                        text = "+$${run.cashEarned}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GripGreen
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditNameDialog) {
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            title = { Text("Nombre de Piloto") },
            text = {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { draftName = it.take(30) },
                    label = { Text("Apodo (2-30 caracteres)") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (draftName.trim().length >= 2) {
                            onUpdateRiderName(draftName)
                            showEditNameDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RacingOrange, contentColor = AsphaltBlack)
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun CareerStatBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CarbonSurfaceElevated)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
            color = color
        )
    }
}

@Composable
private fun SensitivitySliderRow(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    accent: Color
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            Text(
                text = "${(value * 100f).roundToInt()}%",
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = accent
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0.5f..1.8f,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent
            )
        )
    }
}
