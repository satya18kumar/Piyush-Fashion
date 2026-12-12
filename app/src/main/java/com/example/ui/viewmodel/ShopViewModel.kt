package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.BookingEntity
import com.example.data.local.DemoDataSeeder
import com.example.data.local.ProductEntity
import com.example.data.local.ShopSettingsEntity
import com.example.data.model.AppLanguage
import com.example.data.model.BookingStatus
import com.example.data.model.FootwearCategory
import com.example.data.model.PriceSortOption
import com.example.data.repository.ShopRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CatalogFilterState(
    val searchQuery: String = "",
    val selectedCategory: FootwearCategory? = null,
    val selectedSize: String? = null,
    val sortOption: PriceSortOption = PriceSortOption.FEATURED,
)

data class DashboardMetrics(
    val totalProducts: Int = 0,
    val totalBookings: Int = 0,
    val pendingBookings: Int = 0,
    val todaysBookings: Int = 0,
    val lowStockItems: List<ProductEntity> = emptyList(),
)

class ShopViewModel(private val repository: ShopRepository) : ViewModel() {

    private val _catalogFilter = MutableStateFlow(CatalogFilterState())
    val catalogFilter: StateFlow<CatalogFilterState> = _catalogFilter.asStateFlow()

    val settings: StateFlow<ShopSettingsEntity> = repository.observeSettings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DemoDataSeeder.defaultSettings())

    val visibleProducts: StateFlow<List<ProductEntity>> = repository.observeVisibleProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allProducts: StateFlow<List<ProductEntity>> = repository.observeAllProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBookings: StateFlow<List<BookingEntity>> = repository.observeAllBookings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredProducts: StateFlow<List<ProductEntity>> =
        combine(visibleProducts, _catalogFilter) { products, filter ->
            val q = filter.searchQuery.trim().lowercase()
            val filtered = products.filter { product ->
                val matchesQuery = q.isEmpty() ||
                    product.name.lowercase().contains(q) ||
                    product.brand.lowercase().contains(q) ||
                    product.category.lowercase().contains(q) ||
                    product.description.lowercase().contains(q)
                val matchesCategory = filter.selectedCategory == null ||
                    product.category.equals(filter.selectedCategory.key, ignoreCase = true)
                val matchesSize = filter.selectedSize == null ||
                    product.sizesList.any { it.equals(filter.selectedSize, ignoreCase = true) }
                matchesQuery && matchesCategory && matchesSize
            }
            when (filter.sortOption) {
                PriceSortOption.FEATURED -> filtered
                PriceSortOption.LOW_TO_HIGH -> filtered.sortedBy { it.priceInr }
                PriceSortOption.HIGH_TO_LOW -> filtered.sortedByDescending { it.priceInr }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dashboardMetrics: StateFlow<DashboardMetrics> =
        combine(allProducts, allBookings) { products, bookings ->
            DashboardMetrics(
                totalProducts = products.size,
                totalBookings = bookings.size,
                pendingBookings = bookings.count {
                    it.status.equals(BookingStatus.PENDING.key, ignoreCase = true)
                },
                todaysBookings = bookings.count {
                    it.pickupDay.equals("Today", ignoreCase = true)
                },
                lowStockItems = products.filter { it.stockCount <= 3 }.sortedBy { it.stockCount },
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardMetrics())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun toggleLanguage() {
        val current = settings.value
        val nextCode = if (current.languageCode == AppLanguage.ENGLISH.code) {
            AppLanguage.HINGLISH.code
        } else {
            AppLanguage.ENGLISH.code
        }
        viewModelScope.launch {
            repository.saveSettings(current.copy(languageCode = nextCode))
        }
    }

    fun updateSearchQuery(query: String) {
        _catalogFilter.update { it.copy(searchQuery = query) }
    }

    fun selectCategory(category: FootwearCategory?) {
        _catalogFilter.update { it.copy(selectedCategory = category) }
    }

    fun selectSizeFilter(size: String?) {
        _catalogFilter.update { it.copy(selectedSize = size) }
    }

    fun selectSortOption(option: PriceSortOption) {
        _catalogFilter.update { it.copy(sortOption = option) }
    }

    fun clearCatalogFilters() {
        _catalogFilter.value = CatalogFilterState()
    }

    fun submitBooking(
        product: ProductEntity,
        selectedSize: String,
        selectedColor: String,
        customerName: String,
        customerPhone: String,
        pickupDay: String,
        pickupTime: String,
        note: String,
        onCreated: (BookingEntity) -> Unit,
    ) {
        viewModelScope.launch {
            val created = repository.createBooking(
                BookingEntity(
                    bookingCode = "",
                    productId = product.id,
                    productName = product.name,
                    productBrand = product.brand,
                    productImageSource = product.imageSource,
                    priceInr = product.priceInr,
                    selectedSize = selectedSize,
                    selectedColor = selectedColor,
                    customerName = customerName.trim(),
                    customerPhone = customerPhone.trim(),
                    pickupDay = pickupDay,
                    pickupTime = pickupTime,
                    note = note.trim(),
                    status = BookingStatus.PENDING.key,
                )
            )
            onCreated(created)
        }
    }

    fun updateBookingStatus(bookingId: Long, status: BookingStatus) {
        viewModelScope.launch {
            repository.updateBookingStatus(bookingId, status.key)
        }
    }

    fun saveProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.saveProduct(product)
        }
    }

    fun toggleProductVisibility(product: ProductEntity) {
        viewModelScope.launch {
            repository.toggleProductVisibility(product)
        }
    }

    fun deleteProduct(productId: Long) {
        viewModelScope.launch {
            repository.deleteProduct(productId)
        }
    }

    fun saveSettings(updated: ShopSettingsEntity) {
        viewModelScope.launch {
            repository.saveSettings(updated)
        }
    }

    fun resetDemoData() {
        viewModelScope.launch {
            repository.resetDemoData()
            clearCatalogFilters()
        }
    }

    class Factory(private val repository: ShopRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ShopViewModel(repository) as T
        }
    }
}
