package com.example.xavfsiznettest

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.net.VpnService
import android.os.Build
import androidx.core.app.NotificationCompat

class MyVpnService : VpnService() {

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Foreground notification yaratish (VPN icon chiqishi uchun)
        startForeground(1, createNotification())

        val builder = Builder()
        builder.setSession("SafeDNSVPN")

        // Virtual IP (faqat DNS uchun kerak)
        builder.addAddress("10.0.0.2", 32)

        // DNS filtrlash uchun Family DNS misoli
        builder.addDnsServer("1.1.1.3") // Cloudflare Family
        builder.addDnsServer("1.0.0.3")


        // Hech qanday route qo'shmaymiz, faqat DNS o'zgaradi
        try {
            builder.establish()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        stopForeground(true)
    }

    private fun createNotification(): Notification {
        val channelId = "vpn_channel"
        val channelName = "VPN Service Channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId, channelName, NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }

        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("VPN ishlamoqda")
            .setContentText("Xavfsiz DNS ulanishi faol")
            .setSmallIcon(R.drawable.ic_vpn_lock) // drawable bo'lishi kerak
            .build()
    }
}
