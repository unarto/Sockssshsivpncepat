package com.sivpn.core.storage

import android.content.Context
import com.sivpn.core.common.AppConstants

class TunnelPreferences(context: Context) {
    private val mmkvManager = MMKVManager(context)
    private val profilePreferences = ProfilePreferences(context)

    private fun key(name: String): String = "P${profilePreferences.getSelectedProfile()}.$name"

    fun getTunnelMtu(): Int = mmkvManager.getInt(key(StorageKey.MTU), AppConstants.DEFAULT_TUNNEL_MTU)
    fun setTunnelMtu(mtu: Int) = mmkvManager.putInt(key(StorageKey.MTU), mtu)

    fun getIpv4(): Boolean = mmkvManager.getBoolean(key(StorageKey.IPV4), true)
    fun setIpv4(enable: Boolean) = mmkvManager.putBoolean(key(StorageKey.IPV4), enable)

    fun getIpv4Address(): String = mmkvManager.getString(key(StorageKey.IPV4_ADDRESS), AppConstants.DEFAULT_TUNNEL_IPV4)
    fun setIpv4Address(addr: String) = mmkvManager.putString(key(StorageKey.IPV4_ADDRESS), addr)

    fun getIpv4Prefix(): Int = mmkvManager.getInt(key(StorageKey.IPV4_PREFIX), 32)
    fun setIpv4Prefix(prefix: Int) = mmkvManager.putInt(key(StorageKey.IPV4_PREFIX), prefix)

    fun getIpv6(): Boolean = mmkvManager.getBoolean(key(StorageKey.IPV6), true)
    fun setIpv6(enable: Boolean) = mmkvManager.putBoolean(key(StorageKey.IPV6), enable)

    fun getIpv6Address(): String = mmkvManager.getString(key(StorageKey.IPV6_ADDRESS), AppConstants.DEFAULT_TUNNEL_IPV6)
    fun setIpv6Address(addr: String) = mmkvManager.putString(key(StorageKey.IPV6_ADDRESS), addr)

    fun getIpv6Prefix(): Int = mmkvManager.getInt(key(StorageKey.IPV6_PREFIX), 128)
    fun setIpv6Prefix(prefix: Int) = mmkvManager.putInt(key(StorageKey.IPV6_PREFIX), prefix)

    fun getTunnelIcmp(): String = mmkvManager.getString(key(StorageKey.TUNNEL_ICMP), "reply")
    fun setTunnelIcmp(icmp: String) = mmkvManager.putString(key(StorageKey.TUNNEL_ICMP), icmp)

    fun getGlobal(): Boolean = mmkvManager.getBoolean(key(StorageKey.GLOBAL), false)
    fun setGlobal(enable: Boolean) = mmkvManager.putBoolean(key(StorageKey.GLOBAL), enable)

    fun getUdpInTcp(): Boolean = mmkvManager.getBoolean(key(StorageKey.UDP_IN_TCP), false)
    fun setUdpInTcp(enable: Boolean) = mmkvManager.putBoolean(key(StorageKey.UDP_IN_TCP), enable)

    fun getRemoteDns(): Boolean = mmkvManager.getBoolean(key(StorageKey.REMOTE_DNS), true)
    fun setRemoteDns(enable: Boolean) = mmkvManager.putBoolean(key(StorageKey.REMOTE_DNS), enable)
}
