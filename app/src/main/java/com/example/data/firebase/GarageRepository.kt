package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.CamProfile
import com.example.data.model.ClutchPackType
import com.example.data.model.ExhaustCatalog
import com.example.data.model.FuelSystemType
import com.example.data.model.GarageBikeConfig
import com.example.data.model.MotorcycleCatalog
import com.example.data.model.RiderProfile
import com.example.data.model.SprocketRatio
import com.example.data.model.StuntRunRecord
import com.example.data.model.TireCompound
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

enum class MaintenanceServiceType(val label: String, val baseCost: Long) {
    REFUEL_FULL("Tanque Lleno Súper 95", 35L),
    OIL_CHANGE("Cambio de Aceite Sintético 10W-40", 90L),
    TIRE_REPLACE("Cambio de Llantas Nuevas", 260L),
    CHAIN_SERVICE("Limpieza, Tensión y Kit de Arrastre", 140L),
    SPARK_FILTER("Bujía Iridium y Filtro de Aire", 110L),
    FULL_OVERHAUL("Afinamiento Completo de Taller", 480L)
}

class GarageRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Usuario debe iniciar sesión con Google antes de acceder a Firestore.")
    }

    fun observeRiderProfile(userId: String): Flow<RiderProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "UID mismatch" }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        RiderProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeGarageBikes(userId: String): Flow<List<GarageBikeConfig>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "UID mismatch" }
        val path = "users/$uid/garage"
        emitAll(
            db.collection("users").document(uid).collection("garage")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        GarageBikeConfig::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeRecentRuns(userId: String): Flow<List<StuntRunRecord>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "UID mismatch" }
        val path = "users/$uid/runs"
        emitAll(
            db.collection("users").document(uid).collection("runs")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(25)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StuntRunRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureStarterDataInitialized(userId: String, displayName: String?): Result<Unit> {
        var currentPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "UID mismatch" }
            val userDocRef = db.collection("users").document(uid)
            val profileSnap = userDocRef.get().await()
            if (!profileSnap.exists()) {
                val cleanName = (displayName?.trim()?.takeIf { it.length >= 2 } ?: "Piloto Grau").take(30)
                val initialProfile = RiderProfile(
                    userId = uid,
                    riderName = cleanName,
                    cash = 5500L,
                    reputation = 0L,
                    selectedBikeId = "cg_160_titan"
                )
                userDocRef.set(initialProfile.toCreateMap()).await()
            }

            val garageRef = userDocRef.collection("garage")
            val existingBikesSnap = garageRef.get().await()
            val existingIds = existingBikesSnap.documents.map { it.id }.toSet()

            val starterSpecs = MotorcycleCatalog.bikes.filter { it.starterUnlocked }
            for (spec in starterSpecs) {
                if (spec.id !in existingIds) {
                    currentPath = "users/$uid/garage/${spec.id}"
                    val config = MotorcycleCatalog.defaultConfigFor(spec).copy(unlocked = true)
                    garageRef.document(spec.id).set(config.toCreateMap()).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, currentPath)
            Result.failure(e)
        }
    }

    suspend fun selectBike(userId: String, bikeId: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(bikeId.isNotBlank() && bikeId.length <= 64)
            db.collection("users").document(uid).update(
                mapOf(
                    "selectedBikeId" to bikeId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateRiderName(userId: String, newName: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val clean = newName.trim()
            require(clean.length in 2..30) { "El nombre debe tener entre 2 y 30 caracteres." }
            db.collection("users").document(uid).update(
                mapOf(
                    "riderName" to clean,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun purchaseAndUnlockBike(
        userId: String,
        bikeId: String,
        price: Long,
        currentCash: Long
    ): Result<Unit> {
        val userPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(currentCash >= price) { "Fondos insuficientes." }
            val spec = MotorcycleCatalog.findBike(bikeId)
            val newCash = (currentCash - price).coerceAtLeast(0L)

            val garageDocRef = db.collection("users").document(uid).collection("garage").document(bikeId)
            val existing = garageDocRef.get().await()
            if (existing.exists()) {
                garageDocRef.update(
                    mapOf(
                        "unlocked" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val config = MotorcycleCatalog.defaultConfigFor(spec).copy(unlocked = true)
                garageDocRef.set(config.toCreateMap()).await()
            }

            db.collection("users").document(uid).update(
                mapOf(
                    "cash" to newCash,
                    "selectedBikeId" to bikeId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userPath)
            Result.failure(e)
        }
    }

    suspend fun upgradeBikePart(
        userId: String,
        config: GarageBikeConfig,
        partField: String,
        newLevel: Long,
        cost: Long,
        currentCash: Long
    ): Result<Unit> {
        val bikePath = "users/$userId/garage/${config.bikeId}"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val maxLevel = if (partField == "compressionStage") 3L else 5L
            require(newLevel in 1L..maxLevel) { "Nivel de mejora inválido." }
            require(currentCash >= cost) { "Fondos insuficientes." }
            val allowedFields = setOf(
                "engineLevel", "exhaustLevel", "ecuLevel", "suspensionLevel", "brakesLevel", "sprocketLevel", "compressionStage"
            )
            require(partField in allowedFields) { "Componente inválido." }

            val docRef = db.collection("users").document(uid).collection("garage").document(config.bikeId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        partField to newLevel,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val base = config.toCreateMap().toMutableMap()
                base[partField] = newLevel
                docRef.set(base).await()
            }

            db.collection("users").document(uid).update(
                mapOf(
                    "cash" to (currentCash - cost).coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, bikePath)
            Result.failure(e)
        }
    }

    suspend fun installExhaustBrand(
        userId: String,
        config: GarageBikeConfig,
        exhaustBrandId: String,
        cost: Long,
        currentCash: Long
    ): Result<Unit> {
        val bikePath = "users/$userId/garage/${config.bikeId}"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(currentCash >= cost) { "Fondos insuficientes." }
            val exhaust = ExhaustCatalog.find(exhaustBrandId)
            val docRef = db.collection("users").document(uid).collection("garage").document(config.bikeId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "exhaustBrandId" to exhaust.id,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(config.copy(exhaustBrandId = exhaust.id).toCreateMap()).await()
            }
            if (cost > 0L) {
                db.collection("users").document(uid).update(
                    mapOf(
                        "cash" to (currentCash - cost).coerceAtLeast(0L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, bikePath)
            Result.failure(e)
        }
    }

    suspend fun installTireCompound(
        userId: String,
        config: GarageBikeConfig,
        tire: TireCompound,
        currentCash: Long
    ): Result<Unit> {
        val bikePath = "users/$userId/garage/${config.bikeId}"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(currentCash >= tire.priceCash) { "Fondos insuficientes." }
            val docRef = db.collection("users").document(uid).collection("garage").document(config.bikeId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "tireCompound" to tire.name,
                        "tireHealthPct" to 100L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(config.copy(tireCompound = tire.name, tireHealthPct = 100L).toCreateMap()).await()
            }
            if (tire.priceCash > 0L) {
                db.collection("users").document(uid).update(
                    mapOf(
                        "cash" to (currentCash - tire.priceCash).coerceAtLeast(0L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, bikePath)
            Result.failure(e)
        }
    }

    suspend fun installSprocketSetup(
        userId: String,
        config: GarageBikeConfig,
        sprocket: SprocketRatio,
        currentCash: Long
    ): Result<Unit> {
        val bikePath = "users/$userId/garage/${config.bikeId}"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(currentCash >= sprocket.priceCash) { "Fondos insuficientes." }
            val docRef = db.collection("users").document(uid).collection("garage").document(config.bikeId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "sprocketSetup" to sprocket.name,
                        "chainHealthPct" to 100L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(config.copy(sprocketSetup = sprocket.name, chainHealthPct = 100L).toCreateMap()).await()
            }
            if (sprocket.priceCash > 0L) {
                db.collection("users").document(uid).update(
                    mapOf(
                        "cash" to (currentCash - sprocket.priceCash).coerceAtLeast(0L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, bikePath)
            Result.failure(e)
        }
    }

    suspend fun installCamProfile(
        userId: String,
        config: GarageBikeConfig,
        cam: CamProfile,
        currentCash: Long
    ): Result<Unit> {
        val bikePath = "users/$userId/garage/${config.bikeId}"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(currentCash >= cam.priceCash) { "Fondos insuficientes." }
            val docRef = db.collection("users").document(uid).collection("garage").document(config.bikeId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "camProfileId" to cam.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(config.copy(camProfileId = cam.name).toCreateMap()).await()
            }
            if (cam.priceCash > 0L) {
                db.collection("users").document(uid).update(
                    mapOf(
                        "cash" to (currentCash - cam.priceCash).coerceAtLeast(0L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, bikePath)
            Result.failure(e)
        }
    }

    suspend fun installFuelSystem(
        userId: String,
        config: GarageBikeConfig,
        fuelSystem: FuelSystemType,
        currentCash: Long
    ): Result<Unit> {
        val bikePath = "users/$userId/garage/${config.bikeId}"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(currentCash >= fuelSystem.priceCash) { "Fondos insuficientes." }
            val docRef = db.collection("users").document(uid).collection("garage").document(config.bikeId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "fuelSystemId" to fuelSystem.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(config.copy(fuelSystemId = fuelSystem.name).toCreateMap()).await()
            }
            if (fuelSystem.priceCash > 0L) {
                db.collection("users").document(uid).update(
                    mapOf(
                        "cash" to (currentCash - fuelSystem.priceCash).coerceAtLeast(0L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, bikePath)
            Result.failure(e)
        }
    }

    suspend fun installClutchPack(
        userId: String,
        config: GarageBikeConfig,
        clutch: ClutchPackType,
        currentCash: Long
    ): Result<Unit> {
        val bikePath = "users/$userId/garage/${config.bikeId}"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(currentCash >= clutch.priceCash) { "Fondos insuficientes." }
            val docRef = db.collection("users").document(uid).collection("garage").document(config.bikeId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "clutchPackId" to clutch.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(config.copy(clutchPackId = clutch.name).toCreateMap()).await()
            }
            if (clutch.priceCash > 0L) {
                db.collection("users").document(uid).update(
                    mapOf(
                        "cash" to (currentCash - clutch.priceCash).coerceAtLeast(0L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, bikePath)
            Result.failure(e)
        }
    }

    suspend fun performMaintenanceService(
        userId: String,
        config: GarageBikeConfig,
        service: MaintenanceServiceType,
        currentCash: Long
    ): Result<Unit> {
        val bikePath = "users/$userId/garage/${config.bikeId}"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(currentCash >= service.baseCost) { "Fondos insuficientes para ${service.label}." }
            val spec = MotorcycleCatalog.findBike(config.bikeId)
            val docRef = db.collection("users").document(uid).collection("garage").document(config.bikeId)
            val existing = docRef.get().await()

            val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            var nextConfig = config
            when (service) {
                MaintenanceServiceType.REFUEL_FULL -> {
                    val tank = spec.fuelCapacityLiters.toDouble()
                    updates["fuelLiters"] = tank
                    nextConfig = nextConfig.copy(fuelLiters = tank)
                }
                MaintenanceServiceType.OIL_CHANGE -> {
                    updates["oilHealthPct"] = 100L
                    nextConfig = nextConfig.copy(oilHealthPct = 100L)
                }
                MaintenanceServiceType.TIRE_REPLACE -> {
                    updates["tireHealthPct"] = 100L
                    nextConfig = nextConfig.copy(tireHealthPct = 100L)
                }
                MaintenanceServiceType.CHAIN_SERVICE -> {
                    updates["chainHealthPct"] = 100L
                    nextConfig = nextConfig.copy(chainHealthPct = 100L)
                }
                MaintenanceServiceType.SPARK_FILTER -> {
                    updates["sparkPlugHealthPct"] = 100L
                    nextConfig = nextConfig.copy(sparkPlugHealthPct = 100L)
                }
                MaintenanceServiceType.FULL_OVERHAUL -> {
                    val tank = spec.fuelCapacityLiters.toDouble()
                    updates["fuelLiters"] = tank
                    updates["oilHealthPct"] = 100L
                    updates["tireHealthPct"] = 100L
                    updates["chainHealthPct"] = 100L
                    updates["sparkPlugHealthPct"] = 100L
                    nextConfig = nextConfig.copy(
                        fuelLiters = tank,
                        oilHealthPct = 100L,
                        tireHealthPct = 100L,
                        chainHealthPct = 100L,
                        sparkPlugHealthPct = 100L
                    )
                }
            }

            if (existing.exists()) {
                docRef.update(updates).await()
            } else {
                docRef.set(nextConfig.toCreateMap()).await()
            }

            db.collection("users").document(uid).update(
                mapOf(
                    "cash" to (currentCash - service.baseCost).coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, bikePath)
            Result.failure(e)
        }
    }

    suspend fun saveVisualTuning(
        userId: String,
        config: GarageBikeConfig,
        cost: Long,
        currentCash: Long
    ): Result<Unit> {
        val bikePath = "users/$userId/garage/${config.bikeId}"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(currentCash >= cost) { "Fondos insuficientes." }
            val docRef = db.collection("users").document(uid).collection("garage").document(config.bikeId)
            val existing = docRef.get().await()
            val cleanNumber = config.customNumber.trim().take(3)
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "primaryColorHex" to config.primaryColorHex,
                        "accentColorHex" to config.accentColorHex,
                        "rimColorHex" to config.rimColorHex,
                        "finishType" to config.finishType,
                        "underglowHex" to config.underglowHex,
                        "tailTidy" to config.tailTidy,
                        "headlightTint" to config.headlightTint,
                        "customNumber" to cleanNumber,
                        "tankStyle" to config.tankStyle,
                        "seatStyle" to config.seatStyle,
                        "fairingStyle" to config.fairingStyle,
                        "fenderStyle" to config.fenderStyle,
                        "handlebarStyle" to config.handlebarStyle,
                        "headlightStyle" to config.headlightStyle,
                        "mirrorStyle" to config.mirrorStyle,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(config.copy(customNumber = cleanNumber).toCreateMap()).await()
            }

            if (cost > 0L) {
                db.collection("users").document(uid).update(
                    mapOf(
                        "cash" to (currentCash - cost).coerceAtLeast(0L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, bikePath)
            Result.failure(e)
        }
    }

    suspend fun saveStuntRunAndRewards(
        userId: String,
        currentProfile: RiderProfile,
        bikeConfig: GarageBikeConfig,
        record: StuntRunRecord,
        distanceKm: Double,
        remainingFuelLiters: Double,
        newOilHealth: Long,
        newTireHealth: Long,
        newChainHealth: Long,
        newSparkHealth: Long,
        quarterMileSec: Double = 0.0
    ): Result<Unit> {
        val runsPath = "users/$userId/runs"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val userRef = db.collection("users").document(uid)
            val runRef = userRef.collection("runs").document()

            runRef.set(record.toCreateMap()).await()

            val newCash = (currentProfile.cash + record.cashEarned).coerceAtMost(100_000_000L)
            val newRep = currentProfile.reputation + (record.score / 25L).coerceAtLeast(5L)
            val newBestWheelie = maxOf(currentProfile.bestWheelieMeters, record.maxWheelieMeters)
            val newBestCombo = maxOf(currentProfile.bestComboScore, record.score)
            val newTopSpeed = maxOf(currentProfile.topSpeedKmh, record.topSpeedKmh)
            val newDistance = currentProfile.totalDistanceKm + distanceKm.coerceAtLeast(0.0)
            val newBestZeroHundred = when {
                record.zeroToHundredSec <= 0.0 -> currentProfile.bestZeroToHundredSec
                currentProfile.bestZeroToHundredSec <= 0.0 -> record.zeroToHundredSec
                else -> minOf(currentProfile.bestZeroToHundredSec, record.zeroToHundredSec)
            }
            val newBestQuarterMile = when {
                quarterMileSec <= 0.0 -> currentProfile.bestQuarterMileSec
                currentProfile.bestQuarterMileSec <= 0.0 -> quarterMileSec
                else -> minOf(currentProfile.bestQuarterMileSec, quarterMileSec)
            }

            userRef.update(
                mapOf(
                    "cash" to newCash,
                    "reputation" to newRep,
                    "bestWheelieMeters" to newBestWheelie,
                    "bestComboScore" to newBestCombo,
                    "topSpeedKmh" to newTopSpeed,
                    "totalDistanceKm" to newDistance,
                    "bestZeroToHundredSec" to newBestZeroHundred,
                    "bestQuarterMileSec" to newBestQuarterMile,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            // Persist fuel & mechanical wear on the bike if unlocked in garage
            if (bikeConfig.unlocked) {
                val bikeRef = userRef.collection("garage").document(bikeConfig.bikeId)
                val bikeSnap = bikeRef.get().await()
                val nextFuel = remainingFuelLiters.coerceIn(0.0, 40.0)
                val nextOdo = (bikeConfig.odometerKm + distanceKm.coerceAtLeast(0.0))
                if (bikeSnap.exists()) {
                    bikeRef.update(
                        mapOf(
                            "fuelLiters" to nextFuel,
                            "oilHealthPct" to newOilHealth.coerceIn(0L, 100L),
                            "tireHealthPct" to newTireHealth.coerceIn(0L, 100L),
                            "chainHealthPct" to newChainHealth.coerceIn(0L, 100L),
                            "sparkPlugHealthPct" to newSparkHealth.coerceIn(0L, 100L),
                            "odometerKm" to nextOdo,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, runsPath)
            Result.failure(e)
        }
    }
}
