package com.sivpn.cepat

import android.net.VpnService
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.sivpn.core.common.VpnLogger
import com.sivpn.core.storage.AppPreferences
import com.sivpn.core.vpnservice.VpnController
import com.sivpn.feature.home.HomeScreen
import com.sivpn.feature.log.LogScreen
import com.sivpn.feature.settings.AppPickerScreen
import com.sivpn.feature.settings.SettingsScreen
import com.sivpn.feature.statistics.StatisticsScreen

sealed class Screen {
    object Home : Screen()
    object Settings : Screen()
    object Statistics : Screen()
    object Logs : Screen()
    object AppPicker : Screen()
}

class MainActivity : AppCompatActivity() {
    private val vpnPrepareLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            VpnController.startVpn(this)
        } else {
            VpnLogger.w("VPN Permission denied by user")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val repo = AppPreferences(this)
        
        // Sync language setting at startup
        val lang = repo.getLanguage()
        val tag = when (lang) {
            "en" -> "en"
            "in" -> "id"
            else -> ""
        }
        val currentLocales = AppCompatDelegate.getApplicationLocales()
        val targetLocales = LocaleListCompat.forLanguageTags(tag)
        if (currentLocales != targetLocales) {
            AppCompatDelegate.setApplicationLocales(targetLocales)
        }
        
        setContent {
            var themePref by remember { mutableStateOf(repo.getTheme()) }
            
            val isDark = when (themePref) {
                "Dark" -> true
                "Light" -> false
                else -> isSystemInDarkTheme()
            }
            
            val context = LocalContext.current
            val colorScheme = when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                    if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
                }
                isDark -> darkColorScheme()
                else -> lightColorScheme()
            }
            
            MaterialTheme(
                colorScheme = colorScheme
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }
                    
                    when (currentScreen) {
                        Screen.Home -> HomeScreen(
                            onNavigateToSettings = { currentScreen = Screen.Settings },
                            onNavigateToLogs = { currentScreen = Screen.Logs },
                            onNavigateToStats = { currentScreen = Screen.Statistics },
                            onNavigateToAppPicker = { currentScreen = Screen.AppPicker }
                        )
                        Screen.Settings -> SettingsScreen(
                            onNavigateBack = { 
                                currentScreen = Screen.Home 
                            },
                            onThemeChanged = { newTheme ->
                                themePref = newTheme
                            }
                        )
                        Screen.Statistics -> StatisticsScreen(
                            onNavigateBack = { currentScreen = Screen.Home }
                        )
                        Screen.Logs -> LogScreen(
                            onNavigateBack = { currentScreen = Screen.Home }
                        )
                        Screen.AppPicker -> AppPickerScreen(
                            onNavigateBack = { currentScreen = Screen.Home }
                        )
                    }
                }
            }
        }
        checkVpnPermission()
    }

    private fun checkVpnPermission() {
        val intent = VpnService.prepare(this)
        if (intent != null) {
            vpnPrepareLauncher.launch(intent)
        }
    }
}
