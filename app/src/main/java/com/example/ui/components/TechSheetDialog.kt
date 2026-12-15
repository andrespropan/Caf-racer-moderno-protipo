package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.EffectiveBikeStats
import com.example.data.model.MotorcycleSpec
import com.example.data.model.MotorcycleTechSpecs
import com.example.data.model.MotorcycleResearchIndex
import com.example.data.model.SpecSourceStatus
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

@Composable
fun TechSheetDialog(
    spec: MotorcycleSpec,
    effectiveStats: EffectiveBikeStats? = null,
    onDismiss: () -> Unit
) {
    val sheet = MotorcycleTechSpecs.forSpec(spec)
    val uriHandler = LocalUriHandler.current
    val technicalUrl = sheet.technicalReferenceUrl ?: MotorcycleResearchIndex.technicalSearch(spec)
    val visualUrl = sheet.visualReferenceUrl ?: MotorcycleResearchIndex.imageSearch(spec)
    val soundUrl = sheet.soundReferenceUrl ?: MotorcycleResearchIndex.soundSearch(spec)
    val isVerified = sheet.sourceStatus == SpecSourceStatus.VERIFIED_OEM
    val statusColor = if (isVerified) GripGreen else RacingAmber

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonSurface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "${spec.name}${sheet.modelYear?.let { " ($it)" } ?: ""}",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(statusColor.copy(alpha = 0.16f))
                        .border(1.dp, statusColor.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = sheet.sourceStatus.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = statusColor
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "CURVA DE PAR NORMALIZADA PROVISIONAL (NO ES UNA CURVA DE DINAMÓMETRO)",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonCyan
                )
                TorqueCurveChart(
                    curve = sheet.torqueCurve,
                    redlineRpm = (effectiveStats?.redlineRpm ?: spec.redlineRpm).toInt(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp)
                )

                TechSectionLabel("MOTOR Y DISTRIBUCIÓN")
                TechSpecRow("Arquitectura", sheet.engineLayout)
                TechSpecRow("Cilindrada", "${spec.displacementCc} cc")
                TechSpecRow(
                    "Diámetro x Carrera",
                    if (sheet.boreMm != null && sheet.strokeMm != null) {
                        "${sheet.boreMm} x ${sheet.strokeMm} mm"
                    } else {
                        "No documentado / por confirmar"
                    }
                )
                TechSpecRow("Compresión", sheet.compressionRatio)
                TechSpecRow("Distribución", sheet.valvetrain)
                TechSpecRow("Refrigeración", sheet.cooling)
                TechSpecRow(
                    when (sheet.sourceStatus) { SpecSourceStatus.OEM_PARTIAL -> "Potencia publicada"; SpecSourceStatus.VERIFIED_INDEPENDENT_PARTIAL -> "Potencia (fuente independiente)"; SpecSourceStatus.VERIFIED_OEM -> "Potencia OEM"; else -> "Potencia no verificada" },
                    sheet.maxPowerHp?.let { hp ->
                        "${hp} HP${sheet.maxPowerRpm?.let { " @ $it RPM" } ?: " (régimen no publicado)"}"
                    } ?: "No documentada / por confirmar"
                )
                TechSpecRow(
                    "Par usado por la física",
                    "${spec.maxTorqueNm} Nm (base de simulación; no dato OEM verificado)"
                )
                TechSpecRow("Par máximo publicado", sheet.oemMaxTorqueNm?.let { "$it Nm${sheet.maxTorqueRpm?.let { rpm -> " @ $rpm RPM" } ?: ""}" } ?: "No documentado / por confirmar")
                TechSpecRow("Alimentación", sheet.fuelSystemLabel ?: "Por confirmar")
                TechSpecRow("Ralentí / Corte (juego)", "${spec.idleRpm.toInt()} / ${spec.redlineRpm.toInt()} RPM")

                val hasIndividualSource = sheet.sourceStatus == SpecSourceStatus.VERIFIED_OEM ||
                    sheet.sourceStatus == SpecSourceStatus.OEM_PARTIAL ||
                    sheet.sourceStatus == SpecSourceStatus.OEM_MARKET_VARIANT_CONFLICT ||
                    sheet.sourceStatus == SpecSourceStatus.VERIFIED_INDEPENDENT_PARTIAL
                TechSectionLabel("CHASIS, GEOMETRÍA Y FRENOS")
                TechSpecRow(
                    "Peso (parámetro de simulación; pendiente de fuente)",
                    "${spec.dryMassKg} kg"
                )
                TechSpecRow(
                    "Batalla (parámetro de simulación; pendiente de fuente)",
                    "${(spec.wheelbaseM * 1000).toInt()} mm"
                )
                TechSpecRow(
                    "Ángulo / Avance",
                    if (sheet.rakeDeg != null && sheet.trailMm != null) "${sheet.rakeDeg}° / ${sheet.trailMm.toInt()} mm"
                    else "Por confirmar para esta variante"
                )
                TechSpecRow("Neumáticos", "${sheet.frontTireSize} | ${sheet.rearTireSize}")
                TechSpecRow("Suspensión Del.", sheet.frontSuspension)
                TechSpecRow("Suspensión Tras.", sheet.rearSuspension)
                TechSpecRow("Frenos", sheet.brakeSystem)
                TechSpecRow(
                    "Altura Asiento / Largo",
                    "${sheet.seatHeightMm?.let { "$it mm" } ?: "s/d"} / ${sheet.lengthMm?.let { "$it mm" } ?: "s/d"}"
                )
                TechSpecRow("Tanque (parámetro de simulación; pendiente de fuente)", "${spec.fuelCapacityLiters} L")
                TechSpecRow(
                    "Transmisión",
                    sheet.transmissionLabel ?: if (spec.isCvt) "CVT Variador (parámetro del juego)"
                    else "${sheet.oemGearCount ?: spec.gearRatios.size} marchas${if (sheet.oemGearCount == null) " (conteo del catálogo; por verificar)" else " (fuente consultada)"}"
                )

                TechSectionLabel("REFERENCIAS POR MOTOCICLETA")
                ReferenceLinkRow("Ficha técnica / fuentes", technicalUrl) { uriHandler.openUri(technicalUrl) }
                ReferenceLinkRow("Fotos y diseño original", visualUrl) { uriHandler.openUri(visualUrl) }
                ReferenceLinkRow("Vídeos de sonido del motor", soundUrl) { uriHandler.openUri(soundUrl) }
                sheet.researchNote?.let { note ->
                    Text(note, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }

                if (effectiveStats != null) {
                    TechSectionLabel("PREPARACIÓN ACTUAL EN GARAJE")
                    TechSpecRow("Potencia Estimada", "${effectiveStats.peakPowerHp} HP / ${effectiveStats.maxTorqueNm.toInt()} Nm")
                    TechSpecRow("Levas / Alimentación", "${effectiveStats.camProfile.label} • ${effectiveStats.fuelSystem.label}")
                    TechSpecRow("Compresión / Embrague", "Fase ${effectiveStats.compressionStage}/3 • ${effectiveStats.clutchPack.label}")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = RacingOrange, contentColor = AsphaltBlack),
                modifier = Modifier.height(48.dp).testTag("close_tech_sheet_button")
            ) {
                Text("CERRAR", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun TorqueCurveChart(
    curve: List<Pair<Float, Float>>,
    redlineRpm: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(AsphaltBlack)
            .border(1.dp, CarbonBorder, RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            if (curve.size < 2) return@Canvas
            val w = size.width
            val h = size.height
            // Horizontal grid lines
            for (i in 1..3) {
                val y = h * (i / 4f)
                drawLine(
                    color = CarbonBorder.copy(alpha = 0.45f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.dp.toPx()
                )
            }
            val path = Path()
            curve.forEachIndexed { index, (xNorm, yNorm) ->
                val px = (xNorm / 1.05f).coerceIn(0f, 1f) * w
                val py = h - (yNorm.coerceIn(0.2f, 1.05f) - 0.2f) / 0.85f * (h * 0.86f) - h * 0.06f
                if (index == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            drawPath(
                path = path,
                color = RacingOrange,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
            curve.forEach { (xNorm, yNorm) ->
                val px = (xNorm / 1.05f).coerceIn(0f, 1f) * w
                val py = h - (yNorm.coerceIn(0.2f, 1.05f) - 0.2f) / 0.85f * (h * 0.86f) - h * 0.06f
                drawCircle(color = NeonCyan, radius = 3.2.dp.toPx(), center = Offset(px, py))
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Ralentí", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Text("Zona Media", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Text("$redlineRpm RPM", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = RacingAmber)
        }
    }
}

@Composable
private fun ReferenceLinkRow(label: String, url: String, onClick: () -> Unit) {
    Text(
        text = "↗ $label",
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .background(CarbonSurfaceElevated)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
        color = NeonCyan
    )
}

@Composable
private fun TechSectionLabel(text: String) {
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = RacingOrange
    )
}

@Composable
private fun TechSpecRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(CarbonSurfaceElevated)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            modifier = Modifier.weight(0.42f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
            color = TextPrimary,
            modifier = Modifier.weight(0.58f)
        )
    }
}
