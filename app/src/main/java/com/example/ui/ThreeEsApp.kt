package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.ai.AiGenerationState
import com.example.ui.navigation.AppRoutes
import com.example.ui.screens.AcademyScreen
import com.example.ui.screens.AlagaScreen
import com.example.ui.screens.BackupSettingsScreen
import com.example.ui.screens.BudgetScreen
import com.example.ui.screens.BusinessCoachScreen
import com.example.ui.screens.BusinessHubScreen
import com.example.ui.screens.CateringScreen
import com.example.ui.screens.CourseDetailScreen
import com.example.ui.screens.CustomerCrmScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DecorationScreen
import com.example.ui.screens.DocumentGeneratorScreen
import com.example.ui.screens.EventPlannerScreen
import com.example.ui.screens.MixologyScreen
import com.example.ui.screens.SocialMediaScreen
import com.example.ui.screens.StudiosHubScreen
import com.example.ui.screens.SuperAiScreen
import com.example.ui.screens.UsheringScreen
import com.example.ui.theme.ImperialGold

private data class TopNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
)

@Composable
fun ThreeEsApp(viewModel: ThreeEsViewModel = viewModel()) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppRoutes.DASHBOARD

    val userPrefs by viewModel.userPreferences.collectAsStateWithLifecycle()
    val savedProjects by viewModel.savedProjects.collectAsStateWithLifecycle()
    val budgets by viewModel.budgets.collectAsStateWithLifecycle()
    val customers by viewModel.customers.collectAsStateWithLifecycle()
    val docs by viewModel.generatedDocs.collectAsStateWithLifecycle()
    val academyProgress by viewModel.academyProgress.collectAsStateWithLifecycle()
    val recentActivities by viewModel.recentActivities.collectAsStateWithLifecycle()
    val aiCacheCount by viewModel.aiCacheCount.collectAsStateWithLifecycle()
    val aiStates by viewModel.aiStates.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val chatLoading by viewModel.chatLoading.collectAsStateWithLifecycle()
    val chatError by viewModel.chatError.collectAsStateWithLifecycle()
    val statusToast by viewModel.statusToast.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusToast) {
        statusToast?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearStatusToast()
        }
    }

    val topTabs = remember {
        listOf(
            TopNavTab(AppRoutes.DASHBOARD, "Palace", Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "nav_palace"),
            TopNavTab(AppRoutes.STUDIOS_HUB, "Studios", Icons.Filled.Palette, Icons.Outlined.Palette, "nav_studios"),
            TopNavTab(AppRoutes.ACADEMY, "Academy", Icons.Filled.School, Icons.Outlined.School, "nav_academy"),
            TopNavTab(AppRoutes.BUSINESS_HUB, "Business", Icons.Filled.BusinessCenter, Icons.Outlined.BusinessCenter, "nav_business"),
            TopNavTab(AppRoutes.SUPER_AI, "Super AI", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_super_ai"),
        )
    }

    val isTopLevel = topTabs.any { it.route == currentRoute }

    fun navigateTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail && isTopLevel) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.background,
                        tonalElevation = 2.dp
                    ) {
                        topTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ImperialGold,
                                    selectedTextColor = MaterialTheme.colorScheme.onBackground,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(tab.tag)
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
                if (useRail && isTopLevel) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        topTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = AppRoutes.DASHBOARD,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 840.dp)
                    ) {
                        composable(AppRoutes.DASHBOARD) {
                            DashboardScreen(
                                userPrefs = userPrefs,
                                savedProjects = savedProjects,
                                recentActivities = recentActivities,
                                budgetCount = budgets.size,
                                customerCount = customers.size,
                                certCount = academyProgress.count { it.certificateIssued },
                                onNavigate = { route ->
                                    if (topTabs.any { it.route == route }) navigateTopTab(route)
                                    else navController.navigate(route)
                                },
                                onDeleteProject = viewModel::deleteProject
                            )
                        }

                        composable(AppRoutes.STUDIOS_HUB) {
                            StudiosHubScreen(
                                userPrefs = userPrefs,
                                onNavigate = { navController.navigate(it) }
                            )
                        }

                        composable(AppRoutes.ACADEMY) {
                            AcademyScreen(
                                userPrefs = userPrefs,
                                progressList = academyProgress,
                                onOpenCourse = { id -> navController.navigate(AppRoutes.courseDetail(id)) }
                            )
                        }

                        composable(AppRoutes.BUSINESS_HUB) {
                            BusinessHubScreen(
                                userPrefs = userPrefs,
                                budgetCount = budgets.size,
                                docCount = docs.size,
                                customerCount = customers.size,
                                onNavigate = { navController.navigate(it) }
                            )
                        }

                        composable(AppRoutes.SUPER_AI) {
                            SuperAiScreen(
                                messages = chatMessages,
                                isLoading = chatLoading,
                                errorMessage = chatError,
                                userPrefs = userPrefs,
                                onSendMessage = viewModel::sendChatMessage,
                                onClearChat = viewModel::clearChat,
                                onSaveReplyAsProject = { reply ->
                                    viewModel.saveProject(
                                        moduleType = "SUPER_AI",
                                        title = "Super AI Brief",
                                        subtitle = reply.take(48),
                                        content = reply
                                    )
                                }
                            )
                        }

                        composable(AppRoutes.EVENT_PLANNER) {
                            val key = "EVENT_PLANNER"
                            EventPlannerScreen(
                                aiState = aiStates[key] ?: AiGenerationState.Idle,
                                userPrefs = userPrefs,
                                onBack = { navController.popBackStack() },
                                onGenerate = { prompt, force -> viewModel.generateForModule(key, prompt, force) },
                                onRetry = { viewModel.retryModule(key) },
                                onSaveProject = { t, s, c, b -> viewModel.saveProject(key, t, s, c, b) },
                                onMessage = viewModel::showMessage
                            )
                        }

                        composable(AppRoutes.CATERING) {
                            val key = "CATERING"
                            CateringScreen(
                                aiState = aiStates[key] ?: AiGenerationState.Idle,
                                userPrefs = userPrefs,
                                onBack = { navController.popBackStack() },
                                onGenerate = { prompt, force -> viewModel.generateForModule(key, prompt, force) },
                                onRetry = { viewModel.retryModule(key) },
                                onSaveProject = { t, s, c, b -> viewModel.saveProject(key, t, s, c, b) },
                                onMessage = viewModel::showMessage
                            )
                        }

                        composable(AppRoutes.DECORATION) {
                            val key = "DECORATION"
                            DecorationScreen(
                                aiState = aiStates[key] ?: AiGenerationState.Idle,
                                userPrefs = userPrefs,
                                onBack = { navController.popBackStack() },
                                onGenerate = { prompt, force -> viewModel.generateForModule(key, prompt, force) },
                                onRetry = { viewModel.retryModule(key) },
                                onSaveProject = { t, s, c, b -> viewModel.saveProject(key, t, s, c, b) },
                                onMessage = viewModel::showMessage
                            )
                        }

                        composable(AppRoutes.BUDGET) {
                            val key = "BUDGET_AI"
                            BudgetScreen(
                                savedBudgets = budgets,
                                aiState = aiStates[key] ?: AiGenerationState.Idle,
                                userPrefs = userPrefs,
                                onBack = { navController.popBackStack() },
                                onSaveBudget = viewModel::saveBudget,
                                onDeleteBudget = viewModel::deleteBudget,
                                onAnalyzeWithAi = { prompt, force -> viewModel.generateForModule(key, prompt, force) },
                                onRetryAi = { viewModel.retryModule(key) },
                                onSaveProject = { t, s, c, b -> viewModel.saveProject(key, t, s, c, b) },
                                onMessage = viewModel::showMessage
                            )
                        }

                        composable(AppRoutes.USHERING) {
                            val key = "USHERING"
                            UsheringScreen(
                                aiState = aiStates[key] ?: AiGenerationState.Idle,
                                userPrefs = userPrefs,
                                onBack = { navController.popBackStack() },
                                onGenerate = { prompt, force -> viewModel.generateForModule(key, prompt, force) },
                                onRetry = { viewModel.retryModule(key) },
                                onSaveProject = { t, s, c, b -> viewModel.saveProject(key, t, s, c, b) },
                                onMessage = viewModel::showMessage
                            )
                        }

                        composable(AppRoutes.ALAGA) {
                            val key = "ALAGA"
                            AlagaScreen(
                                aiState = aiStates[key] ?: AiGenerationState.Idle,
                                userPrefs = userPrefs,
                                onBack = { navController.popBackStack() },
                                onGenerate = { prompt, force -> viewModel.generateForModule(key, prompt, force) },
                                onRetry = { viewModel.retryModule(key) },
                                onSaveProject = { t, s, c, b -> viewModel.saveProject(key, t, s, c, b) },
                                onMessage = viewModel::showMessage
                            )
                        }

                        composable(AppRoutes.MIXOLOGY) {
                            val key = "MIXOLOGY"
                            MixologyScreen(
                                aiState = aiStates[key] ?: AiGenerationState.Idle,
                                userPrefs = userPrefs,
                                onBack = { navController.popBackStack() },
                                onGenerate = { prompt, force -> viewModel.generateForModule(key, prompt, force) },
                                onRetry = { viewModel.retryModule(key) },
                                onSaveProject = { t, s, c, b -> viewModel.saveProject(key, t, s, c, b) },
                                onMessage = viewModel::showMessage
                            )
                        }

                        composable(
                            route = AppRoutes.COURSE_DETAIL,
                            arguments = listOf(navArgument("courseId") { type = NavType.StringType })
                        ) { entry ->
                            val courseId = entry.arguments?.getString("courseId").orEmpty()
                            val key = "ACADEMY_$courseId"
                            CourseDetailScreen(
                                courseId = courseId,
                                progress = academyProgress.find { it.courseId == courseId },
                                aiState = aiStates[key] ?: AiGenerationState.Idle,
                                userPrefs = userPrefs,
                                onBack = { navController.popBackStack() },
                                onToggleLesson = { idx -> viewModel.toggleAcademyLesson(courseId, idx) },
                                onSubmitAssignment = { txt -> viewModel.submitAcademyAssignment(courseId, txt) },
                                onSubmitQuiz = { score -> viewModel.submitAcademyQuiz(courseId, score) },
                                onGenerateAiTutor = { prompt, force -> viewModel.generateForModule(key, prompt, force) },
                                onRetryAi = { viewModel.retryModule(key) },
                                onSaveAiNote = { title, subtitle, content ->
                                    viewModel.saveProject(key, title, subtitle, content)
                                },
                                onIssueCertificate = { viewModel.issueAcademyCertificateToDocs(courseId) },
                                onOpenDocuments = { navController.navigate(AppRoutes.DOCUMENT_GENERATOR) },
                                onMessage = viewModel::showMessage
                            )
                        }

                        composable(AppRoutes.BUSINESS_COACH) {
                            val key = "BUSINESS_COACH"
                            BusinessCoachScreen(
                                aiState = aiStates[key] ?: AiGenerationState.Idle,
                                userPrefs = userPrefs,
                                onBack = { navController.popBackStack() },
                                onGenerate = { prompt, force -> viewModel.generateForModule(key, prompt, force) },
                                onRetry = { viewModel.retryModule(key) },
                                onSaveProject = { t, s, c, b -> viewModel.saveProject(key, t, s, c, b) },
                                onMessage = viewModel::showMessage
                            )
                        }

                        composable(AppRoutes.DOCUMENT_GENERATOR) {
                            val key = "DOCUMENT_GENERATOR"
                            DocumentGeneratorScreen(
                                savedDocs = docs,
                                aiState = aiStates[key] ?: AiGenerationState.Idle,
                                userPrefs = userPrefs,
                                onBack = { navController.popBackStack() },
                                onGenerate = { prompt, force -> viewModel.generateForModule(key, prompt, force) },
                                onRetry = { viewModel.retryModule(key) },
                                onSaveDocument = viewModel::saveGeneratedDocument,
                                onDeleteDocument = viewModel::deleteDocument,
                                onExportPdf = { doc -> viewModel.exportDocPdf(context, doc) },
                                onPrintDoc = { doc -> viewModel.printDoc(context, doc) },
                                onMessage = viewModel::showMessage
                            )
                        }

                        composable(AppRoutes.SOCIAL_MEDIA) {
                            val key = "SOCIAL_MEDIA"
                            SocialMediaScreen(
                                aiState = aiStates[key] ?: AiGenerationState.Idle,
                                userPrefs = userPrefs,
                                onBack = { navController.popBackStack() },
                                onGenerate = { prompt, force -> viewModel.generateForModule(key, prompt, force) },
                                onRetry = { viewModel.retryModule(key) },
                                onSaveProject = { t, s, c, b -> viewModel.saveProject(key, t, s, c, b) },
                                onMessage = viewModel::showMessage
                            )
                        }

                        composable(AppRoutes.CUSTOMER_CRM) {
                            CustomerCrmScreen(
                                customers = customers,
                                userPrefs = userPrefs,
                                onBack = { navController.popBackStack() },
                                onSaveCustomer = viewModel::saveCustomer,
                                onDeleteCustomer = viewModel::deleteCustomer,
                                onExportCsv = { viewModel.exportCustomersCsv(context) }
                            )
                        }

                        composable(AppRoutes.BACKUP_SETTINGS) {
                            BackupSettingsScreen(
                                userPrefs = userPrefs,
                                aiCacheCount = aiCacheCount,
                                onBack = { navController.popBackStack() },
                                onSaveProfile = viewModel::updateBrandProfile,
                                onToggleCache = viewModel::toggleCache,
                                onClearCache = viewModel::clearCache,
                                onExportBackup = { viewModel.exportFullBackup(context) },
                                onImportBackupJson = viewModel::importBackupJson
                            )
                        }
                    }
                }
            }
        }
    }
}
