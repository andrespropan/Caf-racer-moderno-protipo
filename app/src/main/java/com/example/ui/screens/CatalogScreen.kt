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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsBike
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.BikeCategory
import com.example.data.model.MotorcycleCatalog
import com.example.data.model.MotorcycleSpec
import com.example.ui.components.BikeShowcaseCanvas
import com.example.ui.components.TechSheetDialog
import com.example.ui.theme.AsphaltBlack
import com.example.ui.theme.CarbonBorder
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CarbonSurfaceElevated
import com.example.ui.theme.GripGreen
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.RacingAmber
import com.example.ui.theme.RacingOrange
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.GarageDashboardState

@Composable
fun CatalogScreen(
    state: GarageDashboardState,
    isMutating: Boolean,
    onSelectBike: (String) -> Unit,
    onPurchaseBike: (MotorcycleSpec) -> Unit,
    onOpenTuning: (String) -> Unit,
    onTestRide: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf<BikeCategory?>(null) }
    var onlyCostaRica by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var techSheetBike by remember { mutableStateOf<MotorcycleSpec?>(null) }

    val filteredBikes = remember(selectedCategory, onlyCostaRica, searchQuery) {
        val q = searchQuery.trim().lowercase()
        MotorcycleCatalog.bikes.filter { spec ->
            val catOk = selectedCategory == null || spec.category == selectedCategory
            val crOk = !onlyCostaRica || spec.popularInCostaRica
            val queryOk = q.isEmpty() ||
                spec.name.lowercase().contains(q) ||
                spec.brand.lowercase().contains(q) ||
                spec.subtitle.lowercase().contains(q) ||
                "${spec.displacementCc}".contains(q)
            catOk && crOk && queryOk
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AsphaltBlack)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "CONCESIONARIO GLOBAL",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = "${filteredBikes.size} de ${MotorcycleCatalog.bikes.size} motos reales (Enfoque CR)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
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

        // Search input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Buscar por marca, modelo o cc (ej. Navi, ZS, XR, H2R)") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = NeonCyan) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Filled.Clear, contentDescription = "Limpiar", tint = TextSecondary)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("catalog_search_input")
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Category + Costa Rica Filter Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedCategory == null && !onlyCostaRica,
                    onClick = {
                        selectedCategory = null
                        onlyCostaRica = false
                    },
                    label = { Text("Todas (${MotorcycleCatalog.bikes.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RacingOrange,
                        selectedLabelColor = AsphaltBlack
                    ),
                    modifier = Modifier.testTag("filter_all_bikes")
                )
            }
            item {
                val crCount = MotorcycleCatalog.bikes.count { it.popularInCostaRica }
                FilterChip(
                    selected = onlyCostaRica,
                    onClick = { onlyCostaRica = !onlyCostaRica },
                    label = { Text("Costa Rica ($crCount)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonCyan,
                        selectedLabelColor = AsphaltBlack
                    ),
                    modifier = Modifier.testTag("filter_costa_rica")
                )
            }
            items(BikeCategory.entries) { cat ->
                val count = MotorcycleCatalog.bikes.count { it.category == cat }
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                    label = { Text("${cat.displayName} ($count)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RacingOrange,
                        selectedLabelColor = AsphaltBlack
                    ),
                    modifier = Modifier.testTag("filter_${cat.name.lowercase()}")
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Motorcycle Cards List
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredBikes, key = { it.id }) { spec ->
                val cfg = state.garageByBikeId[spec.id]
                    ?: MotorcycleCatalog.defaultConfigFor(spec).copy(unlocked = spec.starterUnlocked)
                val isUnlocked = cfg.unlocked || spec.starterUnlocked
                val isSelected = state.selectedSpec.id == spec.id
                val stats = MotorcycleCatalog.computeEffectiveStats(spec, cfg)

                Surface(
                    color = if (isSelected) CarbonSurfaceElevated else CarbonSurface,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) RacingOrange else CarbonBorder,
                            shape = RoundedCornerShape(20.dp)
                        )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(NeonCyan.copy(alpha = 0.16f))
                                            .padding(horizontal = 7.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = spec.category.badge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NeonCyan
                                        )
                                    }
                                    if (spec.popularInCostaRica) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(GripGreen.copy(alpha = 0.18f))
                                                .padding(horizontal = 7.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "TOP CR",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = GripGreen
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${spec.displacementCc} cc",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = spec.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${spec.brand} • ${spec.engineType.label}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = RacingAmber
                                )
                            }

                            if (isUnlocked) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = if (isSelected) RacingOrange else GripGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (isSelected) "ACTIVA" else "EN GARAJE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) RacingOrange else GripGreen
                                    )
                                }
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = null,
                                        tint = RacingAmber,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "$${spec.priceCash}",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily
                                        ),
                                        color = RacingAmber
                                    )
                                }
                            }
                        }

                        // Mini Bike Canvas Preview
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(126.dp)
                                .padding(vertical = 6.dp)
                        ) {
                            BikeShowcaseCanvas(
                                spec = spec,
                                config = cfg,
                                isRevving = false,
                                previewWheelie = false,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Text(
                            text = spec.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Quick Specs Grid
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MiniSpecPill("Vel. Máx", "${stats.estimatedTopSpeedKmh} km/h", Modifier.weight(1f))
                            MiniSpecPill("Par", "${stats.maxTorqueNm.toInt()} Nm", Modifier.weight(1f))
                            MiniSpecPill("Peso", "${stats.massKg.toInt()} kg", Modifier.weight(1f))
                            MiniSpecPill("Tanque", "${spec.fuelCapacityLiters} L", Modifier.weight(1f))
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Action Buttons
                        if (isUnlocked) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        onSelectBike(spec.id)
                                        onOpenTuning(spec.id)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("tune_bike_${spec.id}")
                                ) {
                                    Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Taller")
                                }
                                Button(
                                    onClick = { onSelectBike(spec.id) },
                                    enabled = !isSelected && !isMutating,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = RacingOrange,
                                        contentColor = AsphaltBlack
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("select_bike_${spec.id}")
                                ) {
                                    Text(if (isSelected) "Seleccionada" else "Usar Moto")
                                }
                            }
                        } else {
                            val canAfford = state.profile.cash >= spec.priceCash
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onTestRide(spec.id) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(0.9f)
                                        .height(48.dp)
                                        .testTag("test_ride_${spec.id}")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.DirectionsBike, contentDescription = null, modifier = Modifier.size(18.dp), tint = NeonCyan)
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("Probar 3D", color = NeonCyan)
                                }
                                Button(
                                    onClick = { onPurchaseBike(spec) },
                                    enabled = !isMutating,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (canAfford) GripGreen else CarbonSurfaceElevated,
                                        contentColor = if (canAfford) AsphaltBlack else TextSecondary
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1.25f)
                                        .height(48.dp)
                                        .testTag("buy_bike_${spec.id}")
                                ) {
                                    Text(
                                        text = if (canAfford) {
                                            "Comprar $${spec.priceCash}"
                                        } else {
                                            "Faltan $${spec.priceCash - state.profile.cash}"
                                        },
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = { techSheetBike = spec },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("tech_sheet_${spec.id}")
                        ) {
                            Icon(Icons.Filled.Info, contentDescription = null, modifier = Modifier.size(16.dp), tint = NeonCyan)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ver Ficha Técnica OEM & Curva de Par", color = NeonCyan)
                        }
                    }
                }
            }
        }
    }

    techSheetBike?.let { bike ->
        TechSheetDialog(
            spec = bike,
            effectiveStats = MotorcycleCatalog.computeEffectiveStats(
                bike,
                state.garageByBikeId[bike.id] ?: MotorcycleCatalog.defaultConfigFor(bike)
            ),
            onDismiss = { techSheetBike = null }
        )
    }
}

@Composable
private fun MiniSpecPill(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(AsphaltBlack.copy(alpha = 0.55f))
            .padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
            color = TextPrimary
        )
    }
}
