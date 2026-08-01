package com.sivpn.core.vpnservice

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.sivpn.core.common.AppConstants

class VpnStateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (AppConstants.ACTION_VPN_STATE_CHANGED == intent.action) {
            VpnController.handleStateBroadcast(intent)
        }
    }
}
