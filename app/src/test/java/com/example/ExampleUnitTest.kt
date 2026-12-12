package com.example

import com.example.config.ShopConfig
import com.example.data.local.BookingEntity
import com.example.data.local.DemoDataSeeder
import com.example.data.local.ProductEntity
import com.example.data.local.ShopSettingsEntity
import com.example.data.model.BookingStatus
import com.example.data.model.FootwearCategory
import com.example.data.model.PriceSortOption
import com.example.data.repository.ShopRepository
import com.example.ui.viewmodel.ShopViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExampleUnitTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun demoSeeder_has15ProductsAcrossAllCategoriesAnd6Bookings() {
        val products = DemoDataSeeder.sampleProducts()
        val bookings = DemoDataSeeder.sampleBookings()
        val settings = DemoDataSeeder.defaultSettings()

        assertEquals(15, products.size)
        assertEquals(6, bookings.size)
        assertEquals("Piyush Fashion", settings.shopName)
        assertEquals("9555739985", settings.phone)
        assertEquals("1234", settings.ownerPin)

        FootwearCategory.entries.forEach { cat ->
            assertTrue(
                "Category ${cat.key} should have sample products",
                products.any { it.category == cat.key }
            )
        }
        assertTrue(products.all { it.priceInr > 0 })
    }

    @Test
    fun viewModel_filtersSortsAndCreatesBooking() = runTest {
        val repo = FakeShopRepository()
        val vm = ShopViewModel(repo)
        advanceUntilIdle()

        // Filter by Sports Shoes and sort Low to High
        vm.selectCategory(FootwearCategory.SPORTS_SHOES)
        vm.selectSortOption(PriceSortOption.LOW_TO_HIGH)
        val sports = vm.filteredProducts.first { it.isNotEmpty() }
        assertEquals(2, sports.size)
        assertTrue(sports[0].priceInr <= sports[1].priceInr)

        // Filter by UK 11
        vm.selectCategory(null)
        vm.selectSizeFilter("UK 11")
        val uk11 = vm.filteredProducts.first { it.isNotEmpty() && it.size > 2 }
        assertTrue(uk11.isNotEmpty())
        assertTrue(uk11.all { it.sizesList.contains("UK 11") })

        // Create booking
        var createdBooking: BookingEntity? = null
        vm.submitBooking(
            product = uk11.first(),
            selectedSize = "UK 11",
            selectedColor = "Royal Blue",
            customerName = "Rohan",
            customerPhone = "9876543210",
            pickupDay = "Today",
            pickupTime = "4:00 PM – 7:00 PM",
            note = "Test note",
            onCreated = { createdBooking = it },
        )
        advanceUntilIdle()

        assertTrue(createdBooking != null)
        assertEquals(7, vm.allBookings.first { it.size == 7 }.size)
        assertEquals(ShopConfig.DEFAULT_OWNER_PIN, vm.settings.first().ownerPin)
    }

    private class FakeShopRepository : ShopRepository {
        private val productsFlow = MutableStateFlow(
            DemoDataSeeder.sampleProducts().mapIndexed { i, p -> p.copy(id = (i + 1).toLong()) }
        )
        private val bookingsFlow = MutableStateFlow(
            DemoDataSeeder.sampleBookings().mapIndexed { i, b -> b.copy(id = (i + 1).toLong()) }
        )
        private val settingsFlow = MutableStateFlow(DemoDataSeeder.defaultSettings())

        override fun observeVisibleProducts(): Flow<List<ProductEntity>> =
            productsFlow.map { list -> list.filter { it.isVisible } }

        override fun observeAllProducts(): Flow<List<ProductEntity>> = productsFlow
        override fun observeAllBookings(): Flow<List<BookingEntity>> = bookingsFlow
        override fun observeSettings(): Flow<ShopSettingsEntity> = settingsFlow

        override suspend fun ensureSeeded() = Unit
        override suspend fun resetDemoData() = Unit

        override suspend fun getProductById(id: Long): ProductEntity? =
            productsFlow.value.firstOrNull { it.id == id }

        override suspend fun saveProduct(product: ProductEntity): Long {
            val nextId = (productsFlow.value.maxOfOrNull { it.id } ?: 0L) + 1L
            val saved = if (product.id == 0L) product.copy(id = nextId) else product
            productsFlow.value = productsFlow.value.filterNot { it.id == saved.id } + saved
            return saved.id
        }

        override suspend fun toggleProductVisibility(product: ProductEntity) {
            productsFlow.value = productsFlow.value.map {
                if (it.id == product.id) it.copy(isVisible = !it.isVisible) else it
            }
        }

        override suspend fun deleteProduct(productId: Long) {
            productsFlow.value = productsFlow.value.filterNot { it.id == productId }
        }

        override suspend fun createBooking(booking: BookingEntity): BookingEntity {
            val nextId = (bookingsFlow.value.maxOfOrNull { it.id } ?: 0L) + 1L
            val created = booking.copy(id = nextId, bookingCode = "PF-200$nextId")
            bookingsFlow.value = listOf(created) + bookingsFlow.value
            return created
        }

        override suspend fun updateBookingStatus(bookingId: Long, newStatus: String) {
            bookingsFlow.value = bookingsFlow.value.map {
                if (it.id == bookingId) it.copy(status = newStatus) else it
            }
        }

        override suspend fun saveSettings(settings: ShopSettingsEntity) {
            settingsFlow.value = settings
        }
    }
}
