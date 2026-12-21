package com.example.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.design.KavachCard
import com.example.core.design.KavachElectricBlue
import com.example.core.design.KavachLogoMark
import com.example.core.design.KavachMidnight
import com.example.core.design.KavachNavy
import com.example.core.design.KavachPrimaryButton
import com.example.core.design.KavachSecondaryButton
import com.example.core.design.KavachTopBar
import com.example.core.design.LocalKavachColors
import com.example.core.design.PrivacyNoticeBanner
import com.example.core.i18n.LocalKavachStrings
import com.example.data.firebase.GoogleSignInOutcome
import com.example.data.firebase.KavachAuthManager
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    val s = LocalKavachStrings.current
    LaunchedEffect(Unit) {
        delay(900L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(KavachMidnight, KavachNavy, Color(0xFF172554)))
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            KavachLogoMark(size = 88.dp)
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = s.appName.uppercase(),
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = s.fullName,
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFFBFDBFE)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = s.tagline,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF94A3B8)
            )
            Spacer(modifier = Modifier.height(28.dp))
            CircularProgressIndicator(
                color = KavachElectricBlue,
                strokeWidth = 3.dp,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit,
    onSignIn: () -> Unit,
    onContinueAsGuest: () -> Unit
) {
    val s = LocalKavachStrings.current
    Scaffold { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    KavachLogoMark(size = 84.dp)
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = s.fullName,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = s.welcomeTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = s.welcomeSubtitle,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    KavachCard {
                        Text(
                            text = s.tagline,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = s.philosophy,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KavachPrimaryButton(
                        text = s.getStarted,
                        onClick = onGetStarted,
                        modifier = Modifier.testTag("welcome_get_started")
                    )
                    KavachSecondaryButton(
                        text = s.continueWithGoogle,
                        onClick = onSignIn,
                        icon = Icons.Filled.Login,
                        modifier = Modifier.testTag("welcome_sign_in")
                    )
                    TextButton(
                        onClick = onContinueAsGuest,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("welcome_guest_button")
                    ) {
                        Text(text = s.continueAsGuest)
                    }
                }
            }
        }
    }
}

@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    onSkip: () -> Unit
) {
    val s = LocalKavachStrings.current
    var step by remember { mutableIntStateOf(0) }

    val pages = listOf(
        Triple(Icons.Filled.Shield, s.onboarding1Title, s.onboarding1Body),
        Triple(Icons.Filled.Lock, s.onboarding2Title, s.onboarding2Body),
        Triple(Icons.Filled.Groups, s.onboarding3Title, s.onboarding3Body)
    )
    val (icon, title, body) = pages[step]

    Scaffold { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onSkip,
                        modifier = Modifier.testTag("onboarding_skip")
                    ) {
                        Text(s.skip)
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(28.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = body,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        repeat(pages.size) { index ->
                            Box(
                                modifier = Modifier
                                    .size(width = if (index == step) 26.dp else 8.dp, height = 8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (index == step) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outline
                                    )
                            )
                        }
                    }
                }

                KavachPrimaryButton(
                    text = if (step < pages.lastIndex) s.next else s.getStarted,
                    onClick = {
                        if (step < pages.lastIndex) step++ else onFinished()
                    },
                    modifier = Modifier.testTag("onboarding_next")
                )
            }
        }
    }
}

@Composable
fun LoginScreen(
    onAuthenticated: (FirebaseUser) -> Unit,
    onContinueAsGuest: () -> Unit,
    onNavigateSignUp: () -> Unit,
    onNavigateForgotPassword: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    val s = LocalKavachStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            KavachTopBar(
                title = s.signInTitle,
                onBack = onBack,
                backContentDescription = s.back
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                KavachLogoMark(size = 64.dp)
                Text(
                    text = s.signInTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = s.signInSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                if (errorMessage != null) {
                    Surface(
                        color = LocalKavachColors.current.dangerContainer,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage!!,
                            color = LocalKavachColors.current.onDangerContainer,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                KavachPrimaryButton(
                    text = if (isLoading) s.loading else s.continueWithGoogle,
                    enabled = !isLoading,
                    icon = Icons.Filled.VerifiedUser,
                    modifier = Modifier.testTag("google_sign_in_button"),
                    onClick = {
                        isLoading = true
                        errorMessage = null
                        scope.launch {
                            when (val outcome = KavachAuthManager.signInWithGoogle(context)) {
                                is GoogleSignInOutcome.Success -> {
                                    isLoading = false
                                    onAuthenticated(outcome.user)
                                }
                                GoogleSignInOutcome.Cancelled -> {
                                    isLoading = false
                                    errorMessage = "Google Sign-In was cancelled. Tap 'Continue with Google' when ready."
                                }
                                is GoogleSignInOutcome.Error -> {
                                    isLoading = false
                                    errorMessage = outcome.message
                                }
                            }
                        }
                    }
                )

                KavachCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = s.emailAuthNoticeTitle,
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = s.emailAuthNoticeBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(
                            onClick = onNavigateSignUp,
                            modifier = Modifier.testTag("open_sign_up_info")
                        ) {
                            Text(s.signUpTitle)
                        }
                        TextButton(
                            onClick = onNavigateForgotPassword,
                            modifier = Modifier.testTag("open_forgot_password_info")
                        ) {
                            Text(s.forgotPasswordTitle)
                        }
                    }
                }

                PrivacyNoticeBanner(text = s.guestModeNotice)

                KavachSecondaryButton(
                    text = s.continueAsGuest,
                    onClick = onContinueAsGuest,
                    modifier = Modifier.testTag("login_guest_button")
                )
            }
        }
    }
}

@Composable
fun SignUpScreen(
    onAuthenticated: (FirebaseUser) -> Unit,
    onBack: () -> Unit
) {
    val s = LocalKavachStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = { KavachTopBar(title = s.signUpTitle, onBack = onBack, backContentDescription = s.back) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            KavachLogoMark(size = 56.dp)
            Text(text = s.signUpTitle, style = MaterialTheme.typography.headlineSmall)
            Text(
                text = s.signUpSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (errorMessage != null) {
                Surface(
                    color = LocalKavachColors.current.dangerContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage!!,
                        color = LocalKavachColors.current.onDangerContainer,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
            KavachPrimaryButton(
                text = if (isLoading) s.loading else s.continueWithGoogle,
                enabled = !isLoading,
                modifier = Modifier.testTag("signup_google_button"),
                onClick = {
                    isLoading = true
                    errorMessage = null
                    scope.launch {
                        when (val outcome = KavachAuthManager.signInWithGoogle(context)) {
                            is GoogleSignInOutcome.Success -> {
                                isLoading = false
                                onAuthenticated(outcome.user)
                            }
                            GoogleSignInOutcome.Cancelled -> {
                                isLoading = false
                            }
                            is GoogleSignInOutcome.Error -> {
                                isLoading = false
                                errorMessage = outcome.message
                            }
                        }
                    }
                }
            )
            KavachCard {
                Text(text = s.emailAuthNoticeTitle, style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Kavach automatically creates your verified profile in Cloud Firestore the first time you sign in with Google—without duplicating profiles on future logins. To also support Email/Password registration, enable the Email/Password provider in Firebase Console.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun ForgotPasswordScreen(onBack: () -> Unit) {
    val s = LocalKavachStrings.current
    Scaffold(
        topBar = { KavachTopBar(title = s.forgotPasswordTitle, onBack = onBack, backContentDescription = s.back) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            KavachCard {
                Text(text = s.forgotPasswordTitle, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = s.forgotPasswordSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Because Kavach uses verified Google Sign-In via Android Credential Manager, your account password is protected by Google Account Security (myaccount.google.com/security). Never share your Google password or OTP with anyone.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            KavachPrimaryButton(
                text = s.back,
                onClick = onBack,
                modifier = Modifier.testTag("forgot_password_back")
            )
        }
    }
}
