import re

with open("core/vpnservice/src/main/java/com/sivpn/core/vpnservice/HevVpnService.kt", "r") as f:
    content = f.read()

# 1. Add statsJob variable
content = content.replace("private var tunFd: ParcelFileDescriptor? = null\n    private var stopJob: Job? = null", "private var tunFd: ParcelFileDescriptor? = null\n    private var stopJob: Job? = null\n    private var statsJob: Job? = null")

# 2. Add StatsMonitor import
content = content.replace("import com.sivpn.core.nativebridge.NativeBridge", "import com.sivpn.core.nativebridge.NativeBridge\nimport com.sivpn.core.nativebridge.StatsMonitor")

# 3. Cancel statsJob on stopTunnel
content = content.replace("stopJob = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {", "statsJob?.cancel()\n        statsJob = null\n        stopJob = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {")

# 4. In startTunnel, after JNI_START_SUCCESS, launch stats collection
old_success = """            val success = NativeBridge.startEngine(configFile.absolutePath, fd.fd)
            if (success) {
                VpnLogger.i("JNI_START_SUCCESS")
                VpnController.sendStateBroadcast(this@HevVpnService, VpnState.CONNECTED)
                prefs.setEnable(true)
                android.service.quicksettings.TileService.requestListeningState(
                    this@HevVpnService, 
                    android.content.ComponentName(this@HevVpnService, "com.sivpn.cepat.QSTileService")
                )
            } else {"""

new_success = """            val success = NativeBridge.startEngine(configFile.absolutePath, fd.fd)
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
            } else {"""

content = content.replace(old_success, new_success)

with open("core/vpnservice/src/main/java/com/sivpn/core/vpnservice/HevVpnService.kt", "w") as f:
    f.write(content)
