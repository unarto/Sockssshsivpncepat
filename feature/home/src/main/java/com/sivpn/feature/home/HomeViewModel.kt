package com.sivpn.feature.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sivpn.core.common.AppConstants
import com.sivpn.core.common.VpnState
import com.sivpn.core.config.ConfigBuilder
import com.sivpn.core.config.ConfigValidator
import com.sivpn.core.config.TunnelConfig
import com.sivpn.core.nativebridge.StatsMonitor
import com.sivpn.core.nativebridge.NativeStats
import com.sivpn.core.storage.DnsPreferences
import com.sivpn.core.storage.PerformancePreferences
import com.sivpn.core.storage.ProfilePreferences
import com.sivpn.core.storage.SocksPreferences
import com.sivpn.core.storage.TunnelPreferences
import com.sivpn.core.storage.VpnPreferences
import com.sivpn.core.vpnservice.VpnController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {
    private val _configState = MutableStateFlow(TunnelConfig())
    val configState: StateFlow<TunnelConfig> = _configState.asStateFlow()

    private val _isAdvancedMode = MutableStateFlow(false)
    val isAdvancedMode: StateFlow<Boolean> = _isAdvancedMode.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    val statsState: StateFlow<NativeStats> = StatsMonitor.stats
    val vpnState: StateFlow<VpnState> = VpnController.vpnState

    private val _connectedDurationSeconds = MutableStateFlow(0L)
    val connectedDurationSeconds: StateFlow<Long> = _connectedDurationSeconds.asStateFlow()

    private val _pingResult = MutableStateFlow<String?>(null)
    val pingResult: StateFlow<String?> = _pingResult.asStateFlow()

    private val _isPinging = MutableStateFlow(false)
    val isPinging: StateFlow<Boolean> = _isPinging.asStateFlow()


    init {
        viewModelScope.launch {
            vpnState.collect { state ->
                if (state == VpnState.ERROR) {
                    _errorMessage.value = "VPN Connection Error"
                }
            }
        }
    }

    
    fun pingHttp() {
        if (_isPinging.value) return
        _isPinging.value = true
        _pingResult.value = "Pinging..."
        
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val start = System.currentTimeMillis()
            var success = false
            try {
                val url = java.net.URL("http://clients3.google.com/generate_204")
                val connection = url.openConnection() as java.net.HttpURLConnection
                connection.connectTimeout = 3000
                connection.readTimeout = 3000
                connection.requestMethod = "GET"
                connection.connect()
                if (connection.responseCode == 204) {
                    success = true
                }
                connection.disconnect()
            } catch (e: Exception) {
                // Ignore exception
            }
            
            val end = System.currentTimeMillis()
            
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                _isPinging.value = false
                if (success) {
                    _pingResult.value = "${end - start} ms"
                } else {
                    _pingResult.value = "Failed"
                }
            }
        }
    }

    fun toggleVpn(context: Context) {
        val currentState = vpnState.value
        val config = _configState.value
        
        if (currentState == VpnState.CONNECTED || currentState == VpnState.CONNECTING) {
            VpnController.stopVpn(context)
        } else {
            val validationResult = ConfigValidator.validate(config)
            if (validationResult.isFailure) {
                _errorMessage.value = validationResult.exceptionOrNull()?.message ?: "Invalid configuration"
                return
            }
            _errorMessage.value = null
            VpnController.startVpn(context)
        }
    }

    fun loadConfig(context: Context) {
        _configState.value = ConfigBuilder.build(context)
    }

    fun setAdvancedMode(advanced: Boolean) {
        _isAdvancedMode.value = advanced
    }

    fun resetToNativeDefault(context: Context) {
        val tunnel = TunnelPreferences(context)
        val socks = SocksPreferences(context)
        val dns = DnsPreferences(context)
        val perf = PerformancePreferences(context)

        tunnel.setTunnelMtu(AppConstants.DEFAULT_TUNNEL_MTU)
        tunnel.setIpv4Address(AppConstants.DEFAULT_TUNNEL_IPV4)
        tunnel.setIpv6Address(AppConstants.DEFAULT_TUNNEL_IPV6)
        tunnel.setGlobal(false)
        tunnel.setUdpInTcp(false)
        tunnel.setRemoteDns(true)

        dns.setDnsIpv4(AppConstants.DEFAULT_DNS_IPV4)
        dns.setDnsPort(AppConstants.DEFAULT_DNS_PORT)
        dns.setFallbackDns(AppConstants.DEFAULT_FALLBACK_DNS)
        
        socks.setSocksAddress(AppConstants.DEFAULT_SOCKS_ADDR)
        socks.setSocksPort(AppConstants.DEFAULT_SOCKS_PORT)
        socks.setSocksUdpMode(AppConstants.DEFAULT_SOCKS_UDP_MODE)
        socks.setSocksUdpAddress(AppConstants.DEFAULT_UDPGW_ADDR)
        socks.setSocksPipeline(AppConstants.DEFAULT_SOCKS_PIPELINE)
        socks.setSocksUsername("")
        socks.setSocksPassword("")
        socks.setSocksMark(0)
        
        perf.setConnectTimeout(AppConstants.DEFAULT_CONNECT_TIMEOUT)
        perf.setTcpRwTimeout(AppConstants.DEFAULT_TCP_RW_TIMEOUT)
        perf.setUdpRwTimeout(AppConstants.DEFAULT_UDP_RW_TIMEOUT)
        perf.setTaskStackSize(AppConstants.DEFAULT_TASK_STACK_SIZE)
        perf.setTcpBufferSize(AppConstants.DEFAULT_TCP_BUFFER_SIZE)
        perf.setUdpRecvBufferSize(AppConstants.DEFAULT_UDP_RECV_BUFFER_SIZE)
        perf.setUdpCopyBufferNums(AppConstants.DEFAULT_UDP_COPY_BUFFER_NUMS)
        perf.setMaxSessionCount(AppConstants.DEFAULT_MAX_SESSION_COUNT)
        perf.setLogLevel(AppConstants.DEFAULT_LOG_LEVEL)
        perf.setMultiQueue(AppConstants.DEFAULT_MULTI_QUEUE)

        _errorMessage.value = null
        loadConfig(context)
    }

    fun updateConfig(context: Context, update: (TunnelConfig) -> TunnelConfig) {
        val newConfig = update(_configState.value)
        _configState.value = newConfig
        saveConfigToRepo(context, newConfig)
        
        if (vpnState.value == VpnState.CONNECTED) {
            _errorMessage.value = "Reconnect VPN to apply changes."
        }
    }

    private fun saveConfigToRepo(context: Context, config: TunnelConfig) {
        val socks = SocksPreferences(context)
        socks.setSocksAddress(config.socksAddress)
        socks.setSocksPort(config.socksPort)
        socks.setSocksUdpAddress(config.socksUdpAddress)
        socks.setSocksUsername(config.socksUsername)
        socks.setSocksPassword(config.socksPassword)
        socks.setSocksUdpMode(config.socksUdpMode)
        socks.setSocksPipeline(config.socksPipeline)
        socks.setSocksMark(config.socksMark)

        val tunnel = TunnelPreferences(context)
        tunnel.setUdpInTcp(config.udpInTcp)
        tunnel.setRemoteDns(config.remoteDns)
        tunnel.setTunnelMtu(config.mtu)
        tunnel.setIpv4(config.enableIpv4)
        tunnel.setIpv6(config.enableIpv6)
        tunnel.setGlobal(config.global)
        tunnel.setIpv4Address(config.ipv4Address)
        tunnel.setIpv4Prefix(config.ipv4Prefix)
        tunnel.setIpv6Address(config.ipv6Address)
        tunnel.setIpv6Prefix(config.ipv6Prefix)
        tunnel.setTunnelIcmp(config.tunnelIcmp)

        val dns = DnsPreferences(context)
        dns.setDnsIpv4(config.dnsIpv4)
        dns.setFallbackDns(config.fallbackDns)
        dns.setDnsIpv6(config.dnsIpv6)
        dns.setMappedDns(config.mappedDns)
        dns.setMapDnsNetwork(config.mapDnsNetwork)
        dns.setMapDnsNetmask(config.mapDnsNetmask)
        dns.setMapDnsCache(config.mapDnsCache)
        dns.setDnsPort(config.dnsPort)

        val perf = PerformancePreferences(context)
        perf.setTaskStackSize(config.taskStackSize)
        perf.setMultiQueue(config.multiQueue)
        perf.setConnectTimeout(config.connectTimeout)
        perf.setTcpRwTimeout(config.tcpRwTimeout)
        perf.setUdpRwTimeout(config.udpRwTimeout)
        perf.setTcpBufferSize(config.tcpBufferSize)
        perf.setUdpRecvBufferSize(config.udpRecvBufferSize)
        perf.setUdpCopyBufferNums(config.udpCopyBufferNums)
        perf.setMaxSessionCount(config.maxSessionCount)
        perf.setLogLevel(config.logLevel)
    }

    fun getProfileName(context: Context): String {
        return ProfilePreferences(context).getProfileName()
    }
}
