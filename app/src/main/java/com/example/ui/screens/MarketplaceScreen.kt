package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.CurrencyCode
import com.example.model.MarketCategory
import com.example.model.ProductListing
import com.example.model.tr
import com.example.ui.components.PrototypeDisclaimerBanner
import com.example.ui.components.VerifiedBadgePill
import com.example.ui.components.formatBdtAs
import com.example.ui.components.formatMoney
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber700
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald800
import com.example.ui.theme.Emerald950
import com.example.ui.theme.FinanceNumberStyle
import com.example.ui.theme.PureWhite

@Composable
fun MarketplaceScreen(
    language: AppLanguage,
    selectedCategory: MarketCategory,
    searchQuery: String,
    listings: List<ProductListing>,
    onSelectCategory: (MarketCategory) -> Unit,
    onSearchChange: (String) -> Unit,
    onBuyWithEscrow: (ProductListing) -> Unit,
    onOpenPostListing: () -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredListings = remember(listings, selectedCategory, searchQuery) {
        listings.filter { item ->
            val catOk = selectedCategory == MarketCategory.ALL || item.category == selectedCategory
            val q = searchQuery.trim().lowercase()
            val queryOk = q.isEmpty() ||
                item.titleEn.lowercase().contains(q) ||
                item.titleBn.lowercase().contains(q) ||
                item.sellerName.lowercase().contains(q) ||
                item.category.label.en.lowercase().contains(q)
            catOk && queryOk
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PrototypeDisclaimerBanner(language = language)
        }

        // Editorial Escrow Vault Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .testTag("marketplace_hero_banner")
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_escrow),
                    contentDescription = "Escrow Vault Hero",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Emerald950.copy(alpha = 0.90f),
                                    Emerald950.copy(alpha = 0.55f),
                                    Emerald950.copy(alpha = 0.15f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Amber500.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, Amber500.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = Amber500,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = tr(language, "100% ESCROW PROTECTED", "১০০% এসক্রো সুরক্ষিত"),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Amber100
                            )
                        }
                    }
                    Column {
                        Text(
                            text = tr(
                                language,
                                "SafeHaat Marketplace",
                                "সেফহাট মার্কেটপ্লেস"
                            ),
                            style = MaterialTheme.typography.headlineMedium,
                            color = PureWhite
                        )
                        Text(
                            text = tr(
                                language,
                                "Buy clothing, game IDs & digital goods risk-free.",
                                "জামা-কাপড়, গেম আইডি ও ডিজিটাল পণ্য কিনুন নিশ্চিন্তে।"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = Emerald100
                        )
                    }
                }
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = {
                    Text(
                        tr(
                            language,
                            "Search Panjabi, Valorant, Gift Card...",
                            "পাঞ্জাবি, গেম আইডি, গিফট কার্ড খুঁজুন..."
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = if (searchQuery.isNotEmpty()) {
                    {
                        IconButton(
                            onClick = { onSearchChange("") },
                            modifier = Modifier.testTag("clear_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = tr(language, "Clear", "মুছুন")
                            )
                        }
                    }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = Emerald800,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("marketplace_search_input")
            )
        }

        // Category Filter Row
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(MarketCategory.entries) { category ->
                    val isSelected = selectedCategory == category
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectCategory(category) },
                        label = {
                            Text(
                                text = category.label.get(language),
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Emerald800,
                            selectedLabelColor = PureWhite,
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = MaterialTheme.colorScheme.outline,
                            selectedBorderColor = Emerald800
                        ),
                        modifier = Modifier.testTag("market_filter_${category.name.lowercase()}")
                    )
                }
            }
        }

        // Result Count Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tr(
                        language,
                        "${filteredListings.size} Protected Listings",
                        "${filteredListings.size} টি সুরক্ষিত পণ্য"
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    onClick = onOpenPostListing,
                    shape = RoundedCornerShape(50),
                    color = Emerald100,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("inline_post_listing_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = Emerald800,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = tr(language, "Post Listing", "লিস্টিং দিন"),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Emerald800
                        )
                    }
                }
            }
        }

        // Empty State
        if (filteredListings.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = tr(language, "No listings match your filter.", "এই ফিল্টারে কোনো পণ্য পাওয়া যায়নি।"),
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                }
            }
        } else {
            items(filteredListings, key = { it.id }) { listing ->
                ProductListingCard(
                    listing = listing,
                    language = language,
                    onBuyWithEscrow = { onBuyWithEscrow(listing) }
                )
            }
        }
    }
}

@Composable
private fun ProductListingCard(
    listing: ProductListing,
    language: AppLanguage,
    onBuyWithEscrow: () -> Unit
) {
    val bdtApprox = listing.price * listing.currency.bdtPerUnitMock

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("product_card_${listing.id}")
    ) {
        Column {
            // Product Image with category & rating overlay
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            ) {
                Image(
                    painter = painterResource(id = listing.imageRes),
                    contentDescription = listing.titleEn,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Emerald950.copy(alpha = 0.82f)
                    ) {
                        Text(
                            text = listing.category.label.get(language),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = PureWhite,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PureWhite.copy(alpha = 0.94f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = Amber500,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = String.format("%.1f", listing.sellerRating),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Emerald950
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = if (language == AppLanguage.BN) listing.titleBn else listing.titleEn,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (language == AppLanguage.BN) listing.descriptionBn else listing.descriptionEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Seller + Delivery row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = listing.sellerName,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (listing.sellerVerified) {
                            VerifiedBadgePill(language = language, compact = true)
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (language == AppLanguage.BN) listing.deliveryTimeBn else listing.deliveryTimeEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Price + Buy with Escrow Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = formatMoney(listing.price, listing.currency),
                            style = FinanceNumberStyle.copy(fontSize = 19.sp),
                            color = Emerald800
                        )
                        if (listing.currency != CurrencyCode.BDT) {
                            Text(
                                text = "≈ ${formatBdtAs(bdtApprox, CurrencyCode.BDT)} ${tr(language, "demo", "ডেমো")}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Button(
                        onClick = onBuyWithEscrow,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald800),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("buy_escrow_${listing.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tr(language, "Buy with Escrow", "এসক্রোতে কিনুন"),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PostListingModalSheet(
    language: AppLanguage,
    onDismiss: () -> Unit,
    onPublish: (
        title: String,
        category: MarketCategory,
        price: Double,
        currency: CurrencyCode,
        description: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(MarketCategory.CLOTHING) }
    var priceText by remember { mutableStateOf("") }
    var currency by remember { mutableStateOf(CurrencyCode.BDT) }
    var description by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val allowedCategories = listOf(
        MarketCategory.CLOTHING,
        MarketCategory.GAME_IDS,
        MarketCategory.DIGITAL_GOODS
    )
    val allowedCurrencies = listOf(CurrencyCode.BDT, CurrencyCode.USD, CurrencyCode.BTC)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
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
                        text = tr(language, "Post New Listing", "নতুন লিস্টিং পোস্ট করুন"),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = tr(
                            language,
                            "Protected automatically by SafeHaat Escrow Vault.",
                            "সেফহাট এসক্রো ভল্টের অধীনে স্বয়ংক্রিয়ভাবে সুরক্ষিত।"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = tr(language, "Close", "বন্ধ করুন"))
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    errorMsg = null
                },
                label = { Text(tr(language, "Item Title", "পণ্যের শিরোনাম")) },
                placeholder = {
                    Text(tr(language, "e.g., Muslin Sharee / PUBG Conqueror ID", "যেমন: মসলিন শাড়ি / গেম আইডি"))
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("post_title_input")
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = tr(language, "Category", "ক্যাটাগরি"),
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    allowedCategories.forEach { cat ->
                        val selected = cat == category
                        FilterChip(
                            selected = selected,
                            onClick = { category = cat },
                            label = { Text(cat.label.get(language)) },
                            leadingIcon = if (selected) {
                                { Icon(Icons.Rounded.Check, null, Modifier.size(16.dp)) }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Emerald100,
                                selectedLabelColor = Emerald950
                            )
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = {
                        priceText = it
                        errorMsg = null
                    },
                    label = { Text(tr(language, "Price", "মূল্য")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .testTag("post_price_input")
                )
                Row(
                    modifier = Modifier
                        .weight(1.4f)
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    allowedCurrencies.forEach { cur ->
                        val selected = cur == currency
                        Surface(
                            onClick = { currency = cur },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) Emerald800 else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("post_currency_${cur.label.lowercase()}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = cur.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) PureWhite else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text(tr(language, "Description", "বিস্তারিত বিবরণ")) },
                minLines = 3,
                maxLines = 4,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("post_description_input")
            )

            if (errorMsg != null) {
                Text(
                    text = errorMsg!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Amber100
            ) {
                Text(
                    text = tr(
                        language,
                        "Demo note: Published items appear immediately in this prototype session.",
                        "ডেমো নোট: পোস্ট করা পণ্য সাথে সাথেই এই প্রোটোটাইপে দেখা যাবে।"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = Amber700,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Button(
                onClick = {
                    val parsedPrice = priceText.toDoubleOrNull()
                    when {
                        title.isBlank() -> errorMsg = tr(language, "Enter a listing title.", "পণ্যের শিরোনাম দিন।")
                        parsedPrice == null || parsedPrice <= 0.0 -> errorMsg = tr(language, "Enter a valid positive price.", "সঠিক মূল্য দিন।")
                        else -> {
                            onPublish(title, category, parsedPrice, currency, description)
                            onDismiss()
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Emerald800),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("publish_listing_button")
            ) {
                Text(
                    text = tr(language, "Publish with Escrow Protection", "এসক্রো সুরক্ষাসহ প্রকাশ করুন"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
