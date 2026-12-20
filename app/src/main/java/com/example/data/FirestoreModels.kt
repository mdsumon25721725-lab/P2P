package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class FirestoreListing(
    @DocumentId val id: String = "",
    val sellerUid: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "CLOTHING",
    val price: Double = 0.0,
    val currency: String = "BDT",
    val sellerName: String = "",
    val sellerRating: Double = 5.0,
    val sellerVerified: Boolean = false,
    val deliveryTime: String = "",
    val imageKey: String = "clothing",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreP2POffer(
    @DocumentId val id: String = "",
    val merchantUid: String = "",
    val side: String = "BUY",
    val baseCurrency: String = "USD",
    val quoteCurrency: String = "BDT",
    val rate: Double = 119.50,
    val minLimit: Double = 10.0,
    val maxLimit: Double = 500.0,
    val availableAmount: Double = 0.0,
    val merchantName: String = "",
    val completionRate: Double = 100.0,
    val totalTrades: Long = 0L,
    val verified: Boolean = false,
    val paymentMethods: List<String> = emptyList(),
    val avgReleaseMins: Long = 10L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val shopName: String = "",
    val phoneNumber: String = "",
    val sellerCategories: List<String> = emptyList(),
    val sellerVerified: Boolean = false,
    val availableBdt: Double = 85_000.0,
    val lockedEscrowBdt: Double = 0.0,
    val refundedBdt: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreEscrowOrder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val orderType: String = "Marketplace",
    val counterpartyName: String = "",
    val amount: Double = 0.0,
    val currency: String = "BDT",
    val bdtEquivalent: Double = 0.0,
    val status: String = "HELD_IN_VAULT",
    val disputeReason: String? = null,
    val disputeNote: String? = null,
    val refundReviewed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
