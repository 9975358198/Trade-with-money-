package com.example.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CandlestickChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material3.Icon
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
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
import com.example.R
import com.example.data.AppRepository
import com.example.data.BrandConstants
import com.example.data.model.MarketIndexType
import com.example.data.model.UiState
import com.example.data.signOutUser
import com.example.ui.AppViewModel
import com.example.ui.screens.AboutUsScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthFlowRoot
import com.example.ui.screens.CandlestickChartFullScreen
import com.example.ui.screens.CustomerSupportScreen
import com.example.ui.screens.FundingInfoScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.IndexDetailScreen
import com.example.ui.screens.LegalDocumentScreen
import com.example.ui.screens.MoreHubScreen
import com.example.ui.screens.PaperTradingScreen
import com.example.ui.screens.PortfolioScreen
import com.example.ui.screens.PrivacyPolicySections
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RiskDisclosureSections
import com.example.ui.screens.TermsSections
import com.example.ui.screens.TradingHistoryScreen
import com.example.ui.screens.TradingTerminalScreen
import com.example.ui.screens.TransactionHistoryScreen
import com.example.ui.screens.UsaMarketsScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.screens.WatchlistScreen
import com.example.ui.screens.WithdrawalRequestScreen
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OnyxSurface
import com.example.ui.theme.SilverMuted
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private data class TopTab(
    val route: String,
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
)

private val mainTabs = listOf(
    TopTab("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
    TopTab("markets", "Markets", Icons.Filled.ShowChart, Icons.Outlined.ShowChart),
    TopTab("terminal", "Terminal", Icons.Filled.CandlestickChart, Icons.Outlined.CandlestickChart),
    TopTab("wallet", "Wallet", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
    TopTab("more", "More", Icons.Filled.Menu, Icons.Outlined.Menu)
)

@Composable
fun AppNavigation() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthFlowRoot(onAuthenticated = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            AuthenticatedShell(
                uid = user.uid,
                email = user.email.orEmpty(),
                displayName = user.displayName ?: "Sudarshan Trader",
                photoUrl = user.photoUrl?.toString().orEmpty(),
                emailVerified = user.isEmailVerified
            )
        }
    }
}

@Composable
private fun AuthenticatedShell(
    uid: String,
    email: String,
    displayName: String,
    photoUrl: String,
    emailVerified: Boolean
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: AppViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                AppViewModel(
                    repository = AppRepository(db),
                    currentUserId = uid,
                    currentUserEmail = email,
                    currentUserDisplayName = displayName,
                    currentUserPhotoUrl = photoUrl,
                    emailVerified = emailVerified
                )
            }
        }
    )

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: "home"
    val showMainChrome = currentRoute in mainTabs.map { it.route }

    val profileState by viewModel.userProfile.collectAsStateWithLifecycle()
    val profileSaveState by viewModel.profileSaveState.collectAsStateWithLifecycle()
    val watchlistState by viewModel.watchlist.collectAsStateWithLifecycle()
    val positionsState by viewModel.positions.collectAsStateWithLifecycle()
    val tradesState by viewModel.trades.collectAsStateWithLifecycle()
    val withdrawalsState by viewModel.withdrawals.collectAsStateWithLifecycle()
    val fundingState by viewModel.fundingRecords.collectAsStateWithLifecycle()
    val ticketsState by viewModel.supportTickets.collectAsStateWithLifecycle()
    val configState by viewModel.platformConfig.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val selectedSymbol by viewModel.selectedSymbol.collectAsStateWithLifecycle()
    val selectedTimeframe by viewModel.selectedTimeframe.collectAsStateWithLifecycle()
    val snackbarMsg by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val watchlist = (watchlistState as? UiState.Success)?.data.orEmpty()
    val positions = (positionsState as? UiState.Success)?.data.orEmpty()
    val trades = (tradesState as? UiState.Success)?.data.orEmpty()
    val withdrawals = (withdrawalsState as? UiState.Success)?.data.orEmpty()
    val fundingRecords = (fundingState as? UiState.Success)?.data.orEmpty()
    val tickets = (ticketsState as? UiState.Success)?.data.orEmpty()
    val platformConfig = (configState as? UiState.Success)?.data
    val proposedFundingInr = platformConfig?.proposedFundingInr ?: BrandConstants.PROPOSED_FUNDING_INR

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMsg) {
        snackbarMsg?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnackbar()
        }
    }

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun handleSignOut() {
        signOutUser(credentialManager, scope)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(ObsidianBlack)) {
        val isWide = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (isWide && showMainChrome) {
                NavigationRail(
                    containerColor = OnyxSurface,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    mainTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateTab(tab.route) },
                            icon = { Icon(if (selected) tab.activeIcon else tab.inactiveIcon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = GoldBright,
                                selectedTextColor = GoldBright,
                                indicatorColor = GoldContainer,
                                unselectedIconColor = SilverMuted,
                                unselectedTextColor = SilverMuted
                            )
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = ObsidianBlack,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!isWide && showMainChrome) {
                        NavigationBar(
                            containerColor = OnyxSurface,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            mainTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTab(tab.route) },
                                    icon = { Icon(if (selected) tab.activeIcon else tab.inactiveIcon, contentDescription = tab.label) },
                                    label = { Text(tab.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = GoldBright,
                                        selectedTextColor = GoldBright,
                                        indicatorColor = GoldContainer,
                                        unselectedIconColor = SilverMuted,
                                        unselectedTextColor = SilverMuted
                                    )
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    NavHost(navController = navController, startDestination = "home") {
                        composable("home") {
                            HomeDashboardScreen(
                                profile = profile,
                                positions = positions,
                                watchlist = watchlist,
                                onOpenIndex = { navController.navigate("index/${it.id}") },
                                onOpenStock = {
                                    viewModel.selectSymbol(it.symbol)
                                    navigateTab("terminal")
                                },
                                onOpenTerminal = { navigateTab("terminal") },
                                onOpenMarkets = { navigateTab("markets") },
                                onOpenWatchlist = { navController.navigate("watchlist") },
                                onOpenPortfolio = { navController.navigate("portfolio") },
                                onOpenWallet = { navigateTab("wallet") },
                                onOpenSupport = { navController.navigate("support") },
                                onToggleWatchlist = { viewModel.toggleWatchlist(it) }
                            )
                        }
                        composable("markets") {
                            UsaMarketsScreen(
                                watchlist = watchlist,
                                onOpenIndex = { navController.navigate("index/${it.id}") },
                                onOpenStock = {
                                    viewModel.selectSymbol(it.symbol)
                                    navigateTab("terminal")
                                },
                                onToggleWatchlist = { viewModel.toggleWatchlist(it) }
                            )
                        }
                        composable(
                            route = "index/{indexId}",
                            arguments = listOf(navArgument("indexId") { type = NavType.StringType })
                        ) { entry ->
                            val id = entry.arguments?.getString("indexId") ?: "nasdaq"
                            val idxType = MarketIndexType.entries.firstOrNull { it.id == id } ?: MarketIndexType.NASDAQ
                            IndexDetailScreen(
                                indexType = idxType,
                                watchlist = watchlist,
                                onBack = { navController.popBackStack() },
                                onOpenStock = {
                                    viewModel.selectSymbol(it.symbol)
                                    navigateTab("terminal")
                                },
                                onToggleWatchlist = { viewModel.toggleWatchlist(it) }
                            )
                        }
                        composable("terminal") {
                            TradingTerminalScreen(
                                selectedSymbol = selectedSymbol,
                                timeframe = selectedTimeframe,
                                profile = profile,
                                positions = positions,
                                watchlist = watchlist,
                                onSelectSymbol = { viewModel.selectSymbol(it) },
                                onSelectTimeframe = { viewModel.selectTimeframe(it) },
                                onToggleWatchlist = { viewModel.toggleWatchlist(it) },
                                onSubmitOrder = { stock, side, type, qty, price ->
                                    viewModel.submitPaperOrder(stock, side, type, qty, price)
                                },
                                onOpenFullChart = { navController.navigate("charts") },
                                onOpenPaperDesk = { navController.navigate("paper_trading") },
                                onOpenHistory = { navController.navigate("trade_history") }
                            )
                        }
                        composable("charts") {
                            CandlestickChartFullScreen(
                                symbol = selectedSymbol,
                                timeframe = selectedTimeframe,
                                onSelectTimeframe = { viewModel.selectTimeframe(it) },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("watchlist") {
                            WatchlistScreen(
                                watchlist = watchlist,
                                onBack = { navController.popBackStack() },
                                onOpenStock = {
                                    viewModel.selectSymbol(it.symbol)
                                    navigateTab("terminal")
                                },
                                onToggleWatchlist = { viewModel.toggleWatchlist(it) }
                            )
                        }
                        composable("paper_trading") {
                            PaperTradingScreen(
                                profile = profile,
                                positions = positions,
                                onBack = { navController.popBackStack() },
                                onClosePosition = { stock, qty ->
                                    viewModel.submitPaperOrder(stock, "SELL", "MARKET", qty, stock.price)
                                },
                                onResetCash = { viewModel.resetPaperBalance() },
                                onSelectSymbol = {
                                    viewModel.selectSymbol(it)
                                    navigateTab("terminal")
                                }
                            )
                        }
                        composable("portfolio") {
                            PortfolioScreen(
                                profile = profile,
                                positions = positions,
                                onBack = { navController.popBackStack() },
                                onOpenHistory = { navController.navigate("trade_history") }
                            )
                        }
                        composable("trade_history") {
                            TradingHistoryScreen(
                                trades = trades,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("wallet") {
                            WalletScreen(
                                profile = profile,
                                withdrawals = withdrawals,
                                fundingRecords = fundingRecords,
                                proposedFundingInr = proposedFundingInr,
                                onOpenFundingInfo = { navController.navigate("funding_info") },
                                onOpenWithdrawal = { navController.navigate("withdrawal") },
                                onOpenTransactions = { navController.navigate("transactions") }
                            )
                        }
                        composable("funding_info") {
                            FundingInfoScreen(
                                fundingRecords = fundingRecords,
                                proposedFundingInr = proposedFundingInr,
                                onLogInquiry = { amt, ch, note, cb -> viewModel.logFundingInquiry(amt, ch, note, cb) },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("withdrawal") {
                            WithdrawalRequestScreen(
                                profile = profile,
                                withdrawals = withdrawals,
                                onSubmitWithdrawal = { amt, note, cb -> viewModel.createWithdrawal(amt, note, cb) },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("transactions") {
                            TransactionHistoryScreen(
                                withdrawals = withdrawals,
                                fundingRecords = fundingRecords,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("more") {
                            MoreHubScreen(
                                userId = uid,
                                authDisplayName = displayName,
                                authPhotoUrl = photoUrl,
                                profile = profile,
                                isAdmin = isAdmin,
                                onNavigate = { navController.navigate(it) },
                                onSignOut = ::handleSignOut
                            )
                        }
                        composable("profile") {
                            ProfileScreen(
                                userId = uid,
                                authEmail = email,
                                authDisplayName = displayName,
                                authPhotoUrl = photoUrl,
                                emailVerified = emailVerified,
                                profileState = profileState,
                                saveState = profileSaveState,
                                onSaveProfile = { name, phone, country -> viewModel.updateUserProfile(name, phone, country) },
                                onResetSaveState = { viewModel.resetProfileSaveState() },
                                onRetryLoad = { viewModel.retryEnsureProfile() },
                                onSignOut = ::handleSignOut,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("support") {
                            CustomerSupportScreen(
                                tickets = tickets,
                                onSubmitTicket = { sub, msg, cat, ref -> viewModel.submitSupportTicket(sub, msg, cat, ref) },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("about") { AboutUsScreen(onBack = { navController.popBackStack() }) }
                        composable("privacy") {
                            LegalDocumentScreen("Privacy Policy", "Data Handling & Security", PrivacyPolicySections) {
                                navController.popBackStack()
                            }
                        }
                        composable("terms") {
                            LegalDocumentScreen("Terms & Conditions", "Platform Usage Rules", TermsSections) {
                                navController.popBackStack()
                            }
                        }
                        composable("risk") {
                            LegalDocumentScreen("Risk Disclosure", "Important Trading & Funding Warnings", RiskDisclosureSections) {
                                navController.popBackStack()
                            }
                        }
                        composable("admin") {
                            val aUsers by if (isAdmin) viewModel.adminUsers.collectAsStateWithLifecycle() else remember { mutableStateOf(UiState.Success(emptyList())) }
                            val aWithdrawals by if (isAdmin) viewModel.adminWithdrawals.collectAsStateWithLifecycle() else remember { mutableStateOf(UiState.Success(emptyList())) }
                            val aFunding by if (isAdmin) viewModel.adminFunding.collectAsStateWithLifecycle() else remember { mutableStateOf(UiState.Success(emptyList())) }
                            val aTickets by if (isAdmin) viewModel.adminTickets.collectAsStateWithLifecycle() else remember { mutableStateOf(UiState.Success(emptyList())) }
                            val aLogs by if (isAdmin) viewModel.adminAuditLogs.collectAsStateWithLifecycle() else remember { mutableStateOf(UiState.Success(emptyList())) }

                            AdminDashboardScreen(
                                isAdmin = isAdmin,
                                users = (aUsers as? UiState.Success)?.data.orEmpty(),
                                withdrawals = (aWithdrawals as? UiState.Success)?.data.orEmpty(),
                                fundingRecords = (aFunding as? UiState.Success)?.data.orEmpty(),
                                tickets = (aTickets as? UiState.Success)?.data.orEmpty(),
                                auditLogs = (aLogs as? UiState.Success)?.data.orEmpty(),
                                config = platformConfig,
                                onUpdateWithdrawal = { id, st, note -> viewModel.adminSetWithdrawalStatus(id, st, note) },
                                onUpdateFunding = { id, st, note -> viewModel.adminSetFundingStatus(id, st, note) },
                                onUpdateTicket = { id, st -> viewModel.adminSetTicketStatus(id, st) },
                                onUpdateUserKyc = { id, st -> viewModel.adminSetUserKyc(id, st) },
                                onSaveConfig = { amt, mode -> viewModel.adminSaveConfig(amt, mode) },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
