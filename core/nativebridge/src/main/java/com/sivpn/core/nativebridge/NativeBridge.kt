package com.sivpn.core.nativebridge

import com.sivpn.core.common.VpnLogger

object NativeBridge {
    var engine: NativeEngine? = null

    fun startEngine(configPath: String, fd: Int): Boolean {
        return engine?.startEngine(configPath, fd) ?: false
    }

    fun stopEngine(): Boolean {
        return engine?.stopEngine() ?: false
    }

    fun isRunning(): Boolean {
        return engine?.isRunning() ?: false
    }

    fun getStats(): LongArray? {
        return engine?.getStats()
    }

    fun fetchStats(): NativeStats {
        return try {
            val stats = getStats()
            if (stats != null && stats.size >= 4) {
                // The C code returns: tx_packets, tx_bytes, rx_packets, rx_bytes
                // We use indices 1 and 3 for bytes
                NativeStats(txBytes = stats[1], rxBytes = stats[3], isRunning = isRunning())
            } else {
                NativeStats(isRunning = isRunning())
            }
        } catch (e: Throwable) {
            VpnLogger.e("Error fetching native stats", e)
            NativeStats()
        }
    }
}
