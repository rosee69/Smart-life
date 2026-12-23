package ua.edu.mobile.smartlife.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import ua.edu.mobile.smartlife.data.model.RecordType
import ua.edu.mobile.smartlife.ui.auth.LoginScreen
import ua.edu.mobile.smartlife.ui.auth.LoginViewModel
import ua.edu.mobile.smartlife.ui.auth.RegisterScreen
import ua.edu.mobile.smartlife.ui.auth.RegisterViewModel
import ua.edu.mobile.smartlife.ui.auth.SessionViewModel
import ua.edu.mobile.smartlife.ui.ble.BleScreen
import ua.edu.mobile.smartlife.ui.components.AddRecordDialog
import ua.edu.mobile.smartlife.ui.devices.DevicesScreen
import ua.edu.mobile.smartlife.ui.home.HomeScreen
import ua.edu.mobile.smartlife.ui.home.HomeViewModel
import ua.edu.mobile.smartlife.ui.location.LocationScreen
import ua.edu.mobile.smartlife.ui.location.MapScreen
import ua.edu.mobile.smartlife.ui.profile.ProfileScreen
import ua.edu.mobile.smartlife.ui.profile.ProfileViewModel
import ua.edu.mobile.smartlife.ui.profile.SettingsViewModel
import ua.edu.mobile.smartlife.ui.records.RecordDetailsScreen
import ua.edu.mobile.smartlife.ui.records.RecordsScreen
import ua.edu.mobile.smartlife.ui.records.RecordsViewModel
import ua.edu.mobile.smartlife.ui.sensors.SensorsScreen
import ua.edu.mobile.smartlife.ui.statistics.StatisticsScreen

@Composable
fun SmartLifeApp() {

    val navController = rememberNavController()

    val sessionViewModel: SessionViewModel = hiltViewModel()
    val sessionState by sessionViewModel.uiState.collectAsStateWithLifecycle()

    val recordsViewModel: RecordsViewModel = hiltViewModel()
    val settingsViewModel: SettingsViewModel = hiltViewModel()

    val userSettings by settingsViewModel.userSettings.collectAsStateWithLifecycle()

    val records by recordsViewModel.records.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    val allRecords by recordsViewModel.allRecords.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    val selectedType by recordsViewModel.selectedType.collectAsStateWithLifecycle()
    val searchQuery by recordsViewModel.searchQuery.collectAsStateWithLifecycle()

    var showAddRecordDialog by remember {
        mutableStateOf(false)
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route

    val homeRoute = HomeRoute::class.qualifiedName
    val recordsRoute = RecordsRoute::class.qualifiedName
    val deviceRoute = DeviceRoute::class.qualifiedName
    val mapRoute = MapRoute::class.qualifiedName
    val profileRoute = ProfileRoute::class.qualifiedName
    val statisticsRoute = StatisticsRoute::class.qualifiedName

    val showBottomBar =
        currentRoute == homeRoute ||
                currentRoute == recordsRoute ||
                currentRoute == profileRoute ||
                currentRoute == statisticsRoute ||
                currentRoute == deviceRoute ||
                currentRoute == mapRoute

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {

                    NavigationBarItem(
                        selected = currentRoute == homeRoute,
                        onClick = {
                            navController.navigate(HomeRoute) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(Icons.Default.Home, contentDescription = "Головна")
                        },
                        label = { Text("Головна", maxLines = 1) }
                    )

                    NavigationBarItem(
                        selected = currentRoute == recordsRoute,
                        onClick = {
                            navController.navigate(RecordsRoute) {
                                launchSingleTop = true
                            }
                        },
                        icon = {
                            Icon(Icons.Default.List, contentDescription = "Журнал")
                        },
                        label = { Text("Журнал", maxLines = 1) }
                    )

                    NavigationBarItem(
                        selected = currentRoute == statisticsRoute,
                        onClick = {
                            navController.navigate(StatisticsRoute) {
                                launchSingleTop = true
                            }
                        },
                        icon = {
                            Icon(Icons.Default.BarChart, contentDescription = "Статистика")
                        },
                        label = { Text("Стат.", maxLines = 1) }
                    )

                    NavigationBarItem(
                        selected = currentRoute == deviceRoute,
                        onClick = {
                            navController.navigate(DeviceRoute) {
                                launchSingleTop = true
                            }
                        },
                        icon = {
                            Icon(Icons.Default.Devices, contentDescription = "Пристрої")
                        },
                        label = { Text("Пристрої", maxLines = 1) }
                    )

                    NavigationBarItem(
                        selected = currentRoute == mapRoute,
                        onClick = {
                            navController.navigate(MapRoute) {
                                launchSingleTop = true
                            }
                        },
                        icon = {
                            Icon(Icons.Default.Map, contentDescription = "Карта")
                        },
                        label = { Text("Карта", maxLines = 1) }
                    )

                    NavigationBarItem(
                        selected = currentRoute == profileRoute,
                        onClick = {
                            navController.navigate(ProfileRoute) {
                                launchSingleTop = true
                            }
                        },
                        icon = {
                            Icon(Icons.Default.Person, contentDescription = "Профіль")
                        },
                        label = { Text("Профіль", maxLines = 1) }
                    )
                }
            }
        }
    ) { innerPadding ->

        if (sessionState.isChecking) {

            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

        } else {

            NavHost(
                navController = navController,
                startDestination = if (sessionState.isLoggedIn) {
                    HomeRoute
                } else {
                    LoginRoute
                },
                modifier = Modifier.padding(innerPadding)
            ) {

                composable<LoginRoute> {
                    val loginViewModel: LoginViewModel = hiltViewModel()
                    val uiState by loginViewModel.uiState.collectAsStateWithLifecycle()

                    LaunchedEffect(uiState.isLoggedIn) {
                        if (uiState.isLoggedIn) {
                            navController.navigate(HomeRoute) {
                                popUpTo<LoginRoute> {
                                    inclusive = true
                                }
                            }
                        }
                    }

                    LoginScreen(
                        uiState = uiState,
                        onLogin = { username, password, rememberMe ->
                            loginViewModel.login(
                                username = username,
                                password = password,
                                rememberMe = rememberMe
                            )
                        },
                        onRegister = {
                            navController.navigate(RegisterRoute)
                        }
                    )
                }
                composable<RegisterRoute> {
                    val registerViewModel: RegisterViewModel = hiltViewModel()
                    val uiState by registerViewModel.uiState.collectAsStateWithLifecycle()

                    RegisterScreen(
                        uiState = uiState,
                        onRegister = { username, password, email, firstName, lastName ->
                            registerViewModel.register(
                                username = username,
                                password = password,
                                email = email,
                                firstName = firstName,
                                lastName = lastName
                            )
                        },
                        onBackToLogin = {
                            navController.popBackStack()
                        }
                    )
                }

                composable<HomeRoute> {
                    val homeViewModel: HomeViewModel = hiltViewModel()

                    val weatherState by homeViewModel.weatherState
                        .collectAsStateWithLifecycle()

                    LaunchedEffect(Unit) {
                        homeViewModel.loadWeather()
                    }

                    HomeScreen(
                        weatherState = weatherState,
                        records = allRecords,
                        userName = userSettings.userName,
                        dailyWaterGoal = userSettings.dailyWaterGoal,
                        onRecordClick = { recordId ->
                            navController.navigate(RecordDetailsRoute(recordId))
                        },
                        onAddRecord = {
                            showAddRecordDialog = true
                        },
                        onAddWaterGlass = {
                            recordsViewModel.addWaterGlass()
                        }
                    )
                }

                composable<RecordsRoute> {
                    val exportedFileUri by recordsViewModel.exportedFileUri
                        .collectAsStateWithLifecycle()

                    RecordsScreen(
                        records = records,
                        selectedType = selectedType,
                        onFilterChange = { type ->
                            recordsViewModel.setFilter(type)
                        },
                        searchQuery = searchQuery,
                        onSearchChange = { query ->
                            recordsViewModel.searchRecords(query)
                        },
                        onRecordClick = { recordId ->
                            navController.navigate(RecordDetailsRoute(recordId))
                        },
                        onAddRecord = {
                            showAddRecordDialog = true
                        },
                        onDeleteRecord = { recordId ->
                            recordsViewModel.deleteRecord(recordId)
                        },
                        onUndoDelete = {
                            recordsViewModel.undoDelete()
                        },
                        exportedFileUri = exportedFileUri,
                        onExportRecords = {
                            recordsViewModel.exportRecords()
                        },
                        onExportHandled = {
                            recordsViewModel.clearExportedFileUri()
                        }
                    )
                }

                composable<RecordDetailsRoute> { backStackEntry ->
                    val route = backStackEntry.toRoute<RecordDetailsRoute>()

                    val record = records.find {
                        it.id == route.recordId
                    }

                    if (record != null) {
                        RecordDetailsScreen(
                            record = record,
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                }

                composable<ProfileRoute> {
                    val profileSettingsViewModel: SettingsViewModel = hiltViewModel()
                    val profileViewModel: ProfileViewModel = hiltViewModel()

                    val profileUserSettings by profileSettingsViewModel.userSettings
                        .collectAsStateWithLifecycle()

                    val profileState by profileViewModel.uiState
                        .collectAsStateWithLifecycle()

                    LaunchedEffect(Unit) {
                        profileViewModel.loadUser()
                    }

                    ProfileScreen(
                        userSettings = profileUserSettings,
                        profileState = profileState,
                        onUserNameChange = {
                            profileSettingsViewModel.updateUserName(it)
                        },
                        onThemeChange = {
                            profileSettingsViewModel.updateTheme(it)
                        },
                        onWaterGoalChange = {
                            profileSettingsViewModel.updateDailyWaterGoal(it)
                        },
                        onPhotoSelected = {
                            profileSettingsViewModel.updateProfilePhoto(it)
                        },
                        onPhotoDeleted = {
                            profileSettingsViewModel.deleteProfilePhoto()
                        },
                        onLogout = {
                            sessionViewModel.logout {
                                navController.navigate(LoginRoute) {
                                    popUpTo(navController.graph.id) {
                                        inclusive = true
                                    }
                                }
                            }
                        }
                    )
                }

                composable<StatisticsRoute> {
                    StatisticsScreen(
                        records = records
                    )
                }

                composable<DeviceRoute> {
                    DevicesScreen(
                        onOpenBle = {
                            navController.navigate(BleRoute)
                        },
                        onOpenLocation = {
                            navController.navigate(LocationRoute)
                        },
                        onOpenSensors = {
                            navController.navigate(SensorsRoute)
                        }
                    )
                }

                composable<BleRoute> {
                    BleScreen(
                        onSavePulse = { heartRate ->
                            recordsViewModel.addRecord(
                                type = RecordType.PULSE,
                                value = heartRate.toDouble(),
                                note = "Виміряно через Bluetooth LE"
                            )
                        }
                    )
                }

                composable<LocationRoute> {
                    LocationScreen()
                }

                composable<MapRoute> {
                    MapScreen(
                        onBack = {
                            navController.popBackStack()
                        }
                    )
                }

                composable<SensorsRoute> {
                    SensorsScreen(
                        onBack = {
                            navController.popBackStack()
                        }
                    )
                }
            }
        }

        if (showAddRecordDialog) {
            AddRecordDialog(
                onDismiss = {
                    showAddRecordDialog = false
                },
                onSave = { type, value, note ->
                    recordsViewModel.addRecord(
                        type = type,
                        value = value,
                        note = note
                    )
                    showAddRecordDialog = false
                }
            )
        }
    }
}
