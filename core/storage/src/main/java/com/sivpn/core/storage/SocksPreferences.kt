package com.sivpn.core.storage

import android.content.Context
import com.sivpn.core.common.AppConstants

class SocksPreferences(context: Context) {
    private val mmkvManager = MMKVManager(context)
    private val profilePreferences = ProfilePreferences(context)

    private fun key(name: String): String = "P${profilePreferences.getSelectedProfile()}.$name"

    fun getSocksAddress(): String = mmkvManager.getString(key(StorageKey.SOCKS_ADDR), AppConstants.DEFAULT_SOCKS_ADDR)
    fun setSocksAddress(addr: String) = mmkvManager.putString(key(StorageKey.SOCKS_ADDR), addr)

    fun getSocksUdpAddress(): String = mmkvManager.getString(key(StorageKey.SOCKS_UDP_ADDR), AppConstants.DEFAULT_UDPGW_ADDR)
    fun setSocksUdpAddress(addr: String) = mmkvManager.putString(key(StorageKey.SOCKS_UDP_ADDR), addr)

    fun getSocksPort(): Int = mmkvManager.getInt(key(StorageKey.SOCKS_PORT), AppConstants.DEFAULT_SOCKS_PORT)
    fun setSocksPort(port: Int) = mmkvManager.putInt(key(StorageKey.SOCKS_PORT), port)

    fun getSocksUsername(): String = mmkvManager.getString(key(StorageKey.SOCKS_USER), "")
    fun setSocksUsername(user: String) = mmkvManager.putString(key(StorageKey.SOCKS_USER), user)

    fun getSocksPassword(): String = mmkvManager.getString(key(StorageKey.SOCKS_PASS), "")
    fun setSocksPassword(pass: String) = mmkvManager.putString(key(StorageKey.SOCKS_PASS), pass)

    fun getSocksUdpMode(): String = mmkvManager.getString(key(StorageKey.SOCKS_UDP_MODE), AppConstants.DEFAULT_SOCKS_UDP_MODE)
    fun setSocksUdpMode(mode: String) = mmkvManager.putString(key(StorageKey.SOCKS_UDP_MODE), mode)

    fun getSocksPipeline(): Boolean = mmkvManager.getBoolean(key(StorageKey.SOCKS_PIPELINE), AppConstants.DEFAULT_SOCKS_PIPELINE)
    fun setSocksPipeline(enable: Boolean) = mmkvManager.putBoolean(key(StorageKey.SOCKS_PIPELINE), enable)

    fun getSocksMark(): Int = mmkvManager.getInt(key(StorageKey.SOCKS_MARK), 0)
    fun setSocksMark(mark: Int) = mmkvManager.putInt(key(StorageKey.SOCKS_MARK), mark)
}
