package com.example.ui.components

import android.content.Context
import android.content.Intent
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object Formatters {
    private val dateTimeFmt = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    private val dateFmt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    fun currency(amount: Double, symbol: String = "৳"): String {
        val sign = if (amount < 0) "-" else ""
        return "$sign$symbol%,.0f".format(abs(amount))
    }

    fun compactCurrency(amount: Double, symbol: String = "৳"): String {
        val value = abs(amount)
        val sign = if (amount < 0) "-" else ""
        return when {
            value >= 1_000_000 -> "$sign$symbol${"%.1f".format(value / 1_000_000)}M"
            value >= 1_000 -> "$sign$symbol${"%.1f".format(value / 1_000)}K"
            else -> "$sign$symbol${"%.0f".format(value)}"
        }
    }

    fun dateTime(timestamp: Long): String = dateTimeFmt.format(Date(timestamp))

    fun date(timestamp: Long): String = dateFmt.format(Date(timestamp))

    fun relativeTime(timestamp: Long): String {
        val diff = (System.currentTimeMillis() - timestamp).coerceAtLeast(0L)
        val mins = diff / 60_000L
        val hours = mins / 60L
        val days = hours / 24L
        return when {
            mins < 1 -> "Just now"
            mins < 60 -> "${mins}m ago"
            hours < 24 -> "${hours}h ago"
            days == 1L -> "Yesterday"
            days < 7 -> "${days}d ago"
            else -> date(timestamp)
        }
    }

    fun shareText(context: Context, title: String, content: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, content)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }
}
