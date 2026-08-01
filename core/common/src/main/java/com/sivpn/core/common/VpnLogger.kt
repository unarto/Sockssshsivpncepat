package com.sivpn.core.common

import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class LogLevel {
    INFO, WARNING, ERROR, DEBUG
}

data class LogEntry(
    val timestamp: String,
    val level: LogLevel,
    val message: String
)

object VpnLogger {
    private const val TAG = "SiVPN"
    private val dateFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    private val _logs = MutableStateFlow<List<LogEntry>>(emptyList())
    val logs: StateFlow<List<LogEntry>> = _logs.asStateFlow()

    fun i(message: String) = log(LogLevel.INFO, message)
    fun w(message: String) = log(LogLevel.WARNING, message)
    fun e(message: String, throwable: Throwable? = null) {
        val fullMsg = if (throwable != null) "$message: ${throwable.localizedMessage}" else message
        log(LogLevel.ERROR, fullMsg)
        if (throwable != null) Log.e(TAG, message, throwable)
    }
    fun d(message: String) = log(LogLevel.DEBUG, message)

    private fun log(level: LogLevel, message: String) {
        when (level) {
            LogLevel.INFO -> Log.i(TAG, message)
            LogLevel.WARNING -> Log.w(TAG, message)
            LogLevel.ERROR -> Log.e(TAG, message)
            LogLevel.DEBUG -> Log.d(TAG, message)
        }
        val entry = LogEntry(
            timestamp = dateFormat.format(Date()),
            level = level,
            message = message
        )
        val currentList = _logs.value.toMutableList()
        if (currentList.size >= 500) {
            currentList.removeAt(0)
        }
        currentList.add(entry)
        _logs.value = currentList
    }

    fun clear() {
        _logs.value = emptyList()
    }
}
