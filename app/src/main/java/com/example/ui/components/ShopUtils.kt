package com.example.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.data.local.BookingEntity
import com.example.data.local.ShopSettingsEntity
import java.io.File
import java.text.NumberFormat
import java.util.Locale

object ShopUtils {

    fun formatInr(amount: Int): String {
        val formatter = NumberFormat.getNumberInstance(Locale("en", "IN"))
        return "₹${formatter.format(amount)}"
    }

    fun dialPhone(context: Context, rawPhone: String) {
        val digits = rawPhone.filter { it.isDigit() || it == '+' }
        if (digits.isBlank()) {
            Toast.makeText(context, "Phone number is not configured", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$digits"))
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "No dialer app found on this device", Toast.LENGTH_SHORT).show()
        }
    }

    fun openWhatsApp(context: Context, rawPhone: String, message: String = "") {
        val digitsOnly = rawPhone.filter { it.isDigit() }
        if (digitsOnly.isBlank()) {
            Toast.makeText(context, "WhatsApp number is not configured", Toast.LENGTH_SHORT).show()
            return
        }
        val waNumber = when {
            digitsOnly.length == 10 -> "91$digitsOnly"
            else -> digitsOnly
        }
        val encodedText = if (message.isNotBlank()) "?text=${Uri.encode(message)}" else ""
        val uri = Uri.parse("https://wa.me/$waNumber$encodedText")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "Unable to open WhatsApp or browser", Toast.LENGTH_SHORT).show()
        }
    }

    fun openDirections(context: Context, address: String, shopName: String) {
        val query = Uri.encode("$shopName, $address")
        val geoIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$query"))
        try {
            context.startActivity(geoIntent)
        } catch (_: ActivityNotFoundException) {
            val webIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://www.google.com/maps/search/?api=1&query=$query")
            )
            try {
                context.startActivity(webIntent)
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(context, "No maps or browser app available", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun buildCustomerBookingWhatsAppText(
        booking: BookingEntity,
        settings: ShopSettingsEntity,
    ): String {
        return buildString {
            appendLine("Hello *${settings.shopName}*! I have booked a footwear item for shop pickup:")
            appendLine()
            appendLine("*Booking No:* ${booking.bookingCode}")
            appendLine("*Item:* ${booking.productBrand} - ${booking.productName}")
            appendLine("*Size:* ${booking.selectedSize} | *Colour:* ${booking.selectedColor}")
            appendLine("*Price (Pay at Shop):* ${formatInr(booking.priceInr)}")
            appendLine("*Customer:* ${booking.customerName} (${booking.customerPhone})")
            appendLine("*Pickup Slot:* ${booking.pickupDay}, ${booking.pickupTime}")
            if (booking.note.isNotBlank()) {
                appendLine("*Note:* ${booking.note}")
            }
            appendLine()
            append("Please keep this pair ready for me to try & pick up. Thank you!")
        }
    }

    fun buildOwnerStatusWhatsAppText(
        booking: BookingEntity,
        settings: ShopSettingsEntity,
    ): String {
        return buildString {
            appendLine("Namaste ${booking.customerName},")
            appendLine("Update from *${settings.shopName}* regarding your booking *${booking.bookingCode}*:")
            appendLine("*Item:* ${booking.productName} (${booking.selectedSize}, ${booking.selectedColor})")
            appendLine("*Current Status:* ${booking.status}")
            appendLine("*Pickup Slot:* ${booking.pickupDay}, ${booking.pickupTime}")
            appendLine("*Shop Address:* ${settings.address}")
            append("Pay & pick up at our counter. Call ${settings.phone} for any help!")
        }
    }

    /**
     * Copies a photo selected from the Android Photo Picker into internal app storage
     * so the image stays accessible permanently without needing storage permissions.
     */
    fun copyImageUriToInternalStorage(
        context: Context,
        uri: Uri,
        prefix: String = "img",
    ): String? {
        return try {
            val dir = File(context.filesDir, "shop_media").apply { mkdirs() }
            val outFile = File(dir, "${prefix}_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                outFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            outFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }
}
