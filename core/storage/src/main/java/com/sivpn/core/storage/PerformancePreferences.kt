package com.sivpn.core.storage

import android.content.Context
import com.sivpn.core.common.AppConstants

class PerformancePreferences(context: Context) {
    private val mmkvManager = MMKVManager(context)
    private val profilePreferences = ProfilePreferences(context)

    private fun key(name: String): String = "P${profilePreferences.getSelectedProfile()}.$name"

    fun getMultiQueue(): Boolean = mmkvManager.getBoolean(key(StorageKey.MULTI_QUEUE), AppConstants.DEFAULT_MULTI_QUEUE)
    fun setMultiQueue(enable: Boolean) = mmkvManager.putBoolean(key(StorageKey.MULTI_QUEUE), enable)

    fun getTaskStackSize(): Int = mmkvManager.getInt(key(StorageKey.TASK_STACK_SIZE), AppConstants.DEFAULT_TASK_STACK_SIZE)
    fun setTaskStackSize(size: Int) = mmkvManager.putInt(key(StorageKey.TASK_STACK_SIZE), size)

    fun getTcpBufferSize(): Int = mmkvManager.getInt(key(StorageKey.TCP_BUFFER_SIZE), AppConstants.DEFAULT_TCP_BUFFER_SIZE)
    fun setTcpBufferSize(size: Int) = mmkvManager.putInt(key(StorageKey.TCP_BUFFER_SIZE), size)

    fun getUdpRecvBufferSize(): Int = mmkvManager.getInt(key(StorageKey.UDP_RECV_BUFFER_SIZE), AppConstants.DEFAULT_UDP_RECV_BUFFER_SIZE)
    fun setUdpRecvBufferSize(size: Int) = mmkvManager.putInt(key(StorageKey.UDP_RECV_BUFFER_SIZE), size)

    fun getUdpCopyBufferNums(): Int = mmkvManager.getInt(key(StorageKey.UDP_COPY_BUFFER_NUMS), AppConstants.DEFAULT_UDP_COPY_BUFFER_NUMS)
    fun setUdpCopyBufferNums(nums: Int) = mmkvManager.putInt(key(StorageKey.UDP_COPY_BUFFER_NUMS), nums)

    fun getMaxSessionCount(): Int = mmkvManager.getInt(key(StorageKey.MAX_SESSION_COUNT), AppConstants.DEFAULT_MAX_SESSION_COUNT)
    fun setMaxSessionCount(count: Int) = mmkvManager.putInt(key(StorageKey.MAX_SESSION_COUNT), count)

    fun getConnectTimeout(): Int = mmkvManager.getInt(key(StorageKey.CONNECT_TIMEOUT), AppConstants.DEFAULT_CONNECT_TIMEOUT)
    fun setConnectTimeout(timeout: Int) = mmkvManager.putInt(key(StorageKey.CONNECT_TIMEOUT), timeout)

    fun getTcpRwTimeout(): Int = mmkvManager.getInt(key(StorageKey.TCP_RW_TIMEOUT), AppConstants.DEFAULT_TCP_RW_TIMEOUT)
    fun setTcpRwTimeout(timeout: Int) = mmkvManager.putInt(key(StorageKey.TCP_RW_TIMEOUT), timeout)

    fun getUdpRwTimeout(): Int = mmkvManager.getInt(key(StorageKey.UDP_RW_TIMEOUT), AppConstants.DEFAULT_UDP_RW_TIMEOUT)
    fun setUdpRwTimeout(timeout: Int) = mmkvManager.putInt(key(StorageKey.UDP_RW_TIMEOUT), timeout)

    fun getLogLevel(): String = mmkvManager.getString(key(StorageKey.LOG_LEVEL), AppConstants.DEFAULT_LOG_LEVEL)
    fun setLogLevel(level: String) = mmkvManager.putString(key(StorageKey.LOG_LEVEL), level)
}
