package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Garage
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.firebase.GarageRepository
import com.example.data.firebase.signOutUser
import com.example.data.model.GameMode
import com.example.data.model.MotorcycleCatalog
import com.example.data.model.TrafficDensity
import com.example.data.model.UiState
import com.example.data.preferences.GameSettingsRepository
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.GarageScreen
import com.example.ui.screens.PhotoStudioScreen
import com.example.ui.screens.RecordsScreen
import com.example.ui.screens.RideScreen
import com.example.ui.screens.TrackSelectScreen
import com.example.ui.screens.TuningScreen
import com.example.ui.theme.AsphaltBlack
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.GrauProTheme
import com.example.ui.theme.RacingOrange
import com.example.ui.theme.RedlineCrimson
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.GarageViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

const val ROUTE_GARAGE = "garage"
const val ROUTE_CATALOG = "catalog"
const val ROUTE_TUNING = "tuning"
const val ROUTE_TRACKS = "tracks"
const val ROUTE_PHOTO_STUDIO = "photo_studio"
const val ROUTE_RIDE = "ride/{trackId}/{gameMode}/{trafficDensity}/{twoWay}"
const val ROUTE_RECORDS = "records"

data class TopNavItem(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector,
    val testTag: String
)

private val TopNavItems = listOf(
    TopNavItem(ROUTE_GARAGE, R.string.nav_garage, Icons.Filled.Garage, "nav_garage"),
    TopNavItem(ROUTE_CATALOG, R.string.nav_catalog, Icons.Filled.TwoWheeler, "nav_catalog"),
    TopNavItem(ROUTE_TUNING, R.string.nav_tuning, Icons.Filled.Build, "nav_tuning"),
    TopNavItem(ROUTE_RECORDS, R.string.nav_records, Icons.Filled.EmojiEvents, "nav_records")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GrauProTheme {
                GrauProRoot()
            }
        }
    }
}

@Composable
fun GrauProRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = {
                currentUser = Firebase.auth.currentUser
            }
        )
    } else {
        key(user.uid) {
            AuthenticatedGrauApp(
                currentUserId = user.uid,
                displayName = user.displayName
            )
        }
    }
}

@Composable
private fun AuthenticatedGrauApp(
    currentUserId: String,
    displayName: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: GarageViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                GarageViewModel(
                    repository = GarageRepository(db),
                    settingsRepo = GameSettingsRepository(app.applicationContext),
                    currentUserId = currentUserId,
                    initialDisplayName = displayName
                )
            }
        }
    )

    val dashboardUiState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val runsUiState by viewModel.runsState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val isMutating by viewModel.isMutating.collectAsStateWithLifecycle()
    val testRideBikeId by viewModel.testRideBikeId.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.statusMessages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    when (val state = dashboardUiState) {
        is UiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AsphaltBlack),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = RacingOrange)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Cargando tu garaje...",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextSecondary
                    )
                }
            }
        }
        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AsphaltBlack)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Error de Sincronización", style = MaterialTheme.typography.headlineMedium, color = RedlineCrimson)
                    Text(state.message, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Button(
                        onClick = { viewModel.retryBootstrap() },
                        colors = ButtonDefaults.buttonColors(containerColor = RacingOrange, contentColor = AsphaltBlack)
                    ) {
                        Text("Reintentar")
                    }
                }
            }
        }
        is UiState.Success -> {
            val dashboard = state.data
            val navController = rememberNavController()
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = backStackEntry?.destination?.route ?: ROUTE_GARAGE
            val showTopChrome = currentRoute in setOf(ROUTE_GARAGE, ROUTE_CATALOG, ROUTE_TUNING, ROUTE_RECORDS)

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavigationRail = maxWidth >= 700.dp

                Scaffold(
                    containerColor = AsphaltBlack,
                    contentWindowInsets = if (currentRoute.startsWith("ride/") || currentRoute == ROUTE_PHOTO_STUDIO) {
                        WindowInsets(0, 0, 0, 0)
                    } else {
                        WindowInsets.safeDrawing
                    },
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    bottomBar = {
                        if (showTopChrome && !useNavigationRail) {
                            NavigationBar(containerColor = CarbonSurface) {
                                TopNavItems.forEach { item ->
                                    val selected = currentRoute == item.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            navController.navigate(item.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = { Icon(item.icon, contentDescription = stringResource(item.labelRes)) },
                                        label = { Text(stringResource(item.labelRes)) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = AsphaltBlack,
                                            selectedTextColor = RacingOrange,
                                            indicatorColor = RacingOrange,
                                            unselectedIconColor = TextSecondary,
                                            unselectedTextColor = TextSecondary
                                        ),
                                        modifier = Modifier.testTag(item.testTag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (showTopChrome && useNavigationRail) {
                            NavigationRail(
                                containerColor = CarbonSurface,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                Spacer(modifier = Modifier.height(16.dp))
                                TopNavItems.forEach { item ->
                                    val selected = currentRoute == item.route
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = {
                                            navController.navigate(item.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = { Icon(item.icon, contentDescription = stringResource(item.labelRes)) },
                                        label = { Text(stringResource(item.labelRes)) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = AsphaltBlack,
                                            selectedTextColor = RacingOrange,
                                            indicatorColor = RacingOrange,
                                            unselectedIconColor = TextSecondary,
                                            unselectedTextColor = TextSecondary
                                        ),
                                        modifier = Modifier.testTag(item.testTag)
                                    )
                                }
                            }
                        }

                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_GARAGE,
                            modifier = Modifier.weight(1f)
                        ) {
                            composable(ROUTE_GARAGE) {
                                GarageScreen(
                                    state = dashboard,
                                    soundEnabled = settings.soundEnabled,
                                    onSelectBike = { viewModel.selectBike(it) },
                                    onNavigateToCatalog = { navController.navigate(ROUTE_CATALOG) },
                                    onNavigateToTuning = { navController.navigate(ROUTE_TUNING) },
                                    onNavigateToTracks = {
                                        viewModel.setTestRideBike(null)
                                        navController.navigate(ROUTE_TRACKS)
                                    },
                                    onNavigateToPhotoStudio = { navController.navigate(ROUTE_PHOTO_STUDIO) }
                                )
                            }
                            composable(ROUTE_PHOTO_STUDIO) {
                                PhotoStudioScreen(
                                    spec = dashboard.selectedSpec,
                                    config = dashboard.selectedConfig,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable(ROUTE_CATALOG) {
                                CatalogScreen(
                                    state = dashboard,
                                    isMutating = isMutating,
                                    onSelectBike = { viewModel.selectBike(it) },
                                    onPurchaseBike = { spec -> viewModel.purchaseBike(spec, dashboard.profile.cash) },
                                    onOpenTuning = { navController.navigate(ROUTE_TUNING) },
                                    onTestRide = { bikeId ->
                                        viewModel.setTestRideBike(bikeId)
                                        navController.navigate(ROUTE_TRACKS)
                                    }
                                )
                            }
                            composable(ROUTE_TUNING) {
                                TuningScreen(
                                    state = dashboard,
                                    isMutating = isMutating,
                                    soundEnabled = settings.soundEnabled,
                                    onBack = { navController.popBackStack() },
                                    onUpgradePart = { cfg, field, nextLvl, cost, label ->
                                        viewModel.upgradePart(cfg, field, nextLvl, cost, dashboard.profile.cash, label)
                                    },
                                    onSelectExhaustBrand = { cfg, brandId ->
                                        viewModel.installExhaustBrand(cfg, brandId, dashboard.profile.cash)
                                    },
                                    onSelectTireCompound = { cfg, tire ->
                                        viewModel.installTireCompound(cfg, tire, dashboard.profile.cash)
                                    },
                                    onSelectSprocket = { cfg, sprocket ->
                                        viewModel.installSprocketSetup(cfg, sprocket, dashboard.profile.cash)
                                    },
                                    onSelectCamProfile = { cfg, cam ->
                                        viewModel.installCamProfile(cfg, cam, dashboard.profile.cash)
                                    },
                                    onSelectFuelSystem = { cfg, fuelSys ->
                                        viewModel.installFuelSystem(cfg, fuelSys, dashboard.profile.cash)
                                    },
                                    onSelectClutchPack = { cfg, clutch ->
                                        viewModel.installClutchPack(cfg, clutch, dashboard.profile.cash)
                                    },
                                    onPerformMaintenance = { cfg, service ->
                                        viewModel.performMaintenance(cfg, service, dashboard.profile.cash)
                                    },
                                    onSaveVisuals = { cfg, cost ->
                                        viewModel.saveVisualTuning(cfg, cost, dashboard.profile.cash)
                                    }
                                )
                            }
                            composable(ROUTE_TRACKS) {
                                val trackBikeSpec = testRideBikeId?.let { MotorcycleCatalog.findBike(it) }
                                    ?: dashboard.selectedSpec
                                TrackSelectScreen(
                                    selectedBikeName = trackBikeSpec.name,
                                    isTestRide = testRideBikeId != null,
                                    settings = settings,
                                    onToggleAutoShift = { viewModel.setAutoShiftEnabled(it) },
                                    onToggleWheelieAssist = { viewModel.setWheelieAssistEnabled(it) },
                                    onStartTrack = { track, mode, traffic, twoWay ->
                                        navController.navigate("ride/${track.id}/${mode.name}/${traffic.name}/$twoWay")
                                    },
                                    onBack = {
                                        viewModel.setTestRideBike(null)
                                        navController.popBackStack()
                                    }
                                )
                            }
                            composable(
                                route = ROUTE_RIDE,
                                arguments = listOf(
                                    navArgument("trackId") { type = NavType.StringType },
                                    navArgument("gameMode") { type = NavType.StringType },
                                    navArgument("trafficDensity") { type = NavType.StringType },
                                    navArgument("twoWay") { type = NavType.BoolType }
                                )
                            ) { entry ->
                                val trackId = entry.arguments?.getString("trackId") ?: "pista_abierta_cr"
                                val gameModeName = entry.arguments?.getString("gameMode") ?: GameMode.FREE_RIDE.name
                                val trafficName = entry.arguments?.getString("trafficDensity") ?: TrafficDensity.LOW.name
                                val twoWay = entry.arguments?.getBoolean("twoWay") ?: false
                                val track = MotorcycleCatalog.findTrack(trackId)
                                val gameMode = GameMode.entries.firstOrNull { it.name == gameModeName } ?: GameMode.FREE_RIDE
                                val trafficDensity = TrafficDensity.entries.firstOrNull { it.name == trafficName } ?: gameMode.defaultTraffic

                                val isTestRide = testRideBikeId != null
                                val rideSpec = testRideBikeId?.let { MotorcycleCatalog.findBike(it) }
                                    ?: dashboard.selectedSpec
                                val rideConfig = if (isTestRide) {
                                    MotorcycleCatalog.defaultConfigFor(rideSpec)
                                } else {
                                    dashboard.selectedConfig
                                }

                                RideScreen(
                                    spec = rideSpec,
                                    config = rideConfig,
                                    track = track,
                                    settings = settings,
                                    gameMode = gameMode,
                                    trafficDensity = trafficDensity,
                                    twoWayTraffic = twoWay,
                                    isTestRide = isTestRide,
                                    onToggleSound = { viewModel.setSoundEnabled(it) },
                                    onFinishRun = { score, maxWheelieM, maxAngleDeg, topSpeedKmh, distanceKm, remFuel, oilPct, tirePct, chainPct, sparkPct, z100, qMile, onSaved ->
                                        viewModel.recordRideSession(
                                            profile = dashboard.profile,
                                            spec = rideSpec,
                                            config = rideConfig,
                                            track = track,
                                            gameMode = gameMode,
                                            score = score,
                                            maxWheelieMeters = maxWheelieM,
                                            maxAngleDeg = maxAngleDeg,
                                            topSpeedKmh = topSpeedKmh,
                                            distanceKm = distanceKm,
                                            remainingFuelLiters = remFuel,
                                            oilHealthPct = oilPct,
                                            tireHealthPct = tirePct,
                                            chainHealthPct = chainPct,
                                            sparkPlugHealthPct = sparkPct,
                                            zeroToHundredSec = z100,
                                            quarterMileSec = qMile,
                                            onDone = onSaved
                                        )
                                    },
                                    onExitToGarage = {
                                        viewModel.setTestRideBike(null)
                                        navController.popBackStack(ROUTE_GARAGE, inclusive = false)
                                    }
                                )
                            }
                            composable(ROUTE_RECORDS) {
                                RecordsScreen(
                                    profile = dashboard.profile,
                                    runsState = runsUiState,
                                    settings = settings,
                                    onUpdateRiderName = { viewModel.updateRiderName(it) },
                                    onToggleSound = { viewModel.setSoundEnabled(it) },
                                    onToggleHaptics = { viewModel.setHapticsEnabled(it) },
                                    onSetThrottleSensitivity = { viewModel.setThrottleSensitivity(it) },
                                    onSetBrakeSensitivity = { viewModel.setBrakeSensitivity(it) },
                                    onSetSteerSensitivity = { viewModel.setSteerSensitivity(it) },
                                    onSetSteeringMode = { viewModel.setSteeringMode(it) },
                                    onSetGraphicsQuality = { viewModel.setGraphicsQuality(it) },
                                    onSignOut = {
                                        signOutUser(credentialManager, scope)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
