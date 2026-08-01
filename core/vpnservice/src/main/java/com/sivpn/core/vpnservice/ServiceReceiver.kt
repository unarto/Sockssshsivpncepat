package com.sivpn.core.vpnservice

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.sivpn.core.storage.VpnPreferences

class ServiceReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (Intent.ACTION_BOOT_COMPLETED == intent.action) {
            val prefs = VpnPreferences(context)
            if (prefs.getEnable()) {
                VpnController.startVpn(context)
            }
        }
    }
}
