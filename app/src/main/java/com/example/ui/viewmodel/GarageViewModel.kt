package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.GarageRepository
import com.example.data.firebase.MaintenanceServiceType
import com.example.data.model.CamProfile
import com.example.data.model.ClutchPackType
import com.example.data.model.ExhaustCatalog
import com.example.data.model.FuelSystemType
import com.example.data.model.GameMode
import com.example.data.model.GarageBikeConfig
import com.example.data.model.MotorcycleCatalog
import com.example.data.model.MotorcycleSpec
import com.example.data.model.RiderProfile
import com.example.data.model.SprocketRatio
import com.example.data.model.StuntRunRecord
import com.example.data.model.TireCompound
import com.example.data.model.TrackSpec
import com.example.data.model.UiState
import com.example.data.preferences.ControlSteeringMode
import com.example.data.preferences.GameSettings
import com.example.data.preferences.GameSettingsRepository
import com.example.data.preferences.GraphicsQuality
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToLong

data class GarageDashboardState(
    val profile: RiderProfile,
    val garageByBikeId: Map<String, GarageBikeConfig>,
    val selectedSpec: MotorcycleSpec,
    val selectedConfig: GarageBikeConfig
)

class GarageViewModel(
    private val repository: GarageRepository,
    private val settingsRepo: GameSettingsRepository,
    private val currentUserId: String,
    private val initialDisplayName: String?
) : ViewModel() {

    private val _statusMessages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val statusMessages = _statusMessages.asSharedFlow()

    private val _isMutating = MutableStateFlow(false)
    val isMutating: StateFlow<Boolean> = _isMutating.asStateFlow()

    // Allows test-riding any of the 114 catalog bikes on the Open Map immediately
    private val _testRideBikeId = MutableStateFlow<String?>(null)
    val testRideBikeId: StateFlow<String?> = _testRideBikeId.asStateFlow()

    val settings: StateFlow<GameSettings> = settingsRepo.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = GameSettings()
        )

    val dashboardState: StateFlow<UiState<GarageDashboardState>> = combine(
        repository.observeRiderProfile(currentUserId),
        repository.observeGarageBikes(currentUserId)
    ) { profile, garageList ->
        if (profile == null) {
            UiState.Loading
        } else {
            val garageMap = garageList.associateBy { it.bikeId }
            val selectedSpec = MotorcycleCatalog.findBike(profile.selectedBikeId)
            val selectedConfig = garageMap[selectedSpec.id]
                ?: MotorcycleCatalog.defaultConfigFor(selectedSpec).copy(unlocked = selectedSpec.starterUnlocked)
            UiState.Success(
                GarageDashboardState(
                    profile = profile,
                    garageByBikeId = garageMap,
                    selectedSpec = selectedSpec,
                    selectedConfig = selectedConfig
                )
            )
        }
    }.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val root = firestoreError ?: error
        Log.w(TAG, "Error observing garage state", root)
        emit(UiState.Error(root.localizedMessage ?: "Error al sincronizar el garaje"))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = UiState.Loading
    )

    val runsState: StateFlow<UiState<List<StuntRunRecord>>> = repository.observeRecentRuns(currentUserId)
        .map<List<StuntRunRecord>, UiState<List<StuntRunRecord>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Error observing run history", root)
            emit(UiState.Error(root.localizedMessage ?: "Error al cargar récords"))
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    init {
        viewModelScope.launch {
            val res = repository.ensureStarterDataInitialized(currentUserId, initialDisplayName)
            res.onFailure { e ->
                _statusMessages.tryEmit(e.localizedMessage ?: "No se pudo inicializar el perfil")
            }
        }
    }

    fun retryBootstrap() {
        viewModelScope.launch {
            repository.ensureStarterDataInitialized(currentUserId, initialDisplayName)
                .onFailure { e ->
                    _statusMessages.tryEmit(e.localizedMessage ?: "Error al reintentar")
                }
        }
    }

    fun setTestRideBike(bikeId: String?) {
        _testRideBikeId.value = bikeId
    }

    fun selectBike(bikeId: String) {
        _testRideBikeId.value = null
        viewModelScope.launch {
            _isMutating.value = true
            repository.selectBike(currentUserId, bikeId)
                .onSuccess { _statusMessages.tryEmit("Moto seleccionada para rodar") }
                .onFailure { _statusMessages.tryEmit(it.localizedMessage ?: "Error al seleccionar moto") }
            _isMutating.value = false
        }
    }

    fun purchaseBike(spec: MotorcycleSpec, currentCash: Long) {
        if (currentCash < spec.priceCash) {
            _statusMessages.tryEmit("Necesitas $${spec.priceCash - currentCash} más para comprar la ${spec.name}")
            return
        }
        viewModelScope.launch {
            _isMutating.value = true
            repository.purchaseAndUnlockBike(currentUserId, spec.id, spec.priceCash, currentCash)
                .onSuccess { _statusMessages.tryEmit("¡${spec.name} desbloqueada y lista en tu garaje!") }
                .onFailure { _statusMessages.tryEmit(it.localizedMessage ?: "Error en la compra") }
            _isMutating.value = false
        }
    }

    fun upgradePart(
        config: GarageBikeConfig,
        partField: String,
        newLevel: Long,
        cost: Long,
        currentCash: Long,
        partLabel: String
    ) {
        if (currentCash < cost) {
            _statusMessages.tryEmit("Fondos insuficientes para mejorar $partLabel")
            return
        }
        viewModelScope.launch {
            _isMutating.value = true
            repository.upgradeBikePart(currentUserId, config, partField, newLevel, cost, currentCash)
                .onSuccess { _statusMessages.tryEmit("$partLabel mejorado a Fase $newLevel") }
                .onFailure { _statusMessages.tryEmit(it.localizedMessage ?: "Error al mejorar") }
            _isMutating.value = false
        }
    }

    fun installExhaustBrand(
        config: GarageBikeConfig,
        exhaustBrandId: String,
        currentCash: Long
    ) {
        val exhaust = ExhaustCatalog.find(exhaustBrandId)
        if (currentCash < exhaust.priceCash) {
            _statusMessages.tryEmit("Fondos insuficientes para ${exhaust.brand} ${exhaust.modelName}")
            return
        }
        viewModelScope.launch {
            _isMutating.value = true
            repository.installExhaustBrand(currentUserId, config, exhaust.id, exhaust.priceCash, currentCash)
                .onSuccess { _statusMessages.tryEmit("Escape ${exhaust.brand} instalado") }
                .onFailure { _statusMessages.tryEmit(it.localizedMessage ?: "Error al instalar escape") }
            _isMutating.value = false
        }
    }

    fun installTireCompound(
        config: GarageBikeConfig,
        tire: TireCompound,
        currentCash: Long
    ) {
        if (currentCash < tire.priceCash) {
            _statusMessages.tryEmit("Fondos insuficientes para llantas ${tire.label}")
            return
        }
        viewModelScope.launch {
            _isMutating.value = true
            repository.installTireCompound(currentUserId, config, tire, currentCash)
                .onSuccess { _statusMessages.tryEmit("Neumáticos ${tire.label} montados (100%)") }
                .onFailure { _statusMessages.tryEmit(it.localizedMessage ?: "Error al cambiar llantas") }
            _isMutating.value = false
        }
    }

    fun installSprocketSetup(
        config: GarageBikeConfig,
        sprocket: SprocketRatio,
        currentCash: Long
    ) {
        if (currentCash < sprocket.priceCash) {
            _statusMessages.tryEmit("Fondos insuficientes para kit ${sprocket.label}")
            return
        }
        viewModelScope.launch {
            _isMutating.value = true
            repository.installSprocketSetup(currentUserId, config, sprocket, currentCash)
                .onSuccess { _statusMessages.tryEmit("Relación ${sprocket.label} ajustada") }
                .onFailure { _statusMessages.tryEmit(it.localizedMessage ?: "Error al ajustar transmisión") }
            _isMutating.value = false
        }
    }

    fun installCamProfile(
        config: GarageBikeConfig,
        cam: CamProfile,
        currentCash: Long
    ) {
        if (currentCash < cam.priceCash) {
            _statusMessages.tryEmit("Fondos insuficientes para ${cam.label}")
            return
        }
        viewModelScope.launch {
            _isMutating.value = true
            repository.installCamProfile(currentUserId, config, cam, currentCash)
                .onSuccess { _statusMessages.tryEmit("${cam.label} instalado") }
                .onFailure { _statusMessages.tryEmit(it.localizedMessage ?: "Error al instalar levas") }
            _isMutating.value = false
        }
    }

    fun installFuelSystem(
        config: GarageBikeConfig,
        fuelSystem: FuelSystemType,
        currentCash: Long
    ) {
        if (currentCash < fuelSystem.priceCash) {
            _statusMessages.tryEmit("Fondos insuficientes para ${fuelSystem.label}")
            return
        }
        viewModelScope.launch {
            _isMutating.value = true
            repository.installFuelSystem(currentUserId, config, fuelSystem, currentCash)
                .onSuccess { _statusMessages.tryEmit("${fuelSystem.label} montado") }
                .onFailure { _statusMessages.tryEmit(it.localizedMessage ?: "Error al instalar alimentación") }
            _isMutating.value = false
        }
    }

    fun installClutchPack(
        config: GarageBikeConfig,
        clutch: ClutchPackType,
        currentCash: Long
    ) {
        if (currentCash < clutch.priceCash) {
            _statusMessages.tryEmit("Fondos insuficientes para ${clutch.label}")
            return
        }
        viewModelScope.launch {
            _isMutating.value = true
            repository.installClutchPack(currentUserId, config, clutch, currentCash)
                .onSuccess { _statusMessages.tryEmit("${clutch.label} montado") }
                .onFailure { _statusMessages.tryEmit(it.localizedMessage ?: "Error al instalar embrague") }
            _isMutating.value = false
        }
    }

    fun performMaintenance(
        config: GarageBikeConfig,
        service: MaintenanceServiceType,
        currentCash: Long
    ) {
        if (currentCash < service.baseCost) {
            _statusMessages.tryEmit("Fondos insuficientes para ${service.label}")
            return
        }
        viewModelScope.launch {
            _isMutating.value = true
            repository.performMaintenanceService(currentUserId, config, service, currentCash)
                .onSuccess { _statusMessages.tryEmit("${service.label} completado") }
                .onFailure { _statusMessages.tryEmit(it.localizedMessage ?: "Error de mantenimiento") }
            _isMutating.value = false
        }
    }

    fun saveVisualTuning(config: GarageBikeConfig, cost: Long, currentCash: Long) {
        if (currentCash < cost) {
            _statusMessages.tryEmit("Fondos insuficientes para aplicar el tuning visual")
            return
        }
        viewModelScope.launch {
            _isMutating.value = true
            repository.saveVisualTuning(currentUserId, config, cost, currentCash)
                .onSuccess { _statusMessages.tryEmit("Personalización guardada en la nube") }
                .onFailure { _statusMessages.tryEmit(it.localizedMessage ?: "Error al guardar diseño") }
            _isMutating.value = false
        }
    }

    fun recordRideSession(
        profile: RiderProfile,
        spec: MotorcycleSpec,
        config: GarageBikeConfig,
        track: TrackSpec,
        gameMode: GameMode,
        score: Long,
        maxWheelieMeters: Double,
        maxAngleDeg: Double,
        topSpeedKmh: Double,
        distanceKm: Double,
        remainingFuelLiters: Double,
        oilHealthPct: Long,
        tireHealthPct: Long,
        chainHealthPct: Long,
        sparkPlugHealthPct: Long,
        zeroToHundredSec: Double = 0.0,
        quarterMileSec: Double = 0.0,
        onDone: (Long) -> Unit = {}
    ) {
        val cashEarned = ((score / 12.0) * track.rewardMultiplier * gameMode.rewardBonusMult +
            maxWheelieMeters * 2.5 + distanceKm * 120.0)
            .roundToLong()
            .coerceIn(35L, 30000L)

        val record = StuntRunRecord(
            bikeId = spec.id,
            bikeName = spec.name,
            trackId = track.id,
            gameMode = gameMode.name,
            score = score.coerceAtLeast(0L),
            maxWheelieMeters = maxWheelieMeters.coerceAtLeast(0.0),
            maxAngleDeg = maxAngleDeg.coerceIn(0.0, 119.0),
            topSpeedKmh = topSpeedKmh.coerceAtLeast(0.0),
            zeroToHundredSec = zeroToHundredSec.coerceIn(0.0, 120.0),
            cashEarned = cashEarned
        )
        viewModelScope.launch {
            repository.saveStuntRunAndRewards(
                userId = currentUserId,
                currentProfile = profile,
                bikeConfig = config,
                record = record,
                distanceKm = distanceKm,
                remainingFuelLiters = remainingFuelLiters,
                newOilHealth = oilHealthPct,
                newTireHealth = tireHealthPct,
                newChainHealth = chainHealthPct,
                newSparkHealth = sparkPlugHealthPct,
                quarterMileSec = quarterMileSec
            ).onSuccess {
                onDone(cashEarned)
            }.onFailure {
                _statusMessages.tryEmit(it.localizedMessage ?: "No se pudo guardar la sesión")
                onDone(0L)
            }
        }
    }

    fun updateRiderName(newName: String) {
        viewModelScope.launch {
            repository.updateRiderName(currentUserId, newName)
                .onSuccess { _statusMessages.tryEmit("Nombre de piloto actualizado") }
                .onFailure { _statusMessages.tryEmit(it.localizedMessage ?: "Nombre inválido") }
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setSoundEnabled(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setHapticsEnabled(enabled) }
    }

    fun setAutoShiftEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setAutoShiftEnabled(enabled) }
    }

    fun setWheelieAssistEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setWheelieAssistEnabled(enabled) }
    }

    fun setThrottleSensitivity(value: Float) {
        viewModelScope.launch { settingsRepo.setThrottleSensitivity(value) }
    }

    fun setBrakeSensitivity(value: Float) {
        viewModelScope.launch { settingsRepo.setBrakeSensitivity(value) }
    }

    fun setSteerSensitivity(value: Float) {
        viewModelScope.launch { settingsRepo.setSteerSensitivity(value) }
    }

    fun setSteeringMode(mode: ControlSteeringMode) {
        viewModelScope.launch { settingsRepo.setSteeringMode(mode) }
    }

    fun setGraphicsQuality(quality: GraphicsQuality) {
        viewModelScope.launch { settingsRepo.setGraphicsQuality(quality) }
    }

    private companion object {
        const val TAG = "GarageVM"
    }
}
