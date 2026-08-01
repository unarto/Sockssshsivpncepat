package com.sivpn.core.storage

import android.content.Context
import android.content.SharedPreferences
import com.tencent.mmkv.MMKV
import com.sivpn.core.common.AppConstants
import com.sivpn.core.common.VpnLogger

class MMKVManager(private val context: Context) {

    private var mmkv: MMKV? = null
    private val sp: SharedPreferences

    init {
        var initialized = false
        try {
            MMKV.initialize(context)
            mmkv = MMKV.mmkvWithID(StorageKey.PREFS_NAME, MMKV.MULTI_PROCESS_MODE)
            initialized = true
            VpnLogger.i("MMKV Initialized successfully")
        } catch (e: Throwable) {
            VpnLogger.w("MMKV initialization fallback to SharedPreferences: ${e.message}")
        }
        sp = context.getSharedPreferences(StorageKey.PREFS_NAME, Context.MODE_MULTI_PROCESS)
    }

    fun getString(key: String, defaultValue: String): String {
        return mmkv?.decodeString(key, defaultValue) ?: sp.getString(key, defaultValue) ?: defaultValue
    }

    fun putString(key: String, value: String) {
        mmkv?.encode(key, value)
        sp.edit().putString(key, value).apply()
    }

    fun getInt(key: String, defaultValue: Int): Int {
        return mmkv?.decodeInt(key, defaultValue) ?: sp.getInt(key, defaultValue)
    }

    fun putInt(key: String, value: Int) {
        mmkv?.encode(key, value)
        sp.edit().putInt(key, value).apply()
    }

    fun getBoolean(key: String, defaultValue: Boolean): Boolean {
        return mmkv?.decodeBool(key, defaultValue) ?: sp.getBoolean(key, defaultValue)
    }

    fun putBoolean(key: String, value: Boolean) {
        mmkv?.encode(key, value)
        sp.edit().putBoolean(key, value).apply()
    }

    fun getStringSet(key: String, defaultValue: Set<String>): Set<String> {
        return mmkv?.decodeStringSet(key, defaultValue) ?: sp.getStringSet(key, defaultValue) ?: defaultValue
    }

    fun putStringSet(key: String, value: Set<String>) {
        mmkv?.encode(key, value)
        sp.edit().putStringSet(key, value).apply()
    }
}
