package com.sivpn.core.nativebridge

interface NativeEngine {
    fun startEngine(configPath: String, fd: Int): Boolean
    fun stopEngine(): Boolean
    fun isRunning(): Boolean
    fun getStats(): LongArray?
}
