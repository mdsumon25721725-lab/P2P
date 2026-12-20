package com.example.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MockSeedData
import com.example.data.SafeHaatRepository
import com.example.model.AppLanguage
import com.example.model.AppTab
import com.example.model.CurrencyCode
import com.example.model.EscrowOrder
import com.example.model.EscrowStatus
import com.example.model.MarketCategory
import com.example.model.P2POffer
import com.example.model.P2PSide
import com.example.model.ProductListing
import com.example.model.UserProfile
import com.example.model.WalletLedger
import com.example.model.tr
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SafeHaatUiState(
    val language: AppLanguage = AppLanguage.BN,
    val showAuthGate: Boolean = false,
    val authGateReason: String? = null,
    val showSellerOnboarding: Boolean = false,
    val currentTab: AppTab = AppTab.MARKET,
    val user: UserProfile = UserProfile(),
    val authUid: String? = null,
    val selectedCategory: MarketCategory = MarketCategory.ALL,
    val searchQuery: String = "",
    val listings: List<ProductListing> = emptyList(),
    val isLiveCatalogLoaded: Boolean = false,
    val isCloudCatalogEmpty: Boolean = false,
    val isSyncingStarter: Boolean = false,
    val p2pSide: P2PSide = P2PSide.BUY,
    val selectedP2PPair: String = "ALL",
    val p2pOffers: List<P2POffer> = emptyList(),
    val orders: List<EscrowOrder> = emptyList(),
    val wallet: WalletLedger = WalletLedger(
        availableBdt = 85_000.0,
        lockedEscrowBdt = 0.0,
        refundedBdt = 0.0
    ),
    val walletDisplayCurrency: CurrencyCode = CurrencyCode.BDT,
    val activeDisputeOrderId: String? = null,
    val isBusy: Boolean = false,
    val snackbarMessage: String? = null
)

class SafeHaatViewModel(
    private val repository: SafeHaatRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SafeHaatUiState())
    val uiState: StateFlow<SafeHaatUiState> = _uiState.asStateFlow()

    private var privateProfileJob: Job? = null
    private var privateOrdersJob: Job? = null

    init {
        startPublicCatalogListeners()
    }

    private fun startPublicCatalogListeners() {
        viewModelScope.launch {
            repository.observeListings()
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    _uiState.update { state ->
                        state.copy(
                            isLiveCatalogLoaded = true,
                            snackbarMessage = tr(
                                state.language,
                                "Unable to sync live listings: ${fsError?.message ?: error.message}",
                                "লাইভ পণ্য লোড করতে সমস্যা হয়েছে।"
                            )
                        )
                    }
                }
                .collect { liveListings ->
                    _uiState.update {
                        it.copy(
                            listings = liveListings,
                            isLiveCatalogLoaded = true,
                            isCloudCatalogEmpty = liveListings.isEmpty()
                        )
                    }
                }
        }

        viewModelScope.launch {
            repository.observeP2POffers()
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                }
                .collect { liveOffers ->
                    _uiState.update { it.copy(p2pOffers = liveOffers) }
                }
        }
    }

    fun onAuthUserChanged(firebaseUser: FirebaseUser?) {
        privateProfileJob?.cancel()
        privateOrdersJob?.cancel()

        if (firebaseUser == null) {
            _uiState.update { state ->
                state.copy(
                    authUid = null,
                    user = UserProfile(isSignedIn = false),
                    orders = emptyList(),
                    wallet = WalletLedger(availableBdt = 85_000.0, lockedEscrowBdt = 0.0, refundedBdt = 0.0),
                    showSellerOnboarding = false,
                    activeDisputeOrderId = null
                )
            }
            return
        }

        val uid = firebaseUser.uid
        val displayName = firebaseUser.displayName?.takeIf { it.isNotBlank() } ?: "SafeHaat User"
        val email = firebaseUser.email ?: ""

        _uiState.update { state ->
            state.copy(
                authUid = uid,
                user = state.user.copy(
                    isSignedIn = true,
                    displayName = displayName,
                    email = email
                ),
                showAuthGate = false,
                authGateReason = null
            )
        }

        viewModelScope.launch {
            repository.ensureUserProfile(displayName, email)
                .onFailure { err ->
                    _uiState.update { s ->
                        s.copy(
                            snackbarMessage = tr(
                                s.language,
                                "Profile sync issue: ${err.message}",
                                "প্রোফাইল সিঙ্ক করতে সমস্যা হয়েছে।"
                            )
                        )
                    }
                }
        }

        privateProfileJob = viewModelScope.launch {
            repository.observeUserProfile(uid)
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                }
                .collect { profile ->
                    if (profile != null) {
                        val cats = profile.sellerCategories.mapNotNull { raw ->
                            enumValues<MarketCategory>().firstOrNull { it.name == raw }
                        }.toSet()
                        _uiState.update { state ->
                            state.copy(
                                user = state.user.copy(
                                    isSignedIn = true,
                                    displayName = profile.displayName.ifBlank { displayName },
                                    email = profile.email.ifBlank { email },
                                    shopName = profile.shopName,
                                    phoneNumber = profile.phoneNumber,
                                    sellerCategories = cats,
                                    isSellerVerified = profile.sellerVerified
                                ),
                                wallet = WalletLedger(
                                    availableBdt = profile.availableBdt,
                                    lockedEscrowBdt = profile.lockedEscrowBdt,
                                    refundedBdt = profile.refundedBdt
                                )
                            )
                        }
                    }
                }
        }

        privateOrdersJob = viewModelScope.launch {
            repository.observeOrders(uid)
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                }
                .collect { liveOrders ->
                    _uiState.update { it.copy(orders = liveOrders) }
                }
        }
    }

    fun requireSignedInOrPrompt(reasonEn: String, reasonBn: String): Boolean {
        val current = _uiState.value
        if (current.user.isSignedIn && !current.authUid.isNullOrBlank()) {
            return true
        }
        _uiState.update {
            it.copy(
                showAuthGate = true,
                authGateReason = tr(it.language, reasonEn, reasonBn)
            )
        }
        return false
    }

    fun openAuthGate(reasonEn: String? = null, reasonBn: String? = null) {
        _uiState.update {
            it.copy(
                showAuthGate = true,
                authGateReason = if (reasonEn != null && reasonBn != null) {
                    tr(it.language, reasonEn, reasonBn)
                } else {
                    tr(
                        it.language,
                        "Sign in with Google to buy, sell, post listings, and use Escrow Vault.",
                        "কিনতে, বিক্রি করতে, লিস্টিং দিতে এবং এসক্রো ওয়ালেট চালু করতে Google দিয়ে সাইন-ইন করুন।"
                    )
                }
            )
        }
    }

    fun dismissAuthGate() {
        _uiState.update { it.copy(showAuthGate = false, authGateReason = null) }
    }

    fun toggleLanguage() {
        _uiState.update {
            it.copy(
                language = if (it.language == AppLanguage.EN) AppLanguage.BN else AppLanguage.EN
            )
        }
    }

    fun openSellerOnboarding() {
        if (!requireSignedInOrPrompt(
                "Sign in with Google to set up your Seller Shop.",
                "আপনার সেলার শপ সেটআপ করতে Google দিয়ে সাইন-ইন করুন।"
            )
        ) return
        _uiState.update { it.copy(showSellerOnboarding = true) }
    }

    fun dismissSellerOnboarding() {
        _uiState.update { it.copy(showSellerOnboarding = false) }
    }

    fun completeSellerOnboarding(
        shopName: String,
        phoneNumber: String,
        categories: Set<MarketCategory>
    ) {
        if (!requireSignedInOrPrompt(
                "Sign in with Google to save your shop.",
                "আপনার শপ সংরক্ষণ করতে Google দিয়ে সাইন-ইন করুন।"
            )
        ) return
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            val result = repository.saveSellerOnboarding(shopName, phoneNumber, categories)
            _uiState.update { state ->
                result.fold(
                    onSuccess = {
                        state.copy(
                            isBusy = false,
                            showSellerOnboarding = false,
                            snackbarMessage = tr(
                                state.language,
                                "Seller badge activated for ${shopName.trim()}!",
                                "${shopName.trim()} এর জন্য ভেরিফায়েড সেলার ব্যাজ চালু হয়েছে!"
                            )
                        )
                    },
                    onFailure = { err ->
                        state.copy(
                            isBusy = false,
                            snackbarMessage = tr(
                                state.language,
                                "Failed to save seller profile: ${err.message}",
                                "সেলার প্রোফাইল সেভ করা যায়নি।"
                            )
                        )
                    }
                )
            }
        }
    }

    fun seedStarterCatalogToCloud() {
        if (!requireSignedInOrPrompt(
                "Sign in with Google to publish starter products to the real-time shop.",
                "রিয়েল-টাইম শপে প্রাথমিক পণ্য যোগ করতে Google দিয়ে সাইন-ইন করুন।"
            )
        ) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncingStarter = true) }
            val result = repository.seedStarterCatalog()
            _uiState.update { state ->
                result.fold(
                    onSuccess = {
                        state.copy(
                            isSyncingStarter = false,
                            snackbarMessage = tr(
                                state.language,
                                "Real-time catalog synced to Firestore!",
                                "রিয়েল-টাইম শপ ক্যাটালগ সফলভাবে Firestore-এ যুক্ত হয়েছে!"
                            )
                        )
                    },
                    onFailure = { err ->
                        state.copy(
                            isSyncingStarter = false,
                            snackbarMessage = tr(
                                state.language,
                                "Sync failed: ${err.message}",
                                "ক্যাটালগ সিঙ্ক করা যায়নি।"
                            )
                        )
                    }
                )
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(currentTab = tab, activeDisputeOrderId = null) }
    }

    fun selectCategory(category: MarketCategory) {
        if (category == MarketCategory.P2P_TRADE) {
            _uiState.update { it.copy(currentTab = AppTab.P2P) }
        } else {
            _uiState.update { it.copy(selectedCategory = category) }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectP2PSide(side: P2PSide) {
        _uiState.update { it.copy(p2pSide = side) }
    }

    fun selectP2PPair(pair: String) {
        _uiState.update { it.copy(selectedP2PPair = pair) }
    }

    fun setWalletCurrency(currency: CurrencyCode) {
        _uiState.update { it.copy(walletDisplayCurrency = currency) }
    }

    fun addDemoFunds() {
        if (!requireSignedInOrPrompt(
                "Sign in with Google to top up your simulated wallet.",
                "আপনার ওয়ালেটে ফান্ড যোগ করতে Google দিয়ে সাইন-ইন করুন।"
            )
        ) return
        viewModelScope.launch {
            repository.addDemoFunds(25_000.0).fold(
                onSuccess = {
                    _uiState.update { state ->
                        state.copy(
                            snackbarMessage = tr(
                                state.language,
                                "+৳25,000 simulated demo funds added",
                                "ওয়ালেটে +৳২৫,০০০ ডেমো ফান্ড যোগ হয়েছে"
                            )
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update { state ->
                        state.copy(snackbarMessage = err.message ?: "Error adding funds")
                    }
                }
            )
        }
    }

    fun postListing(
        title: String,
        category: MarketCategory,
        price: Double,
        currency: CurrencyCode,
        description: String
    ) {
        if (!requireSignedInOrPrompt(
                "Sign in with Google to publish a live listing.",
                "নতুন পণ্য লিস্ট করতে Google দিয়ে সাইন-ইন করুন।"
            )
        ) return
        val current = _uiState.value
        val sellerName = current.user.shopName.ifBlank { current.user.displayName }
        viewModelScope.launch {
            repository.publishListing(
                title = title,
                category = category,
                price = price,
                currency = currency,
                description = description,
                sellerName = sellerName,
                sellerVerified = current.user.isSellerVerified
            ).fold(
                onSuccess = {
                    _uiState.update { state ->
                        state.copy(
                            selectedCategory = MarketCategory.ALL,
                            snackbarMessage = tr(
                                state.language,
                                "Live listing published to real-time shop!",
                                "আপনার পণ্য রিয়েল-টাইম শপে লাইভ প্রকাশিত হয়েছে!"
                            )
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update { state ->
                        state.copy(
                            snackbarMessage = tr(
                                state.language,
                                "Publish failed: ${err.message}",
                                "পণ্য প্রকাশ করা যায়নি।"
                            )
                        )
                    }
                }
            )
        }
    }

    fun buyListingWithEscrow(listing: ProductListing) {
        if (!requireSignedInOrPrompt(
                "Sign in with Google to buy with Escrow protection.",
                "এসক্রো সুরক্ষায় কেনাকাটা করতে Google দিয়ে সাইন-ইন করুন।"
            )
        ) return
        val state = _uiState.value
        val bdtCost = listing.price * listing.currency.bdtPerUnitMock
        viewModelScope.launch {
            repository.createEscrowOrder(
                title = if (state.language == AppLanguage.BN) listing.titleBn else listing.titleEn,
                orderType = "Marketplace",
                counterpartyName = listing.sellerName,
                amount = listing.price,
                currency = listing.currency,
                bdtEquivalent = bdtCost,
                currentWallet = state.wallet
            ).fold(
                onSuccess = { shortId ->
                    _uiState.update { s ->
                        s.copy(
                            currentTab = AppTab.VAULT,
                            snackbarMessage = tr(
                                s.language,
                                "Locked in Escrow Vault (#$shortId)",
                                "এসক্রো ভল্টে অর্ডার লকড হয়েছে (#$shortId)"
                            )
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update { s ->
                        s.copy(snackbarMessage = err.message ?: "অর্ডার করা যায়নি।")
                    }
                }
            )
        }
    }

    fun startP2PEscrowTrade(offer: P2POffer, baseAmount: Double) {
        if (!requireSignedInOrPrompt(
                "Sign in with Google to place a P2P escrow order.",
                "P2P এসক্রো ট্রেড শুরু করতে Google দিয়ে সাইন-ইন করুন।"
            )
        ) return
        val state = _uiState.value
        val bdtEquivalent = baseAmount * offer.baseCurrency.bdtPerUnitMock
        val actionText = if (offer.side == P2PSide.BUY) "ক্রয়" else "বিক্রয়"
        viewModelScope.launch {
            repository.createEscrowOrder(
                title = "P2P $actionText $baseAmount ${offer.baseCurrency.label}",
                orderType = "P2P",
                counterpartyName = offer.merchantName,
                amount = baseAmount,
                currency = offer.baseCurrency,
                bdtEquivalent = bdtEquivalent,
                currentWallet = state.wallet
            ).fold(
                onSuccess = { shortId ->
                    _uiState.update { s ->
                        s.copy(
                            currentTab = AppTab.VAULT,
                            snackbarMessage = tr(
                                s.language,
                                "P2P trade locked in Escrow (#$shortId)",
                                "P2P ট্রেড এসক্রো ভল্টে লকড হয়েছে (#$shortId)"
                            )
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update { s ->
                        s.copy(snackbarMessage = err.message ?: "P2P ট্রেড ব্যর্থ হয়েছে।")
                    }
                }
            )
        }
    }

    fun simulateSellerDelivery(orderId: String) {
        if (!requireSignedInOrPrompt("Sign in required.", "সাইন-ইন প্রয়োজন।")) return
        viewModelScope.launch {
            repository.markOrderDelivered(orderId).fold(
                onSuccess = {
                    _uiState.update { state ->
                        state.copy(
                            snackbarMessage = tr(
                                state.language,
                                "Marked delivered! Confirm receipt or open a dispute.",
                                "ডেলিভারি মার্ক হয়েছে! এখন কনফার্ম বা ডিসপিউট করুন।"
                            )
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(snackbarMessage = err.message) }
                }
            )
        }
    }

    fun confirmAndReleaseFunds(orderId: String) {
        if (!requireSignedInOrPrompt("Sign in required.", "সাইন-ইন প্রয়োজন।")) return
        val state = _uiState.value
        val order = state.orders.find { it.id == orderId } ?: return
        viewModelScope.launch {
            repository.confirmAndReleaseOrder(order, state.wallet).fold(
                onSuccess = {
                    _uiState.update { s ->
                        s.copy(
                            snackbarMessage = tr(
                                s.language,
                                "Funds released to ${order.counterpartyName}. Trade complete!",
                                "${order.counterpartyName} কে ফান্ড রিলিজ করা হয়েছে। ট্রেড সম্পন্ন!"
                            )
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(snackbarMessage = err.message) }
                }
            )
        }
    }

    fun openDisputeScreen(orderId: String) {
        if (!requireSignedInOrPrompt("Sign in required.", "সাইন-ইন প্রয়োজন।")) return
        _uiState.update { it.copy(activeDisputeOrderId = orderId) }
    }

    fun closeDisputeScreen() {
        _uiState.update { it.copy(activeDisputeOrderId = null) }
    }

    fun submitDispute(orderId: String, reason: String, note: String) {
        if (!requireSignedInOrPrompt("Sign in required.", "সাইন-ইন প্রয়োজন।")) return
        viewModelScope.launch {
            repository.submitDispute(orderId, reason, note).fold(
                onSuccess = {
                    _uiState.update { state ->
                        state.copy(
                            snackbarMessage = tr(
                                state.language,
                                "Dispute opened. Funds remain frozen in vault.",
                                "বিরোধ দাখিল হয়েছে। ফান্ড ভল্টে নিরাপদে ফ্রিজ আছে।"
                            )
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(snackbarMessage = err.message) }
                }
            )
        }
    }

    fun approveDisputeRefundDemo(orderId: String) {
        if (!requireSignedInOrPrompt("Sign in required.", "সাইন-ইন প্রয়োজন।")) return
        val state = _uiState.value
        val order = state.orders.find { it.id == orderId } ?: return
        viewModelScope.launch {
            repository.approveDisputeRefund(order, state.wallet).fold(
                onSuccess = {
                    _uiState.update { s ->
                        s.copy(
                            activeDisputeOrderId = null,
                            snackbarMessage = tr(
                                s.language,
                                "Refund approved! Returned to Available Wallet.",
                                "রিভিউ অনুমোদিত! ফান্ড ব্যবহারযোগ্য ওয়ালেটে রিফান্ড হয়েছে।"
                            )
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(snackbarMessage = err.message) }
                }
            )
        }
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun getDisplayListings(): List<ProductListing> {
        val state = _uiState.value
        return state.listings.ifEmpty {
            if (state.isLiveCatalogLoaded) MockSeedData.initialListings else emptyList()
        }
    }

    fun getDisplayP2POffers(): List<P2POffer> {
        val state = _uiState.value
        return state.p2pOffers.ifEmpty { MockSeedData.initialP2POffers }
    }
}
