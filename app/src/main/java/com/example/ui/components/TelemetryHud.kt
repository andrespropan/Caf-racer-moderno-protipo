package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GameMode
import com.example.data.model.RoadSurface
import com.example.physics.RideTelemetry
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
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun TachometerCluster(
    telemetry: RideTelemetry,
    isCvt: Boolean,
    modifier: Modifier = Modifier
) {
    val rpmRatio = (telemetry.rpm / telemetry.redlineRpm.coerceAtLeast(1000f)).coerceIn(0f, 1.05f)
    val shiftLightOn = rpmRatio > 0.90f || telemetry.revLimiterActive
    val gaugeColor = when {
        telemetry.revLimiterActive || rpmRatio > 0.92f -> RedlineCrimson
        rpmRatio > 0.76f -> RacingAmber
        else -> NeonCyan
    }
    val fuelRatio = (telemetry.fuelLiters / telemetry.fuelCapacityLiters.coerceAtLeast(1f)).coerceIn(0f, 1f)
    val tempColor = when {
        telemetry.overheating -> RedlineCrimson
        telemetry.engineTempC > 100f -> RacingAmber
        else -> GripGreen
    }
    val minMechHealth = min(
        min(telemetry.oilHealthPct, telemetry.tireHealthPct),
        min(telemetry.chainHealthPct, telemetry.sparkPlugHealthPct)
    )

    Column(
        modifier = modifier
            .width(156.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(CarbonSurface.copy(alpha = 0.88f))
            .border(
                width = 1.5.dp,
                color = if (telemetry.revLimiterActive) RedlineCrimson else CarbonBorder,
                shape = RoundedCornerShape(20.dp)
            )
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Shift light + Warning indicators row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (shiftLightOn) RedlineCrimson else Color(0xFF334155))
                )
                Text(
                    text = if (shiftLightOn) "SHIFT" else "RPM",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = if (shiftLightOn) RedlineCrimson else TextSecondary
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Thermostat,
                    contentDescription = "Temperatura motor",
                    tint = tempColor,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "${telemetry.engineTempC.roundToInt()}°C",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp
                    ),
                    color = tempColor
                )
                if (minMechHealth < 25f) {
                    Icon(
                        imageVector = Icons.Filled.Build,
                        contentDescription = "Alerta mantenimiento",
                        tint = RacingAmber,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }

        // Functional Dial + Needle + Speed
        Box(
            modifier = Modifier.size(122.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeW = 9.dp.toPx()
                val pad = strokeW * 0.6f
                val arcSize = Size(size.width - pad * 2f, size.height - pad * 2f)
                val topLeft = Offset(pad, pad)
                val sweepTotal = 240f

                // Track arc
                drawArc(
                    color = Color(0xFF1E293B),
                    startAngle = 150f,
                    sweepAngle = sweepTotal,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )
                // Redline sector
                drawArc(
                    color = RedlineCrimson.copy(alpha = 0.42f),
                    startAngle = 150f + sweepTotal * 0.84f,
                    sweepAngle = sweepTotal * 0.16f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )
                // Active RPM arc
                drawArc(
                    color = gaugeColor,
                    startAngle = 150f,
                    sweepAngle = sweepTotal * rpmRatio.coerceIn(0f, 1f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )

                // Analog needle tip marker
                val angleDeg = 150f + sweepTotal * rpmRatio.coerceIn(0f, 1f)
                val angleRad = Math.toRadians(angleDeg.toDouble())
                val center = Offset(size.width / 2f, size.height / 2f)
                val rOuter = (size.minDimension / 2f) - pad
                val rInner = rOuter - 12.dp.toPx()
                drawLine(
                    color = Color.White,
                    start = Offset(
                        center.x + (cos(angleRad) * rInner).toFloat(),
                        center.y + (sin(angleRad) * rInner).toFloat()
                    ),
                    end = Offset(
                        center.x + (cos(angleRad) * rOuter).toFloat(),
                        center.y + (sin(angleRad) * rOuter).toFloat()
                    ),
                    strokeWidth = 2.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${telemetry.speedKmh.roundToInt()}",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = TextPrimary
                )
                Text(
                    text = "KM/H",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (telemetry.revLimiterActive) RedlineCrimson else RacingOrange)
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = if (isCvt) "CVT" else "M${telemetry.gear}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = AsphaltBlack
                        )
                    }
                    Text(
                        text = "${String.format("%.1f", telemetry.rpm / 1000f)}k",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp
                        ),
                        color = gaugeColor
                    )
                }
            }
        }

        // Fuel Bar inside cluster
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            val fuelColor = when {
                telemetry.outOfFuel -> RedlineCrimson
                telemetry.lowFuel -> RacingAmber
                else -> GripGreen
            }
            Icon(
                imageVector = Icons.Filled.LocalGasStation,
                contentDescription = "Combustible",
                tint = fuelColor,
                modifier = Modifier.size(14.dp)
            )
            LinearProgressIndicator(
                progress = { fuelRatio },
                color = fuelColor,
                trackColor = CarbonSurfaceElevated,
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )
            Text(
                text = "${String.format("%.1f", telemetry.fuelLiters)}L",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.sp
                ),
                color = fuelColor
            )
        }
    }
}

@Composable
fun WheelieInclinometerBadge(
    pitchDeg: Float,
    wheelieMeters: Float,
    modifier: Modifier = Modifier
) {
    val clampedAngle = pitchDeg.coerceIn(-60f, 100f)
    val angleColor = when {
        clampedAngle >= 81f -> RedlineCrimson
        clampedAngle in 52f..80.9f -> GripGreen
        clampedAngle > 14f -> RacingAmber
        clampedAngle < -10f -> NeonCyan
        else -> TextSecondary
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(CarbonSurface.copy(alpha = 0.86f))
            .border(1.dp, CarbonBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Canvas(modifier = Modifier.size(32.dp)) {
            val pivot = Offset(size.width * 0.25f, size.height * 0.82f)
            drawLine(
                color = Color(0xFF475569),
                start = Offset(4f, pivot.y),
                end = Offset(size.width - 2f, pivot.y),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawArc(
                color = GripGreen.copy(alpha = 0.55f),
                startAngle = -80f,
                sweepAngle = 28f,
                useCenter = false,
                topLeft = Offset(pivot.x - 18.dp.toPx(), pivot.y - 18.dp.toPx()),
                size = Size(36.dp.toPx(), 36.dp.toPx()),
                style = Stroke(width = 3.dp.toPx())
            )
            val rad = Math.toRadians(clampedAngle.toDouble())
            val len = 20.dp.toPx()
            drawLine(
                color = angleColor,
                start = pivot,
                end = Offset(
                    pivot.x + (cos(rad) * len).toFloat(),
                    pivot.y - (sin(rad) * len).toFloat()
                ),
                strokeWidth = 3.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        Column {
            Text(
                text = "${clampedAngle.roundToInt()}° ÁNGULO",
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                color = angleColor
            )
            Text(
                text = "${wheelieMeters.roundToInt()} m grau actual",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun SurfaceAndGripPill(
    telemetry: RideTelemetry,
    modifier: Modifier = Modifier
) {
    val surfaceColor = when (telemetry.currentSurface) {
        RoadSurface.ASPHALT_DRY -> NeonCyan
        RoadSurface.ASPHALT_WET -> Color(0xFF38BDF8)
        RoadSurface.CONCRETE_STUNT -> GripGreen
        RoadSurface.DIRT_GRAVEL -> RacingAmber
        RoadSurface.GRASS_SHOULDER -> RacingOrange
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CarbonSurface.copy(alpha = 0.84f))
            .border(1.dp, CarbonBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = telemetry.currentSurface.label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = surfaceColor
            )
            Text(
                text = "Grip ${(telemetry.effectiveGrip * 100f).roundToInt()}%",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                color = TextPrimary
            )
        }
        Text(
            text = "Carga D:${telemetry.frontLoadPct}% T:${telemetry.rearLoadPct}% • Incl:${abs(telemetry.rollDeg).roundToInt()}° • ${String.format("%.2f", telemetry.sessionDistanceKm)} km",
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp
            ),
            color = TextSecondary
        )
    }
}

@Composable
fun ModeTelemetryBadge(
    telemetry: RideTelemetry,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CarbonSurface.copy(alpha = 0.85f))
            .border(1.dp, CarbonBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = telemetry.gameMode.label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
            color = RacingOrange
        )
        when (telemetry.gameMode) {
            GameMode.DRAG_ACCEL -> {
                val z100 = if (telemetry.zeroToHundredSec > 0f) String.format("%.2fs", telemetry.zeroToHundredSec) else "--"
                val qm = if (telemetry.quarterMileSec > 0f) String.format("%.2fs", telemetry.quarterMileSec) else "--"
                Text(
                    text = "t=${String.format("%.2f", telemetry.elapsedRunSec)}s • 0-100: $z100 • 400m: $qm",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp),
                    color = GripGreen
                )
            }
            GameMode.TIME_TRIAL -> {
                Text(
                    text = "Meta: ${telemetry.timeTrialRemainingDistM.roundToInt()}m • ${String.format("%.1f", telemetry.elapsedRunSec)}s",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp),
                    color = NeonCyan
                )
            }
            else -> {
                if (telemetry.nearMissCount > 0 || telemetry.gameMode == GameMode.ENDLESS_TRAFFIC || telemetry.gameMode == GameMode.TWO_WAY_CHALLENGE) {
                    Text(
                        text = "Rosones: ${telemetry.nearMissCount}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp),
                        color = RacingAmber
                    )
                }
            }
        }
    }
}
