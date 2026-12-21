package com.example

import android.net.Uri
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.core.design.KavachTheme
import com.example.core.i18n.AppThemeMode
import com.example.core.i18n.LocalKavachStrings
import com.example.core.i18n.stringsFor
import com.example.core.navigation.KavachRoutes
import com.example.core.network.ConnectivityObserver
import com.example.data.firebase.FirebaseScamAiExplainer
import com.example.data.firebase.KavachAuthManager
import com.example.data.firebase.ScreenshotOcrEngine
import com.example.data.firebase.authStateFlow
import com.example.data.repository.FamilyRepository
import com.example.data.repository.PreferencesRepository
import com.example.data.repository.UserRepository
import com.example.domain.model.ScanSourceType
import com.example.feature.academy.AcademyScreen
import com.example.feature.academy.KnowledgeCheckScreen
import com.example.feature.academy.LearningModuleScreen
import com.example.feature.auth.ForgotPasswordScreen
import com.example.feature.auth.LoginScreen
import com.example.feature.auth.OnboardingScreen
import com.example.feature.auth.SignUpScreen
import com.example.feature.auth.SplashScreen
import com.example.feature.auth.WelcomeScreen
import com.example.feature.callshield.CallShieldScreen
import com.example.feature.emergency.EmergencyCentreScreen
import com.example.feature.emergency.EmergencyVoiceScreen
import com.example.feature.family.CreateFamilyScreen
import com.example.feature.family.FamilyCircleScreen
import com.example.feature.family.FamilyInvitationsScreen
import com.example.feature.family.FamilyMemberDetailsScreen
import com.example.feature.family.FamilyViewModel
import com.example.feature.family.TrustedContactsScreen
import com.example.feature.home.AppSessionViewModel
import com.example.feature.home.HomeScreen
import com.example.feature.privacy.DataExportScreen
import com.example.feature.privacy.DeleteAccountScreen
import com.example.feature.privacy.PrivacyCentreScreen
import com.example.feature.profile.ActivityHistoryScreen
import com.example.feature.profile.EditProfileScreen
import com.example.feature.profile.ProfileScreen
import com.example.feature.scanner.AnalysisResultScreen
import com.example.feature.scanner.DigitalTrustScannerScreen
import com.example.feature.scanner.LinkAnalysisResultScreen
import com.example.feature.scanner.MessageCheckerScreen
import com.example.feature.scanner.ScamDnaScreen
import com.example.feature.scanner.ScannerHubScreen
import com.example.feature.scanner.ScannerViewModel
import com.example.feature.scanner.ScreenshotIntelligenceScreen
import com.example.feature.scanner.ScreenshotOcrReviewScreen
import com.example.feature.settings.AboutKavachScreen
import com.example.feature.settings.HelpSupportScreen
import com.example.feature.settings.LanguageSettingsScreen
import com.example.feature.settings.LegalTermsPrivacyScreen
import com.example.feature.settings.NotificationsScreen
import com.example.feature.settings.ThemeSettingsScreen
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

private data class NavDestinationItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

@Composable
fun KavachApp(
    sharedIncomingText: String? = null,
    onSharedTextConsumed: () -> Unit = {},
    sharedIncomingImageUri: Uri? = null,
    onSharedImageConsumed: () -> Unit = {}
) {
    val context = LocalContext.current
    val appContext = context.applicationContext

    // Reactive Firebase Auth state + one-time silent auto sign-in
    val currentUser by remember { Firebase.auth.authStateFlow() }
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    LaunchedEffect(Unit) {
        KavachAuthManager.attemptSilentAutoSignIn(context)
    }

    // Singleton repositories & engines scoped to application context
    val preferencesRepository = remember(appContext) { PreferencesRepository(appContext) }
    val userRepository = remember(appContext) { UserRepository(appContext) }
    val familyRepository = remember(appContext) { FamilyRepository(appContext) }
    val connectivityObserver = remember(appContext) { ConnectivityObserver(appContext) }
    val aiExplainer = remember { FirebaseScamAiExplainer() }
    val ocrEngine = remember(appContext) { ScreenshotOcrEngine(appContext) }

    val sessionKey = currentUser?.uid ?: "guest"
    // Hoist splash state outside key(sessionKey) so sign-in/out never re-flashes the splash screen.
    var hasShownSplash by rememberSaveable { mutableStateOf(false) }

    // Reset session-scoped ViewModels cleanly on sign-in, sign-out, or account switch
    key(sessionKey) {
        val sessionVm: AppSessionViewModel = viewModel(
            key = "session_$sessionKey",
            factory = object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AppSessionViewModel(
                        currentUserId = currentUser?.uid,
                        preferencesRepository = preferencesRepository,
                        userRepository = userRepository,
                        familyRepository = familyRepository,
                        connectivityObserver = connectivityObserver
                    ) as T
                }
            }
        )

        val familyVm: FamilyViewModel = viewModel(
            key = "family_$sessionKey",
            factory = object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return FamilyViewModel(
                        currentUserId = currentUser?.uid,
                        familyRepository = familyRepository
                    ) as T
                }
            }
        )

        val scannerVm: ScannerViewModel = viewModel(
            key = "scanner_$sessionKey",
            factory = object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ScannerViewModel(
                        aiExplainer = aiExplainer,
                        ocrEngine = ocrEngine
                    ) as T
                }
            }
        )

        // Ensure Firestore profile exists on first verified Google Sign-In
        LaunchedEffect(currentUser?.uid) {
            val user = currentUser
            if (user != null) {
                sessionVm.ensureCloudProfile(user)
            }
        }

        KavachAppShell(
            currentUser = currentUser,
            sessionVm = sessionVm,
            familyVm = familyVm,
            scannerVm = scannerVm,
            aiExplainer = aiExplainer,
            hasShownSplash = hasShownSplash,
            onSplashCompleted = { hasShownSplash = true },
            sharedIncomingText = sharedIncomingText,
            onSharedTextConsumed = onSharedTextConsumed,
            sharedIncomingImageUri = sharedIncomingImageUri,
            onSharedImageConsumed = onSharedImageConsumed
        )
    }
}

@Composable
private fun KavachAppShell(
    currentUser: FirebaseUser?,
    sessionVm: AppSessionViewModel,
    familyVm: FamilyViewModel,
    scannerVm: ScannerViewModel,
    aiExplainer: FirebaseScamAiExplainer,
    hasShownSplash: Boolean,
    onSplashCompleted: () -> Unit,
    sharedIncomingText: String?,
    onSharedTextConsumed: () -> Unit,
    sharedIncomingImageUri: Uri?,
    onSharedImageConsumed: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs by sessionVm.preferences.collectAsStateWithLifecycle()
    val isOnline by sessionVm.isOnline.collectAsStateWithLifecycle()
    val userProfile by sessionVm.userProfile.collectAsStateWithLifecycle()
    val scanHistory by sessionVm.scanHistory.collectAsStateWithLifecycle()
    val trustedContacts by sessionVm.trustedContacts.collectAsStateWithLifecycle()
    val learningProgress by sessionVm.learningProgress.collectAsStateWithLifecycle()
    val sessionError by sessionVm.sessionError.collectAsStateWithLifecycle()
    val statusBanner by sessionVm.statusBanner.collectAsStateWithLifecycle()
    val exportedJson by sessionVm.exportedJson.collectAsStateWithLifecycle()
    val sessionBusy by sessionVm.isBusy.collectAsStateWithLifecycle()

    val families by familyVm.families.collectAsStateWithLifecycle()
    val selectedFamilyId by familyVm.selectedFamilyId.collectAsStateWithLifecycle()
    val members by familyVm.members.collectAsStateWithLifecycle()
    val sentInvitations by familyVm.sentInvitations.collectAsStateWithLifecycle()
    val latestInviteCode by familyVm.latestInviteCode.collectAsStateWithLifecycle()
    val lookedUpInvitation by familyVm.lookedUpInvitation.collectAsStateWithLifecycle()
    val activeAlerts by familyVm.activeAlerts.collectAsStateWithLifecycle()
    val familyError by familyVm.errorMessage.collectAsStateWithLifecycle()
    val familyStatus by familyVm.statusMessage.collectAsStateWithLifecycle()
    val familyBusy by familyVm.isBusy.collectAsStateWithLifecycle()

    val scannerState by scannerVm.uiState.collectAsStateWithLifecycle()

    val strings = remember(prefs.language) { stringsFor(prefs.language) }
    val darkTheme = when (prefs.themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomChrome = currentRoute in KavachRoutes.bottomNavRoutes

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(sessionError, statusBanner) {
        val msg = sessionError ?: statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            sessionVm.clearBanners()
        }
    }

    // Handle Android Share Sheet incoming text -> open Message Checker pre-filled
    LaunchedEffect(sharedIncomingText) {
        if (!sharedIncomingText.isNullOrBlank()) {
            scannerVm.updateMessageInput(sharedIncomingText)
            onSharedTextConsumed()
            navController.navigate(KavachRoutes.MESSAGE_CHECKER) {
                launchSingleTop = true
            }
        }
    }

    // Handle Android Share Sheet incoming image/* -> open Screenshot Intelligence preloaded
    LaunchedEffect(sharedIncomingImageUri) {
        if (sharedIncomingImageUri != null) {
            scannerVm.setScreenshotUri(sharedIncomingImageUri)
            onSharedImageConsumed()
            navController.navigate(KavachRoutes.SCREENSHOT_INTELLIGENCE) {
                launchSingleTop = true
            }
        }
    }

    val completedModuleIds = remember(prefs.localCompletedModuleIds, learningProgress) {
        prefs.localCompletedModuleIds + learningProgress.values
            .filter { it.completionStatus == "COMPLETED" }
            .map { it.moduleId }
    }

    val displayName = userProfile?.displayName?.takeIf { it.isNotBlank() }
        ?: currentUser?.displayName?.takeIf { it.isNotBlank() }
        ?: strings.guestName
    val isAuthenticated = currentUser != null

    val navItems = listOf(
        NavDestinationItem(KavachRoutes.HOME, strings.navHome, Icons.Filled.Home, "nav_home"),
        NavDestinationItem(KavachRoutes.SCAN_HUB, strings.navScan, Icons.Filled.Shield, "nav_scan"),
        NavDestinationItem(KavachRoutes.FAMILY, strings.navFamily, Icons.Filled.Groups, "nav_family"),
        NavDestinationItem(KavachRoutes.ACADEMY, strings.navLearn, Icons.Filled.School, "nav_learn"),
        NavDestinationItem(KavachRoutes.PROFILE, strings.navProfile, Icons.Filled.Person, "nav_profile")
    )

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    CompositionLocalProvider(LocalKavachStrings provides strings) {
        KavachTheme(
            darkTheme = darkTheme,
            useDevanagariFont = prefs.language.usesDevanagari,
            simpleMode = prefs.simpleModeEnabled
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 600.dp

                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (showBottomChrome && !useNavRail) {
                            NavigationBar {
                                navItems.forEach { item ->
                                    NavigationBarItem(
                                        selected = currentRoute == item.route,
                                        onClick = { navigateTopLevel(item.route) },
                                        icon = { Icon(item.icon, contentDescription = item.label) },
                                        label = { Text(item.label) },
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
                        if (showBottomChrome && useNavRail) {
                            NavigationRail {
                                navItems.forEach { item ->
                                    NavigationRailItem(
                                        selected = currentRoute == item.route,
                                        onClick = { navigateTopLevel(item.route) },
                                        icon = { Icon(item.icon, contentDescription = item.label) },
                                        label = { Text(item.label) },
                                        modifier = Modifier.testTag(item.testTag)
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                            NavHost(
                                navController = navController,
                                startDestination = if (hasShownSplash) KavachRoutes.HOME else KavachRoutes.SPLASH
                            ) {
                                // 1. Splash
                                composable(KavachRoutes.SPLASH) {
                                    SplashScreen(
                                        onFinished = {
                                            onSplashCompleted()
                                            val dest = when {
                                                isAuthenticated || prefs.guestModeActive || prefs.onboardingCompleted ->
                                                    KavachRoutes.HOME
                                                else -> KavachRoutes.WELCOME
                                            }
                                            navController.navigate(dest) {
                                                popUpTo(KavachRoutes.SPLASH) { inclusive = true }
                                            }
                                        }
                                    )
                                }

                                // 2. Welcome
                                composable(KavachRoutes.WELCOME) {
                                    WelcomeScreen(
                                        onGetStarted = { navController.navigate(KavachRoutes.ONBOARDING) },
                                        onSignIn = { navController.navigate(KavachRoutes.LOGIN) },
                                        onContinueAsGuest = {
                                            sessionVm.enterGuestMode()
                                            navController.navigate(KavachRoutes.HOME) {
                                                popUpTo(KavachRoutes.WELCOME) { inclusive = true }
                                            }
                                        }
                                    )
                                }

                                // 3. Onboarding
                                composable(KavachRoutes.ONBOARDING) {
                                    OnboardingScreen(
                                        onFinished = {
                                            sessionVm.completeOnboarding()
                                            navController.navigate(KavachRoutes.LOGIN) {
                                                popUpTo(KavachRoutes.WELCOME) { inclusive = true }
                                            }
                                        },
                                        onSkip = {
                                            sessionVm.enterGuestMode()
                                            navController.navigate(KavachRoutes.HOME) {
                                                popUpTo(KavachRoutes.WELCOME) { inclusive = true }
                                            }
                                        }
                                    )
                                }

                                // 4. Login
                                composable(KavachRoutes.LOGIN) {
                                    LoginScreen(
                                        onAuthenticated = { user ->
                                            sessionVm.exitGuestMode()
                                            sessionVm.ensureCloudProfile(user)
                                            navController.navigate(KavachRoutes.HOME) {
                                                popUpTo(0) { inclusive = true }
                                            }
                                        },
                                        onContinueAsGuest = {
                                            sessionVm.enterGuestMode()
                                            navController.navigate(KavachRoutes.HOME) {
                                                popUpTo(0) { inclusive = true }
                                            }
                                        },
                                        onNavigateSignUp = { navController.navigate(KavachRoutes.SIGN_UP) },
                                        onNavigateForgotPassword = { navController.navigate(KavachRoutes.FORGOT_PASSWORD) },
                                        onBack = if (navController.previousBackStackEntry != null) {
                                            { navController.popBackStack() }
                                        } else null
                                    )
                                }

                                // 5. Sign Up
                                composable(KavachRoutes.SIGN_UP) {
                                    SignUpScreen(
                                        onAuthenticated = { user ->
                                            sessionVm.exitGuestMode()
                                            sessionVm.ensureCloudProfile(user)
                                            navController.navigate(KavachRoutes.HOME) {
                                                popUpTo(0) { inclusive = true }
                                            }
                                        },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                // 6. Forgot Password
                                composable(KavachRoutes.FORGOT_PASSWORD) {
                                    ForgotPasswordScreen(onBack = { navController.popBackStack() })
                                }

                                // 7. Home Dashboard
                                composable(KavachRoutes.HOME) {
                                    HomeScreen(
                                        displayName = displayName,
                                        isAuthenticated = isAuthenticated,
                                        isOnline = isOnline,
                                        recentChecks = scanHistory,
                                        families = families,
                                        completedModulesCount = completedModuleIds.size,
                                        onCheckMessage = { navController.navigate(KavachRoutes.MESSAGE_CHECKER) },
                                        onCheckLink = { navController.navigate(KavachRoutes.DIGITAL_TRUST_SCANNER) },
                                        onScreenshotCheck = { navController.navigate(KavachRoutes.SCREENSHOT_INTELLIGENCE) },
                                        onCallShield = { navController.navigate(KavachRoutes.CALL_SHIELD) },
                                        onOpenFamily = { navigateTopLevel(KavachRoutes.FAMILY) },
                                        onOpenAcademy = { navigateTopLevel(KavachRoutes.ACADEMY) },
                                        onOpenEmergency = { navController.navigate(KavachRoutes.EMERGENCY_CENTRE) },
                                        onOpenActivity = { navController.navigate(KavachRoutes.ACTIVITY_HISTORY) },
                                        onOpenNotifications = { navController.navigate(KavachRoutes.NOTIFICATIONS) },
                                        onOpenProfile = { navigateTopLevel(KavachRoutes.PROFILE) },
                                        onSignInPrompt = { navController.navigate(KavachRoutes.LOGIN) }
                                    )
                                }

                                // 8. Scan Hub
                                composable(KavachRoutes.SCAN_HUB) {
                                    ScannerHubScreen(
                                        isOnline = isOnline,
                                        onOpenMessageChecker = { navController.navigate(KavachRoutes.MESSAGE_CHECKER) },
                                        onOpenScreenshotIntelligence = { navController.navigate(KavachRoutes.SCREENSHOT_INTELLIGENCE) },
                                        onOpenDigitalTrustScanner = { navController.navigate(KavachRoutes.DIGITAL_TRUST_SCANNER) },
                                        onOpenCallShield = { navController.navigate(KavachRoutes.CALL_SHIELD) },
                                        onOpenEmergency = { navController.navigate(KavachRoutes.EMERGENCY_CENTRE) }
                                    )
                                }

                                // 9. Message Checker
                                composable(KavachRoutes.MESSAGE_CHECKER) {
                                    MessageCheckerScreen(
                                        messageInput = scannerState.messageInput,
                                        isOnline = isOnline,
                                        onInputChange = scannerVm::updateMessageInput,
                                        onClear = scannerVm::clearMessageInput,
                                        onAnalyze = {
                                            scannerVm.analyzeMessage(sourceType = ScanSourceType.MESSAGE) { result ->
                                                sessionVm.recordScanMetadataIfConsented(
                                                    category = result.category,
                                                    indicatorCodes = result.indicators.map { it.type.code },
                                                    sourceType = ScanSourceType.MESSAGE,
                                                    usedAi = false,
                                                    title = "Message Check"
                                                )
                                                navController.navigate(KavachRoutes.ANALYSIS_RESULT)
                                            }
                                        },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                // 10. Analysis Result
                                composable(KavachRoutes.ANALYSIS_RESULT) {
                                    AnalysisResultScreen(
                                        assessment = scannerState.currentAssessment,
                                        aiState = scannerState.aiState,
                                        isOnline = isOnline,
                                        aiConsentDefaultOn = prefs.consentCloudAiAnalysis,
                                        language = prefs.language,
                                        sourceText = if (scannerState.currentAssessment?.sourceType == ScanSourceType.SCREENSHOT) {
                                            scannerState.ocrExtractedText
                                        } else {
                                            scannerState.messageInput
                                        },
                                        onRequestAiExplanation = {
                                            scannerVm.requestAiExplanation(prefs.language) { updated ->
                                                sessionVm.recordScanMetadataIfConsented(
                                                    category = updated.category,
                                                    indicatorCodes = updated.indicators.map { it.type.code },
                                                    sourceType = updated.sourceType,
                                                    usedAi = true,
                                                    title = "${updated.sourceType.name.lowercase().replaceFirstChar { it.uppercase() }} Check (AI)"
                                                )
                                            }
                                        },
                                        onOpenScamDna = { navController.navigate(KavachRoutes.SCAM_DNA) },
                                        onOpenEmergency = { navController.navigate(KavachRoutes.EMERGENCY_CENTRE) },
                                        onCheckAnother = {
                                            scannerVm.clearMessageInput()
                                            navController.popBackStack()
                                        },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                // 11. Scam DNA
                                composable(KavachRoutes.SCAM_DNA) {
                                    ScamDnaScreen(
                                        assessment = scannerState.currentAssessment,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                // 12. Screenshot Intelligence
                                composable(KavachRoutes.SCREENSHOT_INTELLIGENCE) {
                                    ScreenshotIntelligenceScreen(
                                        selectedUri = scannerState.selectedScreenshotUri,
                                        isRunningOcr = scannerState.isRunningOcr,
                                        ocrError = scannerState.ocrError,
                                        onSelectUri = scannerVm::setScreenshotUri,
                                        onRunOcr = {
                                            scannerVm.runScreenshotOcr(preferDevanagari = prefs.language.usesDevanagari) {
                                                navController.navigate(KavachRoutes.SCREENSHOT_OCR_REVIEW)
                                            }
                                        },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                // 13. Screenshot OCR Review
                                composable(KavachRoutes.SCREENSHOT_OCR_REVIEW) {
                                    ScreenshotOcrReviewScreen(
                                        extractedText = scannerState.ocrExtractedText,
                                        onTextChange = scannerVm::updateOcrExtractedText,
                                        onAnalyseExtracted = {
                                            scannerVm.analyzeMessage(
                                                textOverride = scannerState.ocrExtractedText,
                                                sourceType = ScanSourceType.SCREENSHOT
                                            ) { result ->
                                                sessionVm.recordScanMetadataIfConsented(
                                                    category = result.category,
                                                    indicatorCodes = result.indicators.map { it.type.code },
                                                    sourceType = ScanSourceType.SCREENSHOT,
                                                    usedAi = false,
                                                    title = "Screenshot OCR Check"
                                                )
                                                navController.navigate(KavachRoutes.ANALYSIS_RESULT)
                                            }
                                        },
                                        onScanAgain = { navController.popBackStack() },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                // 14. Digital Trust Scanner
                                composable(KavachRoutes.DIGITAL_TRUST_SCANNER) {
                                    DigitalTrustScannerScreen(
                                        urlInput = scannerState.urlInput,
                                        onUrlChange = scannerVm::updateUrlInput,
                                        onInspect = {
                                            scannerVm.inspectUrl { res ->
                                                sessionVm.recordScanMetadataIfConsented(
                                                    category = res.category,
                                                    indicatorCodes = res.indicators.map { it.type.code },
                                                    sourceType = ScanSourceType.LINK,
                                                    usedAi = false,
                                                    title = "Link Check (${res.registrableDomain.ifBlank { "URL" }})"
                                                )
                                                navController.navigate(KavachRoutes.LINK_ANALYSIS_RESULT)
                                            }
                                        },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                // 15. Link Analysis Result
                                composable(KavachRoutes.LINK_ANALYSIS_RESULT) {
                                    LinkAnalysisResultScreen(
                                        result = scannerState.linkInspectionResult,
                                        onInspectAnother = {
                                            scannerVm.updateUrlInput("")
                                            navController.popBackStack()
                                        },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                // 16. Manual Call Shield
                                composable(KavachRoutes.CALL_SHIELD) {
                                    val category = scannerVm.evaluateCallShieldCategory(scannerState.callShieldAnswers)
                                    CallShieldScreen(
                                        questions = scannerVm.callShieldQuestions,
                                        answers = scannerState.callShieldAnswers,
                                        category = category,
                                        onAnswer = scannerVm::answerCallShieldQuestion,
                                        onReset = scannerVm::resetCallShield,
                                        onOpenEmergency = { navController.navigate(KavachRoutes.EMERGENCY_CENTRE) },
                                        onBack = { navController.popBackStack() },
                                        language = prefs.language,
                                        customPanicPhrase = prefs.customPanicPhrase,
                                        onSaveCustomPanicPhrase = sessionVm::setCustomPanicPhrase,
                                        onOpenEmergencyVoice = { navController.navigate(KavachRoutes.EMERGENCY_VOICE) }
                                    )
                                }

                                // 17. Family Circle
                                composable(KavachRoutes.FAMILY) {
                                    FamilyCircleScreen(
                                        currentUserId = currentUser?.uid,
                                        families = families,
                                        selectedFamilyId = selectedFamilyId,
                                        members = members,
                                        alerts = activeAlerts,
                                        errorMessage = familyError,
                                        statusMessage = familyStatus,
                                        isBusy = familyBusy,
                                        onSelectFamily = familyVm::selectFamily,
                                        onUpdateMyPermissions = familyVm::updateMyPermissions,
                                        onPostAlert = familyVm::postSafetyAlert,
                                        onOpenCreateFamily = { navController.navigate(KavachRoutes.CREATE_FAMILY) },
                                        onOpenInvitations = { navController.navigate(KavachRoutes.FAMILY_INVITATIONS) },
                                        onOpenMemberDetails = { famId, uid ->
                                            navController.navigate(KavachRoutes.familyMemberDetails(famId, uid))
                                        },
                                        onOpenTrustedContacts = { navController.navigate(KavachRoutes.TRUSTED_CONTACTS) },
                                        onSignInPrompt = { navController.navigate(KavachRoutes.LOGIN) },
                                        onDismissMessages = familyVm::clearMessages
                                    )
                                }

                                // 18. Create Family
                                composable(KavachRoutes.CREATE_FAMILY) {
                                    CreateFamilyScreen(
                                        isBusy = familyBusy,
                                        errorMessage = familyError,
                                        onCreate = { name ->
                                            familyVm.createFamily(name) { navController.popBackStack() }
                                        },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                // 19. Family Invitations
                                composable(KavachRoutes.FAMILY_INVITATIONS) {
                                    val activeFamily = families.firstOrNull { it.familyId == selectedFamilyId } ?: families.firstOrNull()
                                    FamilyInvitationsScreen(
                                        currentUserId = currentUser?.uid,
                                        activeFamily = activeFamily,
                                        sentInvitations = sentInvitations,
                                        latestInviteCode = latestInviteCode,
                                        lookedUpInvitation = lookedUpInvitation,
                                        isBusy = familyBusy,
                                        errorMessage = familyError,
                                        statusMessage = familyStatus,
                                        onSendInvitation = familyVm::sendInvitation,
                                        onLookupCode = familyVm::lookupInviteCode,
                                        onAcceptInvitation = { inv ->
                                            familyVm.acceptInvitation(inv) { navController.popBackStack() }
                                        },
                                        onDeclineInvitation = familyVm::declineInvitation,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                // 20. Family Member Details
                                composable(
                                    route = KavachRoutes.FAMILY_MEMBER_DETAILS,
                                    arguments = listOf(
                                        navArgument("familyId") { type = NavType.StringType },
                                        navArgument("memberUid") { type = NavType.StringType }
                                    )
                                ) { entry ->
                                    val famId = entry.arguments?.getString("familyId")
                                    val memUid = entry.arguments?.getString("memberUid")
                                    val family = families.firstOrNull { it.familyId == famId }
                                    val member = members.firstOrNull { it.uid == memUid }
                                    FamilyMemberDetailsScreen(
                                        currentUserId = currentUser?.uid,
                                        family = family,
                                        member = member,
                                        isBusy = familyBusy,
                                        onRemoveMember = { fam, targetUid ->
                                            familyVm.removeMember(fam, targetUid) { navController.popBackStack() }
                                        },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                // 21. Trusted Contacts
                                composable(KavachRoutes.TRUSTED_CONTACTS) {
                                    TrustedContactsScreen(
                                        isAuthenticated = isAuthenticated,
                                        contacts = trustedContacts,
                                        onSaveContact = sessionVm::saveTrustedContact,
                                        onDeleteContact = sessionVm::deleteTrustedContact,
                                        onSignInPrompt = { navController.navigate(KavachRoutes.LOGIN) },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                // 22. Human Firewall Academy
                                composable(KavachRoutes.ACADEMY) {
                                    AcademyScreen(
                                        completedModuleIds = completedModuleIds,
                                        onOpenModule = { modId ->
                                            navController.navigate(KavachRoutes.learningModule(modId))
                                        }
                                    )
                                }

                                // 23. Learning Module
                                composable(
                                    route = KavachRoutes.LEARNING_MODULE,
                                    arguments = listOf(navArgument("moduleId") { type = NavType.StringType })
                                ) { entry ->
                                    val modId = entry.arguments?.getString("moduleId").orEmpty()
                                    LearningModuleScreen(
                                        moduleId = modId,
                                        isCompleted = completedModuleIds.contains(modId),
                                        language = prefs.language,
                                        onTakeKnowledgeCheck = { id ->
                                            navController.navigate(KavachRoutes.knowledgeCheck(id))
                                        },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                // 24. Knowledge Check
                                composable(
                                    route = KavachRoutes.KNOWLEDGE_CHECK,
                                    arguments = listOf(navArgument("moduleId") { type = NavType.StringType })
                                ) { entry ->
                                    val modId = entry.arguments?.getString("moduleId").orEmpty()
                                    KnowledgeCheckScreen(
                                        moduleId = modId,
                                        onCompleted = { id, score ->
                                            sessionVm.saveAcademyProgress(id, completed = true, progress = 100, quizScore = score)
                                        },
                                        onBack = {
                                            navController.popBackStack(KavachRoutes.ACADEMY, inclusive = false)
                                        }
                                    )
                                }

                                // 25. Emergency Response Centre
                                composable(KavachRoutes.EMERGENCY_CENTRE) {
                                    EmergencyCentreScreen(
                                        onOpenEmergencyVoice = {
                                            navController.navigate(KavachRoutes.EMERGENCY_VOICE)
                                        },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                // 25b. Emergency Voice Assistant
                                composable(KavachRoutes.EMERGENCY_VOICE) {
                                    EmergencyVoiceScreen(
                                        language = prefs.language,
                                        isOnline = isOnline,
                                        consentCloudAi = prefs.consentCloudAiAnalysis,
                                        aiExplainer = aiExplainer,
                                        onEnableCloudAiConsent = {
                                            sessionVm.updatePrivacyConsents(
                                                saveMetadata = prefs.consentSaveScanMetadata,
                                                allowCloudAi = true
                                            )
                                        },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                // 26. Activity History
                                composable(KavachRoutes.ACTIVITY_HISTORY) {
                                    ActivityHistoryScreen(
                                        isAuthenticated = isAuthenticated,
                                        records = scanHistory,
                                        isBusy = sessionBusy,
                                        onClearHistory = sessionVm::clearHistory,
                                        onSignInPrompt = { navController.navigate(KavachRoutes.LOGIN) },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                // 27. Profile
                                composable(KavachRoutes.PROFILE) {
                                    ProfileScreen(
                                        displayName = displayName,
                                        email = userProfile?.email ?: currentUser?.email,
                                        isAuthenticated = isAuthenticated,
                                        currentLanguage = prefs.language,
                                        currentTheme = prefs.themeMode,
                                        onOpenEditProfile = { navController.navigate(KavachRoutes.EDIT_PROFILE) },
                                        onOpenActivityHistory = { navController.navigate(KavachRoutes.ACTIVITY_HISTORY) },
                                        onOpenTrustedContacts = { navController.navigate(KavachRoutes.TRUSTED_CONTACTS) },
                                        onOpenNotifications = { navController.navigate(KavachRoutes.NOTIFICATIONS) },
                                        onOpenPrivacyCentre = { navController.navigate(KavachRoutes.PRIVACY_CENTRE) },
                                        onOpenLanguage = { navController.navigate(KavachRoutes.LANGUAGE_SETTINGS) },
                                        onOpenTheme = { navController.navigate(KavachRoutes.THEME_SETTINGS) },
                                        onOpenEmergency = { navController.navigate(KavachRoutes.EMERGENCY_CENTRE) },
                                        onOpenHelpSupport = { navController.navigate(KavachRoutes.HELP_SUPPORT) },
                                        onOpenAbout = { navController.navigate(KavachRoutes.ABOUT_KAVACH) },
                                        onOpenTermsPrivacy = { navController.navigate(KavachRoutes.LEGAL_TERMS_PRIVACY) },
                                        onSignIn = { navController.navigate(KavachRoutes.LOGIN) },
                                        onSignOut = {
                                            scope.launch {
                                                KavachAuthManager.signOut(context)
                                                sessionVm.enterGuestMode()
                                            }
                                        }
                                    )
                                }

                                // 28. Edit Profile
                                composable(KavachRoutes.EDIT_PROFILE) {
                                    EditProfileScreen(
                                        initialDisplayName = displayName,
                                        email = userProfile?.email ?: currentUser?.email,
                                        isBusy = sessionBusy,
                                        onSave = { newName ->
                                            sessionVm.updateDisplayName(newName) { ok ->
                                                if (ok) navController.popBackStack()
                                            }
                                        },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                // 29. Notifications
                                composable(KavachRoutes.NOTIFICATIONS) {
                                    NotificationsScreen(
                                        notifyFamilyInvites = prefs.notifyFamilyInvites,
                                        notifyFamilyAlerts = prefs.notifyFamilyAlerts,
                                        notifyLearningReminders = prefs.notifyLearningReminders,
                                        notifyProductUpdates = prefs.notifyProductUpdates,
                                        onUpdatePrefs = sessionVm::updateNotificationPrefs,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                // 30. Privacy Centre
                                composable(KavachRoutes.PRIVACY_CENTRE) {
                                    PrivacyCentreScreen(
                                        isAuthenticated = isAuthenticated,
                                        consentSaveScanMetadata = prefs.consentSaveScanMetadata,
                                        consentCloudAiAnalysis = prefs.consentCloudAiAnalysis,
                                        onUpdateConsents = sessionVm::updatePrivacyConsents,
                                        onOpenDataExport = { navController.navigate(KavachRoutes.DATA_EXPORT) },
                                        onOpenDeleteAccount = { navController.navigate(KavachRoutes.DELETE_ACCOUNT) },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                // 31. Data Export
                                composable(KavachRoutes.DATA_EXPORT) {
                                    DataExportScreen(
                                        isAuthenticated = isAuthenticated,
                                        isBusy = sessionBusy,
                                        exportedJson = exportedJson,
                                        onGenerateExport = sessionVm::exportUserData,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                // 32. Delete Account
                                composable(KavachRoutes.DELETE_ACCOUNT) {
                                    DeleteAccountScreen(
                                        isAuthenticated = isAuthenticated,
                                        isBusy = sessionBusy,
                                        errorMessage = sessionError,
                                        onConfirmDelete = {
                                            sessionVm.deleteAccount {
                                                scope.launch {
                                                    KavachAuthManager.signOut(context)
                                                }
                                                navController.navigate(KavachRoutes.WELCOME) {
                                                    popUpTo(0) { inclusive = true }
                                                }
                                            }
                                        },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                // 33. Language Settings
                                composable(KavachRoutes.LANGUAGE_SETTINGS) {
                                    LanguageSettingsScreen(
                                        currentLanguage = prefs.language,
                                        onSelectLanguage = sessionVm::setLanguage,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                // 34. Theme Settings
                                composable(KavachRoutes.THEME_SETTINGS) {
                                    ThemeSettingsScreen(
                                        currentTheme = prefs.themeMode,
                                        simpleModeEnabled = prefs.simpleModeEnabled,
                                        onToggleSimpleMode = sessionVm::setSimpleMode,
                                        onSelectTheme = sessionVm::setThemeMode,
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                // 35. Help & Support
                                composable(KavachRoutes.HELP_SUPPORT) {
                                    HelpSupportScreen(onBack = { navController.popBackStack() })
                                }

                                // 36. About Kavach & Legal Terms/Privacy
                                composable(KavachRoutes.ABOUT_KAVACH) {
                                    AboutKavachScreen(onBack = { navController.popBackStack() })
                                }
                                composable(KavachRoutes.LEGAL_TERMS_PRIVACY) {
                                    LegalTermsPrivacyScreen(onBack = { navController.popBackStack() })
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
