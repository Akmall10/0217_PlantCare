package com.example.plantcare

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.plantcare.ui.screens.*
import com.example.plantcare.ui.theme.PlantCareTheme
import com.example.plantcare.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PlantCareTheme {
                PlantCareApp(viewModel)
            }
        }
    }
}

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Beranda : Screen("beranda", "Beranda", Icons.Default.Home)
    object Tanaman : Screen("tanaman_list", "Tanaman", Icons.Default.Spa)
    object Jadwal : Screen("jadwal", "Jadwal", Icons.Default.CalendarToday)
    object Jurnal : Screen("jurnal", "Jurnal", Icons.Default.Book)
    object MasterData : Screen("master_data", "Kategori & Perawatan", Icons.Default.Dataset)
    object Profil : Screen("profil", "Profil", Icons.Default.Person)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantCareApp(viewModel: MainViewModel) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(successMessage) {
        if (successMessage != null) {
            snackbarHostState.showSnackbar(successMessage!!)
            viewModel.clearSuccessMessage()
        }
    }

    LaunchedEffect(errorMessage) {
        if (errorMessage != null) {
            snackbarHostState.showSnackbar(errorMessage!!)
            viewModel.clearError()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                })
            }
    ) {
        if (!isLoggedIn) {
            val authNavController = rememberNavController()
            NavHost(
                navController = authNavController,
                startDestination = "login",
                enterTransition = { fadeIn(tween(250)) + slideInHorizontally(initialOffsetX = { 300 }, animationSpec = tween(250)) },
                exitTransition = { fadeOut(tween(250)) + slideOutHorizontally(targetOffsetX = { -300 }, animationSpec = tween(250)) },
                popEnterTransition = { fadeIn(tween(250)) + slideInHorizontally(initialOffsetX = { -300 }, animationSpec = tween(250)) },
                popExitTransition = { fadeOut(tween(250)) + slideOutHorizontally(targetOffsetX = { 300 }, animationSpec = tween(250)) }
            ) {
                composable(
                    route = "login?email={email}",
                    arguments = listOf(navArgument("email") { defaultValue = "" })
                ) { backStackEntry ->
                    val email = backStackEntry.arguments?.getString("email") ?: ""
                    LoginScreen(viewModel, initialEmail = email) {
                        authNavController.navigate("register")
                    }
                }
                composable("register") {
                    RegisterScreen(viewModel) { registeredEmail ->
                        authNavController.navigate("login?email=$registeredEmail") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                }
            }
        } else {
            val navController = rememberNavController()
            val userRole by viewModel.userRole.collectAsState()

            val items = if (userRole == "admin") {
                listOf(
                    Screen.Tanaman,
                    Screen.MasterData,
                    Screen.Profil
                )
            } else {
                listOf(
                    Screen.Beranda,
                    Screen.Tanaman,
                    Screen.Jadwal,
                    Screen.Jurnal,
                    Screen.MasterData,
                    Screen.Profil
                )
            }
            val startRoute = if (userRole == "admin") Screen.Tanaman.route else Screen.Beranda.route

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.primary
                    ) {
                        val navBackStackEntry by navController.currentBackStackEntryAsState()
                        val currentRoute = navBackStackEntry?.destination?.route

                        items.forEach { screen ->
                            val selected = currentRoute == screen.route ||
                                    (screen == Screen.MasterData && (currentRoute == "kategori" || currentRoute == "jenis_perawatan"))

                            NavigationBarItem(
                                icon = { Icon(screen.icon, contentDescription = screen.title) },
                                label = {
                                    Text(
                                        text = screen.title,
                                        maxLines = 2,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 11.sp),
                                        textAlign = TextAlign.Center
                                    )
                                },
                                selected = selected,
                                alwaysShowLabel = false,
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                onClick = {
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                    if (currentRoute != screen.route) {
                                        navController.navigate(screen.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = startRoute,
                    modifier = Modifier.padding(innerPadding),
                    enterTransition = { fadeIn(tween(250)) + slideInHorizontally(initialOffsetX = { 300 }, animationSpec = tween(250)) },
                    exitTransition = { fadeOut(tween(250)) + slideOutHorizontally(targetOffsetX = { -300 }, animationSpec = tween(250)) },
                    popEnterTransition = { fadeIn(tween(250)) + slideInHorizontally(initialOffsetX = { -300 }, animationSpec = tween(250)) },
                    popExitTransition = { fadeOut(tween(250)) + slideOutHorizontally(targetOffsetX = { 300 }, animationSpec = tween(250)) }
                ) {
                    composable(Screen.Beranda.route) { DashboardScreen(viewModel) }
                    composable(Screen.Tanaman.route) {
                        TanamanListScreen(
                            viewModel = viewModel,
                            onNavigateDetail = { id -> navController.navigate("tanaman_detail/$id") },
                            onNavigateAdd = { navController.navigate("tanaman_form?id=-1") }
                        )
                    }
                    composable(
                        route = "tanaman_form?id={id}",
                        arguments = listOf(navArgument("id") { type = NavType.IntType; defaultValue = -1 })
                    ) { backStackEntry ->
                        val id = backStackEntry.arguments?.getInt("id") ?: -1
                        TanamanFormScreen(viewModel = viewModel, tanamanId = id) { navController.popBackStack() }
                    }
                    composable(
                        route = "tanaman_detail/{id}",
                        arguments = listOf(navArgument("id") { type = NavType.IntType })
                    ) { backStackEntry ->
                        val id = backStackEntry.arguments?.getInt("id") ?: 0
                        TanamanDetailScreen(
                            viewModel = viewModel,
                            tanamanId = id,
                            onBack = { navController.popBackStack() },
                            onNavigateEdit = { editId -> navController.navigate("tanaman_form?id=$editId") }
                        )
                    }
                    composable(Screen.Jadwal.route) {
                        JadwalScreen(
                            viewModel = viewModel,
                            onNavigateAdd = { navController.navigate("jadwal_form?id=-1") },
                            onNavigateEdit = { editId -> navController.navigate("jadwal_form?id=$editId") }
                        )
                    }
                    composable(
                        route = "jadwal_form?id={id}",
                        arguments = listOf(navArgument("id") { type = NavType.IntType; defaultValue = -1 })
                    ) { backStackEntry ->
                        val id = backStackEntry.arguments?.getInt("id") ?: -1
                        JadwalFormScreen(viewModel = viewModel, jadwalId = id) { navController.popBackStack() }
                    }
                    composable(Screen.Jurnal.route) { JurnalScreen(viewModel) }
                    composable(Screen.MasterData.route) { MasterDataScreen(viewModel) }
                    composable(Screen.Profil.route) { ProfilScreen(viewModel) }
                }
            }
        }

        // Global Pop-Up Snackbar at top of device screen (di atas HP)
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 8.dp, start = 16.dp, end = 16.dp)
        )
    }
}
