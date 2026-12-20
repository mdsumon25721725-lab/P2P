package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable

enum class AppLanguage(val code: String, val label: String) {
    EN("en", "EN"),
    BN("bn", "বাংলা")
}

@Immutable
data class BilingualText(val en: String, val bn: String) {
    fun get(lang: AppLanguage): String = if (lang == AppLanguage.BN) bn else en
}

fun tr(lang: AppLanguage, en: String, bn: String): String =
    if (lang == AppLanguage.BN) bn else en

enum class CurrencyCode(
    val symbol: String,
    val label: String,
    val bdtPerUnitMock: Double
) {
    BDT("৳", "BDT", 1.0),
    USD("$", "USD", 119.50),
    EUR("€", "EUR", 129.80),
    GBP("£", "GBP", 151.20),
    BTC("₿", "BTC", 11_522_190.0)
}

enum class MarketCategory(val label: BilingualText) {
    ALL(BilingualText("All", "সব")),
    CLOTHING(BilingualText("Clothing", "জামা-কাপড়")),
    GAME_IDS(BilingualText("Game IDs", "গেম আইডি")),
    DIGITAL_GOODS(BilingualText("Digital Items", "ডিজিটাল আইটেম")),
    P2P_TRADE(BilingualText("P2P Trade", "P2P ট্রেড"))
}

enum class AppTab(val label: BilingualText) {
    MARKET(BilingualText("Market", "বাজার")),
    P2P(BilingualText("P2P Trade", "P2P ট্রেড")),
    VAULT(BilingualText("Escrow", "এসক্রো")),
    PROFILE(BilingualText("Profile", "প্রোফাইল"))
}

enum class P2PSide(val label: BilingualText) {
    BUY(BilingualText("BUY", "কিনুন")),
    SELL(BilingualText("SELL", "বিক্রি করুন"))
}

enum class EscrowStatus(val stepIndex: Int, val label: BilingualText) {
    BUYER_PAID(0, BilingualText("Buyer Pays", "ক্রেতা পেমেন্ট করেছে")),
    HELD_IN_VAULT(1, BilingualText("Held in Escrow Vault", "এসক্রো ভল্টে লকড")),
    SELLER_DELIVERED(2, BilingualText("Seller Delivers", "বিক্রেতা ডেলিভারি করেছে")),
    COMPLETED(3, BilingualText("Released & Completed", "ফান্ড রিলিজড ও সম্পন্ন")),
    DISPUTED(2, BilingualText("Under Dispute Review", "বিরোধ পর্যালোচনায়")),
    REFUNDED(3, BilingualText("Refunded to Buyer", "ক্রেতাকে রিফান্ডকৃত"))
}

@Immutable
data class UserProfile(
    val isSignedIn: Boolean = false,
    val displayName: String = "Md Sumon",
    val email: String = "mdsumon257217@gmail.com",
    val shopName: String = "",
    val phoneNumber: String = "",
    val sellerCategories: Set<MarketCategory> = emptySet(),
    val isSellerVerified: Boolean = false
)

@Immutable
data class ProductListing(
    val id: String,
    val titleEn: String,
    val titleBn: String,
    val descriptionEn: String,
    val descriptionBn: String,
    val category: MarketCategory,
    val price: Double,
    val currency: CurrencyCode,
    val sellerName: String,
    val sellerRating: Double,
    val sellerVerified: Boolean,
    val deliveryTimeEn: String,
    val deliveryTimeBn: String,
    @DrawableRes val imageRes: Int,
    val isUserCreated: Boolean = false
)

@Immutable
data class P2POffer(
    val id: String,
    val side: P2PSide, // From user's perspective: BUY means user buys baseCurrency
    val baseCurrency: CurrencyCode,
    val quoteCurrency: CurrencyCode,
    val mockRate: Double,
    val minLimit: Double,
    val maxLimit: Double,
    val availableAmount: Double,
    val merchantName: String,
    val completionRate: Double,
    val totalTrades: Int,
    val verified: Boolean,
    val paymentMethods: List<String>,
    val avgReleaseMins: Int
)

@Immutable
data class EscrowOrder(
    val id: String,
    val titleEn: String,
    val titleBn: String,
    val orderType: String, // "Marketplace" or "P2P"
    val counterpartyName: String,
    val amount: Double,
    val currency: CurrencyCode,
    val bdtEquivalent: Double,
    val status: EscrowStatus,
    val timestampLabel: String,
    val disputeReason: String? = null,
    val disputeNote: String? = null,
    val refundReviewed: Boolean = false
)

@Immutable
data class WalletLedger(
    val availableBdt: Double = 85_000.0,
    val lockedEscrowBdt: Double = 0.0,
    val refundedBdt: Double = 0.0
)

@Immutable
data class MockRateItem(
    val pairLabel: String,
    val rateText: String,
    val changePercent: String,
    val isPositive: Boolean
)
