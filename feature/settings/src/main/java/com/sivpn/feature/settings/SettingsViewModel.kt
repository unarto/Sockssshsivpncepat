package com.sivpn.feature.settings

import android.app.Application
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class AppItem(
    val appName: String,
    val packageName: String,
    val isSystem: Boolean,
    val iconBitmap: ImageBitmap? = null
)

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val _installedApps = MutableStateFlow<List<AppItem>>(emptyList())
    val installedApps: StateFlow<List<AppItem>> = _installedApps

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun loadInstalledApps() {
        if (_installedApps.value.isNotEmpty()) return
        
        viewModelScope.launch {
            _isLoading.value = true
            val apps = getInstalledApps(getApplication())
            _installedApps.value = apps
            _isLoading.value = false
        }
    }

    private suspend fun getInstalledApps(context: Application): List<AppItem> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val packages = pm.getInstalledApplications(PackageManager.GET_META_DATA)
        val selfPackage = context.packageName

        packages.mapNotNull { appInfo ->
            if (appInfo.packageName == selfPackage) return@mapNotNull null
            
            try {
                val appName = pm.getApplicationLabel(appInfo).toString()
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                val iconDrawable = try { pm.getApplicationIcon(appInfo) } catch (e: Exception) { null }
                val iconBitmap = iconDrawable?.toBitmap()?.asImageBitmap()

                AppItem(
                    appName = appName,
                    packageName = appInfo.packageName,
                    isSystem = isSystem,
                    iconBitmap = iconBitmap
                )
            } catch (e: Exception) {
                null
            }
        }.sortedBy { it.appName.lowercase() }
    }

    private fun Drawable.toBitmap(): Bitmap {
        if (this is BitmapDrawable && this.bitmap != null) {
            return this.bitmap
        }
        val width = if (intrinsicWidth > 0) intrinsicWidth else 48
        val height = if (intrinsicHeight > 0) intrinsicHeight else 48
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        setBounds(0, 0, canvas.width, canvas.height)
        draw(canvas)
        return bitmap
    }
}
