package com.sivpn.core.config

import com.sivpn.core.common.AppConstants

data class TunnelConfig(
    val socksAddress: String = AppConstants.DEFAULT_SOCKS_ADDR,
    val socksPort: Int = AppConstants.DEFAULT_SOCKS_PORT,
    val socksUdpAddress: String = AppConstants.DEFAULT_UDPGW_ADDR,
    val socksUsername: String = "",
    val socksPassword: String = "",
    val udpInTcp: Boolean = false,
    val remoteDns: Boolean = true,
    val mappedDns: String = AppConstants.DEFAULT_MAPPED_DNS,
    val mapDnsNetwork: String = "240.0.0.0",
    val mapDnsNetmask: String = "240.0.0.0",
    val mapDnsCache: Int = 10000,
    val tunnelIcmp: String = "reply",
    val mtu: Int = AppConstants.DEFAULT_TUNNEL_MTU,
    val ipv4Address: String = AppConstants.DEFAULT_TUNNEL_IPV4,
    val ipv4Prefix: Int = 32,
    val ipv6Address: String = AppConstants.DEFAULT_TUNNEL_IPV6,
    val ipv6Prefix: Int = 128,
    val enableIpv4: Boolean = true,
    val enableIpv6: Boolean = true,
    val dnsIpv4: String = AppConstants.DEFAULT_DNS_IPV4,
    val fallbackDns: String = AppConstants.DEFAULT_FALLBACK_DNS,
    val dnsIpv6: String = AppConstants.DEFAULT_DNS_IPV6,
    val dnsPort: Int = AppConstants.DEFAULT_DNS_PORT,
    val global: Boolean = false,
    val taskStackSize: Int = AppConstants.DEFAULT_TASK_STACK_SIZE,
    val multiQueue: Boolean = AppConstants.DEFAULT_MULTI_QUEUE,
    
    // Advanced Fields
    val socksUdpMode: String = AppConstants.DEFAULT_SOCKS_UDP_MODE,
    val socksPipeline: Boolean = AppConstants.DEFAULT_SOCKS_PIPELINE,
    val socksMark: Int = 0,
    val connectTimeout: Int = AppConstants.DEFAULT_CONNECT_TIMEOUT,
    val tcpRwTimeout: Int = AppConstants.DEFAULT_TCP_RW_TIMEOUT,
    val udpRwTimeout: Int = AppConstants.DEFAULT_UDP_RW_TIMEOUT,
    val tcpBufferSize: Int = AppConstants.DEFAULT_TCP_BUFFER_SIZE,
    val udpRecvBufferSize: Int = AppConstants.DEFAULT_UDP_RECV_BUFFER_SIZE,
    val udpCopyBufferNums: Int = AppConstants.DEFAULT_UDP_COPY_BUFFER_NUMS,
    val maxSessionCount: Int = AppConstants.DEFAULT_MAX_SESSION_COUNT,
    val logLevel: String = AppConstants.DEFAULT_LOG_LEVEL
)
