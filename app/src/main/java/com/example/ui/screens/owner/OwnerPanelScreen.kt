package com.example.ui.screens.owner

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import com.example.data.local.BookingEntity
import com.example.data.local.ProductEntity
import com.example.data.local.ShopSettingsEntity
import com.example.data.model.BookingStatus
import com.example.ui.viewmodel.DashboardMetrics

enum class OwnerTab(val label: String) {
    DASHBOARD("Dashboard"),
    PRODUCTS("Products"),
    BOOKINGS("Bookings"),
    SETTINGS("Settings"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerPanelScreen(
    settings: ShopSettingsEntity,
    metrics: DashboardMetrics,
    allProducts: List<ProductEntity>,
    allBookings: List<BookingEntity>,
    onExitToStore: () -> Unit,
    onSaveProduct: (ProductEntity) -> Unit,
    onToggleProductVisibility: (ProductEntity) -> Unit,
    onDeleteProduct: (Long) -> Unit,
    onUpdateBookingStatus: (Long, BookingStatus) -> Unit,
    onSaveSettings: (ShopSettingsEntity) -> Unit,
    onResetDemoData: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeTab by remember { mutableStateOf(OwnerTab.DASHBOARD) }
    var productToEditFromDashboard by remember { mutableStateOf<ProductEntity?>(null) }

    BackHandler {
        if (activeTab != OwnerTab.DASHBOARD) {
            activeTab = OwnerTab.DASHBOARD
        } else {
            onExitToStore()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Owner Panel",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                        Text(
                            text = settings.shopName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = onExitToStore,
                        modifier = Modifier.testTag("owner_exit_to_store_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Storefront,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                        )
                        Text(
                            text = " Store View",
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                ),
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                OwnerTab.entries.forEach { tab ->
                    val icon = when (tab) {
                        OwnerTab.DASHBOARD -> Icons.Rounded.Dashboard
                        OwnerTab.PRODUCTS -> Icons.Rounded.Inventory2
                        OwnerTab.BOOKINGS -> Icons.Rounded.ReceiptLong
                        OwnerTab.SETTINGS -> Icons.Rounded.Settings
                    }
                    NavigationBarItem(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        icon = { Icon(icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        ),
                        modifier = Modifier.testTag("owner_tab_${tab.name.lowercase()}"),
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeTab) {
                OwnerTab.DASHBOARD -> {
                    val pendingList = remember(allBookings) {
                        allBookings.filter {
                            it.status.equals(BookingStatus.PENDING.key, ignoreCase = true)
                        }
                    }
                    OwnerDashboardTab(
                        metrics = metrics,
                        pendingBookingsList = pendingList,
                        onGoToProducts = { activeTab = OwnerTab.PRODUCTS },
                        onGoToBookings = { activeTab = OwnerTab.BOOKINGS },
                        onEditLowStockProduct = { prod ->
                            productToEditFromDashboard = prod
                            activeTab = OwnerTab.PRODUCTS
                        },
                        onQuickConfirmBooking = { bookingId ->
                            onUpdateBookingStatus(bookingId, BookingStatus.CONFIRMED)
                        },
                    )
                }
                OwnerTab.PRODUCTS -> {
                    OwnerProductsTab(
                        products = allProducts,
                        initialEditingProduct = productToEditFromDashboard,
                        onClearInitialEditing = { productToEditFromDashboard = null },
                        onSaveProduct = onSaveProduct,
                        onToggleVisibility = onToggleProductVisibility,
                        onDeleteProduct = onDeleteProduct,
                    )
                }
                OwnerTab.BOOKINGS -> {
                    OwnerBookingsTab(
                        bookings = allBookings,
                        settings = settings,
                        onUpdateStatus = onUpdateBookingStatus,
                    )
                }
                OwnerTab.SETTINGS -> {
                    OwnerSettingsTab(
                        settings = settings,
                        onSaveSettings = onSaveSettings,
                        onResetDemoData = onResetDemoData,
                    )
                }
            }
        }
    }
}
