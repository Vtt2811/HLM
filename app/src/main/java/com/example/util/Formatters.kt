package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.OrderEntity
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object Formatters {
    private val wholeMoney = DecimalFormat("#,##0")
    private val decimalMoney = DecimalFormat("#,##0.##")

    fun currency(amount: Double, symbol: String): String {
        val formatted = if (abs(amount - amount.toLong()) < 0.005) {
            wholeMoney.format(amount)
        } else {
            decimalMoney.format(amount)
        }
        return "$symbol$formatted"
    }

    fun vp(points: Double): String {
        return "${decimalMoney.format(points)} VP"
    }

    fun shortDate(millis: Long): String {
        return SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(millis))
    }

    fun fullDateTime(millis: Long): String {
        return SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(millis))
    }

    fun fullDate(millis: Long): String {
        return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(millis))
    }

    fun isToday(millis: Long): Boolean {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply { timeInMillis = millis }
        return now.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
            now.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR)
    }

    fun isCurrentMonth(millis: Long): Boolean {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply { timeInMillis = millis }
        return now.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
            now.get(Calendar.MONTH) == target.get(Calendar.MONTH)
    }

    fun greetingSlot(): Int {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when {
            hour < 12 -> 0
            hour < 17 -> 1
            else -> 2
        }
    }

    fun dialPhone(context: Context, phone: String) {
        val clean = phone.trim()
        if (clean.isEmpty()) return
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun shareOrderSummary(context: Context, order: OrderEntity, currencySymbol: String) {
        val statusLine = buildString {
            append(if (order.isDelivered) "Delivered" else "Pending Delivery")
            if (order.isPaymentRemaining) {
                append(" | Remaining: ${currency(order.remainingAmount, currencySymbol)}")
            } else {
                append(" | Paid in Full")
            }
        }
        val text = buildString {
            appendLine("Order Receipt - HLM")
            appendLine("Customer: ${order.customerName}")
            appendLine("Product: ${order.productName} x ${order.quantity}")
            appendLine("Total: ${currency(order.totalAmount, currencySymbol)}")
            appendLine("Paid: ${currency(order.paidAmount, currencySymbol)}")
            if (order.isPaymentRemaining) {
                appendLine("Balance Due: ${currency(order.remainingAmount, currencySymbol)}")
            }
            appendLine("Status: $statusLine")
            appendLine("Date: ${fullDate(order.orderDateMillis)}")
        }
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        runCatching {
            context.startActivity(Intent.createChooser(shareIntent, "Share Receipt"))
        }
    }

    fun shareBackupFile(context: Context, uri: Uri) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "HLM Offline Backup")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, "Share Backup File"))
        }
    }
}
