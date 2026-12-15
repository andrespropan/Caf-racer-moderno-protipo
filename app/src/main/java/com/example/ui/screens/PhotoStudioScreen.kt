package com.example.ui.screens

import android.opengl.GLSurfaceView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FilterVintage
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.GarageBikeConfig
import com.example.data.model.MotorcycleCatalog
import com.example.data.model.MotorcycleSpec
import com.example.render3d.Moto3DWorldRenderer
import com.example.render3d.StudioColorFilter
import com.example.render3d.StudioLightingPreset
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.GripGreen
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.RacingAmber
import com.example.ui.theme.RacingOrange
import com.example.ui.theme.TextSecondary
import com.example.ui.util.PhotoCaptureHelper

@Composable
fun PhotoStudioScreen(
    spec: MotorcycleSpec,
    config: GarageBikeConfig,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    var orbitYaw by remember { mutableFloatStateOf(38f) }
    var orbitPitch by remember { mutableFloatStateOf(16f) }
    var zoom by remember { mutableFloatStateOf(3.1f) }
    var selectedLighting by remember { mutableStateOf(StudioLightingPreset.STUDIO) }
    var selectedFilter by remember { mutableStateOf(StudioColorFilter.NORMAL) }
    var captureStatus by remember { mutableStateOf<String?>(null) }
    var isCapturing by remember { mutableStateOf(false) }

    val studioTrack = remember { MotorcycleCatalog.tracks.first() }
    val renderer = remember(spec.id, config) {
        Moto3DWorldRenderer(
            spec = spec,
            config = config,
            track = studioTrack,
            isPhotoStudioMode = true
        )
    }
    renderer.studioOrbitYawDeg = orbitYaw
    renderer.studioOrbitPitchDeg = orbitPitch
    renderer.studioZoom = zoom
    renderer.studioLighting = selectedLighting
    renderer.studioFilter = selectedFilter

    var glViewRef by remember { mutableStateOf<GLSurfaceView?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090C12))
    ) {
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
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        orbitYaw = (orbitYaw + dragAmount.x * 0.42f) % 360f
                        orbitPitch = (orbitPitch + dragAmount.y * 0.25f).coerceIn(5f, 62f)
                    }
                }
        )

        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .systemBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .background(CarbonSurface.copy(alpha = 0.85f), RoundedCornerShape(12.dp))
                        .testTag("photo_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "ESTUDIO FOTO 3D",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    Text(
                        text = "${spec.name} • Arrastra para girar 360°",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonCyan
                    )
                }
            }

            Button(
                onClick = {
                    val view = glViewRef ?: return@Button
                    isCapturing = true
                    PhotoCaptureHelper.captureAndSave(context, view, spec.id) { res ->
                        isCapturing = false
                        captureStatus = res.fold(
                            onSuccess = { it },
                            onFailure = { "Error: ${it.localizedMessage}" }
                        )
                    }
                },
                enabled = !isCapturing,
                colors = ButtonDefaults.buttonColors(containerColor = RacingOrange),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("photo_capture_button")
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isCapturing) "Guardando..." else "Capturar", fontWeight = FontWeight.Bold)
            }
        }

        // Capture feedback pill
        if (captureStatus != null) {
            Surface(
                color = GripGreen.copy(alpha = 0.92f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 86.dp, start = 20.dp, end = 20.dp)
            ) {
                Text(
                    text = captureStatus.orEmpty(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF042214),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }

        // Bottom Studio Controls Panel
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .systemBarsPadding()
                .padding(14.dp)
                .background(CarbonSurface.copy(alpha = 0.88f), RoundedCornerShape(18.dp))
                .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Zoom",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    modifier = Modifier.width(48.dp)
                )
                Slider(
                    value = zoom,
                    onValueChange = { zoom = it },
                    valueRange = 1.9f..5.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = RacingOrange,
                        activeTrackColor = RacingOrange
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("photo_zoom_slider")
                )
                Text(
                    text = String.format("%.1fm", zoom),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.WbSunny, contentDescription = null, tint = RacingAmber, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Iluminación", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 8.dp)
            ) {
                items(StudioLightingPreset.entries) { preset ->
                    FilterChip(
                        selected = selectedLighting == preset,
                        onClick = { selectedLighting = preset },
                        label = { Text(preset.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RacingAmber.copy(alpha = 0.25f),
                            selectedLabelColor = RacingAmber
                        ),
                        modifier = Modifier.height(48.dp)
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.FilterVintage, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Filtro Visual", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 8.dp)
            ) {
                items(StudioColorFilter.entries) { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonCyan.copy(alpha = 0.25f),
                            selectedLabelColor = NeonCyan
                        ),
                        modifier = Modifier.height(48.dp)
                    )
                }
            }
        }
    }
}
