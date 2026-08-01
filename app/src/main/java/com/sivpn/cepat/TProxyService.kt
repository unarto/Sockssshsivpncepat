package com.sivpn.cepat

import com.sivpn.core.common.VpnLogger
import com.sivpn.core.nativebridge.NativeEngine

object TProxyService : NativeEngine {
    private var isLoaded = false

    @Synchronized
    fun loadLibrary() {
        if (!isLoaded) {
            try {
                System.loadLibrary("hev-socks5-tunnel")
                isLoaded = true
                VpnLogger.i("Native library 'hev-socks5-tunnel' loaded successfully.")
            } catch (e: UnsatisfiedLinkError) {
                VpnLogger.e("Failed to load native library 'hev-socks5-tunnel'", e)
            }
        }
    }

    @JvmStatic
    external fun TProxyStartService(configPath: String, fd: Int): Boolean

    @JvmStatic
    external fun TProxyStopService(): Boolean

    @JvmStatic
    external fun TProxyIsRunning(): Boolean

    @JvmStatic
    external fun TProxyGetStats(): LongArray?

    override fun startEngine(configPath: String, fd: Int): Boolean {
        return TProxyStartService(configPath, fd)
    }

    override fun stopEngine(): Boolean {
        return TProxyStopService()
    }

    override fun isRunning(): Boolean {
        return TProxyIsRunning()
    }

    override fun getStats(): LongArray? {
        return TProxyGetStats()
    }
}
