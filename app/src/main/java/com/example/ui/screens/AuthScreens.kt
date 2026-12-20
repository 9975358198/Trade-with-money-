package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.LockReset
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.BrandConstants
import com.example.data.attemptAutoSignIn
import com.example.data.onGoogleSignInClicked
import com.example.ui.components.BadgeTone
import com.example.ui.components.DisclaimerStrip
import com.example.ui.components.GoldCard
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.GoldTopBar
import com.example.ui.components.StatusBadge
import com.example.ui.components.SudarshanEmblem
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.BearCrimson
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.SilverMuted
import kotlinx.coroutines.delay

enum class AuthStep { SPLASH, WELCOME, LOGIN, REGISTER, FORGOT_PASSWORD }

@Composable
fun AuthFlowRoot(
    onAuthenticated: () -> Unit
) {
    var step by remember { mutableStateOf(AuthStep.SPLASH) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    when (step) {
        AuthStep.SPLASH -> SplashScreen(
            onDone = {
                attemptAutoSignIn(
                    context = context,
                    credentialManager = credentialManager,
                    onAuthSuccess = onAuthenticated,
                    onUnauthenticated = { step = AuthStep.WELCOME },
                    scope = scope
                )
            }
        )
        AuthStep.WELCOME -> WelcomeScreen(
            onSignIn = { step = AuthStep.LOGIN },
            onRegister = { step = AuthStep.REGISTER }
        )
        AuthStep.LOGIN -> LoginScreen(
            credentialManager = credentialManager,
            onBack = { step = AuthStep.WELCOME },
            onAuthSuccess = onAuthenticated,
            onGoRegister = { step = AuthStep.REGISTER },
            onGoForgot = { step = AuthStep.FORGOT_PASSWORD }
        )
        AuthStep.REGISTER -> RegisterScreen(
            credentialManager = credentialManager,
            onBack = { step = AuthStep.WELCOME },
            onAuthSuccess = onAuthenticated,
            onGoLogin = { step = AuthStep.LOGIN }
        )
        AuthStep.FORGOT_PASSWORD -> ForgotPasswordScreen(
            onBack = { step = AuthStep.LOGIN }
        )
    }
}

@Composable
fun SplashScreen(onDone: () -> Unit) {
    val transition = rememberInfiniteTransition(label = "gold_pulse")
    val glowAlpha by transition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
        label = "alpha"
    )
    LaunchedEffect(Unit) {
        delay(1250)
        onDone()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0E0C07), ObsidianBlack, ObsidianBlack)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            SudarshanEmblem(size = 86.dp, modifier = Modifier.alpha(glowAlpha))
            Spacer(modifier = Modifier.height(22.dp))
            Text(
                text = BrandConstants.APP_NAME,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = PlayfairDisplayFontFamily,
                    color = GoldBright,
                    letterSpacing = 1.6.sp
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "USA MARKET ANALYSIS & PAPER TRADING",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = SilverMuted,
                    letterSpacing = 1.8.sp
                )
            )
            Spacer(modifier = Modifier.height(28.dp))
            CircularProgressIndicator(
                color = GoldPrimary,
                strokeWidth = 2.dp,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@Composable
fun WelcomeScreen(
    onSignIn: () -> Unit,
    onRegister: () -> Unit
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_welcome_hero),
                contentDescription = "Trade with Sudarshan financial market banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.55f), ObsidianBlack)
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SudarshanEmblem(size = 44.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = BrandConstants.APP_NAME,
                        style = MaterialTheme.typography.titleMedium.copy(color = GoldBright, letterSpacing = 1.1.sp)
                    )
                    Text(
                        text = "Founder: ${BrandConstants.FOUNDER_NAME}",
                        style = MaterialTheme.typography.bodySmall.copy(color = SilverMuted)
                    )
                }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                StatusBadge("PAPER TRADING MVP", BadgeTone.GOLD)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Institutional Clarity for US Equities",
                    style = MaterialTheme.typography.displayMedium.copy(color = IvoryText)
                )
            }
        }

        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
            Text(
                text = "Analyze NASDAQ, NYSE, S&P 500, and Dow Jones with interactive candlestick charts, RSI, MACD, moving averages, and a risk-free virtual paper trading desk.",
                style = MaterialTheme.typography.bodyLarge.copy(color = SilverMuted)
            )
            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WelcomeMetricChip("4 US Indices", "Demo Feed", Modifier.weight(1f))
                WelcomeMetricChip("$100K", "Virtual Cash", Modifier.weight(1f))
                WelcomeMetricChip("₹5,000", "Proposed Plan", Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(24.dp))
            GoldPrimaryButton(
                text = "Sign In to Platform",
                onClick = onSignIn,
                icon = Icons.AutoMirrored.Filled.ArrowForward,
                modifier = Modifier.fillMaxWidth(),
                testTag = "welcome_signin_button"
            )
            Spacer(modifier = Modifier.height(12.dp))
            GoldOutlinedButton(
                text = "Create Account",
                onClick = onRegister,
                icon = Icons.Outlined.PersonAdd,
                modifier = Modifier.fillMaxWidth(),
                testTag = "welcome_register_button"
            )

            Spacer(modifier = Modifier.height(18.dp))
            DisclaimerStrip(
                "Market quotes shown in this MVP are labeled DEMO DATA. Real-money broker execution remains disabled until an authorized broker is integrated."
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, GoldHairline, RoundedCornerShape(12.dp))
                    .clickable {
                        openExternalUrl(
                            context,
                            BrandConstants.whatsappUrl(BrandConstants.WHATSAPP_FUNDING_MESSAGE)
                        )
                    }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Outlined.SupportAgent, contentDescription = "Support", tint = GoldBright, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Official Support: ${BrandConstants.SUPPORT_PHONE}",
                    style = MaterialTheme.typography.labelLarge.copy(color = GoldBright)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun WelcomeMetricChip(value: String, label: String, modifier: Modifier = Modifier) {
    GoldCard(modifier = modifier) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(value, style = MaterialTheme.typography.titleMedium.copy(color = GoldBright))
            Spacer(modifier = Modifier.height(2.dp))
            Text(label, style = MaterialTheme.typography.bodySmall.copy(color = SilverMuted), maxLines = 1)
        }
    }
}

@Composable
fun LoginScreen(
    credentialManager: CredentialManager,
    onBack: () -> Unit,
    onAuthSuccess: () -> Unit,
    onGoRegister: () -> Unit,
    onGoForgot: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
    ) {
        GoldTopBar(title = "Trader Sign In", subtitle = "Verified Cloud Authentication", onBack = onBack)
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SudarshanEmblem(size = 52.dp)
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(BrandConstants.APP_NAME, style = MaterialTheme.typography.titleMedium.copy(color = GoldBright))
                    Text("Secure Google Identity Sign-In", style = MaterialTheme.typography.bodySmall.copy(color = SilverMuted))
                }
            }
            Spacer(modifier = Modifier.height(22.dp))

            GoldCard(highlighted = true) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Security, contentDescription = null, tint = GoldBright, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Protected Session Access", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Sign in securely with your Google account to sync your watchlist, paper trading portfolio, withdrawal requests, and support tickets.",
                        style = MaterialTheme.typography.bodySmall.copy(color = SilverMuted)
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Button(
                        onClick = {
                            isLoading = true
                            errorMessage = null
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isLoading = false
                                    onAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    errorMessage = msg
                                },
                                scope = scope,
                                onAuthCancelled = { isLoading = false }
                            )
                        },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("google_signin_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldPrimary,
                            contentColor = ObsidianBlack
                        )
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = ObsidianBlack,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Continue with Google", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                        }
                    }

                    if (errorMessage != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.bodySmall.copy(color = BearCrimson)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            GoldCard {
                Column {
                    StatusBadge("INTEGRATION NOTE", BadgeTone.AMBER)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Password-based login is not enabled in this environment. No passwords are stored on device. Use verified Google Sign-In above for instant secure access.",
                        style = MaterialTheme.typography.bodySmall.copy(color = SilverMuted)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Need an account? Register",
                    style = MaterialTheme.typography.labelLarge.copy(color = GoldBright),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onGoRegister)
                        .padding(vertical = 12.dp, horizontal = 4.dp)
                        .testTag("goto_register_link")
                )
                Text(
                    text = "Forgot Password?",
                    style = MaterialTheme.typography.labelLarge.copy(color = SilverMuted),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onGoForgot)
                        .padding(vertical = 12.dp, horizontal = 4.dp)
                        .testTag("goto_forgot_link")
                )
            }
        }
    }
}

@Composable
fun RegisterScreen(
    credentialManager: CredentialManager,
    onBack: () -> Unit,
    onAuthSuccess: () -> Unit,
    onGoLogin: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
    ) {
        GoldTopBar(title = "Registration", subtitle = "Create Your Trader Profile", onBack = onBack)
        Column(modifier = Modifier.padding(20.dp)) {
            GoldCard(highlighted = true) {
                Column {
                    StatusBadge("INSTANT ONBOARDING", BadgeTone.GOLD)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Start With Paper Trading", style = MaterialTheme.typography.headlineMedium, color = IvoryText)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Creating an account via Google Sign-In automatically provisions:\n• \$100,000.00 virtual paper trading cash\n• Personal USA market watchlist\n• ₹0.00 real wallet balance (deposits remain disabled pending authorized provider)\n• Cloud-synced support & withdrawal request tracking",
                        style = MaterialTheme.typography.bodySmall.copy(color = SilverMuted),
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    GoldPrimaryButton(
                        text = if (isLoading) "Registering..." else "Register with Google",
                        enabled = !isLoading,
                        onClick = {
                            isLoading = true
                            errorMessage = null
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isLoading = false
                                    onAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    errorMessage = msg
                                },
                                scope = scope,
                                onAuthCancelled = { isLoading = false }
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "google_register_button"
                    )
                    if (errorMessage != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(errorMessage!!, style = MaterialTheme.typography.bodySmall.copy(color = BearCrimson))
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            DisclaimerStrip(
                "₹5,000 is listed inside the Wallet as a proposed initial funding amount only—registration never charges money or credits a real balance."
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Already registered? Sign In",
                style = MaterialTheme.typography.labelLarge.copy(color = GoldBright),
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clickable(onClick = onGoLogin)
                    .padding(12.dp)
            )
        }
    }
}

@Composable
fun ForgotPasswordScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
    ) {
        GoldTopBar(title = "Account Recovery", subtitle = "Password & Access Help", onBack = onBack)
        Column(modifier = Modifier.padding(20.dp)) {
            GoldCard(highlighted = true) {
                Column {
                    Icon(Icons.Outlined.LockReset, contentDescription = null, tint = GoldBright, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Recover Your Account", style = MaterialTheme.typography.titleLarge, color = IvoryText)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Because Trade with Sudarshan uses Google Sign-In instead of storing local passwords, you can securely recover access directly through Google Account Recovery.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = SilverMuted)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    GoldPrimaryButton(
                        text = "Open Google Account Recovery",
                        onClick = { openExternalUrl(context, "https://accounts.google.com/signin/recovery") },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "open_google_recovery_button"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    GoldOutlinedButton(
                        text = "Contact WhatsApp Support",
                        onClick = {
                            openExternalUrl(
                                context,
                                BrandConstants.whatsappUrl("Hello Trade with Sudarshan Support, I need assistance recovering access to my account.")
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "recovery_whatsapp_button"
                    )
                }
            }
        }
    }
}
