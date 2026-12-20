package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.onGoogleSignInClicked
import com.example.model.AppLanguage
import com.example.model.MarketCategory
import com.example.model.UserProfile
import com.example.model.tr
import com.example.ui.components.LanguageToggleChip
import com.example.ui.components.VerifiedBadgePill
import com.example.ui.theme.Amber500
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald800
import com.example.ui.theme.Emerald950
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Rose100
import com.example.ui.theme.Rose700

/**
 * Reusable real Jetpack Credential Manager Google Sign-In button.
 */
@Composable
fun RealGoogleSignInButton(
    language: AppLanguage,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }

    Surface(
        onClick = {
            if (!isLoading) {
                isLoading = true
                onGoogleSignInClicked(
                    context = context,
                    credentialManager = credentialManager,
                    onAuthSuccess = {
                        isLoading = false
                        onAuthSuccess()
                    },
                    onAuthError = { msg ->
                        isLoading = false
                        onAuthError(msg)
                    },
                    scope = scope,
                    onAuthCancelled = {
                        isLoading = false
                    }
                )
            }
        },
        shape = RoundedCornerShape(14.dp),
        color = PureWhite,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("google_signin_button")
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Emerald800,
                    strokeWidth = 2.5.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = tr(language, "Signing in...", "সাইন-ইন হচ্ছে..."),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            } else {
                GoogleBrandMark(modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = tr(
                        language,
                        "Continue with Google",
                        "Google দিয়ে সাইন-ইন করুন"
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

/**
 * Auth-Gate ModalBottomSheet opened whenever a guest tries to buy, sell, post, or use Escrow.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoogleAuthGateSheet(
    language: AppLanguage,
    reasonText: String?,
    onDismiss: () -> Unit,
    onAuthSuccess: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .padding(bottom = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = tr(language, "Close", "বন্ধ করুন")
                    )
                }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Emerald100)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = Emerald800,
                    modifier = Modifier.size(34.dp)
                )
            }

            Text(
                text = tr(
                    language,
                    "Sign in to unlock SafeHaat",
                    "সব অপশন চালু করতে সাইন-ইন করুন"
                ),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )

            Text(
                text = reasonText ?: tr(
                    language,
                    "Browse freely anytime. Sign in with your Google account to buy, sell, post real-time listings, trade P2P, and use Escrow Vault.",
                    "অ্যাপে ঘুরে দেখতে কোনো লগইন লাগবে না। তবে কেনা, বিক্রি, রিয়েল-টাইম লিস্টিং পোস্ট, P2P ট্রেড ও এসক্রো ওয়ালেট ব্যবহার করতে আপনার Google অ্যাকাউন্ট দিয়ে সাইন-ইন করুন।"
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Emerald50,
                border = BorderStroke(1.dp, Emerald800.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Lock, null, tint = Emerald800, modifier = Modifier.size(18.dp))
                    Text(
                        text = tr(
                            language,
                            "Protected by real Firebase Authentication & Firestore real-time database.",
                            "আসল Firebase অথেনটিকেশন ও রিয়েল-টাইম Firestore ডেটাবেস দ্বারা সুরক্ষিত।"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = Emerald950
                    )
                }
            }

            if (errorMsg != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Rose100,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = Rose700,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            RealGoogleSignInButton(
                language = language,
                onAuthSuccess = {
                    errorMsg = null
                    onAuthSuccess()
                },
                onAuthError = { msg -> errorMsg = msg }
            )
        }
    }
}

/**
 * Compact inline Guest Lock Card shown inside private tabs (Escrow Vault / Profile).
 */
@Composable
fun GuestLockPromptCard(
    language: AppLanguage,
    title: String,
    subtitle: String,
    onSignInSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Emerald100)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = Emerald800,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (errorMsg != null) {
                Text(
                    text = errorMsg!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }
            RealGoogleSignInButton(
                language = language,
                onAuthSuccess = {
                    errorMsg = null
                    onSignInSuccess()
                },
                onAuthError = { msg -> errorMsg = msg }
            )
        }
    }
}

@Composable
private fun GoogleBrandMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = size.minDimension * 0.22f, cap = StrokeCap.Butt)
        val inset = size.minDimension * 0.12f
        val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
        val topLeft = Offset(inset, inset)
        drawArc(Color(0xFF4285F4), -45f, 100f, false, topLeft, arcSize, style = stroke)
        drawArc(Color(0xFF34A853), 55f, 95f, false, topLeft, arcSize, style = stroke)
        drawArc(Color(0xFFFBBC05), 150f, 65f, false, topLeft, arcSize, style = stroke)
        drawArc(Color(0xFFEA4335), 215f, 100f, false, topLeft, arcSize, style = stroke)
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(size.width * 0.50f, size.height * 0.50f),
            end = Offset(size.width * 0.90f, size.height * 0.50f),
            strokeWidth = size.minDimension * 0.20f
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SellerOnboardingScreen(
    language: AppLanguage,
    user: UserProfile,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    onSaveSeller: (shopName: String, phone: String, categories: Set<MarketCategory>) -> Unit
) {
    BackHandler(onBack = onBack)

    var shopName by remember { mutableStateOf(user.shopName.ifBlank { "${user.displayName} শপ" }) }
    var phone by remember { mutableStateOf(user.phoneNumber.ifBlank { "+880 17" }) }
    var selectedCategories by remember {
        mutableStateOf(
            if (user.sellerCategories.isNotEmpty()) user.sellerCategories
            else setOf(MarketCategory.CLOTHING)
        )
    }
    var showError by remember { mutableStateOf(false) }

    val selectableCategories = listOf(
        MarketCategory.CLOTHING,
        MarketCategory.GAME_IDS,
        MarketCategory.DIGITAL_GOODS,
        MarketCategory.P2P_TRADE
    )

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
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("seller_onboarding_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = tr(language, "Back", "পেছনে")
                    )
                }
                Text(
                    text = tr(language, "Seller Setup", "সেলার শপ সেটআপ"),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            LanguageToggleChip(language = language, onToggle = onToggleLanguage)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .widthIn(max = 560.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Emerald950,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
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
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Emerald800)
                            ) {
                                Text(
                                    text = shopName.take(1).uppercase().ifBlank { "S" },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PureWhite
                                )
                            }
                            Column {
                                Text(
                                    text = shopName.ifBlank { tr(language, "Your Shop Name", "আপনার শপের নাম") },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite
                                )
                                Text(
                                    text = phone,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Emerald100
                                )
                            }
                        }
                        VerifiedBadgePill(language = language, compact = true)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Verified, null, tint = Amber500, modifier = Modifier.size(16.dp))
                        Text(
                            text = tr(language, "Live Shop Badge saved in Firestore", "লাইভ শপ ব্যাজ Firestore-এ সংরক্ষিত হবে"),
                            style = MaterialTheme.typography.labelSmall,
                            color = Amber500
                        )
                    }
                }
            }

            OutlinedTextField(
                value = shopName,
                onValueChange = {
                    shopName = it
                    showError = false
                },
                label = { Text(tr(language, "Business / Shop Name", "ব্যবসা / শপের নাম")) },
                leadingIcon = { Icon(Icons.Rounded.Storefront, contentDescription = null) },
                singleLine = true,
                isError = showError && shopName.isBlank(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shop_name_input")
            )

            OutlinedTextField(
                value = phone,
                onValueChange = {
                    phone = it
                    showError = false
                },
                label = { Text(tr(language, "Contact Phone Number", "যোগাযোগের ফোন নম্বর")) },
                leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                isError = showError && phone.isBlank(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shop_phone_input")
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = tr(language, "Select Selling Categories", "বিক্রির ক্যাটাগরি নির্বাচন করুন"),
                    style = MaterialTheme.typography.titleSmall
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    selectableCategories.forEach { category ->
                        val isSelected = selectedCategories.contains(category)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedCategories = if (isSelected) {
                                    selectedCategories - category
                                } else {
                                    selectedCategories + category
                                }
                                showError = false
                            },
                            label = { Text(category.label.get(language)) },
                            leadingIcon = if (isSelected) {
                                { Icon(Icons.Rounded.Check, null, Modifier.size(16.dp)) }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Emerald100,
                                selectedLabelColor = Emerald950,
                                selectedLeadingIconColor = Emerald800
                            )
                        )
                    }
                }
            }

            if (showError) {
                Text(
                    text = tr(
                        language,
                        "Please enter shop name, phone number, and at least one category.",
                        "শপের নাম, ফোন নম্বর এবং অন্তত একটি ক্যাটাগরি দিন।"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    if (shopName.isBlank() || phone.isBlank() || selectedCategories.isEmpty()) {
                        showError = true
                    } else {
                        onSaveSeller(shopName, phone, selectedCategories)
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Emerald800),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("activate_seller_button")
            ) {
                Icon(Icons.Rounded.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr(language, "Save & Activate Seller Badge", "সেভ করে সেলার ব্যাজ চালু করুন"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
