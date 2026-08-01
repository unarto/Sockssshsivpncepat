package com.sivpn.core.vpnservice

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.sivpn.core.common.AppConstants

object NotificationHelper {

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nameRes = context.resources.getIdentifier("notif_channel_name", "string", context.packageName)
            val name = if (nameRes != 0) context.getString(nameRes) else "SiVPN Cepat Service"
            val channel = NotificationChannel(
                AppConstants.NOTIFICATION_CHANNEL_ID,
                name,
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun buildNotification(context: Context, mainActivityClass: Class<*>): Notification {
        val intent = Intent(context, mainActivityClass).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val titleRes = context.resources.getIdentifier("app_name", "string", context.packageName)
        val title = if (titleRes != 0) context.getString(titleRes) else "SiVPN Cepat"

        val textRes = context.resources.getIdentifier("notif_vpn_running", "string", context.packageName)
        val text = if (textRes != 0) context.getString(textRes) else "VPN Service Running"

        return NotificationCompat.Builder(context, AppConstants.NOTIFICATION_CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(context.resources.getIdentifier("ic_tile", "drawable", context.packageName).takeIf { it != 0 } ?: android.R.drawable.sym_def_app_icon)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    fun updateNotification(context: Context, mainActivityClass: Class<*>, txBytes: Long, rxBytes: Long) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        
        val intent = Intent(context, mainActivityClass).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val titleRes = context.resources.getIdentifier("app_name", "string", context.packageName)
        val title = if (titleRes != 0) context.getString(titleRes) else "SiVPN Cepat"
        
        val formattedTx = com.sivpn.core.common.FormatUtils.formatBytes(txBytes)
        val formattedRx = com.sivpn.core.common.FormatUtils.formatBytes(rxBytes)
        val text = "↑ $formattedTx  ↓ $formattedRx"

        val notification = NotificationCompat.Builder(context, AppConstants.NOTIFICATION_CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(context.resources.getIdentifier("ic_tile", "drawable", context.packageName).takeIf { it != 0 } ?: android.R.drawable.sym_def_app_icon)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true) // Crucial to prevent sound/vibration on every update
            .build()
            
        manager.notify(AppConstants.NOTIFICATION_ID, notification)
    }
}
