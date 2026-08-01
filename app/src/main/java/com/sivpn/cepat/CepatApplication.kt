package com.sivpn.cepat

import android.app.Application
import com.sivpn.core.nativebridge.NativeBridge

class CepatApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // Initialize Native Bridge with the app module implementation
        NativeBridge.engine = TProxyService
        TProxyService.loadLibrary()
    }
}
