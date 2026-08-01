package com.sivpn.core.vpnservice

import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import com.sivpn.core.common.AppConstants
import com.sivpn.core.common.VpnLogger
import com.sivpn.core.common.VpnState
import com.sivpn.core.config.ConfigBuilder
import com.sivpn.core.config.ConfigWriter
import com.sivpn.core.nativebridge.NativeBridge
import com.sivpn.core.nativebridge.StatsMonitor
import com.sivpn.core.storage.VpnPreferences
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class HevVpnService : VpnService() {

    private var tunFd: ParcelFileDescriptor? = null
    private var stopJob: Job? = null
    private var statsJob: Job? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent != null && AppConstants.ACTION_DISCONNECT == intent.action) {
            stopTunnel()
            return START_NOT_STICKY
        }
        startTunnel()
        return START_STICKY
    }

    override fun onDestroy() {
        stopTunnel()
        
        stopJob?.let {
            if (it.isActive) {
                runBlocking { it.join() }
            }
        }
        
        super.onDestroy()
        kotlin.system.exitProcess(0)
    }

    override fun onRevoke() {
        stopTunnel()
        super.onRevoke()
    }

    private fun startTunnel() {
        VpnLogger.i("ENGINE_START_REQUEST")

        if (NativeBridge.isRunning()) {
            VpnLogger.i("ENGINE_RUNNING: Native Engine is already running.")
            return
        }

        VpnController.sendStateBroadcast(this, VpnState.CONNECTING)

        NotificationHelper.createNotificationChannel(this)
        
        // Resolve target class using package manager for safety, instead of hardcoding Class.forName
        val notificationIntent = packageManager.getLaunchIntentForPackage(packageName)
        val notificationClass = notificationIntent?.component?.className?.let {
            try {
                Class.forName(it)
            } catch (e: Exception) {
                null
            }
        } ?: javaClass
        
        val notification = NotificationHelper.buildNotification(this, notificationClass)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(AppConstants.NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(AppConstants.NOTIFICATION_ID, notification)
        }

        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            val prefs = VpnPreferences(this@HevVpnService)
            val config = ConfigBuilder.build(this@HevVpnService)
            val selectedApps = prefs.getApps()

            val fd = TunnelBuilder.establishTunnel(this@HevVpnService, config, selectedApps)
            if (fd == null) {
                VpnLogger.e("Failed to establish VPN tunnel")
                VpnController.sendStateBroadcast(this@HevVpnService, VpnState.ERROR)
                stopSelf()
                return@launch
            }
            tunFd = fd
            VpnLogger.i("TUN_CREATED")

            val configFile: File = try {
                ConfigWriter.writeConfigFile(cacheDir, config)
            } catch (e: IOException) {
                VpnLogger.e("Failed to write config file", e)
                VpnController.sendStateBroadcast(this@HevVpnService, VpnState.ERROR)
                stopSelf()
                return@launch
            }
            VpnLogger.i("CONFIG_CREATED")

            val success = NativeBridge.startEngine(configFile.absolutePath, fd.fd)
            if (success) {
                VpnLogger.i("JNI_START_SUCCESS")
                VpnController.sendStateBroadcast(this@HevVpnService, VpnState.CONNECTED)
                prefs.setEnable(true)
                android.service.quicksettings.TileService.requestListeningState(
                    this@HevVpnService, 
                    android.content.ComponentName(this@HevVpnService, "com.sivpn.cepat.QSTileService")
                )
                
                // Start collecting stats and updating notification
                statsJob = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
                    StatsMonitor.stats.collect { stats ->
                        if (stats.isRunning && notificationClass != null) {
                            NotificationHelper.updateNotification(this@HevVpnService, notificationClass, stats.txBytes, stats.rxBytes)
                        }
                    }
                }
            } else {
                VpnLogger.e("Failed to start Native Engine")
                VpnController.sendStateBroadcast(this@HevVpnService, VpnState.ERROR)
                stopTunnel()
            }
        }
    }

    private fun stopTunnel() {
        if (tunFd == null && !NativeBridge.isRunning()) {
            return
        }

        VpnLogger.i("ENGINE_STOP_REQUEST")
        VpnController.sendStateBroadcast(this, VpnState.DISCONNECTING)

        val prefs = VpnPreferences(this)
        prefs.setEnable(false)
        android.service.quicksettings.TileService.requestListeningState(
            this, 
            android.content.ComponentName(this, "com.sivpn.cepat.QSTileService")
        )

        // Close tunFd FIRST to unblock C task_lwip_io read on tun_fd
        try {
            tunFd?.close()
            VpnLogger.i("TUN_CLOSED")
        } catch (e: IOException) {
            VpnLogger.e("Error closing TUN descriptor", e)
        }
        tunFd = null

        // Stop native hev-socks5-tunnel engine
        statsJob?.cancel()
        statsJob = null
        stopJob = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            try {
                if (NativeBridge.isRunning()) {
                    NativeBridge.stopEngine()
                    VpnLogger.i("ENGINE_STOPPED")
                }
            } catch (e: Exception) {
                VpnLogger.e("Error stopping native engine", e)
            } finally {
                stopForeground(STOP_FOREGROUND_REMOVE)
                VpnController.sendStateBroadcast(this@HevVpnService, VpnState.DISCONNECTED)
                stopSelf()
            }
        }
    }
}
