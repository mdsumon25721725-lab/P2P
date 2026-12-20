package com.example.data

import com.example.R
import com.example.model.CurrencyCode
import com.example.model.EscrowOrder
import com.example.model.EscrowStatus
import com.example.model.MarketCategory
import com.example.model.MockRateItem
import com.example.model.P2POffer
import com.example.model.P2PSide
import com.example.model.ProductListing

object MockSeedData {

    val demoRates: List<MockRateItem> = listOf(
        MockRateItem("USD / BDT", "৳119.50", "+0.4%", true),
        MockRateItem("EUR / BDT", "৳129.80", "+0.2%", true),
        MockRateItem("GBP / BDT", "৳151.20", "-0.1%", false),
        MockRateItem("BTC / USD", "$96,420", "+1.8%", true),
        MockRateItem("BTC / BDT", "৳11.52M", "+1.9%", true)
    )

    val initialListings: List<ProductListing> = listOf(
        ProductListing(
            id = "lst-101",
            titleEn = "Handloom Cotton Panjabi — Teal Trim",
            titleBn = "হ্যান্ডলুম কটন পাঞ্জাবি — টিল এমব্রয়ডারি",
            descriptionEn = "Premium breathable Bangladeshi cotton panjabi with woven collar detail. Sizes M, L, XL ready for Dhaka & nationwide courier.",
            descriptionBn = "আরামদায়ক বাংলাদেশি সুতি হ্যান্ডলুম পাঞ্জাবি, সূক্ষ্ম এমব্রয়ডারি কলারসহ। সাইজ M, L, XL স্টকে আছে।",
            category = MarketCategory.CLOTHING,
            price = 2450.0,
            currency = CurrencyCode.BDT,
            sellerName = "Aarong Loom Studio",
            sellerRating = 4.9,
            sellerVerified = true,
            deliveryTimeEn = "1–2 days courier",
            deliveryTimeBn = "১–২ দিনে কুরিয়ার",
            imageRes = R.drawable.img_clothing_panjabi
        ),
        ProductListing(
            id = "lst-102",
            titleEn = "Valorant Immortal Peak ID (Asia)",
            titleBn = "ভ্যালোর‍্যান্ট ইমর্টাল র‍্যাংক আইডি (এশিয়া)",
            descriptionEn = "Verified OG email handover, 18+ premium weapon skins, clean match history. Transferred strictly under escrow verification.",
            descriptionBn = "ভেরিফায়েড ইমেইল হ্যান্ডওভার, ১৮+ প্রিমিয়াম স্কিন, ক্লিন হিস্ট্রি। এসক্রো ভেরিফিকেশনের মাধ্যমে নিরাপদ ট্রান্সফার।",
            category = MarketCategory.GAME_IDS,
            price = 95.0,
            currency = CurrencyCode.USD,
            sellerName = "DhakaLoot Vault",
            sellerRating = 4.8,
            sellerVerified = true,
            deliveryTimeEn = "15–30 min handover",
            deliveryTimeBn = "১৫–৩০ মিনিটে হস্তান্তর",
            imageRes = R.drawable.img_game_id
        ),
        ProductListing(
            id = "lst-103",
            titleEn = "Pro UI Kit & Commercial Font License",
            titleBn = "প্রো UI কিট ও কমার্শিয়াল ফন্ট লাইসেন্স",
            descriptionEn = "120+ mobile fintech screen templates, Figma source file, and commercial license key delivered immediately after escrow lock.",
            descriptionBn = "১২০+ ফিনটেক মোবাইল স্ক্রিন টেমপ্লেট, ফিগমা ফাইল এবং কমার্শিয়াল লাইসেন্স কী তাৎক্ষণিক ডেলিভারি।",
            category = MarketCategory.DIGITAL_GOODS,
            price = 0.00042,
            currency = CurrencyCode.BTC,
            sellerName = "PixelCraft BD",
            sellerRating = 4.95,
            sellerVerified = true,
            deliveryTimeEn = "Instant digital key",
            deliveryTimeBn = "তাৎক্ষণিক ডিজিটাল কী",
            imageRes = R.drawable.img_digital_goods
        ),
        ProductListing(
            id = "lst-104",
            titleEn = "Festive Silk Blend Kurta Set",
            titleBn = "উৎসবের সিল্ক ব্লেন্ড কুর্তা সেট",
            descriptionEn = "Tailored ivory cotton-silk kurta set with stitched inner finish. 7-day return & escrow buyer inspection window included.",
            descriptionBn = "প্রিমিয়াম আইভরি কটন-সিল্ক কুর্তা সেট। ৭ দিনের রিটার্ন ও এসক্রো ইনস্পেকশন সুবিধা অন্তর্ভুক্ত।",
            category = MarketCategory.CLOTHING,
            price = 3800.0,
            currency = CurrencyCode.BDT,
            sellerName = "Nawab Heritage Wear",
            sellerRating = 4.7,
            sellerVerified = true,
            deliveryTimeEn = "2–3 days courier",
            deliveryTimeBn = "২–৩ দিনে কুরিয়ার",
            imageRes = R.drawable.img_clothing_panjabi
        ),
        ProductListing(
            id = "lst-105",
            titleEn = "eFootball Div-1 Stacked Squad ID",
            titleBn = "ই-ফুটবল ডিভ-১ স্ট্যাকড স্কোয়াড আইডি",
            descriptionEn = "Konami ID transfer with 3180+ team strength, 14 Epic cards. Buyer inspects account before releasing escrow funds.",
            descriptionBn = "৩১৮০+ টিম স্ট্রেংথ ও ১৪টি এপিক কার্ডসহ কোনামি আইডি। ফান্ড রিলিজের আগে যাচাইয়ের সুযোগ।",
            category = MarketCategory.GAME_IDS,
            price = 6200.0,
            currency = CurrencyCode.BDT,
            sellerName = "ApexArena Hub",
            sellerRating = 4.85,
            sellerVerified = true,
            deliveryTimeEn = "20 min live check",
            deliveryTimeBn = "২০ মিনিটে লাইভ চেক",
            imageRes = R.drawable.img_game_id
        ),
        ProductListing(
            id = "lst-106",
            titleEn = "Cloud Backup Gift Voucher ($50)",
            titleBn = "ক্লাউড ব্যাকআপ গিফট ভাউচার ($৫০)",
            descriptionEn = "Official global redeem voucher code ($50 face value) valid for new or existing accounts with code-check warranty.",
            descriptionBn = "অফিশিয়াল গ্লোবাল রিডিম ভাউচার কোড ($৫০ সমমূল্য)। কোড যাচাই ওয়ারেন্টিসহ।",
            category = MarketCategory.DIGITAL_GOODS,
            price = 48.0,
            currency = CurrencyCode.USD,
            sellerName = "VoucherDesk Global",
            sellerRating = 4.92,
            sellerVerified = true,
            deliveryTimeEn = "5 min delivery",
            deliveryTimeBn = "৫ মিনিটে ডেলিভারি",
            imageRes = R.drawable.img_digital_goods
        )
    )

    val initialP2POffers: List<P2POffer> = listOf(
        P2POffer(
            id = "p2p-201",
            side = P2PSide.BUY,
            baseCurrency = CurrencyCode.USD,
            quoteCurrency = CurrencyCode.BDT,
            mockRate = 119.50,
            minLimit = 20.0,
            maxLimit = 500.0,
            availableAmount = 1240.0,
            merchantName = "TrustFX Dhaka",
            completionRate = 99.4,
            totalTrades = 842,
            verified = true,
            paymentMethods = listOf("bKash", "Nagad", "Bank Transfer"),
            avgReleaseMins = 6
        ),
        P2POffer(
            id = "p2p-202",
            side = P2PSide.BUY,
            baseCurrency = CurrencyCode.EUR,
            quoteCurrency = CurrencyCode.BDT,
            mockRate = 129.80,
            minLimit = 25.0,
            maxLimit = 400.0,
            availableAmount = 680.0,
            merchantName = "EuroBridge Desk",
            completionRate = 98.7,
            totalTrades = 415,
            verified = true,
            paymentMethods = listOf("Wise", "City Bank", "bKash"),
            avgReleaseMins = 9
        ),
        P2POffer(
            id = "p2p-203",
            side = P2PSide.BUY,
            baseCurrency = CurrencyCode.BTC,
            quoteCurrency = CurrencyCode.BDT,
            mockRate = 11_522_190.0,
            minLimit = 0.001,
            maxLimit = 0.05,
            availableAmount = 0.145,
            merchantName = "VaultBit Demo",
            completionRate = 99.1,
            totalTrades = 528,
            verified = true,
            paymentMethods = listOf("Bank Transfer", "Nagad"),
            avgReleaseMins = 12
        ),
        P2POffer(
            id = "p2p-204",
            side = P2PSide.SELL,
            baseCurrency = CurrencyCode.USD,
            quoteCurrency = CurrencyCode.BDT,
            mockRate = 118.90,
            minLimit = 15.0,
            maxLimit = 600.0,
            availableAmount = 2100.0,
            merchantName = "Padma Exchange",
            completionRate = 99.6,
            totalTrades = 1290,
            verified = true,
            paymentMethods = listOf("bKash", "Nagad", "Rocket"),
            avgReleaseMins = 5
        ),
        P2POffer(
            id = "p2p-205",
            side = P2PSide.SELL,
            baseCurrency = CurrencyCode.GBP,
            quoteCurrency = CurrencyCode.BDT,
            mockRate = 150.40,
            minLimit = 20.0,
            maxLimit = 350.0,
            availableAmount = 490.0,
            merchantName = "LondonRemit BD",
            completionRate = 98.2,
            totalTrades = 274,
            verified = true,
            paymentMethods = listOf("Bank Transfer", "bKash"),
            avgReleaseMins = 11
        ),
        P2POffer(
            id = "p2p-206",
            side = P2PSide.SELL,
            baseCurrency = CurrencyCode.BTC,
            quoteCurrency = CurrencyCode.USD,
            mockRate = 96_150.0,
            minLimit = 0.0005,
            maxLimit = 0.08,
            availableAmount = 0.32,
            merchantName = "Satoshis BD (Demo)",
            completionRate = 98.9,
            totalTrades = 319,
            verified = true,
            paymentMethods = listOf("Wise", "Escrow USD"),
            avgReleaseMins = 8
        )
    )

    val initialOrders: List<EscrowOrder> = listOf(
        EscrowOrder(
            id = "ESC-8492",
            titleEn = "Valorant Immortal Peak ID (Asia)",
            titleBn = "ভ্যালোর‍্যান্ট ইমর্টাল র‍্যাংক আইডি (এশিয়া)",
            orderType = "Marketplace",
            counterpartyName = "DhakaLoot Vault",
            amount = 95.0,
            currency = CurrencyCode.USD,
            bdtEquivalent = 95.0 * CurrencyCode.USD.bdtPerUnitMock,
            status = EscrowStatus.SELLER_DELIVERED,
            timestampLabel = "Today, 14:20"
        ),
        EscrowOrder(
            id = "ESC-8487",
            titleEn = "P2P Buy 50 USD @ ৳119.50 (Demo)",
            titleBn = "P2P ক্রয় ৫০ USD @ ৳১১৯.৫০ (ডেমো)",
            orderType = "P2P",
            counterpartyName = "TrustFX Dhaka",
            amount = 50.0,
            currency = CurrencyCode.USD,
            bdtEquivalent = 50.0 * 119.50,
            status = EscrowStatus.HELD_IN_VAULT,
            timestampLabel = "Today, 11:05"
        ),
        EscrowOrder(
            id = "ESC-8410",
            titleEn = "Handloom Cotton Panjabi — Teal Trim",
            titleBn = "হ্যান্ডলুম কটন পাঞ্জাবি — টিল এমব্রয়ডারি",
            orderType = "Marketplace",
            counterpartyName = "Aarong Loom Studio",
            amount = 2450.0,
            currency = CurrencyCode.BDT,
            bdtEquivalent = 2450.0,
            status = EscrowStatus.REFUNDED,
            timestampLabel = "Yesterday",
            disputeReason = "Package damaged during courier transit",
            disputeNote = "Reviewed photo proof — simulated full escrow refund approved.",
            refundReviewed = true
        )
    )
}
