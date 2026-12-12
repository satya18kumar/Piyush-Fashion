package com.example.data.repository

import com.example.data.local.BookingDao
import com.example.data.local.BookingEntity
import com.example.data.local.DemoDataSeeder
import com.example.data.local.ProductDao
import com.example.data.local.ProductEntity
import com.example.data.local.ShopSettingsDao
import com.example.data.local.ShopSettingsEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Clean repository contract separating UI/ViewModel from storage.
 * Currently backed by local Room database; swap this implementation
 * with a Firebase Firestore / REST backend later without changing screens.
 */
interface ShopRepository {
    fun observeVisibleProducts(): Flow<List<ProductEntity>>
    fun observeAllProducts(): Flow<List<ProductEntity>>
    fun observeAllBookings(): Flow<List<BookingEntity>>
    fun observeSettings(): Flow<ShopSettingsEntity>

    suspend fun ensureSeeded()
    suspend fun resetDemoData()

    suspend fun getProductById(id: Long): ProductEntity?
    suspend fun saveProduct(product: ProductEntity): Long
    suspend fun toggleProductVisibility(product: ProductEntity)
    suspend fun deleteProduct(productId: Long)

    suspend fun createBooking(booking: BookingEntity): BookingEntity
    suspend fun updateBookingStatus(bookingId: Long, newStatus: String)

    suspend fun saveSettings(settings: ShopSettingsEntity)
}

class LocalShopRepository(
    private val productDao: ProductDao,
    private val bookingDao: BookingDao,
    private val settingsDao: ShopSettingsDao,
) : ShopRepository {

    private val seedMutex = Mutex()

    override fun observeVisibleProducts(): Flow<List<ProductEntity>> =
        productDao.observeVisibleProducts()

    override fun observeAllProducts(): Flow<List<ProductEntity>> =
        productDao.observeAllProducts()

    override fun observeAllBookings(): Flow<List<BookingEntity>> =
        bookingDao.observeAllBookings()

    override fun observeSettings(): Flow<ShopSettingsEntity> =
        settingsDao.observeSettings().map { it ?: DemoDataSeeder.defaultSettings() }

    override suspend fun ensureSeeded() {
        seedMutex.withLock {
            if (settingsDao.getSettingsOnce() == null) {
                settingsDao.upsertSettings(DemoDataSeeder.defaultSettings())
            }
            if (productDao.getProductCount() == 0 && bookingDao.getBookingCount() == 0) {
                productDao.insertProducts(DemoDataSeeder.sampleProducts())
                bookingDao.insertBookings(DemoDataSeeder.sampleBookings())
            }
        }
    }

    override suspend fun resetDemoData() {
        seedMutex.withLock {
            productDao.clearAllProducts()
            bookingDao.clearAllBookings()
            productDao.insertProducts(DemoDataSeeder.sampleProducts())
            bookingDao.insertBookings(DemoDataSeeder.sampleBookings())
            settingsDao.upsertSettings(DemoDataSeeder.defaultSettings())
        }
    }

    override suspend fun getProductById(id: Long): ProductEntity? =
        productDao.getProductById(id)

    override suspend fun saveProduct(product: ProductEntity): Long {
        return if (product.id == 0L) {
            productDao.insertProduct(product)
        } else {
            productDao.updateProduct(product)
            product.id
        }
    }

    override suspend fun toggleProductVisibility(product: ProductEntity) {
        productDao.updateProduct(product.copy(isVisible = !product.isVisible))
    }

    override suspend fun deleteProduct(productId: Long) {
        productDao.deleteProductById(productId)
    }

    override suspend fun createBooking(booking: BookingEntity): BookingEntity {
        val uniqueSuffix = (1050..9999).random()
        val withCode = booking.copy(
            bookingCode = if (booking.bookingCode.isBlank()) "PF-$uniqueSuffix" else booking.bookingCode,
            createdAtMillis = System.currentTimeMillis(),
        )
        val insertedId = bookingDao.insertBooking(withCode)
        return withCode.copy(id = insertedId)
    }

    override suspend fun updateBookingStatus(bookingId: Long, newStatus: String) {
        bookingDao.updateBookingStatus(bookingId, newStatus)
    }

    override suspend fun saveSettings(settings: ShopSettingsEntity) {
        settingsDao.upsertSettings(settings.copy(id = 1))
    }
}
