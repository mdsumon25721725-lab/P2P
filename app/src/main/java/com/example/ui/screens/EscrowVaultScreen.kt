package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.CurrencyCode
import com.example.model.EscrowOrder
import com.example.model.EscrowStatus
import com.example.model.WalletLedger
import com.example.model.tr
import com.example.ui.components.EscrowStatusBadge
import com.example.ui.components.EscrowStatusTracker
import com.example.ui.components.PrototypeDisclaimerBanner
import com.example.ui.components.formatBdtAs
import com.example.ui.components.formatMoney
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber700
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald800
import com.example.ui.theme.Emerald900
import com.example.ui.theme.Emerald950
import com.example.ui.theme.FinanceNumberStyle
import com.example.ui.theme.Indigo100
import com.example.ui.theme.Indigo700
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Rose100
import com.example.ui.theme.Rose700

@Composable
fun EscrowVaultScreen(
    language: AppLanguage,
    wallet: WalletLedger,
    displayCurrency: CurrencyCode,
    orders: List<EscrowOrder>,
    onSelectDisplayCurrency: (CurrencyCode) -> Unit,
    onAddDemoFunds: () -> Unit,
    onSimulateDelivery: (String) -> Unit,
    onConfirmRelease: (String) -> Unit,
    onOpenDispute: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeCount = orders.count {
        it.status == EscrowStatus.BUYER_PAID ||
            it.status == EscrowStatus.HELD_IN_VAULT ||
            it.status == EscrowStatus.SELLER_DELIVERED ||
            it.status == EscrowStatus.DISPUTED
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PrototypeDisclaimerBanner(language = language)
        }

        // Deep Emerald Wallet & Escrow Ledger Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.linearGradient(listOf(Emerald950, Emerald900, Emerald800)),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .padding(18.dp)
                    .testTag("escrow_wallet_card")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = Amber500,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = tr(language, "Escrow Vault Ledger", "এসক্রো ভল্ট লেজার"),
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite
                            )
                        }
                        // Currency Switcher
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            listOf(CurrencyCode.BDT, CurrencyCode.USD, CurrencyCode.BTC).forEach { cur ->
                                val selected = cur == displayCurrency
                                Surface(
                                    onClick = { onSelectDisplayCurrency(cur) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (selected) Amber500 else PureWhite.copy(alpha = 0.14f),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("wallet_cur_${cur.label.lowercase()}")
                                ) {
                                    Text(
                                        text = cur.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Emerald950 else PureWhite,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Main Available Balance
                    Column {
                        Text(
                            text = tr(language, "Available Balance (Demo)", "ব্যবহারযোগ্য ব্যালেন্স (ডেমো)"),
                            style = MaterialTheme.typography.labelSmall,
                            color = Emerald100
                        )
                        Text(
                            text = formatBdtAs(wallet.availableBdt, displayCurrency),
                            style = FinanceNumberStyle.copy(fontSize = 30.sp),
                            color = PureWhite
                        )
                    }

                    HorizontalDivider(color = PureWhite.copy(alpha = 0.16f))

                    // Locked & Refunded sub-ledger
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LedgerSubBox(
                            label = tr(language, "Locked in Escrow", "এসক্রোতে লকড"),
                            value = formatBdtAs(wallet.lockedEscrowBdt, displayCurrency),
                            accent = Amber500,
                            modifier = Modifier.weight(1f)
                        )
                        LedgerSubBox(
                            label = tr(language, "Refunded", "রিফান্ডকৃত"),
                            value = formatBdtAs(wallet.refundedBdt, displayCurrency),
                            accent = Color(0xFFA5B4FC),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Surface(
                        onClick = onAddDemoFunds,
                        shape = RoundedCornerShape(12.dp),
                        color = PureWhite.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("add_demo_funds_button")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = tr(
                                    language,
                                    "Top Up +৳25,000 Demo Funds",
                                    "+৳২৫,০০০ ডেমো ফান্ড যোগ করুন"
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = PureWhite
                            )
                        }
                    }
                }
            }
        }

        // Orders Section Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tr(language, "Protected Orders", "সুরক্ষিত অর্ডারসমূহ"),
                    style = MaterialTheme.typography.titleLarge
                )
                Surface(shape = RoundedCornerShape(50), color = Emerald100) {
                    Text(
                        text = "$activeCount ${tr(language, "Active", "সক্রিয়")}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Emerald800,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Order Cards
        items(orders, key = { it.id }) { order ->
            EscrowOrderCard(
                order = order,
                language = language,
                onSimulateDelivery = { onSimulateDelivery(order.id) },
                onConfirmRelease = { onConfirmRelease(order.id) },
                onOpenDispute = { onOpenDispute(order.id) }
            )
        }
    }
}

@Composable
private fun LedgerSubBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = PureWhite.copy(alpha = 0.09f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Emerald100.copy(alpha = 0.85f)
            )
            Text(
                text = value,
                style = FinanceNumberStyle.copy(fontSize = 15.sp),
                color = accent
            )
        }
    }
}

@Composable
private fun EscrowOrderCard(
    order: EscrowOrder,
    language: AppLanguage,
    onSimulateDelivery: () -> Unit,
    onConfirmRelease: () -> Unit,
    onOpenDispute: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("escrow_order_card_${order.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Row: ID + Type + Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = order.id,
                        style = FinanceNumberStyle.copy(fontSize = 12.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = order.orderType,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                EscrowStatusBadge(status = order.status, language = language)
            }

            // Title & Amount
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Text(
                        text = if (language == AppLanguage.BN) order.titleBn else order.titleEn,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${tr(language, "Counterparty", "বিক্রেতা")}: ${order.counterpartyName} • ${order.timestampLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formatMoney(order.amount, order.currency),
                        style = FinanceNumberStyle.copy(fontSize = 16.sp),
                        color = Emerald800
                    )
                    if (order.currency != CurrencyCode.BDT) {
                        Text(
                            text = "≈ ${formatMoney(order.bdtEquivalent, CurrencyCode.BDT)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 4-Step Visual Escrow Status Tracker
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier.fillMaxWidth()
            ) {
                EscrowStatusTracker(
                    status = order.status,
                    language = language,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)
                )
            }

            // Dispute / Refund Note if present
            if (order.disputeReason != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (order.status == EscrowStatus.REFUNDED) Indigo100 else Rose100,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = order.disputeReason,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (order.status == EscrowStatus.REFUNDED) Indigo700 else Rose700
                        )
                        order.disputeNote?.let { note ->
                            Text(
                                text = note,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Interactive Actions based on Escrow State
            when (order.status) {
                EscrowStatus.BUYER_PAID, EscrowStatus.HELD_IN_VAULT -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onSimulateDelivery,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("simulate_delivery_${order.id}")
                        ) {
                            Icon(Icons.Rounded.LocalShipping, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = tr(language, "Mark Delivered", "ডেলিভারি ডেমো"),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenDispute,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Rose700.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Rose700),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("dispute_button_${order.id}")
                        ) {
                            Icon(Icons.Rounded.Gavel, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = tr(language, "Dispute / Refund", "বিরোধ / রিফান্ড"),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }

                EscrowStatus.SELLER_DELIVERED -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onConfirmRelease,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Emerald800),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("release_funds_${order.id}")
                        ) {
                            Icon(Icons.Rounded.CheckCircle, null, Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = tr(
                                    language,
                                    "Confirm Receipt & Release Funds",
                                    "পণ্য বুঝে পেয়েছি — ফান্ড রিলিজ করুন"
                                ),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenDispute,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Rose700.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Rose700),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("dispute_button_${order.id}")
                        ) {
                            Icon(Icons.Rounded.Gavel, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = tr(
                                    language,
                                    "Dispute / Refund Request",
                                    "বিরোধ / রিফান্ড আবেদন"
                                ),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                EscrowStatus.DISPUTED -> {
                    Button(
                        onClick = onOpenDispute,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Indigo700),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("review_dispute_${order.id}")
                    ) {
                        Icon(Icons.Rounded.Replay, null, Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = tr(
                                language,
                                "Open Dispute Review & Refund",
                                "বিরোধ পর্যালোচনা ও রিফান্ড দেখুন"
                            ),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                EscrowStatus.COMPLETED, EscrowStatus.REFUNDED -> Unit
            }
        }
    }
}

@Composable
fun DisputeRefundScreen(
    language: AppLanguage,
    order: EscrowOrder,
    onBack: () -> Unit,
    onSubmitDispute: (reason: String, note: String) -> Unit,
    onApproveRefundDemo: () -> Unit
) {
    BackHandler(onBack = onBack)

    val reasons = listOf(
        tr(language, "Item / Game ID not received", "পণ্য / গেম আইডি পাইনি"),
        tr(language, "Item differs from description", "পণ্যের বিবরণের সাথে মিল নেই"),
        tr(language, "P2P payment not released by seller", "বিক্রেতা P2P পেমেন্ট রিলিজ করেনি"),
        tr(language, "Damaged package / invalid digital key", "ক্ষতিগ্রস্ত প্যাকেজ / অকার্যকর ডিজিটাল কী")
    )
    var selectedReason by remember { mutableStateOf(order.disputeReason ?: reasons.first()) }
    var note by remember { mutableStateOf(order.disputeNote ?: "") }

    val isAlreadyDisputed = order.status == EscrowStatus.DISPUTED

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("dispute_screen_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = tr(language, "Back", "পেছনে")
                )
            }
            Text(
                text = tr(language, "Dispute & Escrow Refund", "বিরোধ ও এসক্রো রিফান্ড"),
                style = MaterialTheme.typography.titleLarge
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .widthIn(max = 560.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Frozen Amount Hero
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Rose100,
                border = BorderStroke(1.dp, Rose700.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Lock, null, tint = Rose700, modifier = Modifier.size(18.dp))
                        Text(
                            text = tr(language, "Funds Safely Frozen in Escrow", "এসক্রো ভল্টে ফান্ড নিরাপদে ফ্রিজ আছে"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Rose700
                        )
                    }
                    Text(
                        text = formatMoney(order.bdtEquivalent, CurrencyCode.BDT),
                        style = FinanceNumberStyle.copy(fontSize = 24.sp),
                        color = Rose700
                    )
                    Text(
                        text = "${order.id} • ${if (language == AppLanguage.BN) order.titleBn else order.titleEn}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            EscrowStatusTracker(
                status = if (isAlreadyDisputed) EscrowStatus.DISPUTED else EscrowStatus.HELD_IN_VAULT,
                language = language
            )

            // Reason Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = tr(language, "Select Dispute Reason", "বিরোধের কারণ নির্বাচন করুন"),
                    style = MaterialTheme.typography.titleSmall
                )
                reasons.forEach { reason ->
                    val selected = selectedReason == reason
                    Surface(
                        onClick = { selectedReason = reason },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) Emerald100 else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (selected) Emerald800 else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (selected) Icons.Rounded.RadioButtonChecked else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (selected) Emerald800 else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = reason,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(tr(language, "Evidence / Explanation Note", "প্রমাণ / বিস্তারিত নোট")) },
                placeholder = {
                    Text(
                        tr(
                            language,
                            "Describe what happened (e.g., seller stopped replying)...",
                            "কি ঘটেছে তা লিখুন (যেমন: বিক্রেতা সাড়া দিচ্ছেন না)..."
                        )
                    )
                },
                minLines = 3,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dispute_note_input")
            )

            if (!isAlreadyDisputed) {
                Button(
                    onClick = { onSubmitDispute(selectedReason, note) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Rose700),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("submit_dispute_button")
                ) {
                    Icon(Icons.Rounded.Gavel, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = tr(language, "Open Dispute & Freeze Funds", "বিরোধ দাখিল ও ফান্ড ফ্রিজ করুন"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Demo Review Approval Card -> Returns money to buyer's Available Wallet
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Indigo100,
                border = BorderStroke(1.dp, Indigo700.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = tr(
                            language,
                            "Simulated Escrow Review Resolution",
                            "সিমুলেটেড এসক্রো রিভিউ সমাধান"
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        color = Indigo700
                    )
                    Text(
                        text = tr(
                            language,
                            "In production, a licensed escrow team reviews evidence. Tap below to simulate approving the refund back to the buyer's Available Wallet.",
                            "বাস্তব সিস্টেমে এসক্রো টিম প্রমাণ যাচাই করে। নিচে ট্যাপ করে ক্রেতার ওয়ালেটে রিফান্ড অনুমোদন সিমুলেট করুন।"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Button(
                        onClick = onApproveRefundDemo,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Indigo700),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("approve_refund_demo_button")
                    ) {
                        Icon(Icons.Rounded.Replay, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = tr(
                                language,
                                "Approve Review & Refund Buyer (Demo)",
                                "রিভিউ অনুমোদন ও রিফান্ড করুন (ডেমো)"
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
