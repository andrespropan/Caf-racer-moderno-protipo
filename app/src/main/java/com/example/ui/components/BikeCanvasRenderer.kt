package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.data.model.BikeCategory
import com.example.data.model.EngineType
import com.example.data.model.ExhaustCatalog
import com.example.data.model.FinishType
import com.example.data.model.GarageBikeConfig
import com.example.data.model.HeadlightTint
import com.example.data.model.MotorcycleSpec
import com.example.data.model.RealExhaustSpec
import kotlin.math.cos
import kotlin.math.sin

fun parseHexColor(hex: String, fallback: Color = Color(0xFFFF5500)): Color {
    return try {
        if (hex == "NONE" || !hex.startsWith("#")) return fallback
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        fallback
    }
}

/**
 * Draws a detailed parametric motorcycle + rider pivoted around the rear axle at [rearAxleScreen].
 * 1 meter = [pxPerMeter] pixels.
 */
fun DrawScope.drawDetailedMotorcycle(
    spec: MotorcycleSpec,
    config: GarageBikeConfig,
    rearAxleScreen: Offset,
    pxPerMeter: Float,
    pitchDeg: Float,
    wheelRotRad: Float,
    frontSuspComp: Float,
    rearSuspComp: Float,
    leanInput: Float,
    backfireIntensity: Float,
    textMeasurer: TextMeasurer? = null,
    drawRider: Boolean = true
) {
    val primaryColor = parseHexColor(config.primaryColorHex, Color(0xFFFF5500))
    val accentColor = parseHexColor(config.accentColorHex, Color.White)
    val rimColor = parseHexColor(config.rimColorHex, Color(0xFFFFB300))
    val finish = FinishType.fromRaw(config.finishType)
    val realExhaust = ExhaustCatalog.find(config.exhaustBrandId)
    val headlightTint = HeadlightTint.fromRaw(config.headlightTint)
    val underglowColor = if (config.underglowHex != "NONE") {
        parseHexColor(config.underglowHex, Color.Transparent)
    } else null

    val wb = spec.wheelbaseM * pxPerMeter
    val rearR = spec.rearWheelRadiusM * pxPerMeter
    val frontR = spec.frontWheelRadiusM * pxPerMeter
    val fCompPx = frontSuspComp.coerceIn(0f, 1f) * (spec.frontTravelM * pxPerMeter * 0.65f)
    val rCompPx = rearSuspComp.coerceIn(0f, 1f) * (spec.rearTravelM * pxPerMeter * 0.65f)

    // Underglow pool on ground beneath rear axle & chassis
    if (underglowColor != null) {
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(underglowColor.copy(alpha = 0.55f), Color.Transparent),
                center = Offset(rearAxleScreen.x + wb * 0.45f, rearAxleScreen.y + rearR * 0.92f),
                radius = wb * 0.72f
            ),
            topLeft = Offset(rearAxleScreen.x - wb * 0.25f, rearAxleScreen.y + rearR * 0.68f),
            size = Size(wb * 1.4f, rearR * 0.48f)
        )
    }

    // Rotate chassis around rear axle (negative in screen coordinates since Y goes down)
    rotate(degrees = -pitchDeg, pivot = rearAxleScreen) {
        val rx = rearAxleScreen.x
        val ry = rearAxleScreen.y
        val fx = rx + wb
        val fy = ry + (rearR - frontR)

        // Subtle chassis-mounted underglow strip
        if (underglowColor != null) {
            drawLine(
                color = underglowColor.copy(alpha = 0.8f),
                start = Offset(rx + wb * 0.2f, ry - 6f),
                end = Offset(rx + wb * 0.72f, ry - 4f),
                strokeWidth = 6f,
                cap = StrokeCap.Round
            )
        }

        // Body coordinates relative to rear axle (adjusted by rear suspension compression)
        val hipY = ry - pxPerMeter * 0.44f + rCompPx * 0.6f
        val headCenter = Offset(rx + wb * 0.83f, fy - pxPerMeter * (if (spec.category == BikeCategory.DIRT_BIKE) 0.58f else 0.46f) + fCompPx)

        // 1. Rear & Front Wheels
        drawRealisticWheel(
            center = Offset(rx, ry),
            radius = rearR,
            rimColor = rimColor,
            rotRad = wheelRotRad,
            isSpoked = spec.category == BikeCategory.DIRT_BIKE,
            isFatTire = spec.category == BikeCategory.SUPERBIKE || spec.category == BikeCategory.STREET
        )
        drawRealisticWheel(
            center = Offset(fx, fy),
            radius = frontR,
            rimColor = rimColor,
            rotRad = wheelRotRad * (rearR / frontR),
            isSpoked = spec.category == BikeCategory.DIRT_BIKE,
            isFatTire = spec.category == BikeCategory.SUPERBIKE
        )

        // 2. Swingarm & Rear Shock
        val swingPivot = Offset(rx + wb * 0.36f, ry - pxPerMeter * 0.08f + rCompPx * 0.4f)
        if (spec.category == BikeCategory.SCOOTER) {
            // CVT belt housing swingarm
            drawLine(
                color = Color(0xFF334155),
                start = Offset(rx, ry),
                end = swingPivot,
                strokeWidth = pxPerMeter * 0.11f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF64748B),
                start = Offset(rx + 4f, ry),
                end = Offset(swingPivot.x - 4f, swingPivot.y),
                strokeWidth = pxPerMeter * 0.045f,
                cap = StrokeCap.Round
            )
        } else {
            // Aluminum/steel swingarm
            drawLine(
                color = Color(0xFF94A3B8),
                start = Offset(rx, ry),
                end = swingPivot,
                strokeWidth = pxPerMeter * 0.065f,
                cap = StrokeCap.Round
            )
            // Chain line
            drawLine(
                color = Color(0xFF475569),
                start = Offset(rx, ry - rearR * 0.38f),
                end = Offset(swingPivot.x, swingPivot.y - rearR * 0.25f),
                strokeWidth = 2.5f
            )
        }
        // Rear shock coil
        drawLine(
            color = if (spec.id.contains("sp") || spec.id.contains("r")) Color(0xFFFFB300) else Color(0xFFEF4444),
            start = Offset(rx + wb * 0.22f, ry - pxPerMeter * 0.06f),
            end = Offset(rx + wb * 0.28f, hipY + pxPerMeter * 0.08f),
            strokeWidth = pxPerMeter * 0.045f,
            cap = StrokeCap.Round
        )

        // 3. Engine Block & Header Pipes
        val engineCenter = Offset(rx + wb * 0.48f, ry - pxPerMeter * 0.14f + rCompPx * 0.35f)
        drawRoundRect(
            color = Color(0xFF27303F),
            topLeft = Offset(engineCenter.x - pxPerMeter * 0.15f, engineCenter.y - pxPerMeter * 0.12f),
            size = Size(pxPerMeter * 0.30f, pxPerMeter * 0.22f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        drawCircle(
            color = Color(0xFF475569),
            radius = pxPerMeter * 0.075f,
            center = Offset(engineCenter.x - pxPerMeter * 0.04f, engineCenter.y + pxPerMeter * 0.02f)
        )
        // Exhaust Header & Muffler
        drawExhaustSystem(
            spec = spec,
            exhaust = realExhaust,
            engineCenter = engineCenter,
            rearAxle = Offset(rx, ry),
            tailY = hipY,
            pxPerMeter = pxPerMeter,
            backfireIntensity = backfireIntensity
        )

        // 4. Front Forks & Triple Clamp
        val steeringNeck = Offset(rx + wb * 0.74f, fy - pxPerMeter * 0.56f + fCompPx)
        // Lower stanchion (sliding)
        drawLine(
            color = Color(0xFFE2E8F0),
            start = Offset(fx, fy),
            end = Offset(
                fx + (steeringNeck.x - fx) * 0.56f,
                fy + (steeringNeck.y - fy) * 0.56f
            ),
            strokeWidth = pxPerMeter * 0.045f,
            cap = StrokeCap.Round
        )
        // Upper USD fork tube (gold/black/silver)
        val forkTubeColor = when (spec.category) {
            BikeCategory.SUPERBIKE, BikeCategory.DIRT_BIKE -> Color(0xFFD97706)
            else -> Color(0xFF334155)
        }
        drawLine(
            color = forkTubeColor,
            start = Offset(
                fx + (steeringNeck.x - fx) * 0.42f,
                fy + (steeringNeck.y - fy) * 0.42f
            ),
            end = steeringNeck,
            strokeWidth = pxPerMeter * 0.062f,
            cap = StrokeCap.Round
        )

        // Front Brake Caliper
        drawCircle(
            color = Color(0xFFFF5500),
            radius = pxPerMeter * 0.04f,
            center = Offset(fx - frontR * 0.38f, fy + frontR * 0.25f)
        )

        // 5. Category-Specific Bodywork & Frame
        val bodyBrush = buildFinishBrush(primaryColor, finish, Offset(rx, hipY - pxPerMeter * 0.35f), Offset(fx, ry))
        when (spec.category) {
            BikeCategory.SCOOTER -> drawScooterBody(
                rx = rx, ry = ry, fx = fx, fy = fy,
                wb = wb, pxPerMeter = pxPerMeter,
                hipY = hipY, steeringNeck = steeringNeck,
                bodyBrush = bodyBrush, primaryColor = primaryColor,
                accentColor = accentColor, finish = finish,
                tailTidy = config.tailTidy
            )
            BikeCategory.DIRT_BIKE -> drawDirtBikeBody(
                rx = rx, ry = ry, fx = fx, fy = fy,
                wb = wb, pxPerMeter = pxPerMeter,
                hipY = hipY, steeringNeck = steeringNeck,
                bodyBrush = bodyBrush, primaryColor = primaryColor,
                accentColor = accentColor, finish = finish,
                tailTidy = config.tailTidy
            )
            BikeCategory.STREET, BikeCategory.COMMUTER -> drawStreetBody(
                rx = rx, ry = ry, fx = fx, fy = fy,
                wb = wb, pxPerMeter = pxPerMeter,
                hipY = hipY, steeringNeck = steeringNeck,
                bodyBrush = bodyBrush, primaryColor = primaryColor,
                accentColor = accentColor, finish = finish,
                tailTidy = config.tailTidy
            )
            BikeCategory.SUPERBIKE -> drawSuperbikeBody(
                rx = rx, ry = ry, fx = fx, fy = fy,
                wb = wb, pxPerMeter = pxPerMeter,
                hipY = hipY, steeringNeck = steeringNeck,
                bodyBrush = bodyBrush, primaryColor = primaryColor,
                accentColor = accentColor, finish = finish,
                tailTidy = config.tailTidy
            )
        }

        // 6. Custom Race Number Plate
        if (config.customNumber.isNotBlank() && textMeasurer != null) {
            val plateCenter = Offset(rx + wb * 0.26f, hipY - pxPerMeter * 0.04f)
            drawRoundRect(
                color = Color(0xFFF8FAFC).copy(alpha = 0.92f),
                topLeft = Offset(plateCenter.x - pxPerMeter * 0.11f, plateCenter.y - pxPerMeter * 0.075f),
                size = Size(pxPerMeter * 0.22f, pxPerMeter * 0.15f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            val measured = textMeasurer.measure(
                text = config.customNumber,
                style = TextStyle(
                    color = Color(0xFF0A0D12),
                    fontSize = (pxPerMeter * 0.105f).coerceIn(7f, 16f).sp,
                    fontWeight = FontWeight.ExtraBold
                )
            )
            drawText(
                textLayoutResult = measured,
                topLeft = Offset(
                    plateCenter.x - measured.size.width / 2f,
                    plateCenter.y - measured.size.height / 2f
                )
            )
        }

        // 7. Headlight + Volumetric Light Beam
        val beamPath = Path().apply {
            moveTo(headCenter.x, headCenter.y)
            lineTo(headCenter.x + pxPerMeter * 2.4f, headCenter.y - pxPerMeter * 0.45f)
            lineTo(headCenter.x + pxPerMeter * 2.4f, headCenter.y + pxPerMeter * 0.55f)
            close()
        }
        drawPath(
            path = beamPath,
            brush = Brush.horizontalGradient(
                colors = listOf(headlightTint.tintColor.copy(alpha = 0.36f), Color.Transparent),
                startX = headCenter.x,
                endX = headCenter.x + pxPerMeter * 2.4f
            )
        )
        drawCircle(
            color = headlightTint.tintColor,
            radius = pxPerMeter * 0.055f,
            center = headCenter
        )

        // 8. Articulated Rider
        if (drawRider) {
            drawArticulatedRider(
                spec = spec,
                rx = rx,
                wb = wb,
                hipY = hipY,
                steeringNeck = steeringNeck,
                pxPerMeter = pxPerMeter,
                leanInput = leanInput,
                accentColor = accentColor
            )
        }
    }
}

private fun DrawScope.drawRealisticWheel(
    center: Offset,
    radius: Float,
    rimColor: Color,
    rotRad: Float,
    isSpoked: Boolean,
    isFatTire: Boolean
) {
    val tireThick = radius * (if (isFatTire) 0.32f else 0.27f)
    val rimR = radius - tireThick * 0.72f

    // Tire outer rubber
    drawCircle(
        color = Color(0xFF11141B),
        radius = radius,
        center = center
    )
    // Tire sidewall highlight
    drawCircle(
        color = Color(0xFF232A38),
        radius = radius * 0.88f,
        center = center,
        style = Stroke(width = 2.5f)
    )
    // Rim outer ring
    drawCircle(
        color = rimColor,
        radius = rimR,
        center = center,
        style = Stroke(width = (radius * 0.14f).coerceAtLeast(3f))
    )
    // Inner dark hub area
    drawCircle(
        color = Color(0xFF0F131B),
        radius = rimR * 0.84f,
        center = center
    )
    // Spokes / Alloy arms
    val spokeCount = if (isSpoked) 10 else 5
    val spokeWidth = if (isSpoked) 1.8f else (radius * 0.09f).coerceAtLeast(2.5f)
    val spokeColor = if (isSpoked) Color(0xFFCBD5E1) else rimColor.copy(alpha = 0.9f)
    for (i in 0 until spokeCount) {
        val a = rotRad + (i * (2f * Math.PI.toFloat() / spokeCount))
        val end = Offset(center.x + cos(a) * rimR * 0.88f, center.y + sin(a) * rimR * 0.88f)
        drawLine(
            color = spokeColor,
            start = center,
            end = end,
            strokeWidth = spokeWidth,
            cap = StrokeCap.Round
        )
    }
    // Brake rotor
    drawCircle(
        color = Color(0xFF94A3B8).copy(alpha = 0.75f),
        radius = rimR * 0.56f,
        center = center,
        style = Stroke(width = 2.2f)
    )
    // Axle nut
    drawCircle(
        color = Color(0xFFE2E8F0),
        radius = (radius * 0.12f).coerceAtLeast(2.5f),
        center = center
    )
}

private fun DrawScope.drawExhaustSystem(
    spec: MotorcycleSpec,
    exhaust: RealExhaustSpec,
    engineCenter: Offset,
    rearAxle: Offset,
    tailY: Float,
    pxPerMeter: Float,
    backfireIntensity: Float
) {
    val headerStart = Offset(engineCenter.x + pxPerMeter * 0.12f, engineCenter.y + pxPerMeter * 0.02f)
    val midPipe = Offset(engineCenter.x - pxPerMeter * 0.14f, rearAxle.y + pxPerMeter * 0.05f)
    val headerColor = if (exhaust.id.contains("TI") || exhaust.id.contains("SC_PROJECT")) {
        Color(0xFF93C5FD)
    } else {
        Color(0xFF94A3B8)
    }
    drawLine(
        color = headerColor,
        start = headerStart,
        end = midPipe,
        strokeWidth = pxPerMeter * 0.042f,
        cap = StrokeCap.Round
    )

    if (spec.engineType == EngineType.TWO_STROKE || exhaust.twoStrokeOnly) {
        drawOval(
            color = Color(0xFFCBD5E1),
            topLeft = Offset(midPipe.x - pxPerMeter * 0.06f, midPipe.y - pxPerMeter * 0.09f),
            size = Size(pxPerMeter * 0.22f, pxPerMeter * 0.11f)
        )
    }

    val len = exhaust.canisterLengthFactor.coerceIn(0.50f, 1.05f)
    val isHighMount = spec.category == BikeCategory.DIRT_BIKE || exhaust.id == "FMF_FACTORY_41" || exhaust.id == "FMF_FATTY_2T"
    val mufflerEnd = if (isHighMount) {
        Offset(rearAxle.x - pxPerMeter * (0.04f + 0.14f * len), tailY + pxPerMeter * 0.03f)
    } else {
        Offset(rearAxle.x - pxPerMeter * (0.04f + 0.16f * (len - 0.5f)), rearAxle.y - pxPerMeter * (0.08f + 0.10f * len))
    }

    val bodyColor = parseHexColor(exhaust.canisterColorHex, Color(0xFF334155))
    val tipColor = parseHexColor(exhaust.tipColorHex, Color(0xFFE2E8F0))

    drawLine(
        color = bodyColor,
        start = midPipe,
        end = mufflerEnd,
        strokeWidth = pxPerMeter * (0.068f + 0.022f * len),
        cap = StrokeCap.Round
    )

    drawCircle(
        color = tipColor,
        radius = pxPerMeter * 0.042f,
        center = mufflerEnd
    )

    if (backfireIntensity > 0.05f) {
        val flameLen = pxPerMeter * (0.28f + 0.35f * backfireIntensity)
        val flamePath = Path().apply {
            moveTo(mufflerEnd.x, mufflerEnd.y - pxPerMeter * 0.04f)
            lineTo(mufflerEnd.x - flameLen, mufflerEnd.y + pxPerMeter * 0.02f)
            lineTo(mufflerEnd.x, mufflerEnd.y + pxPerMeter * 0.05f)
            close()
        }
        drawPath(
            path = flamePath,
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFFFEF08A), Color(0xFFFF5500), Color.Transparent),
                startX = mufflerEnd.x,
                endX = mufflerEnd.x - flameLen
            )
        )
    }
}

private fun buildFinishBrush(
    base: Color,
    finish: FinishType,
    topLeft: Offset,
    bottomRight: Offset
): Brush {
    return when (finish) {
        FinishType.GLOSS -> Brush.linearGradient(
            colors = listOf(base.copy(alpha = 1f), base, Color.White.copy(alpha = 0.25f).compositeOverSafe(base)),
            start = topLeft,
            end = bottomRight
        )
        FinishType.MATTE -> Brush.linearGradient(
            colors = listOf(base.copy(alpha = 0.88f), base.copy(alpha = 0.78f)),
            start = topLeft,
            end = bottomRight
        )
        FinishType.METALLIC -> Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.35f).compositeOverSafe(base),
                base,
                Color.Black.copy(alpha = 0.35f).compositeOverSafe(base)
            ),
            start = topLeft,
            end = bottomRight
        )
        FinishType.CARBON -> Brush.linearGradient(
            colors = listOf(Color(0xFF1F242D), base.copy(alpha = 0.65f), Color(0xFF111318)),
            start = topLeft,
            end = bottomRight
        )
    }
}

private fun Color.compositeOverSafe(dst: Color): Color {
    val a = this.alpha
    return Color(
        red = this.red * a + dst.red * (1f - a),
        green = this.green * a + dst.green * (1f - a),
        blue = this.blue * a + dst.blue * (1f - a),
        alpha = 1f
    )
}

private fun DrawScope.drawScooterBody(
    rx: Float, ry: Float, fx: Float, fy: Float,
    wb: Float, pxPerMeter: Float, hipY: Float, steeringNeck: Offset,
    bodyBrush: Brush, primaryColor: Color, accentColor: Color,
    finish: FinishType, tailTidy: Boolean
) {
    // Step-through floorboard
    val floorPath = Path().apply {
        moveTo(rx + wb * 0.25f, ry - pxPerMeter * 0.15f)
        lineTo(rx + wb * 0.68f, ry - pxPerMeter * 0.14f)
        lineTo(rx + wb * 0.74f, steeringNeck.y + pxPerMeter * 0.04f)
        lineTo(rx + wb * 0.85f, steeringNeck.y + pxPerMeter * 0.10f)
        lineTo(rx + wb * 0.78f, fy - pxPerMeter * 0.22f)
        lineTo(rx + wb * 0.30f, ry - pxPerMeter * 0.22f)
        close()
    }
    drawPath(floorPath, brush = bodyBrush)

    // Rear bulky scooter tail + seat
    val tailPath = Path().apply {
        moveTo(rx - pxPerMeter * 0.06f, hipY + pxPerMeter * 0.06f)
        lineTo(rx + wb * 0.45f, hipY - pxPerMeter * 0.02f)
        lineTo(rx + wb * 0.48f, ry - pxPerMeter * 0.20f)
        lineTo(rx + pxPerMeter * 0.06f, ry - pxPerMeter * 0.18f)
        close()
    }
    drawPath(tailPath, brush = bodyBrush)

    // Wide stepped scooter seat
    drawRoundRect(
        color = Color(0xFF141820),
        topLeft = Offset(rx + wb * 0.04f, hipY - pxPerMeter * 0.08f),
        size = Size(wb * 0.42f, pxPerMeter * 0.10f),
        cornerRadius = CornerRadius(12f, 12f)
    )

    // Accent racing stripe
    drawLine(
        color = accentColor,
        start = Offset(rx + wb * 0.06f, hipY + pxPerMeter * 0.05f),
        end = Offset(rx + wb * 0.40f, hipY + pxPerMeter * 0.02f),
        strokeWidth = pxPerMeter * 0.03f,
        cap = StrokeCap.Round
    )

    // Front fender
    drawArc(
        brush = bodyBrush,
        startAngle = 200f,
        sweepAngle = 115f,
        useCenter = false,
        topLeft = Offset(fx - pxPerMeter * 0.26f, fy - pxPerMeter * 0.26f),
        size = Size(pxPerMeter * 0.52f, pxPerMeter * 0.52f),
        style = Stroke(width = pxPerMeter * 0.05f, cap = StrokeCap.Round)
    )

    // Tail mudguard if not tail-tidy
    if (!tailTidy) {
        drawLine(
            color = Color(0xFF1E293B),
            start = Offset(rx - pxPerMeter * 0.04f, hipY + pxPerMeter * 0.04f),
            end = Offset(rx - pxPerMeter * 0.18f, ry - pxPerMeter * 0.06f),
            strokeWidth = pxPerMeter * 0.04f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawDirtBikeBody(
    rx: Float, ry: Float, fx: Float, fy: Float,
    wb: Float, pxPerMeter: Float, hipY: Float, steeringNeck: Offset,
    bodyBrush: Brush, primaryColor: Color, accentColor: Color,
    finish: FinishType, tailTidy: Boolean
) {
    // Perimeter frame
    drawLine(
        color = Color(0xFFCBD5E1),
        start = Offset(rx + wb * 0.36f, ry - pxPerMeter * 0.14f),
        end = steeringNeck,
        strokeWidth = pxPerMeter * 0.05f,
        cap = StrokeCap.Round
    )
    // Flat MX bench seat + high tail fender
    val seatPath = Path().apply {
        moveTo(rx - pxPerMeter * 0.14f, hipY - pxPerMeter * 0.07f)
        lineTo(rx + wb * 0.70f, steeringNeck.y - pxPerMeter * 0.02f)
        lineTo(rx + wb * 0.64f, steeringNeck.y + pxPerMeter * 0.12f)
        lineTo(rx + wb * 0.25f, hipY + pxPerMeter * 0.06f)
        close()
    }
    drawPath(seatPath, brush = bodyBrush)

    // MX Grip Seat cover
    drawLine(
        color = Color(0xFF18181B),
        start = Offset(rx + wb * 0.08f, hipY - pxPerMeter * 0.06f),
        end = Offset(rx + wb * 0.58f, steeringNeck.y + pxPerMeter * 0.01f),
        strokeWidth = pxPerMeter * 0.065f,
        cap = StrokeCap.Round
    )

    // High MX front beak fender
    drawLine(
        color = primaryColor,
        start = Offset(steeringNeck.x, steeringNeck.y + pxPerMeter * 0.12f),
        end = Offset(fx + pxPerMeter * 0.24f, steeringNeck.y + pxPerMeter * 0.15f),
        strokeWidth = pxPerMeter * 0.052f,
        cap = StrokeCap.Round
    )

    // Radiator shroud accent
    drawRoundRect(
        color = accentColor,
        topLeft = Offset(rx + wb * 0.54f, steeringNeck.y + pxPerMeter * 0.04f),
        size = Size(pxPerMeter * 0.18f, pxPerMeter * 0.14f),
        cornerRadius = CornerRadius(6f, 6f)
    )

    // High crossbar handlebars
    drawLine(
        color = Color(0xFF94A3B8),
        start = steeringNeck,
        end = Offset(steeringNeck.x - pxPerMeter * 0.07f, steeringNeck.y - pxPerMeter * 0.13f),
        strokeWidth = pxPerMeter * 0.036f,
        cap = StrokeCap.Round
    )

    if (!tailTidy) {
        drawLine(
            color = Color(0xFF1E293B),
            start = Offset(rx - pxPerMeter * 0.10f, hipY - pxPerMeter * 0.04f),
            end = Offset(rx - pxPerMeter * 0.22f, ry - pxPerMeter * 0.16f),
            strokeWidth = pxPerMeter * 0.032f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawStreetBody(
    rx: Float, ry: Float, fx: Float, fy: Float,
    wb: Float, pxPerMeter: Float, hipY: Float, steeringNeck: Offset,
    bodyBrush: Brush, primaryColor: Color, accentColor: Color,
    finish: FinishType, tailTidy: Boolean
) {
    // Exposed steel/trellis frame
    drawLine(
        color = Color(0xFF475569),
        start = Offset(rx + wb * 0.36f, ry - pxPerMeter * 0.14f),
        end = steeringNeck,
        strokeWidth = pxPerMeter * 0.045f,
        cap = StrokeCap.Round
    )
    // Sculpted street fuel tank
    val tankPath = Path().apply {
        moveTo(rx + wb * 0.42f, hipY + pxPerMeter * 0.01f)
        quadraticTo(
            rx + wb * 0.62f, steeringNeck.y - pxPerMeter * 0.14f,
            rx + wb * 0.74f, steeringNeck.y + pxPerMeter * 0.02f
        )
        lineTo(rx + wb * 0.66f, steeringNeck.y + pxPerMeter * 0.18f)
        lineTo(rx + wb * 0.40f, hipY + pxPerMeter * 0.10f)
        close()
    }
    drawPath(tankPath, brush = bodyBrush)

    // Tail cowl + grab bar ("alça" for grau!)
    val tailPath = Path().apply {
        moveTo(rx - pxPerMeter * 0.10f, hipY - pxPerMeter * 0.06f)
        lineTo(rx + wb * 0.36f, hipY + pxPerMeter * 0.01f)
        lineTo(rx + wb * 0.30f, hipY + pxPerMeter * 0.11f)
        lineTo(rx - pxPerMeter * 0.04f, hipY + pxPerMeter * 0.03f)
        close()
    }
    drawPath(tailPath, brush = bodyBrush)

    // Rear stunt grab bar
    drawLine(
        color = Color(0xFFE2E8F0),
        start = Offset(rx - pxPerMeter * 0.06f, hipY - pxPerMeter * 0.05f),
        end = Offset(rx - pxPerMeter * 0.17f, hipY - pxPerMeter * 0.09f),
        strokeWidth = pxPerMeter * 0.032f,
        cap = StrokeCap.Round
    )

    // Seat
    drawLine(
        color = Color(0xFF11141B),
        start = Offset(rx + wb * 0.04f, hipY - pxPerMeter * 0.04f),
        end = Offset(rx + wb * 0.44f, hipY + pxPerMeter * 0.02f),
        strokeWidth = pxPerMeter * 0.075f,
        cap = StrokeCap.Round
    )

    // Accent tank stripe
    drawLine(
        color = accentColor,
        start = Offset(rx + wb * 0.47f, steeringNeck.y + pxPerMeter * 0.06f),
        end = Offset(rx + wb * 0.68f, steeringNeck.y - pxPerMeter * 0.01f),
        strokeWidth = pxPerMeter * 0.028f,
        cap = StrokeCap.Round
    )

    // Handlebars
    drawLine(
        color = Color(0xFF94A3B8),
        start = steeringNeck,
        end = Offset(steeringNeck.x - pxPerMeter * 0.08f, steeringNeck.y - pxPerMeter * 0.09f),
        strokeWidth = pxPerMeter * 0.032f,
        cap = StrokeCap.Round
    )

    if (!tailTidy) {
        drawLine(
            color = Color(0xFF1E293B),
            start = Offset(rx - pxPerMeter * 0.05f, hipY + pxPerMeter * 0.02f),
            end = Offset(rx - pxPerMeter * 0.19f, ry - pxPerMeter * 0.12f),
            strokeWidth = pxPerMeter * 0.038f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawSuperbikeBody(
    rx: Float, ry: Float, fx: Float, fy: Float,
    wb: Float, pxPerMeter: Float, hipY: Float, steeringNeck: Offset,
    bodyBrush: Brush, primaryColor: Color, accentColor: Color,
    finish: FinishType, tailTidy: Boolean
) {
    // Full aerodynamic side fairing + nose cone
    val fairingPath = Path().apply {
        moveTo(rx + wb * 0.36f, ry - pxPerMeter * 0.05f)
        lineTo(rx + wb * 0.40f, hipY + pxPerMeter * 0.04f)
        quadraticTo(
            rx + wb * 0.62f, steeringNeck.y - pxPerMeter * 0.15f,
            rx + wb * 0.88f, steeringNeck.y + pxPerMeter * 0.04f
        )
        lineTo(rx + wb * 0.78f, fy - pxPerMeter * 0.12f)
        lineTo(rx + wb * 0.50f, ry - pxPerMeter * 0.02f)
        close()
    }
    drawPath(fairingPath, brush = bodyBrush)

    // Carbon/Dark belly pan
    drawLine(
        color = accentColor,
        start = Offset(rx + wb * 0.44f, ry - pxPerMeter * 0.06f),
        end = Offset(rx + wb * 0.76f, steeringNeck.y + pxPerMeter * 0.12f),
        strokeWidth = pxPerMeter * 0.038f,
        cap = StrokeCap.Round
    )

    // Tinted aerodynamic windscreen bubble
    val screenPath = Path().apply {
        moveTo(rx + wb * 0.74f, steeringNeck.y - pxPerMeter * 0.02f)
        quadraticTo(
            rx + wb * 0.82f, steeringNeck.y - pxPerMeter * 0.17f,
            rx + wb * 0.88f, steeringNeck.y + pxPerMeter * 0.04f
        )
        close()
    }
    drawPath(screenPath, color = Color(0xFF38BDF8).copy(alpha = 0.45f))

    // Sharp sport tail section
    val tailPath = Path().apply {
        moveTo(rx - pxPerMeter * 0.12f, hipY - pxPerMeter * 0.13f)
        lineTo(rx + wb * 0.36f, hipY + pxPerMeter * 0.02f)
        lineTo(rx + wb * 0.30f, hipY + pxPerMeter * 0.11f)
        lineTo(rx - pxPerMeter * 0.02f, hipY - pxPerMeter * 0.04f)
        close()
    }
    drawPath(tailPath, brush = bodyBrush)

    // Sport seat
    drawLine(
        color = Color(0xFF0F172A),
        start = Offset(rx + wb * 0.14f, hipY - pxPerMeter * 0.03f),
        end = Offset(rx + wb * 0.42f, hipY + pxPerMeter * 0.03f),
        strokeWidth = pxPerMeter * 0.06f,
        cap = StrokeCap.Round
    )

    if (!tailTidy) {
        drawLine(
            color = Color(0xFF1E293B),
            start = Offset(rx - pxPerMeter * 0.08f, hipY - pxPerMeter * 0.08f),
            end = Offset(rx - pxPerMeter * 0.21f, ry - pxPerMeter * 0.15f),
            strokeWidth = pxPerMeter * 0.03f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawArticulatedRider(
    spec: MotorcycleSpec,
    rx: Float,
    wb: Float,
    hipY: Float,
    steeringNeck: Offset,
    pxPerMeter: Float,
    leanInput: Float,
    accentColor: Color
) {
    val barGrip = when (spec.category) {
        BikeCategory.SUPERBIKE -> Offset(steeringNeck.x - pxPerMeter * 0.04f, steeringNeck.y + pxPerMeter * 0.02f)
        BikeCategory.DIRT_BIKE -> Offset(steeringNeck.x - pxPerMeter * 0.07f, steeringNeck.y - pxPerMeter * 0.13f)
        BikeCategory.SCOOTER -> Offset(steeringNeck.x - pxPerMeter * 0.06f, steeringNeck.y - pxPerMeter * 0.12f)
        BikeCategory.STREET, BikeCategory.COMMUTER -> Offset(steeringNeck.x - pxPerMeter * 0.08f, steeringNeck.y - pxPerMeter * 0.09f)
    }

    val hip = Offset(rx + wb * 0.25f, hipY - pxPerMeter * 0.06f)
    val footPeg = Offset(
        rx + wb * (if (spec.category == BikeCategory.SCOOTER) 0.48f else 0.34f),
        hipY + pxPerMeter * 0.26f
    )
    val knee = Offset(
        (hip.x + footPeg.x) * 0.5f + pxPerMeter * 0.15f,
        (hip.y + footPeg.y) * 0.5f - pxPerMeter * 0.04f
    )

    val baseTorsoLean = when (spec.category) {
        BikeCategory.SUPERBIKE -> 0.45f
        BikeCategory.SCOOTER -> 0.05f
        BikeCategory.DIRT_BIKE -> 0.18f
        BikeCategory.STREET, BikeCategory.COMMUTER -> 0.22f
    }
    val dynamicLean = (baseTorsoLean + leanInput * 0.32f).coerceIn(-0.28f, 0.72f)
    val torsoLen = pxPerMeter * 0.44f
    val shoulder = Offset(
        hip.x + sin(dynamicLean) * torsoLen,
        hip.y - cos(dynamicLean) * torsoLen
    )
    val elbow = Offset(
        (shoulder.x + barGrip.x) * 0.5f - pxPerMeter * 0.05f,
        (shoulder.y + barGrip.y) * 0.5f + pxPerMeter * 0.07f
    )
    val helmetCenter = Offset(
        shoulder.x + sin(dynamicLean * 0.7f) * pxPerMeter * 0.16f,
        shoulder.y - pxPerMeter * 0.16f
    )

    // Legs (Riding jeans/leather)
    drawLine(Color(0xFF1E293B), hip, knee, strokeWidth = pxPerMeter * 0.105f, cap = StrokeCap.Round)
    drawLine(Color(0xFF1E293B), knee, footPeg, strokeWidth = pxPerMeter * 0.085f, cap = StrokeCap.Round)
    // Boot
    drawLine(Color(0xFF0F172A), footPeg, Offset(footPeg.x + pxPerMeter * 0.10f, footPeg.y + pxPerMeter * 0.02f), strokeWidth = pxPerMeter * 0.065f, cap = StrokeCap.Round)

    // Jacket / Torso
    drawLine(Color(0xFF111827), hip, shoulder, strokeWidth = pxPerMeter * 0.135f, cap = StrokeCap.Round)
    drawLine(accentColor.copy(alpha = 0.85f), hip, shoulder, strokeWidth = pxPerMeter * 0.035f, cap = StrokeCap.Round)

    // Arm
    drawLine(Color(0xFF1F2937), shoulder, elbow, strokeWidth = pxPerMeter * 0.08f, cap = StrokeCap.Round)
    drawLine(Color(0xFF1F2937), elbow, barGrip, strokeWidth = pxPerMeter * 0.07f, cap = StrokeCap.Round)

    // Helmet
    val helmR = pxPerMeter * 0.125f
    drawCircle(color = Color(0xFFF1F5F9), radius = helmR, center = helmetCenter)
    // Visor
    drawArc(
        color = Color(0xFF0284C7),
        startAngle = -35f,
        sweepAngle = 70f,
        useCenter = true,
        topLeft = Offset(helmetCenter.x - helmR * 0.75f, helmetCenter.y - helmR * 0.75f),
        size = Size(helmR * 1.75f, helmR * 1.45f)
    )
    // MX Peak visor if Dirt Bike
    if (spec.category == BikeCategory.DIRT_BIKE) {
        drawLine(
            color = accentColor,
            start = Offset(helmetCenter.x, helmetCenter.y - helmR * 0.8f),
            end = Offset(helmetCenter.x + helmR * 1.45f, helmetCenter.y - helmR * 0.55f),
            strokeWidth = pxPerMeter * 0.032f,
            cap = StrokeCap.Round
        )
    }
}
