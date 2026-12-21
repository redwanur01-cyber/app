package com.example.data

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object NotificationHelper {
    const val CHANNEL_ORDERS = "fcs_orders"
    const val CHANNEL_STOCK = "fcs_stock"
    const val CHANNEL_PAYMENTS = "fcs_payments"
    const val CHANNEL_SYNC = "fcs_sync"
    const val CHANNEL_ADVISORY = "fcs_advisory"

    private var notificationSequence = 1001

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channels = listOf(
            NotificationChannel(
                CHANNEL_ORDERS,
                context.getString(R.string.notification_channel_orders),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply { description = "New dealer orders, dispatches, and invoice updates" },
            NotificationChannel(
                CHANNEL_STOCK,
                context.getString(R.string.notification_channel_stock),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply { description = "Low stock and critical inventory replenishment alerts" },
            NotificationChannel(
                CHANNEL_PAYMENTS,
                context.getString(R.string.notification_channel_payments),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply { description = "Payment collection receipts and credit due reminders" },
            NotificationChannel(
                CHANNEL_SYNC,
                context.getString(R.string.notification_channel_sync),
                NotificationManager.IMPORTANCE_LOW,
            ).apply { description = "Offline queue and background sync completion updates" },
            NotificationChannel(
                CHANNEL_ADVISORY,
                context.getString(R.string.notification_channel_advisory),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply { description = "Seasonal pest alerts and Fortune Crop Science advisories" },
        )

        manager.createNotificationChannels(channels)
    }

    fun hasPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    fun sendNotification(
        context: Context,
        title: String,
        message: String,
        category: String,
        prefs: DmsPreferences,
    ) {
        if (!prefs.pushEnabled) return
        val categoryEnabled = when (category) {
            NotificationCategory.ORDER -> prefs.notifyOrders
            NotificationCategory.STOCK -> prefs.notifyLowStock
            NotificationCategory.PAYMENT -> prefs.notifyPayments
            NotificationCategory.SYNC -> prefs.notifySync
            NotificationCategory.ADVISORY -> prefs.notifyAdvisory
            else -> true
        }
        if (!categoryEnabled || !hasPermission(context)) return

        createChannels(context)

        val channelId = when (category) {
            NotificationCategory.ORDER -> CHANNEL_ORDERS
            NotificationCategory.STOCK -> CHANNEL_STOCK
            NotificationCategory.PAYMENT -> CHANNEL_PAYMENTS
            NotificationCategory.SYNC -> CHANNEL_SYNC
            else -> CHANNEL_ADVISORY
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_tab", "alerts")
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationSequence,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_fortune)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(
                if (category == NotificationCategory.STOCK || category == NotificationCategory.ORDER) {
                    NotificationCompat.PRIORITY_HIGH
                } else {
                    NotificationCompat.PRIORITY_DEFAULT
                },
            )
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationSequence++, notification)
        }
    }
}
