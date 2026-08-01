package com.sivpn.core.storage

import android.content.Context

class AppPreferences(context: Context) {
    private val mmkvManager = MMKVManager(context)

    fun getTheme(): String = mmkvManager.getString(StorageKey.THEME, "System")
    fun setTheme(theme: String) = mmkvManager.putString(StorageKey.THEME, theme)

    fun getLanguage(): String = mmkvManager.getString(StorageKey.LANGUAGE, "System")
    fun setLanguage(language: String) = mmkvManager.putString(StorageKey.LANGUAGE, language)
}
