package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.CurrencyCode
import com.example.model.EscrowStatus
import com.example.model.tr
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber50
import com.example.ui.theme.Amber600
import com.example.ui.theme.Amber700
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Emerald800
import com.example.ui.theme.Indigo100
import com.example.ui.theme.Indigo700
import com.example.ui.theme.Rose100
import com.example.ui.theme.Rose700
import java.text.NumberFormat
import java.util.Locale

fun formatMoney(amount: Double, currency: CurrencyCode): String {
    return when (currency) {
        CurrencyCode.BTC -> String.format(Locale.US, "₿%.5f", amount)
        CurrencyCode.BDT -> {
            val nf = NumberFormat.getNumberInstance(Locale.US)
            nf.maximumFractionDigits = if (amount % 1.0 == 0.0) 0 else 2
            "৳${nf.format(amount)}"
        }
        CurrencyCode.USD, CurrencyCode.EUR, CurrencyCode.GBP -> {
            val nf = NumberFormat.getNumberInstance(Locale.US)
            nf.minimumFractionDigits = if (amount % 1.0 == 0.0) 0 else 2
            nf.maximumFractionDigits = 2
            "${currency.symbol}${nf.format(amount)}"
        }
    }
}

fun formatBdtAs(bdtAmount: Double, displayCurrency: CurrencyCode): String {
    val converted = bdtAmount / displayCurrency.bdtPerUnitMock
    return formatMoney(converted, displayCurrency)
}

@Composable
fun LanguageToggleChip(
    language: AppLanguage,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("language_toggle_chip")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Language,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = if (language == AppLanguage.EN) "বাংলা" else "EN",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun PrototypeDisclaimerBanner(
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Amber50,
        border = BorderStroke(1.dp, Amber600.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .testTag("safety_disclaimer_banner")
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = Amber700,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = tr(
                        language,
                        "Live Firebase shop & Google Auth • Simulated wallet/FX rates",
                        "লাইভ Firebase শপ ও Google লগইন • সিমুলেটেড ব্যালেন্স ও FX রেট"
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Amber700,
                    modifier = Modifier.weight(1f),
                    maxLines = if (expanded) 3 else 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = Amber700,
                    modifier = Modifier.size(18.dp)
                )
            }
            AnimatedVisibility(visible = expanded) {
                Text(
                    text = tr(
                        language,
                        "Listings, seller profiles, escrow orders, and Google Sign-In use real Firebase Auth & Firestore. Wallet balances and FX/crypto rates are simulated—real money requires a licensed payment/escrow gateway.",
                        "পণ্য, সেলার প্রোফাইল, এসক্রো অর্ডার ও Google সাইন-ইন আসল Firebase Auth ও Firestore ব্যবহার করে। ওয়ালেট ব্যালেন্স ও FX/ক্রিপ্টো রেট সিমুলেটেড—আসল টাকার লেনদেনের জন্য লাইসেন্সপ্রাপ্ত পেমেন্ট/এসক্রো গেটওয়ে প্রয়োজন।"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = Amber700.copy(alpha = 0.9f),
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}

@Composable
fun VerifiedBadgePill(
    language: AppLanguage,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Emerald100,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 6.dp else 9.dp,
                vertical = if (compact) 3.dp else 4.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Verified,
                contentDescription = tr(language, "Verified", "ভেরিফায়েড"),
                tint = Emerald800,
                modifier = Modifier.size(if (compact) 13.dp else 15.dp)
            )
            if (!compact) {
                Text(
                    text = tr(language, "Verified Seller", "ভেরিফায়েড সেলার"),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Emerald800
                )
            }
        }
    }
}

@Composable
fun EscrowStatusBadge(
    status: EscrowStatus,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val (bg, fg, icon) = when (status) {
        EscrowStatus.BUYER_PAID -> Triple(Emerald50, Emerald700, Icons.Rounded.AccountBalanceWallet)
        EscrowStatus.HELD_IN_VAULT -> Triple(Amber100, Amber700, Icons.Rounded.Lock)
        EscrowStatus.SELLER_DELIVERED -> Triple(Emerald100, Emerald800, Icons.Rounded.LocalShipping)
        EscrowStatus.COMPLETED -> Triple(Emerald100, Emerald800, Icons.Rounded.CheckCircle)
        EscrowStatus.DISPUTED -> Triple(Rose100, Rose700, Icons.Rounded.Gavel)
        EscrowStatus.REFUNDED -> Triple(Indigo100, Indigo700, Icons.Rounded.Replay)
    }

    Surface(
        shape = RoundedCornerShape(50),
        color = bg,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = status.label.get(language),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = fg
            )
        }
    }
}

@Composable
fun EscrowStatusTracker(
    status: EscrowStatus,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val isDisputeFlow = status == EscrowStatus.DISPUTED || status == EscrowStatus.REFUNDED
    val steps: List<Pair<String, ImageVector>> = if (isDisputeFlow) {
        listOf(
            tr(language, "Paid", "পেমেন্ট") to Icons.Rounded.AccountBalanceWallet,
            tr(language, "Vault", "ভল্ট") to Icons.Rounded.Lock,
            tr(language, "Dispute", "বিরোধ") to Icons.Rounded.Gavel,
            tr(language, "Refunded", "রিফান্ড") to Icons.Rounded.Replay
        )
    } else {
        listOf(
            tr(language, "Buyer\nPays", "ক্রেতা\nপেমেন্ট") to Icons.Rounded.AccountBalanceWallet,
            tr(language, "Escrow\nVault", "এসক্রো\nভল্ট") to Icons.Rounded.Lock,
            tr(language, "Seller\nDelivers", "বিক্রেতা\nডেলিভারি") to Icons.Rounded.LocalShipping,
            tr(language, "Funds\nReleased", "ফান্ড\nরিলিজ") to Icons.Rounded.CheckCircle
        )
    }

    val activeColor = when {
        status == EscrowStatus.REFUNDED -> Indigo700
        status == EscrowStatus.DISPUTED -> Rose700
        else -> Emerald800
    }

    val inactiveColor = MaterialTheme.colorScheme.outline

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            steps.forEachIndexed { index, (_, icon) ->
                val isReached = index <= status.stepIndex
                val isCurrent = index == status.stepIndex
                val circleColor = when {
                    isReached -> activeColor
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
                val iconTint = if (isReached) Color.White else MaterialTheme.colorScheme.onSurfaceVariant

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(if (isCurrent) 34.dp else 28.dp)
                        .clip(CircleShape)
                        .background(circleColor)
                        .then(
                            if (isCurrent) {
                                Modifier.border(3.dp, activeColor.copy(alpha = 0.25f), CircleShape)
                            } else Modifier
                        )
                ) {
                    Icon(
                        imageVector = if (isReached && !isCurrent) Icons.Rounded.Check else icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(16.dp)
                    )
                }

                if (index < steps.lastIndex) {
                    val connectorFilled = index < status.stepIndex
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .background(if (connectorFilled) activeColor else inactiveColor)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            steps.forEachIndexed { index, (label, _) ->
                val isReached = index <= status.stepIndex
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    fontWeight = if (index == status.stepIndex) FontWeight.Bold else FontWeight.Medium,
                    color = if (isReached) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    lineHeight = 13.sp,
                    modifier = Modifier.width(68.dp)
                )
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun InfoNoteRow(
    text: String,
    tint: Color = Emerald800,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Info,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
