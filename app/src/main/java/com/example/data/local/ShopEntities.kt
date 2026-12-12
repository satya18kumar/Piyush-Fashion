package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.config.ShopConfig

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val brand: String,
    val category: String,
    val priceInr: Int,
    val sizesCsv: String,
    val colorsCsv: String,
    val description: String,
    val stockCount: Int,
    val isVisible: Boolean = true,
    /**
     * Either a bundled preset key ("preset:sports", "preset:formal", "preset:sandal", "preset:banner")
     * or an absolute local file path copied from the Android Photo Picker.
     */
    val imageSource: String,
) {
    val sizesList: List<String>
        get() = sizesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    val colorsList: List<String>
        get() = colorsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val bookingCode: String,
    val productId: Long,
    val productName: String,
    val productBrand: String,
    val productImageSource: String,
    val priceInr: Int,
    val selectedSize: String,
    val selectedColor: String,
    val customerName: String,
    val customerPhone: String,
    val pickupDay: String,
    val pickupTime: String,
    val note: String = "",
    val status: String = "Pending",
    val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "shop_settings")
data class ShopSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val shopName: String = ShopConfig.DEFAULT_SHOP_NAME,
    val phone: String = ShopConfig.DEFAULT_PHONE,
    val address: String = ShopConfig.DEFAULT_ADDRESS,
    val openingHours: String = ShopConfig.DEFAULT_OPENING_HOURS,
    val bannerTitle: String = ShopConfig.DEFAULT_BANNER_TITLE,
    val bannerSubtitle: String = ShopConfig.DEFAULT_BANNER_SUBTITLE,
    val logoPath: String = "",
    val brandThemeId: String = "deep_blue_orange",
    val ownerPin: String = ShopConfig.DEFAULT_OWNER_PIN,
    val languageCode: String = "en",
)
