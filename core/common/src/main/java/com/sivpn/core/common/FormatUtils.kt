package com.sivpn.core.common

object FormatUtils {
    fun formatBytes(bytes: Long, decimals: Int = 2): String {
        if (bytes < 1024) return "$bytes B"
        val exp = (Math.log(bytes.toDouble()) / Math.log(1024.0)).toInt()
        val pre = "KMGTPE"[exp - 1]
        val formatString = if (decimals == 1) "%.1f %sB" else "%.2f %sB"
        return String.format(formatString, bytes / Math.pow(1024.0, exp.toDouble()), pre)
    }
}
