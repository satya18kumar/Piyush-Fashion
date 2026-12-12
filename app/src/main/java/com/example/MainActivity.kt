package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.ShopDatabase
import com.example.data.repository.LocalShopRepository
import com.example.ui.PiyushFashionApp
import com.example.ui.viewmodel.ShopViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = ShopDatabase.getInstance(applicationContext)
        val repository = LocalShopRepository(
            productDao = db.productDao(),
            bookingDao = db.bookingDao(),
            settingsDao = db.shopSettingsDao(),
        )

        setContent {
            val viewModel: ShopViewModel = viewModel(
                factory = ShopViewModel.Factory(repository)
            )
            PiyushFashionApp(viewModel = viewModel)
        }
    }
}
