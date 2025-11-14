package com.example.xavfsiznettest

import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    // Activity Result launcher (VPN permission uchun)
    private val vpnPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            // User ruxsat berdi → VPN servisni foregroundda ishga tushiramiz
            startVpnService()
        } else {
            Toast.makeText(this, "VPN ruxsati rad etildi", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val startVpnButton = findViewById<Button>(R.id.startVpnButton)
        val stopVpnButton = findViewById<Button>(R.id.stopVpnButton)

        // VPNni ishga tushirish
        startVpnButton.setOnClickListener {
            val intent = VpnService.prepare(this)
            if (intent != null) {
                vpnPermissionLauncher.launch(intent)
            } else {
                // Allaqachon ruxsat berilgan bo‘lsa, to‘g‘ridan-to‘g‘ri servisni boshlaymiz
                startVpnService()
            }
        }

        // VPNni to‘xtatish
        stopVpnButton.setOnClickListener {
            stopVpnService()
        }
    }

    private fun startVpnService() {
        val vpnIntent = Intent(this, MyVpnService::class.java)
        ContextCompat.startForegroundService(this, vpnIntent)
        Toast.makeText(this, "VPN ishga tushirildi", Toast.LENGTH_SHORT).show()
    }

    private fun stopVpnService() {
        val vpnIntent = Intent(this, MyVpnService::class.java)
        stopService(vpnIntent)
        Toast.makeText(this, "VPN to‘xtatildi", Toast.LENGTH_SHORT).show()
    }
}
