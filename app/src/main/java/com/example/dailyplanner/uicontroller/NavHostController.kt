package com.example.dailyplanner.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.dailyplanner.R
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.dailyplanner.apiservice.RetrofitClient
import com.example.dailyplanner.local.TokenManager
import com.example.dailyplanner.repository.AuthRepository
import com.example.dailyplanner.uicontroller.routes.Routes
import com.example.dailyplanner.view.auth.LoginScreen
import com.example.dailyplanner.view.auth.RegisterScreen
import com.example.dailyplanner.viewmodel.AuthViewModel
import com.example.dailyplanner.viewmodel.AuthViewModelFactory
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.example.dailyplanner.local.BiometricHelper
import com.example.dailyplanner.local.GoalDeadlineStore
import com.example.dailyplanner.repository.AiRepository
import com.example.dailyplanner.repository.EvaluationRepository
import com.example.dailyplanner.repository.GoalRepository
import com.example.dailyplanner.repository.RoutineRepository
import com.example.dailyplanner.repository.TaskRepository
import com.example.dailyplanner.view.ProfileScreen
import com.example.dailyplanner.view.evaluation.EvaluationScreen
import com.example.dailyplanner.view.routine.RoutineScreen
import com.example.dailyplanner.view.target.TargetScreen
import com.example.dailyplanner.view.timeline.TimelineScreen
import com.example.dailyplanner.viewmodel.AiViewModel
import com.example.dailyplanner.viewmodel.AiViewModelFactory
import com.example.dailyplanner.viewmodel.EvaluationViewModel
import com.example.dailyplanner.viewmodel.EvaluationViewModelFactory
import com.example.dailyplanner.viewmodel.GoalViewModel
import com.example.dailyplanner.viewmodel.GoalViewModelFactory
import com.example.dailyplanner.viewmodel.RoutineViewModel
import com.example.dailyplanner.viewmodel.RoutineViewModelFactory
import com.example.dailyplanner.viewmodel.TaskViewModel
import com.example.dailyplanner.viewmodel.TaskViewModelFactory

private data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun DailyPlannerNavGraph(
    navController: NavHostController = rememberNavController()
) {

    val context = LocalContext.current.applicationContext
    val tokenManager = remember { TokenManager(context) }
    val authRepository = remember (tokenManager){
        val authApi = RetrofitClient.createAuthApiService(tokenManager)
        AuthRepository(authApi, tokenManager)
    }

    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModelFactory(authRepository)
    )
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(authState.isLoggedIn, authState.user?.id) {
        if (authState.isLoggedIn && authState.user == null) {
            authViewModel.loadProfile()
        }
    }
    val accountCreatedDate = remember(authState.user?.createdAt) {
        isoTimestampToWibDate(authState.user?.createdAt)
    }
    val startDestination = when {
        authState.isLoggedIn && tokenManager.isBiometricEnabled() -> Routes.BIOMETRIC_LOCK
        authState.isLoggedIn -> Routes.TIMELINE
        else -> Routes.LOGIN
    }

    val routineRepository = remember(tokenManager) {
        val routineApi = RetrofitClient.createRoutineApiService(tokenManager)
        RoutineRepository(routineApi)
    }
    val routineViewModel: RoutineViewModel = viewModel(
        factory = RoutineViewModelFactory(routineRepository)
    )

    val taskRepository = remember(tokenManager) {
        val taskApi = RetrofitClient.createTaskApiService(tokenManager)
        TaskRepository(taskApi)
    }
    val taskViewModel: TaskViewModel = viewModel(
        factory = TaskViewModelFactory(taskRepository)
    )

    val goalDeadlineStore = remember(context) { GoalDeadlineStore(context) }
    val goalRepository = remember(tokenManager) {
        val goalApi = RetrofitClient.createGoalApiService(tokenManager)
        GoalRepository(goalApi)
    }
    val goalViewModel: GoalViewModel = viewModel(
        factory = GoalViewModelFactory(goalRepository, goalDeadlineStore)
    )

    val evaluationRepository = remember(tokenManager) {
        val evaluationApi = RetrofitClient.createEvaluationApiService(tokenManager)
        EvaluationRepository(evaluationApi)
    }
    val evaluationViewModel: EvaluationViewModel = viewModel(
        factory = EvaluationViewModelFactory(evaluationRepository)
    )

    val aiRepository = remember(tokenManager) {
        val aiApi = RetrofitClient.createAiApiService(tokenManager)
        AiRepository(aiApi)
    }
    val aiViewModel: AiViewModel = viewModel(
        factory = AiViewModelFactory(aiRepository)
    )

    val resetSessionData: () -> Unit = {
        taskViewModel.resetState()
        routineViewModel.resetState()
        goalViewModel.resetState()
        evaluationViewModel.resetState()
        aiViewModel.resetState()
    }

    val bottomNavItems = listOf(
        BottomNavItem(Routes.TIMELINE, stringResource(R.string.nav_timeline), Icons.Default.Today),
        BottomNavItem(Routes.ROUTINE, stringResource(R.string.nav_routine), Icons.Default.CalendarMonth),
        BottomNavItem(Routes.TARGET, stringResource(R.string.nav_target), Icons.Default.TrackChanges),
        BottomNavItem(Routes.EVALUATION, stringResource(R.string.nav_evaluation), Icons.Default.BarChart),
        BottomNavItem(Routes.PROFILE, stringResource(R.string.nav_profile), Icons.Default.Person)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in bottomNavItems.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    modifier = Modifier
                        .height(dimensionResource(R.dimen.nav_bar_height))
                        .clip(
                            RoundedCornerShape(
                                topStart = dimensionResource(R.dimen.radius_nav_top),
                                topEnd = dimensionResource(R.dimen.radius_nav_top)
                            )
                        ),
                    windowInsets = WindowInsets(0, 0, 0, 0)
                ) {
                    bottomNavItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.BIOMETRIC_LOCK) {
                val activity = LocalContext.current as? FragmentActivity
                var errorText by remember { mutableStateOf<String?>(null) }

                LaunchedEffect(Unit) {
                    if (activity != null) {
                        BiometricHelper.showPrompt(
                            activity = activity,
                            onSuccess = {
                                navController.navigate(Routes.TIMELINE) {
                                    popUpTo(Routes.BIOMETRIC_LOCK) { inclusive = true }
                                }
                            },
                            onError = { msg -> errorText = msg }
                        )
                    }
                }

                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("DailyPlanner Terkunci", style = MaterialTheme.typography.titleLarge)
                    errorText?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = {
                        if (activity != null) {
                            BiometricHelper.showPrompt(
                                activity = activity,
                                onSuccess = {
                                    navController.navigate(Routes.TIMELINE) {
                                        popUpTo(Routes.BIOMETRIC_LOCK) { inclusive = true }
                                    }
                                },
                                onError = { msg -> errorText = msg }
                            )
                        }
                    }) {
                        Text("Buka dengan Biometrik")
                    }
                    TextButton(onClick = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.BIOMETRIC_LOCK) { inclusive = true }
                        }
                    }) {
                        Text("Gunakan Password")
                    }
                }
            }

            composable(Routes.LOGIN) {
                LoginScreen(
                    viewModel = authViewModel,
                    onNavigateToRegister = {
                        navController.navigate(Routes.REGISTER)
                    },
                    onLoginSuccess = {
                        resetSessionData()
                        if (BiometricHelper.isBiometricAvailable(context)) {
                            tokenManager.setBiometricEnabled(true)
                        }
                        navController.navigate(Routes.TIMELINE) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    }
                )
            }



            composable(Routes.REGISTER) {
                RegisterScreen(
                    viewModel = authViewModel,
                    onNavigateToLogin = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Routes.TIMELINE) {
                TimelineScreen(
                    viewModel = taskViewModel,
                    goalViewModel = goalViewModel,
                    aiViewModel = aiViewModel,
                    minDate = accountCreatedDate
                )
            }

            composable(Routes.ROUTINE) {
                RoutineScreen(viewModel = routineViewModel)
            }

            composable(Routes.TARGET) {
                TargetScreen(
                    viewModel = goalViewModel,
                    minDate = accountCreatedDate
                )
            }

            composable(Routes.EVALUATION) {
                EvaluationScreen(viewModel = evaluationViewModel)
            }

            composable(Routes.PROFILE) {
                ProfileScreen(
                    viewModel = authViewModel,
                    onNavigateToLogin = {
                        resetSessionData()
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
    }
}

private fun isoTimestampToWibDate(isoTimestamp: String?): String? {
    if (isoTimestamp.isNullOrBlank()) return null
    val patterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'"
    )
    val wibZone = TimeZone.getTimeZone("Asia/Jakarta")
    val outFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = wibZone
    }
    for (pattern in patterns) {
        try {
            val inFormat = SimpleDateFormat(pattern, Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val parsed = inFormat.parse(isoTimestamp)
            if (parsed != null) return outFormat.format(parsed)
        } catch (_: Exception) {
            // Try next pattern
        }
    }
    return isoTimestamp.take(10).takeIf { Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(it) }
}