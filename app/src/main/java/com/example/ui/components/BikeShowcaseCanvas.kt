package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.rememberTextMeasurer
import com.example.data.model.GarageBikeConfig
import com.example.data.model.MotorcycleSpec
import kotlinx.coroutines.delay

@Composable
fun BikeShowcaseCanvas(
    spec: MotorcycleSpec,
    config: GarageBikeConfig,
    isRevving: Boolean,
    previewWheelie: Boolean,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()

    val pitchDeg by animateFloatAsState(
        targetValue = if (previewWheelie) 46f else 0f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 220f),
        label = "previewPitch"
    )

    var wheelSpin by remember { mutableFloatStateOf(0f) }
    var flamePulse by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isRevving) {
        if (isRevving) {
            while (true) {
                wheelSpin += 0.35f
                flamePulse = if (flamePulse > 0.4f) 0.15f else 0.95f
                delay(35L)
            }
        } else {
            flamePulse = 0f
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val pxPerMeter = (minOf(w / 2.25f, h / 1.55f)).coerceIn(72f, 175f)
        val groundY = h * 0.80f
        val rearAxleX = w * 0.5f - (spec.wheelbaseM * pxPerMeter * 0.46f)
        val rearAxleY = groundY - spec.rearWheelRadiusM * pxPerMeter

        // Garage floor spotlight & shadow
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF00E5FF).copy(alpha = 0.14f), Color.Transparent),
                center = Offset(w * 0.5f, groundY + 4f),
                radius = w * 0.42f
            ),
            topLeft = Offset(w * 0.08f, groundY - 18f),
            size = Size(w * 0.84f, 44f)
        )
        drawLine(
            color = Color(0xFF2B3548),
            start = Offset(w * 0.05f, groundY),
            end = Offset(w * 0.95f, groundY),
            strokeWidth = 2f
        )

        drawDetailedMotorcycle(
            spec = spec,
            config = config,
            rearAxleScreen = Offset(rearAxleX, rearAxleY),
            pxPerMeter = pxPerMeter,
            pitchDeg = pitchDeg,
            wheelRotRad = wheelSpin,
            frontSuspComp = if (previewWheelie) 0.02f else 0.16f,
            rearSuspComp = if (previewWheelie || isRevving) 0.34f else 0.18f,
            leanInput = if (previewWheelie) -0.6f else 0f,
            backfireIntensity = flamePulse,
            textMeasurer = textMeasurer,
            drawRider = previewWheelie
        )
    }
}
