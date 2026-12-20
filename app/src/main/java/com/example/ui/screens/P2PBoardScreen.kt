package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MockSeedData
import com.example.model.AppLanguage
import com.example.model.CurrencyCode
import com.example.model.P2POffer
import com.example.model.P2PSide
import com.example.model.tr
import com.example.ui.components.PrototypeDisclaimerBanner
import com.example.ui.components.formatMoney
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber700
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Emerald800
import com.example.ui.theme.Emerald950
import com.example.ui.theme.FinanceNumberStyle
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Rose100
import com.example.ui.theme.Rose700
import java.text.NumberFormat
import java.util.Locale

@Composable
fun P2PBoardScreen(
    language: AppLanguage,
    selectedSide: P2PSide,
    selectedPairFilter: String,
    offers: List<P2POffer>,
    onSelectSide: (P2PSide) -> Unit,
    onSelectPairFilter: (String) -> Unit,
    onStartEscrowTrade: (P2POffer, Double) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTradeOffer by remember { mutableStateOf<P2POffer?>(null) }

    val filteredOffers = remember(offers, selectedSide, selectedPairFilter) {
        offers.filter { offer ->
            offer.side == selectedSide &&
                (selectedPairFilter == "ALL" || offer.baseCurrency.label == selectedPairFilter)
        }
    }

    val pairFilters = listOf("ALL", "USD", "EUR", "GBP", "BTC")

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PrototypeDisclaimerBanner(language = language)
        }

        // Simulated Demo Rates Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CurrencyExchange,
                            contentDescription = null,
                            tint = Emerald800,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = tr(language, "P2P Market Rates", "P2P মার্কেট রেট"),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Surface(shape = RoundedCornerShape(50), color = Amber100) {
                        Text(
                            text = tr(language, "SIMULATED / DEMO", "ডেমো রেট"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Amber700,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(MockSeedData.demoRates) { rate ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = rate.pairLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = rate.rateText,
                                        style = FinanceNumberStyle.copy(fontSize = 14.sp),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = rate.changePercent,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (rate.isPositive) Emerald700 else Rose700
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // BUY / SELL Segmented Switcher
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    P2PSide.entries.forEach { side ->
                        val isSelected = selectedSide == side
                        val activeBg = if (side == P2PSide.BUY) Emerald800 else Rose700
                        Surface(
                            onClick = { onSelectSide(side) },
                            shape = RoundedCornerShape(11.dp),
                            color = if (isSelected) activeBg else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("p2p_side_${side.name.lowercase()}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (side == P2PSide.BUY) {
                                        tr(language, "BUY (Escrow)", "কিনুন (এসক্রো)")
                                    } else {
                                        tr(language, "SELL (Escrow)", "বিক্রি করুন (এসক্রো)")
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Pair Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(pairFilters) { pair ->
                    val isSelected = selectedPairFilter == pair
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectPairFilter(pair) },
                        label = {
                            Text(
                                text = when (pair) {
                                    "ALL" -> tr(language, "All Pairs", "সব পেয়ার")
                                    "BTC" -> "BTC"
                                    else -> "$pair ⇄ BDT"
                                },
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Emerald100,
                            selectedLabelColor = Emerald950,
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier.testTag("p2p_pair_${pair.lowercase()}")
                    )
                }
            }
        }

        // Offers List
        if (filteredOffers.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = tr(
                                language,
                                "No demo offers for this pair right now.",
                                "এই পেয়ারে এই মুহূর্তে কোনো ডেমো অফার নেই।"
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredOffers, key = { it.id }) { offer ->
                P2POfferCard(
                    offer = offer,
                    language = language,
                    onTradeClick = { activeTradeOffer = offer }
                )
            }
        }
    }

    activeTradeOffer?.let { offer ->
        P2PTradeCalculatorSheet(
            offer = offer,
            language = language,
            onDismiss = { activeTradeOffer = null },
            onConfirmTrade = { amount ->
                onStartEscrowTrade(offer, amount)
                activeTradeOffer = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun P2POfferCard(
    offer: P2POffer,
    language: AppLanguage,
    onTradeClick: () -> Unit
) {
    val isBuy = offer.side == P2PSide.BUY
    val nf = remember { NumberFormat.getNumberInstance(Locale.US).apply { maximumFractionDigits = 2 } }
    val rateFormatted = "${offer.quoteCurrency.symbol}${nf.format(offer.mockRate)}"

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("p2p_offer_card_${offer.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Trader Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(if (isBuy) Emerald100 else Rose100)
                    ) {
                        Text(
                            text = offer.merchantName.take(1),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isBuy) Emerald800 else Rose700
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = offer.merchantName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            if (offer.verified) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = tr(language, "Verified", "ভেরিফায়েড"),
                                    tint = Emerald700,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                        Text(
                            text = "${offer.totalTrades} ${tr(language, "trades", "ট্রেড")} • ${offer.completionRate}% ${tr(language, "completion", "সম্পন্ন")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${offer.avgReleaseMins}m",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Rate + Limits + Trade Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = rateFormatted,
                            style = FinanceNumberStyle.copy(fontSize = 21.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "/ 1 ${offer.baseCurrency.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "${tr(language, "Available", "উপলব্ধ")}: ${formatMoney(offer.availableAmount, offer.baseCurrency)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${tr(language, "Limits", "সীমা")}: ${formatMoney(offer.minLimit, offer.baseCurrency)} – ${formatMoney(offer.maxLimit, offer.baseCurrency)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = onTradeClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isBuy) Emerald800 else Rose700
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("trade_button_${offer.id}")
                ) {
                    Text(
                        text = if (isBuy) {
                            "${tr(language, "Buy", "কিনুন")} ${offer.baseCurrency.label}"
                        } else {
                            "${tr(language, "Sell", "বিক্রি")} ${offer.baseCurrency.label}"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Payment Method Pills
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                offer.paymentMethods.forEach { method ->
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Emerald50,
                        border = BorderStroke(1.dp, Emerald800.copy(alpha = 0.16f))
                    ) {
                        Text(
                            text = method,
                            style = MaterialTheme.typography.labelSmall,
                            color = Emerald800,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun P2PTradeCalculatorSheet(
    offer: P2POffer,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onConfirmTrade: (Double) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val defaultAmount = remember(offer) {
        if (offer.baseCurrency == CurrencyCode.BTC) "0.002" else "50"
    }
    var amountText by remember { mutableStateOf(defaultAmount) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val parsedAmount = amountText.toDoubleOrNull() ?: 0.0
    val totalQuote = parsedAmount * offer.mockRate
    val isBuy = offer.side == P2PSide.BUY

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isBuy) {
                            tr(language, "Buy ${offer.baseCurrency.label} via Escrow", "${offer.baseCurrency.label} কিনুন (এসক্রো)")
                        } else {
                            tr(language, "Sell ${offer.baseCurrency.label} via Escrow", "${offer.baseCurrency.label} বিক্রি করুন (এসক্রো)")
                        },
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "${offer.merchantName} • ${offer.completionRate}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = tr(language, "Close", "বন্ধ করুন"))
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Amber100
            ) {
                Text(
                    text = tr(
                        language,
                        "Simulated demo rate: 1 ${offer.baseCurrency.label} = ${formatMoney(offer.mockRate, offer.quoteCurrency)}",
                        "সিমুলেটেড ডেমো রেট: ১ ${offer.baseCurrency.label} = ${formatMoney(offer.mockRate, offer.quoteCurrency)}"
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = Amber700,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(12.dp)
                )
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = {
                    amountText = it
                    errorMsg = null
                },
                label = {
                    Text(tr(language, "Amount (${offer.baseCurrency.label})", "পরিমাণ (${offer.baseCurrency.label})"))
                },
                supportingText = {
                    Text("${tr(language, "Limits", "সীমা")}: ${offer.minLimit} – ${offer.maxLimit} ${offer.baseCurrency.label}")
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("p2p_amount_input")
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Emerald50,
                border = BorderStroke(1.dp, Emerald800.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr(language, "Escrow Total (Demo)", "এসক্রো মোট (ডেমো)"),
                        style = MaterialTheme.typography.labelLarge,
                        color = Emerald950
                    )
                    Text(
                        text = formatMoney(totalQuote, offer.quoteCurrency),
                        style = FinanceNumberStyle.copy(fontSize = 18.sp),
                        color = Emerald800
                    )
                }
            }

            if (errorMsg != null) {
                Text(
                    text = errorMsg!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    when {
                        parsedAmount < offer.minLimit || parsedAmount > offer.maxLimit -> {
                            errorMsg = tr(
                                language,
                                "Enter an amount between ${offer.minLimit} and ${offer.maxLimit}.",
                                "${offer.minLimit} থেকে ${offer.maxLimit} এর মধ্যে পরিমাণ দিন।"
                            )
                        }
                        else -> onConfirmTrade(parsedAmount)
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isBuy) Emerald800 else Rose700
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("confirm_p2p_escrow_button")
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr(
                        language,
                        "Lock Order in Escrow Vault",
                        "এসক্রো ভল্টে অর্ডার লক করুন"
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
