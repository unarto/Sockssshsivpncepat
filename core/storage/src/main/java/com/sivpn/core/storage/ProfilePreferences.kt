package com.sivpn.core.storage

import android.content.Context
import com.sivpn.core.common.AppConstants

class ProfilePreferences(context: Context) {
    private val mmkvManager = MMKVManager(context)

    fun getSelectedProfile(): Int = mmkvManager.getInt(StorageKey.SELECTED, 0)
    
    private fun key(name: String): String = "P${getSelectedProfile()}.$name"

    fun getProfileName(): String = mmkvManager.getString(key(StorageKey.NAME), AppConstants.DEFAULT_PROFILE_NAME)
}
