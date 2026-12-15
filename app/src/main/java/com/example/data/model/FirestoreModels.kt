package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class RiderProfile(
    val userId: String = "",
    val riderName: String = "Piloto Grau",
    val cash: Long = 4500L,
    val reputation: Long = 0L,
    val selectedBikeId: String = "cg_160_titan",
    val bestWheelieMeters: Double = 0.0,
    val bestComboScore: Long = 0L,
    val topSpeedKmh: Double = 0.0,
    val totalDistanceKm: Double = 0.0,
    val bestZeroToHundredSec: Double = 0.0,
    val bestQuarterMileSec: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "riderName" to riderName,
        "cash" to cash,
        "reputation" to reputation,
        "selectedBikeId" to selectedBikeId,
        "bestWheelieMeters" to bestWheelieMeters,
        "bestComboScore" to bestComboScore,
        "topSpeedKmh" to topSpeedKmh,
        "totalDistanceKm" to totalDistanceKm,
        "bestZeroToHundredSec" to bestZeroToHundredSec,
        "bestQuarterMileSec" to bestQuarterMileSec,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class GarageBikeConfig(
    @DocumentId val id: String = "",
    val bikeId: String = "",
    val unlocked: Boolean = false,
    // Mechanical Tuning Stages (1..5)
    val engineLevel: Long = 1L,       // Pistón / Cilindro / Big Bore
    val exhaustLevel: Long = 1L,      // Culata y Válvulas
    val ecuLevel: Long = 1L,          // Filtro de Aire + Encendido / ECU
    val suspensionLevel: Long = 1L,   // Suspensión Hidráulica / Horquilla
    val brakesLevel: Long = 1L,       // Frenos / Bomba Radial
    val sprocketLevel: Long = 1L,     // Ajuste Fino Transmisión
    val compressionStage: Long = 1L,  // Relación de Compresión (1..3)
    // Real Mechanical Assemblies
    val exhaustBrandId: String = "STOCK",
    val tireCompound: String = TireCompound.COMMUTER.name,
    val sprocketSetup: String = SprocketRatio.STANDARD.name,
    val camProfileId: String = CamProfile.STOCK.name,
    val fuelSystemId: String = FuelSystemType.STOCK.name,
    val clutchPackId: String = ClutchPackType.STOCK.name,
    // Fuel & Engine Maintenance System
    val fuelLiters: Double = 12.0,
    val oilHealthPct: Long = 100L,
    val tireHealthPct: Long = 100L,
    val chainHealthPct: Long = 100L,
    val sparkPlugHealthPct: Long = 100L,
    val odometerKm: Double = 0.0,
    // Visual Livery & Modular 3D Body Parts
    val primaryColorHex: String = "#FF5500",
    val accentColorHex: String = "#F8FAFC",
    val rimColorHex: String = "#FFB300",
    val finishType: String = FinishType.GLOSS.name,
    val underglowHex: String = "NONE",
    val tailTidy: Boolean = false,
    val headlightTint: String = HeadlightTint.CLEAR.name,
    val customNumber: String = "01",
    val tankStyle: String = TankStyle.STOCK.name,
    val seatStyle: String = SeatStyle.STOCK.name,
    val fairingStyle: String = FairingStyle.STOCK.name,
    val fenderStyle: String = FenderStyle.STOCK.name,
    val handlebarStyle: String = HandlebarStyle.STOCK.name,
    val headlightStyle: String = HeadlightStyle.STOCK.name,
    val mirrorStyle: String = MirrorStyle.STOCK.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "bikeId" to bikeId,
        "unlocked" to unlocked,
        "engineLevel" to engineLevel.coerceIn(1L, 5L),
        "exhaustLevel" to exhaustLevel.coerceIn(1L, 5L),
        "ecuLevel" to ecuLevel.coerceIn(1L, 5L),
        "suspensionLevel" to suspensionLevel.coerceIn(1L, 5L),
        "brakesLevel" to brakesLevel.coerceIn(1L, 5L),
        "sprocketLevel" to sprocketLevel.coerceIn(1L, 5L),
        "compressionStage" to compressionStage.coerceIn(1L, 3L),
        "exhaustBrandId" to exhaustBrandId,
        "tireCompound" to tireCompound,
        "sprocketSetup" to sprocketSetup,
        "camProfileId" to camProfileId,
        "fuelSystemId" to fuelSystemId,
        "clutchPackId" to clutchPackId,
        "fuelLiters" to fuelLiters.coerceIn(0.0, 40.0),
        "oilHealthPct" to oilHealthPct.coerceIn(0L, 100L),
        "tireHealthPct" to tireHealthPct.coerceIn(0L, 100L),
        "chainHealthPct" to chainHealthPct.coerceIn(0L, 100L),
        "sparkPlugHealthPct" to sparkPlugHealthPct.coerceIn(0L, 100L),
        "odometerKm" to odometerKm.coerceAtLeast(0.0),
        "primaryColorHex" to primaryColorHex,
        "accentColorHex" to accentColorHex,
        "rimColorHex" to rimColorHex,
        "finishType" to finishType,
        "underglowHex" to underglowHex,
        "tailTidy" to tailTidy,
        "headlightTint" to headlightTint,
        "customNumber" to customNumber.take(3),
        "tankStyle" to tankStyle,
        "seatStyle" to seatStyle,
        "fairingStyle" to fairingStyle,
        "fenderStyle" to fenderStyle,
        "handlebarStyle" to handlebarStyle,
        "headlightStyle" to headlightStyle,
        "mirrorStyle" to mirrorStyle,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class StuntRunRecord(
    @DocumentId val id: String = "",
    val bikeId: String = "",
    val bikeName: String = "",
    val trackId: String = "",
    val gameMode: String = GameMode.FREE_RIDE.name,
    val score: Long = 0L,
    val maxWheelieMeters: Double = 0.0,
    val maxAngleDeg: Double = 0.0,
    val topSpeedKmh: Double = 0.0,
    val zeroToHundredSec: Double = 0.0,
    val cashEarned: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "bikeId" to bikeId,
        "bikeName" to bikeName.take(64),
        "trackId" to trackId.take(40),
        "gameMode" to gameMode.take(32),
        "score" to score.coerceAtLeast(0L),
        "maxWheelieMeters" to maxWheelieMeters.coerceAtLeast(0.0),
        "maxAngleDeg" to maxAngleDeg.coerceIn(0.0, 120.0),
        "topSpeedKmh" to topSpeedKmh.coerceAtLeast(0.0),
        "zeroToHundredSec" to zeroToHundredSec.coerceIn(0.0, 120.0),
        "cashEarned" to cashEarned.coerceIn(0L, 1000000L),
        "createdAt" to FieldValue.serverTimestamp()
    )
}
