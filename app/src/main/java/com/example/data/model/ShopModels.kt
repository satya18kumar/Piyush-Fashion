package com.example.data.model

enum class FootwearCategory(
    val key: String,
    val labelEn: String,
    val labelHi: String,
) {
    MEN("Men", "Men", "Gents / Men"),
    WOMEN("Women", "Women", "Ladies / Women"),
    KIDS("Kids", "Kids", "Bachon Ke"),
    SPORTS_SHOES("Sports Shoes", "Sports Shoes", "Sports Jootay"),
    SANDALS_SLIPPERS("Sandals & Slippers", "Sandals & Slippers", "Sandals & Chappal"),
    FORMAL_SHOES("Formal Shoes", "Formal Shoes", "Formal Jootay");

    fun displayLabel(lang: AppLanguage): String =
        if (lang == AppLanguage.HINGLISH) labelHi else labelEn

    companion object {
        fun fromKey(key: String): FootwearCategory =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: MEN
    }
}

enum class BookingStatus(
    val key: String,
    val labelEn: String,
    val labelHi: String,
) {
    PENDING("Pending", "Pending", "Pending Hai"),
    CONFIRMED("Confirmed", "Confirmed", "Confirm Ho Gaya"),
    PICKED_UP("Picked Up", "Picked Up", "Le Liya Gaya"),
    CANCELLED("Cancelled", "Cancelled", "Cancel Ho Gaya");

    fun displayLabel(lang: AppLanguage): String =
        if (lang == AppLanguage.HINGLISH) labelHi else labelEn

    companion object {
        fun fromKey(key: String): BookingStatus =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: PENDING
    }
}

enum class PriceSortOption(val labelEn: String, val labelHi: String) {
    FEATURED("Featured", "Popular"),
    LOW_TO_HIGH("Price: Low to High", "Kam Se Zyada ₹"),
    HIGH_TO_LOW("Price: High to Low", "Zyada Se Kam ₹");

    fun displayLabel(lang: AppLanguage): String =
        if (lang == AppLanguage.HINGLISH) labelHi else labelEn
}

enum class AppLanguage(val code: String, val badgeLabel: String) {
    ENGLISH("en", "EN"),
    HINGLISH("hi", "Hinglish");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

/**
 * Simple bilingual helper so customers and shop staff can toggle
 * cleanly between English and friendly Hinglish labels.
 */
object AppStrings {
    fun pickupBanner(lang: AppLanguage): String = if (lang == AppLanguage.HINGLISH) {
        "Online Book Karein • Dukaan Par Pay & Pickup Karein • No Delivery"
    } else {
        "Book online, pay and pick up at the shop. No delivery."
    }

    fun searchPlaceholder(lang: AppLanguage): String = if (lang == AppLanguage.HINGLISH) {
        "Jootay, brand ya category khojein..."
    } else {
        "Search shoes, brand or style..."
    }

    fun exploreFootwear(lang: AppLanguage): String = if (lang == AppLanguage.HINGLISH) {
        "Sabhi Jootay Dekhein"
    } else {
        "Explore Footwear"
    }

    fun shopByCategory(lang: AppLanguage): String = if (lang == AppLanguage.HINGLISH) {
        "Category Chunein"
    } else {
        "Shop by Category"
    }

    fun featuredCollection(lang: AppLanguage): String = if (lang == AppLanguage.HINGLISH) {
        "Trending Jootay"
    } else {
        "Trending Footwear"
    }

    fun bookThisItem(lang: AppLanguage): String = if (lang == AppLanguage.HINGLISH) {
        "Yeh Item Book Karein"
    } else {
        "Book This Item"
    }

    fun outOfStock(lang: AppLanguage): String = if (lang == AppLanguage.HINGLISH) {
        "Stock Khatam"
    } else {
        "Out of Stock"
    }

    fun lowStock(count: Int, lang: AppLanguage): String = if (lang == AppLanguage.HINGLISH) {
        "Sirf $count Bache Hain"
    } else {
        "Only $count Left"
    }

    fun inStock(count: Int, lang: AppLanguage): String = if (lang == AppLanguage.HINGLISH) {
        "Stock Mein Hai ($count)"
    } else {
        "In Stock ($count)"
    }

    fun payAtShopNotice(shopName: String, lang: AppLanguage): String =
        if (lang == AppLanguage.HINGLISH) {
            "Koi online payment nahi hai. $shopName par aakar try karein, pay karein aur pickup karein."
        } else {
            "No online payment needed. Pay by Cash or UPI when you pick up at $shopName."
        }

    fun confirmBookingBtn(lang: AppLanguage): String = if (lang == AppLanguage.HINGLISH) {
        "Shop Booking Confirm Karein"
    } else {
        "Confirm Shop Booking"
    }

    fun navHome(lang: AppLanguage): String = "Home"
    fun navShop(lang: AppLanguage): String = if (lang == AppLanguage.HINGLISH) "Dukaan" else "Shop"
    fun navBookings(lang: AppLanguage): String = "Bookings"
    fun navInfo(lang: AppLanguage): String = if (lang == AppLanguage.HINGLISH) "Pata / Info" else "Info"

    fun myBookingsTitle(lang: AppLanguage): String = if (lang == AppLanguage.HINGLISH) {
        "Meri Bookings"
    } else {
        "My Bookings"
    }

    fun shopInfoTitle(lang: AppLanguage): String = if (lang == AppLanguage.HINGLISH) {
        "Dukaan Ki Jankari"
    } else {
        "Shop Details & Contact"
    }

    fun callNow(lang: AppLanguage): String = if (lang == AppLanguage.HINGLISH) "Call Karein" else "Call Now"
    fun whatsappShop(lang: AppLanguage): String = if (lang == AppLanguage.HINGLISH) "WhatsApp Karein" else "WhatsApp"
    fun getDirections(lang: AppLanguage): String = if (lang == AppLanguage.HINGLISH) "Rasta Dekhein" else "Get Directions"
    fun ownerLogin(lang: AppLanguage): String = if (lang == AppLanguage.HINGLISH) "Dukaan Malik Login" else "Owner Login"
}

val ALL_UK_SIZES = listOf("UK 5", "UK 6", "UK 7", "UK 8", "UK 9", "UK 10", "UK 11")
val PICKUP_TIME_SLOTS = listOf(
    "10:00 AM – 1:00 PM",
    "1:00 PM – 4:00 PM",
    "4:00 PM – 7:00 PM",
    "7:00 PM – 9:00 PM"
)
