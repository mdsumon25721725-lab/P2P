package com.example.data

import android.content.Context
import com.example.R
import com.example.model.CurrencyCode
import com.example.model.EscrowOrder
import com.example.model.EscrowStatus
import com.example.model.MarketCategory
import com.example.model.P2POffer
import com.example.model.P2PSide
import com.example.model.ProductListing
import com.example.model.WalletLedger
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Locale

class SafeHaatRepository(
    private val db: FirebaseFirestore?,
    private val auth: com.google.firebase.auth.FirebaseAuth?
) {

    constructor(context: Context) : this(
        db = if (isFirebaseReady(context)) {
            try {
                val dbId = context.applicationContext.getString(R.string.firestore_database_id).trim()
                if (dbId.isNotBlank()) FirebaseFirestore.getInstance(dbId) else null
            } catch (_: Exception) {
                null
            }
        } else null,
        auth = safeFirebaseAuthOrNull(context)
    )

    val isFirebaseConnected: Boolean
        get() = db != null && auth != null

    private fun requireDb(): FirebaseFirestore {
        return db ?: throw IllegalStateException("এই APK-তে Firebase কনফিগার করা নেই (google-services.json যুক্ত নেই)।")
    }

    private fun requireUserId(): String {
        return auth?.currentUser?.uid
            ?: throw IllegalStateException("প্রথমে Google দিয়ে সাইন-ইন করুন।")
    }

    // --- PUBLIC REAL-TIME CATALOG (Guest Browse Allowed!) ---

    fun observeListings(): Flow<List<ProductListing>> = flow {
        val firestore = db
        if (firestore == null) {
            emit(emptyList())
            return@flow
        }
        val path = "listings"
        emitAll(
            firestore.collection(path)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(60)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreListing::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { it.toDomain() }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeP2POffers(): Flow<List<P2POffer>> = flow {
        val firestore = db
        if (firestore == null) {
            emit(emptyList())
            return@flow
        }
        val path = "p2pOffers"
        emitAll(
            firestore.collection(path)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(60)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreP2POffer::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { it.toDomain() }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    // --- PRIVATE AUTH-GATED STREAMS (Owner-Only!) ---

    fun observeUserProfile(uid: String): Flow<FirestoreUserProfile?> = flow {
        require(uid.isNotBlank())
        val firestore = db
        if (firestore == null) {
            emit(null)
            return@flow
        }
        val path = "users/$uid"
        emitAll(
            firestore.collection("users").document(uid)
                .snapshots()
                .map { doc ->
                    if (doc.exists()) {
                        doc.toObject(
                            FirestoreUserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth?.currentUser?.uid == uid) {
                        val toLog = fsError ?: (error as? Exception)
                        if (toLog != null) handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeOrders(uid: String): Flow<List<EscrowOrder>> = flow {
        require(uid.isNotBlank())
        val firestore = db
        if (firestore == null) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$uid/orders"
        emitAll(
            firestore.collection("users").document(uid).collection("orders")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreEscrowOrder::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { it.toDomain() }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth?.currentUser?.uid == uid) {
                        val toLog = fsError ?: (error as? Exception)
                        if (toLog != null) handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    // --- AUTH-GATED MUTATIONS (Result<Unit> Crash-Safe!) ---

    suspend fun ensureUserProfile(displayName: String, email: String?): Result<Unit> {
        val firestore = db ?: return Result.failure(IllegalStateException("এই APK-তে Firebase কনফিগার করা নেই (google-services.json যুক্ত নেই)।"))
        val uid = auth?.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docPath = "users/$uid"
        return try {
            val docRef = firestore.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to displayName.trim().ifBlank { "SafeHaat User" }.take(80),
                    "email" to (email?.take(120) ?: ""),
                    "shopName" to "",
                    "phoneNumber" to "",
                    "sellerCategories" to emptyList<String>(),
                    "sellerVerified" to false,
                    "availableBdt" to 85_000.0,
                    "lockedEscrowBdt" to 0.0,
                    "refundedBdt" to 0.0,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveSellerOnboarding(
        shopName: String,
        phoneNumber: String,
        categories: Set<MarketCategory>
    ): Result<Unit> {
        var docPath = "users/${auth?.currentUser?.uid ?: "guest"}"
        return try {
            val firestore = requireDb()
            val uid = requireUserId()
            docPath = "users/$uid"
            val docRef = firestore.collection("users").document(uid)
            val catNames = categories.map { it.name }.take(5)
            docRef.update(
                mapOf(
                    "shopName" to shopName.trim().take(80),
                    "phoneNumber" to phoneNumber.trim().take(30),
                    "sellerCategories" to catNames,
                    "sellerVerified" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun publishListing(
        title: String,
        category: MarketCategory,
        price: Double,
        currency: CurrencyCode,
        description: String,
        sellerName: String,
        sellerVerified: Boolean
    ): Result<Unit> {
        var docPath = "listings"
        return try {
            val firestore = requireDb()
            val uid = requireUserId()
            val validCat = when (category) {
                MarketCategory.GAME_IDS, MarketCategory.DIGITAL_GOODS -> category
                else -> MarketCategory.CLOTHING
            }
            val imageKey = when (validCat) {
                MarketCategory.GAME_IDS -> "game_ids"
                MarketCategory.DIGITAL_GOODS -> "digital_goods"
                else -> "clothing"
            }
            val docRef = firestore.collection("listings").document()
            docPath = docRef.path
            val payload = mapOf(
                "sellerUid" to uid,
                "title" to title.trim().take(120),
                "description" to description.trim().ifBlank { "সেফহাট এসক্রো সুরক্ষাসহ লিস্ট করা হয়েছে।" }.take(1000),
                "category" to validCat.name,
                "price" to price,
                "currency" to currency.name,
                "sellerName" to sellerName.trim().ifBlank { "SafeHaat Seller" }.take(80),
                "sellerRating" to 5.0,
                "sellerVerified" to sellerVerified,
                "deliveryTime" to "১–২ দিনে ডেলিভারি",
                "imageKey" to imageKey,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteListing(listingId: String): Result<Unit> {
        val docPath = "listings/$listingId"
        return try {
            val firestore = requireDb()
            requireUserId()
            firestore.collection("listings").document(listingId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addDemoFunds(amountBdt: Double = 25_000.0): Result<Unit> {
        var docPath = "users/${auth?.currentUser?.uid ?: "guest"}"
        return try {
            val firestore = requireDb()
            val uid = requireUserId()
            docPath = "users/$uid"
            firestore.collection("users").document(uid).update(
                mapOf(
                    "availableBdt" to FieldValue.increment(amountBdt),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createEscrowOrder(
        title: String,
        orderType: String,
        counterpartyName: String,
        amount: Double,
        currency: CurrencyCode,
        bdtEquivalent: Double,
        currentWallet: WalletLedger
    ): Result<String> {
        var docPath = "users/${auth?.currentUser?.uid ?: "guest"}/orders"
        return try {
            val firestore = requireDb()
            val uid = requireUserId()
            if (currentWallet.availableBdt < bdtEquivalent) {
                return Result.failure(IllegalStateException("পর্যাপ্ত ব্যালেন্স নেই। এসক্রো ওয়ালেট থেকে ফান্ড যোগ করুন।"))
            }
            val userRef = firestore.collection("users").document(uid)
            val orderRef = userRef.collection("orders").document()
            docPath = orderRef.path
            val orderPayload = mapOf(
                "userId" to uid,
                "title" to title.trim().take(160),
                "orderType" to if (orderType == "P2P") "P2P" else "Marketplace",
                "counterpartyName" to counterpartyName.trim().ifBlank { "Seller" }.take(80),
                "amount" to amount,
                "currency" to currency.name,
                "bdtEquivalent" to bdtEquivalent,
                "status" to EscrowStatus.HELD_IN_VAULT.name,
                "refundReviewed" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            firestore.runBatch { batch ->
                batch.set(orderRef, orderPayload)
                batch.update(
                    userRef,
                    mapOf(
                        "availableBdt" to (currentWallet.availableBdt - bdtEquivalent).coerceAtLeast(0.0),
                        "lockedEscrowBdt" to (currentWallet.lockedEscrowBdt + bdtEquivalent),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(orderRef.id.take(8).uppercase())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markOrderDelivered(orderId: String): Result<Unit> {
        var docPath = "users/${auth?.currentUser?.uid ?: "guest"}/orders/$orderId"
        return try {
            val firestore = requireDb()
            val uid = requireUserId()
            docPath = "users/$uid/orders/$orderId"
            firestore.collection("users").document(uid).collection("orders").document(orderId)
                .update(
                    mapOf(
                        "status" to EscrowStatus.SELLER_DELIVERED.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun confirmAndReleaseOrder(order: EscrowOrder, wallet: WalletLedger): Result<Unit> {
        var docPath = "users/${auth?.currentUser?.uid ?: "guest"}/orders/${order.id}"
        return try {
            val firestore = requireDb()
            val uid = requireUserId()
            val userRef = firestore.collection("users").document(uid)
            val orderRef = userRef.collection("orders").document(order.id)
            docPath = orderRef.path
            firestore.runBatch { batch ->
                batch.update(
                    orderRef,
                    mapOf(
                        "status" to EscrowStatus.COMPLETED.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    userRef,
                    mapOf(
                        "lockedEscrowBdt" to (wallet.lockedEscrowBdt - order.bdtEquivalent).coerceAtLeast(0.0),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitDispute(orderId: String, reason: String, note: String): Result<Unit> {
        var docPath = "users/${auth?.currentUser?.uid ?: "guest"}/orders/$orderId"
        return try {
            val firestore = requireDb()
            val uid = requireUserId()
            docPath = "users/$uid/orders/$orderId"
            firestore.collection("users").document(uid).collection("orders").document(orderId)
                .update(
                    mapOf(
                        "status" to EscrowStatus.DISPUTED.name,
                        "disputeReason" to reason.trim().take(200),
                        "disputeNote" to note.trim().ifBlank { "ক্রেতা এসক্রো রিভিউ আবেদন করেছেন।" }.take(1000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun approveDisputeRefund(order: EscrowOrder, wallet: WalletLedger): Result<Unit> {
        var docPath = "users/${auth?.currentUser?.uid ?: "guest"}/orders/${order.id}"
        return try {
            val firestore = requireDb()
            val uid = requireUserId()
            val userRef = firestore.collection("users").document(uid)
            val orderRef = userRef.collection("orders").document(order.id)
            docPath = orderRef.path
            firestore.runBatch { batch ->
                batch.update(
                    orderRef,
                    mapOf(
                        "status" to EscrowStatus.REFUNDED.name,
                        "refundReviewed" to true,
                        "disputeNote" to (order.disputeNote ?: "রিভিউ শেষে ক্রেতাকে রিফান্ড অনুমোদিত হয়েছে।").take(1000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    userRef,
                    mapOf(
                        "lockedEscrowBdt" to (wallet.lockedEscrowBdt - order.bdtEquivalent).coerceAtLeast(0.0),
                        "availableBdt" to (wallet.availableBdt + order.bdtEquivalent),
                        "refundedBdt" to (wallet.refundedBdt + order.bdtEquivalent),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun seedStarterCatalog(): Result<Unit> {
        var docPath = "listings"
        return try {
            val firestore = requireDb()
            val uid = requireUserId()
            val batch = firestore.batch()
            MockSeedData.initialListings.forEach { item ->
                val imageKey = when (item.category) {
                    MarketCategory.GAME_IDS -> "game_ids"
                    MarketCategory.DIGITAL_GOODS -> "digital_goods"
                    else -> "clothing"
                }
                val ref = firestore.collection("listings").document("seed_${item.id}")
                docPath = ref.path
                batch.set(
                    ref,
                    mapOf(
                        "sellerUid" to uid,
                        "title" to item.titleBn,
                        "description" to item.descriptionBn,
                        "category" to item.category.name,
                        "price" to item.price,
                        "currency" to item.currency.name,
                        "sellerName" to item.sellerName,
                        "sellerRating" to item.sellerRating,
                        "sellerVerified" to item.sellerVerified,
                        "deliveryTime" to item.deliveryTimeBn,
                        "imageKey" to imageKey,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            MockSeedData.initialP2POffers.forEach { offer ->
                val ref = firestore.collection("p2pOffers").document("seed_${offer.id}")
                docPath = ref.path
                batch.set(
                    ref,
                    mapOf(
                        "merchantUid" to uid,
                        "side" to offer.side.name,
                        "baseCurrency" to offer.baseCurrency.name,
                        "quoteCurrency" to offer.quoteCurrency.name,
                        "rate" to offer.mockRate,
                        "minLimit" to offer.minLimit,
                        "maxLimit" to offer.maxLimit,
                        "availableAmount" to offer.availableAmount,
                        "merchantName" to offer.merchantName,
                        "completionRate" to offer.completionRate,
                        "totalTrades" to offer.totalTrades.toLong(),
                        "verified" to offer.verified,
                        "paymentMethods" to offer.paymentMethods,
                        "avgReleaseMins" to offer.avgReleaseMins.toLong(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // --- SAFE MAPPERS ---

    private fun FirestoreListing.toDomain(): ProductListing {
        val cat = enumValues<MarketCategory>().firstOrNull { it.name == category } ?: MarketCategory.CLOTHING
        val cur = enumValues<CurrencyCode>().firstOrNull { it.name == currency } ?: CurrencyCode.BDT
        val img = when (imageKey) {
            "game_ids" -> R.drawable.img_game_id
            "digital_goods" -> R.drawable.img_digital_goods
            else -> R.drawable.img_clothing_panjabi
        }
        return ProductListing(
            id = id,
            titleEn = title,
            titleBn = title,
            descriptionEn = description,
            descriptionBn = description,
            category = cat,
            price = price,
            currency = cur,
            sellerName = sellerName,
            sellerRating = sellerRating,
            sellerVerified = sellerVerified,
            deliveryTimeEn = deliveryTime,
            deliveryTimeBn = deliveryTime,
            imageRes = img,
            isUserCreated = auth?.currentUser?.uid == sellerUid
        )
    }

    private fun FirestoreP2POffer.toDomain(): P2POffer {
        val parsedSide = enumValues<P2PSide>().firstOrNull { it.name == side } ?: P2PSide.BUY
        val base = enumValues<CurrencyCode>().firstOrNull { it.name == baseCurrency } ?: CurrencyCode.USD
        val quote = enumValues<CurrencyCode>().firstOrNull { it.name == quoteCurrency } ?: CurrencyCode.BDT
        return P2POffer(
            id = id,
            side = parsedSide,
            baseCurrency = base,
            quoteCurrency = quote,
            mockRate = rate,
            minLimit = minLimit,
            maxLimit = maxLimit,
            availableAmount = availableAmount,
            merchantName = merchantName,
            completionRate = completionRate,
            totalTrades = totalTrades.toInt(),
            verified = verified,
            paymentMethods = paymentMethods,
            avgReleaseMins = avgReleaseMins.toInt()
        )
    }

    private fun FirestoreEscrowOrder.toDomain(): EscrowOrder {
        val cur = enumValues<CurrencyCode>().firstOrNull { it.name == currency } ?: CurrencyCode.BDT
        val st = enumValues<EscrowStatus>().firstOrNull { it.name == status } ?: EscrowStatus.HELD_IN_VAULT
        val timeText = createdAt?.toDate()?.let {
            SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(it)
        } ?: "এইমাত্র"
        return EscrowOrder(
            id = id,
            titleEn = title,
            titleBn = title,
            orderType = orderType,
            counterpartyName = counterpartyName,
            amount = amount,
            currency = cur,
            bdtEquivalent = bdtEquivalent,
            status = st,
            timestampLabel = timeText,
            disputeReason = disputeReason,
            disputeNote = disputeNote,
            refundReviewed = refundReviewed
        )
    }
}
