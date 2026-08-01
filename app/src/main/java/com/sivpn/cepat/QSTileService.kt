package com.sivpn.cepat

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.VpnService
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.core.content.ContextCompat
import com.sivpn.core.common.AppConstants
import com.sivpn.core.common.VpnState
import com.sivpn.core.storage.VpnPreferences
import com.sivpn.core.vpnservice.VpnController

class QSTileService : TileService() {
    private val vpnStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == AppConstants.ACTION_VPN_STATE_CHANGED) {
                val stateString = intent.getStringExtra(AppConstants.EXTRA_STATE) ?: return
                val state = try {
                    VpnState.valueOf(stateString)
                } catch (e: IllegalArgumentException) {
                    return
                }
                updateTileState(state)
            }
        }
    }

    override fun onStartListening() {
        super.onStartListening()
        
        // Register receiver to listen for VPN state changes in real-time
        val filter = IntentFilter(AppConstants.ACTION_VPN_STATE_CHANGED)
        ContextCompat.registerReceiver(
            applicationContext,
            vpnStateReceiver,
            filter,
            ContextCompat.RECEIVER_EXPORTED
        )
        
        // Initial state update
        val enable = VpnPreferences(this).getEnable()
        val initialState = if (enable) VpnState.CONNECTED else VpnState.DISCONNECTED
        updateTileState(initialState)
    }

    override fun onStopListening() {
        super.onStopListening()
        try {
            applicationContext.unregisterReceiver(vpnStateReceiver)
        } catch (e: IllegalArgumentException) {
            // Ignored if not registered
        }
    }

    override fun onClick() {
        super.onClick()
        val prefs = VpnPreferences(this)
        
        if (qsTile?.state == Tile.STATE_ACTIVE) {
            VpnController.stopVpn(this)
        } else {
            val prepare = VpnService.prepare(this)
            if (prepare != null) {
                // Needs VPN permission
                val intent = packageManager.getLaunchIntentForPackage(packageName)
                if (intent != null) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                        val pi = PendingIntent.getActivity(
                            this, 0, intent,
                            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                        )
                        startActivityAndCollapse(pi)
                    } else {
                        @Suppress("DEPRECATION")
                        startActivityAndCollapse(intent)
                    }
                }
                return
            }
            VpnController.startVpn(this)
        }
    }

    private fun updateTileState(state: VpnState) {
        val tile = qsTile ?: return
        when (state) {
            VpnState.CONNECTED -> {
                tile.state = Tile.STATE_ACTIVE
                tile.label = "SiVPN Cepat"
            }
            VpnState.DISCONNECTED -> {
                tile.state = Tile.STATE_INACTIVE
                tile.label = "SiVPN Cepat"
            }
            VpnState.CONNECTING, VpnState.DISCONNECTING -> {
                tile.state = Tile.STATE_UNAVAILABLE
                tile.label = if (state == VpnState.CONNECTING) "Connecting..." else "Disconnecting..."
            }
            else -> {
                tile.state = Tile.STATE_INACTIVE
                tile.label = "SiVPN Cepat"
            }
        }
        tile.updateTile()
    }

    companion object {
        fun requestUpdate(context: Context) {
            requestListeningState(context, ComponentName(context, QSTileService::class.java))
        }
    }
}
