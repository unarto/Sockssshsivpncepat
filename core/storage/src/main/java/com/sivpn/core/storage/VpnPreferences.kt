package com.sivpn.core.storage

import android.content.Context

class VpnPreferences(context: Context) {
    private val mmkvManager = MMKVManager(context)
    private val profilePreferences = ProfilePreferences(context)

    private fun key(name: String): String = "P${profilePreferences.getSelectedProfile()}.$name"

    fun getEnable(): Boolean = mmkvManager.getBoolean(StorageKey.ENABLE, false)
    fun setEnable(enable: Boolean) = mmkvManager.putBoolean(StorageKey.ENABLE, enable)

    fun getApps(): Set<String> = mmkvManager.getStringSet(key(StorageKey.APPS), emptySet())
    fun setApps(apps: Set<String>) = mmkvManager.putStringSet(key(StorageKey.APPS), apps)
}
