package com.sivpn.core.storage

import android.content.Context
import com.sivpn.core.common.AppConstants

class DnsPreferences(context: Context) {
    private val mmkvManager = MMKVManager(context)
    private val profilePreferences = ProfilePreferences(context)

    private fun key(name: String): String = "P${profilePreferences.getSelectedProfile()}.$name"

    fun getDnsIpv4(): String = mmkvManager.getString(key(StorageKey.DNS_IPV4), AppConstants.DEFAULT_DNS_IPV4)
    fun setDnsIpv4(dns: String) = mmkvManager.putString(key(StorageKey.DNS_IPV4), dns)

    fun getFallbackDns(): String = mmkvManager.getString(key(StorageKey.FALLBACK_DNS), AppConstants.DEFAULT_FALLBACK_DNS)
    fun setFallbackDns(dns: String) = mmkvManager.putString(key(StorageKey.FALLBACK_DNS), dns)

    fun getDnsIpv6(): String = mmkvManager.getString(key(StorageKey.DNS_IPV6), AppConstants.DEFAULT_DNS_IPV6)
    fun setDnsIpv6(dns: String) = mmkvManager.putString(key(StorageKey.DNS_IPV6), dns)

    fun getDnsPort(): Int = mmkvManager.getInt(key(StorageKey.DNS_PORT), AppConstants.DEFAULT_DNS_PORT)
    fun setDnsPort(port: Int) = mmkvManager.putInt(key(StorageKey.DNS_PORT), port)

    fun getMappedDns(): String = mmkvManager.getString(key(StorageKey.MAP_DNS), AppConstants.DEFAULT_MAPPED_DNS)
    fun setMappedDns(dns: String) = mmkvManager.putString(key(StorageKey.MAP_DNS), dns)

    fun getMapDnsNetwork(): String = mmkvManager.getString(key(StorageKey.MAP_DNS_NETWORK), "240.0.0.0")
    fun setMapDnsNetwork(network: String) = mmkvManager.putString(key(StorageKey.MAP_DNS_NETWORK), network)

    fun getMapDnsNetmask(): String = mmkvManager.getString(key(StorageKey.MAP_DNS_NETMASK), "240.0.0.0")
    fun setMapDnsNetmask(netmask: String) = mmkvManager.putString(key(StorageKey.MAP_DNS_NETMASK), netmask)

    fun getMapDnsCache(): Int = mmkvManager.getInt(key(StorageKey.MAP_DNS_CACHE), 10000)
    fun setMapDnsCache(cache: Int) = mmkvManager.putInt(key(StorageKey.MAP_DNS_CACHE), cache)
}
