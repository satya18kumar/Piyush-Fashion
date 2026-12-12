package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.BookingEntity
import com.example.data.local.ProductEntity
import com.example.data.model.AppLanguage
import com.example.data.model.AppStrings
import com.example.data.model.BookingStatus
import com.example.ui.components.OwnerPinDialog
import com.example.ui.screens.customer.BookingConfirmationScreen
import com.example.ui.screens.customer.BookingFlowScreen
import com.example.ui.screens.customer.CatalogScreen
import com.example.ui.screens.customer.HomeScreen
import com.example.ui.screens.customer.MyBookingsScreen
import com.example.ui.screens.customer.ProductDetailScreen
import com.example.ui.screens.customer.ShopInfoScreen
import com.example.ui.screens.owner.OwnerPanelScreen
import com.example.ui.theme.BrandThemePreset
import com.example.ui.theme.PiyushFashionTheme
import com.example.ui.viewmodel.ShopViewModel

enum class CustomerTab {
    HOME,
    SHOP,
    BOOKINGS,
    INFO;

    fun label(language: AppLanguage): String = when (this) {
        HOME -> AppStrings.navHome(language)
        SHOP -> AppStrings.navShop(language)
        BOOKINGS -> AppStrings.navBookings(language)
        INFO -> AppStrings.navInfo(language)
    }
}

sealed interface CustomerOverlay {
    data class ProductDetail(val productId: Long) : CustomerOverlay
    data class BookingFlow(
        val product: ProductEntity,
        val size: String,
        val color: String,
    ) : CustomerOverlay
    data class BookingConfirmation(val booking: BookingEntity) : CustomerOverlay
}

@Composable
fun PiyushFashionApp(viewModel: ShopViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val visibleProducts by viewModel.visibleProducts.collectAsStateWithLifecycle()
    val filteredProducts by viewModel.filteredProducts.collectAsStateWithLifecycle()
    val allProducts by viewModel.allProducts.collectAsStateWithLifecycle()
    val allBookings by viewModel.allBookings.collectAsStateWithLifecycle()
    val filterState by viewModel.catalogFilter.collectAsStateWithLifecycle()
    val dashboardMetrics by viewModel.dashboardMetrics.collectAsStateWithLifecycle()

    val language = AppLanguage.fromCode(settings.languageCode)
    val brandPreset = BrandThemePreset.fromId(settings.brandThemeId)

    var activeTab by remember { mutableStateOf(CustomerTab.HOME) }
    var overlay by remember { mutableStateOf<CustomerOverlay?>(null) }
    var isOwnerMode by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }

    PiyushFashionTheme(brandPreset = brandPreset) {
        if (isOwnerMode) {
            OwnerPanelScreen(
                settings = settings,
                metrics = dashboardMetrics,
                allProducts = allProducts,
                allBookings = allBookings,
                onExitToStore = { isOwnerMode = false },
                onSaveProduct = viewModel::saveProduct,
                onToggleProductVisibility = viewModel::toggleProductVisibility,
                onDeleteProduct = viewModel::deleteProduct,
                onUpdateBookingStatus = viewModel::updateBookingStatus,
                onSaveSettings = viewModel::saveSettings,
                onResetDemoData = viewModel::resetDemoData,
            )
        } else {
            val currentOverlay = overlay
            if (currentOverlay != null) {
                BackHandler {
                    overlay = when (currentOverlay) {
                        is CustomerOverlay.BookingFlow ->
                            CustomerOverlay.ProductDetail(currentOverlay.product.id)
                        else -> null
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets.safeDrawing,
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (currentOverlay) {
                            is CustomerOverlay.ProductDetail -> {
                                val product = visibleProducts.firstOrNull { it.id == currentOverlay.productId }
                                    ?: allProducts.firstOrNull { it.id == currentOverlay.productId }
                                if (product == null) {
                                    overlay = null
                                } else {
                                    ProductDetailScreen(
                                        product = product,
                                        language = language,
                                        onBackClick = { overlay = null },
                                        onBookItemClick = { chosenSize, chosenColor ->
                                            overlay = CustomerOverlay.BookingFlow(
                                                product = product,
                                                size = chosenSize,
                                                color = chosenColor,
                                            )
                                        },
                                    )
                                }
                            }
                            is CustomerOverlay.BookingFlow -> {
                                BookingFlowScreen(
                                    product = currentOverlay.product,
                                    initialSize = currentOverlay.size,
                                    initialColor = currentOverlay.color,
                                    settings = settings,
                                    language = language,
                                    onBackClick = {
                                        overlay = CustomerOverlay.ProductDetail(currentOverlay.product.id)
                                    },
                                    onSubmitBooking = { size, color, name, phone, day, time, note ->
                                        viewModel.submitBooking(
                                            product = currentOverlay.product,
                                            selectedSize = size,
                                            selectedColor = color,
                                            customerName = name,
                                            customerPhone = phone,
                                            pickupDay = day,
                                            pickupTime = time,
                                            note = note,
                                            onCreated = { createdBooking ->
                                                overlay = CustomerOverlay.BookingConfirmation(createdBooking)
                                            },
                                        )
                                    },
                                )
                            }
                            is CustomerOverlay.BookingConfirmation -> {
                                BookingConfirmationScreen(
                                    booking = currentOverlay.booking,
                                    settings = settings,
                                    language = language,
                                    onViewMyBookings = {
                                        overlay = null
                                        activeTab = CustomerTab.BOOKINGS
                                    },
                                    onBackToShop = {
                                        overlay = null
                                        activeTab = CustomerTab.SHOP
                                    },
                                )
                            }
                        }
                    }
                }
            } else {
                if (activeTab != CustomerTab.HOME) {
                    BackHandler { activeTab = CustomerTab.HOME }
                }

                val pendingCount = remember(allBookings) {
                    allBookings.count {
                        it.status.equals(BookingStatus.PENDING.key, ignoreCase = true) ||
                            it.status.equals(BookingStatus.CONFIRMED.key, ignoreCase = true)
                    }
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useNavRail = maxWidth >= 700.dp

                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        contentWindowInsets = WindowInsets.safeDrawing,
                        bottomBar = {
                            if (!useNavRail) {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                ) {
                                    CustomerTab.entries.forEach { tab ->
                                        val selected = activeTab == tab
                                        val icon = tabIcon(tab, selected)
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { activeTab = tab },
                                            icon = {
                                                if (tab == CustomerTab.BOOKINGS && pendingCount > 0) {
                                                    BadgedBox(badge = { Badge { Text("$pendingCount") } }) {
                                                        Icon(icon, contentDescription = tab.label(language))
                                                    }
                                                } else {
                                                    Icon(icon, contentDescription = tab.label(language))
                                                }
                                            },
                                            label = {
                                                Text(
                                                    text = tab.label(language),
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                            ),
                                            modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                                        )
                                    }
                                }
                            }
                        },
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                        ) {
                            if (useNavRail) {
                                NavigationRail(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                ) {
                                    CustomerTab.entries.forEach { tab ->
                                        val selected = activeTab == tab
                                        val icon = tabIcon(tab, selected)
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = { activeTab = tab },
                                            icon = {
                                                if (tab == CustomerTab.BOOKINGS && pendingCount > 0) {
                                                    BadgedBox(badge = { Badge { Text("$pendingCount") } }) {
                                                        Icon(icon, contentDescription = tab.label(language))
                                                    }
                                                } else {
                                                    Icon(icon, contentDescription = tab.label(language))
                                                }
                                            },
                                            label = { Text(tab.label(language)) },
                                            colors = NavigationRailItemDefaults.colors(
                                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                            ),
                                            modifier = Modifier.testTag("nav_rail_${tab.name.lowercase()}"),
                                        )
                                    }
                                }
                            }

                            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                                when (activeTab) {
                                    CustomerTab.HOME -> HomeScreen(
                                        settings = settings,
                                        products = visibleProducts,
                                        language = language,
                                        onToggleLanguage = viewModel::toggleLanguage,
                                        onSearchSubmit = { query ->
                                            viewModel.updateSearchQuery(query)
                                            activeTab = CustomerTab.SHOP
                                        },
                                        onCategoryClick = { category ->
                                            viewModel.clearCatalogFilters()
                                            viewModel.selectCategory(category)
                                            activeTab = CustomerTab.SHOP
                                        },
                                        onExploreAllClick = {
                                            viewModel.clearCatalogFilters()
                                            activeTab = CustomerTab.SHOP
                                        },
                                        onProductClick = { id ->
                                            overlay = CustomerOverlay.ProductDetail(id)
                                        },
                                        onOwnerLoginClick = { showPinDialog = true },
                                    )

                                    CustomerTab.SHOP -> CatalogScreen(
                                        products = filteredProducts,
                                        filterState = filterState,
                                        language = language,
                                        onSearchChange = viewModel::updateSearchQuery,
                                        onSelectCategory = viewModel::selectCategory,
                                        onSelectSize = viewModel::selectSizeFilter,
                                        onSelectSort = viewModel::selectSortOption,
                                        onClearFilters = viewModel::clearCatalogFilters,
                                        onProductClick = { id ->
                                            overlay = CustomerOverlay.ProductDetail(id)
                                        },
                                    )

                                    CustomerTab.BOOKINGS -> MyBookingsScreen(
                                        bookings = allBookings,
                                        settings = settings,
                                        language = language,
                                        onCancelBooking = { bookingId ->
                                            viewModel.updateBookingStatus(bookingId, BookingStatus.CANCELLED)
                                        },
                                        onBrowseShop = { activeTab = CustomerTab.SHOP },
                                    )

                                    CustomerTab.INFO -> ShopInfoScreen(
                                        settings = settings,
                                        language = language,
                                        onOwnerLoginClick = { showPinDialog = true },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (showPinDialog) {
                OwnerPinDialog(
                    expectedPin = settings.ownerPin,
                    onDismiss = { showPinDialog = false },
                    onSuccess = {
                        showPinDialog = false
                        isOwnerMode = true
                    },
                )
            }
        }
    }
}

private fun tabIcon(tab: CustomerTab, selected: Boolean) = when (tab) {
    CustomerTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    CustomerTab.SHOP -> if (selected) Icons.Rounded.Storefront else Icons.Outlined.Storefront
    CustomerTab.BOOKINGS -> if (selected) Icons.Rounded.ReceiptLong else Icons.Outlined.ReceiptLong
    CustomerTab.INFO -> if (selected) Icons.Rounded.Info else Icons.Outlined.Info
}
