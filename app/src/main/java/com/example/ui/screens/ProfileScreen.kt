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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.ProductListing
import com.example.model.UserProfile
import com.example.model.tr
import com.example.ui.components.VerifiedBadgePill
import com.example.ui.components.formatMoney
import com.example.ui.theme.Amber50
import com.example.ui.theme.Amber600
import com.example.ui.theme.Amber700
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald800
import com.example.ui.theme.Emerald950
import com.example.ui.theme.FinanceNumberStyle
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Rose700

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    language: AppLanguage,
    user: UserProfile,
    myListings: List<ProductListing>,
    onToggleLanguage: () -> Unit,
    onOpenSellerSetup: () -> Unit,
    onResetDemo: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Account Header Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Emerald800)
                    ) {
                        Text(
                            text = user.displayName.take(1).uppercase(),
                            style = MaterialTheme.typography.headlineMedium,
                            color = PureWhite
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = user.displayName,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = user.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        if (user.isSellerVerified) {
                            VerifiedBadgePill(language = language)
                        } else {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = tr(language, "Buyer Account (Demo)", "ক্রেতা অ্যাকাউন্ট (ডেমো)"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Seller Shop Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Emerald950,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Storefront, null, tint = Emerald100)
                            Text(
                                text = tr(language, "Seller Shop Profile", "সেলার শপ প্রোফাইল"),
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite
                            )
                        }
                        if (user.isSellerVerified) {
                            Icon(Icons.Rounded.Verified, null, tint = Emerald100)
                        }
                    }

                    if (user.isSellerVerified) {
                        Text(
                            text = user.shopName,
                            style = MaterialTheme.typography.headlineMedium,
                            color = PureWhite
                        )
                        Text(
                            text = user.phoneNumber,
                            style = MaterialTheme.typography.bodySmall,
                            color = Emerald100
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            user.sellerCategories.forEach { cat ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = PureWhite.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = cat.label.get(language),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PureWhite,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            text = tr(
                                language,
                                "Complete quick onboarding to get your shop name, contact phone, and Verified Seller Badge.",
                                "শপের নাম, ফোন নম্বর এবং ভেরিফায়েড সেলার ব্যাজ পেতে সেটআপ সম্পন্ন করুন।"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = Emerald100
                        )
                    }

                    Button(
                        onClick = onOpenSellerSetup,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Emerald100,
                            contentColor = Emerald950
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("profile_seller_setup_button")
                    ) {
                        Icon(
                            imageVector = if (user.isSellerVerified) Icons.Rounded.Edit else Icons.Rounded.Verified,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (user.isSellerVerified) {
                                tr(language, "Edit Seller Shop", "সেলার শপ এডিট করুন")
                            } else {
                                tr(language, "Start Seller Onboarding", "সেলার সেটআপ শুরু করুন")
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // My Posted Listings
        if (myListings.isNotEmpty()) {
            item {
                Text(
                    text = tr(language, "My Posted Listings (${myListings.size})", "আমার পোস্ট করা পণ্য (${myListings.size})"),
                    style = MaterialTheme.typography.titleMedium
                )
            }
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        myListings.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.titleEn,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = item.category.label.get(language),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = formatMoney(item.price, item.currency),
                                    style = FinanceNumberStyle,
                                    color = Emerald800
                                )
                            }
                        }
                    }
                }
            }
        }

        // Language Toggle Card
        item {
            Surface(
                onClick = onToggleLanguage,
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_language_button")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Language, null, tint = Emerald800)
                        Column {
                            Text(
                                text = tr(language, "Interface Language", "অ্যাপের ভাষা"),
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = tr(language, "English / বাংলা bilingual UI", "বাংলা / English দ্বিভাষিক ইন্টারফেস"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Surface(shape = RoundedCornerShape(50), color = Emerald100) {
                        Text(
                            text = if (language == AppLanguage.EN) "বাংলা" else "English",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Emerald800,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Full Legal / Safety Disclaimer Card
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Amber50,
                border = BorderStroke(1.dp, Amber600.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.WarningAmber, null, tint = Amber700, modifier = Modifier.size(18.dp))
                        Text(
                            text = tr(language, "Safety & Prototype Disclaimer", "নিরাপত্তা ও প্রোটোটাইপ ডিসক্লেইমার"),
                            style = MaterialTheme.typography.titleSmall,
                            color = Amber700
                        )
                    }
                    Text(
                        text = tr(
                            language,
                            "This prototype uses simulated wallet balances, mock crypto/FX rates, and local interactive state. Real-money transactions require a production backend, KYC/AML compliance, and a licensed payment & escrow provider.",
                            "এই প্রোটোটাইপে সিমুলেটেড ওয়ালেট ব্যালেন্স, মক ক্রিপ্টো/FX রেট এবং লোকাল ইন্টার‍্যাক্টিভ ডেটা ব্যবহৃত হয়েছে। বাস্তব লেনদেনের জন্য প্রোডাকশন ব্যাকএন্ড, KYC/AML কমপ্লায়েন্স এবং লাইসেন্সপ্রাপ্ত পেমেন্ট ও এসক্রো প্রোভাইডার প্রয়োজন।"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = Amber700
                    )
                }
            }
        }

        // Reset & Sign Out
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onResetDemo,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("sync_shop_button")
                ) {
                    Icon(Icons.Rounded.Refresh, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr(language, "Sync Catalog", "শপ সিঙ্ক"))
                }
                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Rose700.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Rose700),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr(language, "Sign Out", "সাইন আউট"))
                }
            }
        }
    }
}
