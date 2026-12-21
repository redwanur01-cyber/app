package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.ui.components.Formatters
import java.net.URLEncoder

object ContactActionsHelper {
    private fun cleanPhone(raw: String): String =
        raw.replace(Regex("[^0-9+]"), "")

    private fun whatsappDigits(raw: String): String =
        raw.replace(Regex("[^0-9]"), "")

    fun dialPhone(context: Context, phone: String) {
        val number = cleanPhone(phone)
        if (number.isBlank()) {
            Toast.makeText(context, "Phone number unavailable", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, "No dialer app found", Toast.LENGTH_SHORT).show()
        }
    }

    fun sendSms(context: Context, phone: String, message: String) {
        val number = cleanPhone(phone)
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:$number")
            putExtra("sms_body", message)
        }
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            // Fallback share sheet if no SMS app exists
            Formatters.shareText(context, "SMS Message", message)
        }
    }

    fun openWhatsApp(context: Context, phone: String, message: String) {
        val digits = whatsappDigits(phone)
        val encoded = URLEncoder.encode(message, "UTF-8")
        val url = if (digits.isNotBlank()) {
            "https://wa.me/$digits?text=$encoded"
        } else {
            "https://wa.me/?text=$encoded"
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            Formatters.shareText(context, "WhatsApp Message", message)
        }
    }

    fun buildDueReminderMessage(
        dealerName: String,
        ownerName: String,
        dueAmount: Double,
        currencySymbol: String,
        isBangla: Boolean,
    ): String {
        val dueStr = Formatters.currency(dueAmount, currencySymbol)
        return if (isBangla) {
            "আসসালামু আলাইকুম $ownerName ($dealerName),\nফরচুন ক্রপ সায়েন্স-এর পক্ষ থেকে বিনীত অনুরোধ: আপনার বর্তমান বকেয়া ব্যালেন্স $dueStr। অনুগ্রহ করে সুবিধামতো পরিশোধ করে সহযোগিতা করুন।\nধন্যবাদ — ফরচুন ক্রপ সায়েন্স।"
        } else {
            "Hello $ownerName ($dealerName),\nFriendly payment reminder from Fortune Crop Science: your current outstanding due balance is $dueStr. Please arrange payment at your earliest convenience.\nThank you — Fortune Crop Science."
        }
    }

    fun buildOrderNoticeMessage(
        invoiceNo: String,
        dealerName: String,
        status: String,
        totalAmount: Double,
        dueAmount: Double,
        currencySymbol: String,
        isBangla: Boolean,
    ): String {
        val totalStr = Formatters.currency(totalAmount, currencySymbol)
        val dueStr = Formatters.currency(dueAmount, currencySymbol)
        return if (isBangla) {
            "ফরচুন ক্রপ সায়েন্স ইনভয়েস আপডেট\nঅর্ডার: $invoiceNo ($dealerName)\nস্ট্যাটাস: $status\nমোট মূল্য: $totalStr | বকেয়া: $dueStr\nধন্যবাদ!"
        } else {
            "Fortune Crop Science Order Update\nInvoice: $invoiceNo ($dealerName)\nStatus: $status\nTotal: $totalStr | Due: $dueStr\nThank you!"
        }
    }
}
