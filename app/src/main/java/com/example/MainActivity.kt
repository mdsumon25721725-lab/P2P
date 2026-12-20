package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExtendedFloatingActionButton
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.SafeHaatRepository
import com.example.data.attemptAutoSignIn
import com.example.data.performSignOut
import com.example.data.safeFirebaseAuthOrNull
import com.example.model.AppLanguage
import com.example.model.AppTab
import com.example.model.EscrowStatus
import com.example.model.tr
import com.example.state.SafeHaatViewModel
import com.example.ui.components.LanguageToggleChip
import com.example.ui.screens.DisputeRefundScreen
import com.example.ui.screens.EscrowVaultScreen
import com.example.ui.screens.GoogleAuthGateSheet
import com.example.ui.screens.GuestLockPromptCard
import com.example.ui.screens.MarketplaceScreen
import com.example.ui.screens.P2PBoardScreen
import com.example.ui.screens.PostListingModalSheet
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SellerOnboardingScreen
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber700
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald800
import com.example.ui.theme.Emerald950
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SafeHaatTheme
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContext = applicationContext
        setContent {
            val vm: SafeHaatViewModel = viewModel(
                factory = viewModelFactory {
                    initializer {
                        SafeHaatViewModel(SafeHaatRepository(appContext))
                    }
                }
            )
            val state by vm.uiState.collectAsStateWithLifecycle()
            SafeHaatTheme(isBangla = state.language == AppLanguage.BN) {
                SafeHaatAppRoot(viewModel = vm)
            }
        }
    }
}

@Composable
private fun SafeHaatAppRoot(viewModel: SafeHaatViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showPostModal by remember { mutableStateOf(false) }

    // Listen to real Firebase Auth state safely (no crash if Firebase isn't configured in standalone GitHub APK)
    DisposableEffect(context) {
        val auth = safeFirebaseAuthOrNull(context)
        if (auth != null) {
            val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                viewModel.onAuthUserChanged(firebaseAuth.currentUser)
            }
            auth.addAuthStateListener(listener)
            onDispose { auth.removeAuthStateListener(listener) }
        } else {
            onDispose { }
        }
    }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                viewModel.onAuthUserChanged(safeFirebaseAuthOrNull(context)?.currentUser)
            },
            onUnauthenticated = { /* Stay in guest-browse mode smoothly! */ },
            scope = scope
        )
    }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val activeEscrowCount = remember(state.orders) {
        state.orders.count {
            it.status == EscrowStatus.BUYER_PAID ||
                it.status == EscrowStatus.HELD_IN_VAULT ||
                it.status == EscrowStatus.SELLER_DELIVERED ||
                it.status == EscrowStatus.DISPUTED
        }
    }

    val visibleListings = viewModel.getDisplayListings()
    val visibleP2POffers = viewModel.getDisplayP2POffers()

    // Full-screen secondary sub-screens (only reachable when signed in!)
    if (state.user.isSignedIn && state.showSellerOnboarding) {
        SellerOnboardingScreen(
            language = state.language,
            user = state.user,
            onToggleLanguage = viewModel::toggleLanguage,
            onBack = viewModel::dismissSellerOnboarding,
            onSaveSeller = viewModel::completeSellerOnboarding
        )
        return
    }

    val activeDisputeOrder = state.activeDisputeOrderId?.let { id ->
        state.orders.find { it.id == id }
    }
    if (state.user.isSignedIn && activeDisputeOrder != null) {
        DisputeRefundScreen(
            language = state.language,
            order = activeDisputeOrder,
            onBack = viewModel::closeDisputeScreen,
            onSubmitDispute = { reason, note ->
                viewModel.submitDispute(activeDisputeOrder.id, reason, note)
            },
            onApproveRefundDemo = {
                viewModel.approveDisputeRefundDemo(activeDisputeOrder.id)
            }
        )
        return
    }

    // MAIN GUEST-BROWSE-FIRST SHELL (No login screen blocking launch!)
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 840.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SafeHaatTopBar(
                    language = state.language,
                    currentTab = state.currentTab,
                    isSignedIn = state.user.isSignedIn,
                    onSignInClick = { viewModel.openAuthGate() },
                    onToggleLanguage = viewModel::toggleLanguage
                )
            },
            floatingActionButton = {
                if (state.currentTab == AppTab.MARKET) {
                    ExtendedFloatingActionButton(
                        onClick = {
                            if (viewModel.requireSignedInOrPrompt(
                                    "Sign in with Google to post a listing to the real-time shop.",
                                    "রিয়েল-টাইম শপে নতুন পণ্য পোস্ট করতে Google দিয়ে সাইন-ইন করুন।"
                                )
                            ) {
                                showPostModal = true
                            }
                        },
                        containerColor = Emerald800,
                        contentColor = PureWhite,
                        icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                        text = {
                            Text(
                                text = tr(state.language, "Post Listing", "লিস্টিং দিন"),
                                fontWeight = FontWeight.Bold
                            )
                        },
                        modifier = Modifier
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .testTag("fab_post_listing")
                    )
                }
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = PureWhite,
                        tonalElevation = 3.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = state.currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    TabIconWithBadge(
                                        tab = tab,
                                        selected = selected,
                                        activeEscrowCount = activeEscrowCount
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label.get(state.language),
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Emerald800,
                                    selectedTextColor = Emerald800,
                                    indicatorColor = Emerald100
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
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
                if (useNavRail) {
                    NavigationRail(
                        containerColor = PureWhite,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        Spacer(modifier = Modifier.weight(0.15f))
                        AppTab.entries.forEach { tab ->
                            val selected = state.currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    TabIconWithBadge(
                                        tab = tab,
                                        selected = selected,
                                        activeEscrowCount = activeEscrowCount
                                    )
                                },
                                label = { Text(tab.label.get(state.language)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = Emerald800,
                                    selectedTextColor = Emerald800,
                                    indicatorColor = Emerald100
                                ),
                                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}")
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 820.dp)
                            .fillMaxSize()
                    ) {
                        // One-tap banner to sync starter catalog when Firestore DB is brand new & empty
                        if (state.currentTab == AppTab.MARKET && state.user.isSignedIn && state.isCloudCatalogEmpty) {
                            Surface(
                                onClick = { viewModel.seedStarterCatalogToCloud() },
                                shape = RoundedCornerShape(12.dp),
                                color = Amber100,
                                border = BorderStroke(1.dp, Amber500.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                                    .testTag("seed_catalog_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.CloudUpload, null, tint = Amber700, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = if (state.isSyncingStarter) {
                                            tr(state.language, "Syncing starter shop to Firestore...", "রিয়েল-টাইম শপ সিঙ্ক হচ্ছে...")
                                        } else {
                                            tr(state.language, "Tap to publish starter products live to Firestore", "Firestore-এ প্রাথমিক পণ্যগুলো লাইভ পাবলিশ করতে ট্যাপ করুন")
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Amber700
                                    )
                                }
                            }
                        }

                        when (state.currentTab) {
                            AppTab.MARKET -> MarketplaceScreen(
                                language = state.language,
                                selectedCategory = state.selectedCategory,
                                searchQuery = state.searchQuery,
                                listings = visibleListings,
                                onSelectCategory = viewModel::selectCategory,
                                onSearchChange = viewModel::updateSearchQuery,
                                onBuyWithEscrow = viewModel::buyListingWithEscrow,
                                onOpenPostListing = {
                                    if (viewModel.requireSignedInOrPrompt(
                                            "Sign in with Google to post a listing.",
                                            "নতুন পণ্য পোস্ট করতে Google দিয়ে সাইন-ইন করুন।"
                                        )
                                    ) {
                                        showPostModal = true
                                    }
                                }
                            )

                            AppTab.P2P -> P2PBoardScreen(
                                language = state.language,
                                selectedSide = state.p2pSide,
                                selectedPairFilter = state.selectedP2PPair,
                                offers = visibleP2POffers,
                                onSelectSide = viewModel::selectP2PSide,
                                onSelectPairFilter = viewModel::selectP2PPair,
                                onStartEscrowTrade = viewModel::startP2PEscrowTrade
                            )

                            AppTab.VAULT -> {
                                if (!state.user.isSignedIn) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(20.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        GuestLockPromptCard(
                                            language = state.language,
                                            title = tr(
                                                state.language,
                                                "Your Escrow Vault & Wallet",
                                                "আপনার এসক্রো ভল্ট ও ওয়ালেট"
                                            ),
                                            subtitle = tr(
                                                state.language,
                                                "Sign in with Google to lock orders, track deliveries in real time, and manage refunds.",
                                                "অর্ডার লক করতে, রিয়েল-টাইম ডেলিভারি ট্র্যাক করতে এবং রিফান্ড নিতে Google দিয়ে সাইন-ইন করুন।"
                                            ),
                                            onSignInSuccess = {
                                                viewModel.onAuthUserChanged(safeFirebaseAuthOrNull(context)?.currentUser)
                                            }
                                        )
                                    }
                                } else {
                                    EscrowVaultScreen(
                                        language = state.language,
                                        wallet = state.wallet,
                                        displayCurrency = state.walletDisplayCurrency,
                                        orders = state.orders,
                                        onSelectDisplayCurrency = viewModel::setWalletCurrency,
                                        onAddDemoFunds = viewModel::addDemoFunds,
                                        onSimulateDelivery = viewModel::simulateSellerDelivery,
                                        onConfirmRelease = viewModel::confirmAndReleaseFunds,
                                        onOpenDispute = viewModel::openDisputeScreen
                                    )
                                }
                            }

                            AppTab.PROFILE -> {
                                if (!state.user.isSignedIn) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(20.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        GuestLockPromptCard(
                                            language = state.language,
                                            title = tr(
                                                state.language,
                                                "Account & Seller Shop",
                                                "অ্যাকাউন্ট ও সেলার শপ"
                                            ),
                                            subtitle = tr(
                                                state.language,
                                                "Sign in with Google to activate your Verified Seller badge, manage posted products, and save orders.",
                                                "আপনার ভেরিফায়েড সেলার ব্যাজ চালু করতে এবং পণ্য ও অর্ডার ম্যানেজ করতে Google দিয়ে সাইন-ইন করুন।"
                                            ),
                                            onSignInSuccess = {
                                                viewModel.onAuthUserChanged(safeFirebaseAuthOrNull(context)?.currentUser)
                                            }
                                        )
                                    }
                                } else {
                                    ProfileScreen(
                                        language = state.language,
                                        user = state.user,
                                        myListings = state.listings.filter { it.isUserCreated },
                                        onToggleLanguage = viewModel::toggleLanguage,
                                        onOpenSellerSetup = viewModel::openSellerOnboarding,
                                        onResetDemo = { viewModel.seedStarterCatalogToCloud() },
                                        onSignOut = {
                                            performSignOut(
                                                context = context,
                                                credentialManager = credentialManager,
                                                scope = scope,
                                                onSignOutComplete = {
                                                    viewModel.showMessage(
                                                        tr(
                                                            state.language,
                                                            "Signed out safely.",
                                                            "সফলভাবে সাইন-আউট হয়েছে।"
                                                        )
                                                    )
                                                }
                                            )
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

    if (showPostModal && state.user.isSignedIn) {
        PostListingModalSheet(
            language = state.language,
            onDismiss = { showPostModal = false },
            onPublish = viewModel::postListing
        )
    }

    if (state.showAuthGate) {
        GoogleAuthGateSheet(
            language = state.language,
            reasonText = state.authGateReason,
            onDismiss = viewModel::dismissAuthGate,
            onAuthSuccess = {
                viewModel.onAuthUserChanged(safeFirebaseAuthOrNull(context)?.currentUser)
                viewModel.showMessage(
                    tr(
                        state.language,
                        "Welcome! All real-time features unlocked.",
                        "স্বাগতম! এখন সব রিয়েল-টাইম অপশন চালু হয়েছে।"
                    )
                )
            }
        )
    }
}

@Composable
private fun SafeHaatTopBar(
    language: AppLanguage,
    currentTab: AppTab,
    isSignedIn: Boolean,
    onSignInClick: () -> Unit,
    onToggleLanguage: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(36.dp)
                        .background(Emerald950, RoundedCornerShape(10.dp))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = Amber500,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = "SafeHaat",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = currentTab.label.get(language),
                        style = MaterialTheme.typography.labelSmall,
                        color = Emerald800
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!isSignedIn) {
                    Surface(
                        onClick = onSignInClick,
                        shape = RoundedCornerShape(50),
                        color = Emerald800,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("topbar_signin_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Login,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = tr(language, "Sign In", "সাইন ইন"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite
                            )
                        }
                    }
                }
                LanguageToggleChip(
                    language = language,
                    onToggle = onToggleLanguage
                )
            }
        }
    }
}

@Composable
private fun TabIconWithBadge(
    tab: AppTab,
    selected: Boolean,
    activeEscrowCount: Int
) {
    val icon = when (tab) {
        AppTab.MARKET -> if (selected) Icons.Rounded.Storefront else Icons.Outlined.Storefront
        AppTab.P2P -> if (selected) Icons.Rounded.CurrencyExchange else Icons.Outlined.CurrencyExchange
        AppTab.VAULT -> if (selected) Icons.Rounded.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet
        AppTab.PROFILE -> if (selected) Icons.Rounded.Person else Icons.Outlined.Person
    }
    if (tab == AppTab.VAULT && activeEscrowCount > 0) {
        BadgedBox(
            badge = {
                Badge(containerColor = Amber500, contentColor = Emerald950) {
                    Text(activeEscrowCount.toString())
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = null)
        }
    } else {
        Icon(imageVector = icon, contentDescription = null)
    }
}
