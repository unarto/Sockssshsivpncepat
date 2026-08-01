package com.sivpn.core.nativebridge

data class NativeStats(
    val txBytes: Long = 0L,
    val rxBytes: Long = 0L,
    val isRunning: Boolean = false
)
