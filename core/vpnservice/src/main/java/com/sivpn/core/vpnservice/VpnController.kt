package com.sivpn.core.vpnservice

import android.content.Context
import android.content.Intent
import android.os.Build
import com.sivpn.core.common.AppConstants
import com.sivpn.core.common.VpnLogger
import com.sivpn.core.common.VpnState
import com.sivpn.core.storage.VpnPreferences
import com.sivpn.core.nativebridge.StatsMonitor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object VpnController {

    private val _vpnState = MutableStateFlow(VpnState.IDLE)
    val vpnState: StateFlow<VpnState> = _vpnState.asStateFlow()

    fun sendStateBroadcast(context: Context, state: VpnState) {
        VpnLogger.i("Broadcasting VPN State: $state")
        try {
            val intent = Intent(AppConstants.ACTION_VPN_STATE_CHANGED).apply {
                putExtra(AppConstants.EXTRA_STATE, state.name)
                setPackage(context.packageName)
            }
            context.sendBroadcast(intent)
        } catch (e: Exception) {
            VpnLogger.e("Error sending state broadcast", e)
        }
    }

    fun handleStateBroadcast(intent: Intent) {
        val stateName = intent.getStringExtra(AppConstants.EXTRA_STATE)
        if (stateName != null) {
            try {
                val state = VpnState.valueOf(stateName)
                _vpnState.value = state
                VpnLogger.i("VpnController updated local state from broadcast: $state")
                
                if (state == VpnState.CONNECTED) {
                    StatsMonitor.startPolling()
                } else if (state == VpnState.DISCONNECTED || state == VpnState.ERROR) {
                    StatsMonitor.stopPolling()
                }
            } catch (e: Exception) {
                VpnLogger.e("Invalid state received: $stateName", e)
            }
        }
    }

    fun startVpn(context: Context) {
        val repo = VpnPreferences(context)
        repo.setEnable(true)
        // Let HevVpnService broadcast the CONNECTING state
        val intent = Intent(context, HevVpnService::class.java).apply {
            action = AppConstants.ACTION_CONNECT
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
    }

    fun stopVpn(context: Context) {
        val repo = VpnPreferences(context)
        repo.setEnable(false)
        // Let HevVpnService broadcast the DISCONNECTING state
        val intent = Intent(context, HevVpnService::class.java).apply {
            action = AppConstants.ACTION_DISCONNECT
        }
        context.startService(intent)
    }
}
