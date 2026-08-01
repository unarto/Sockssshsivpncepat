package com.sivpn.core.common

object AppConstants {
    const val PREFS_NAME = "SocksPrefs"

    // Default DNS
    const val DEFAULT_DNS_IPV4 = "94.140.14.14"
    const val DEFAULT_DNS_IPV6 = "2001:4860:4860::8888"
    const val DEFAULT_DNS_PORT = 53
    const val DEFAULT_FALLBACK_DNS = "94.140.15.15"

    // Default SOCKS5
    const val DEFAULT_SOCKS_ADDR = "127.0.0.1"
    const val DEFAULT_SOCKS_PORT = 1080
    const val DEFAULT_SOCKS_UDP_MODE = "udpgw"
    const val DEFAULT_UDPGW_ADDR = "127.0.0.1:7300"
    const val DEFAULT_SOCKS_PIPELINE = false

    // Default Tunnel
    const val DEFAULT_TUNNEL_MTU = 8500
    const val DEFAULT_MULTI_QUEUE = true
    const val DEFAULT_TUNNEL_IPV4 = "198.18.0.1"
    const val DEFAULT_TUNNEL_IPV6 = "fc00::1"
    const val DEFAULT_MAPPED_DNS = "198.18.0.2"

    // Default Performance
    const val DEFAULT_CONNECT_TIMEOUT = 10000
    const val DEFAULT_TCP_RW_TIMEOUT = 300000
    const val DEFAULT_UDP_RW_TIMEOUT = 60000
    const val DEFAULT_TASK_STACK_SIZE = 86016
    const val DEFAULT_TCP_BUFFER_SIZE = 65536
    const val DEFAULT_UDP_RECV_BUFFER_SIZE = 524288
    const val DEFAULT_UDP_COPY_BUFFER_NUMS = 10
    const val DEFAULT_MAX_SESSION_COUNT = 0

    // Default Logging
    const val DEFAULT_LOG_LEVEL = "warn"

    const val DEFAULT_PROFILE_NAME = "Default"

    const val NOTIFICATION_CHANNEL_ID = "hev_socks5_channel"
    const val NOTIFICATION_ID = 1001

    const val ACTION_CONNECT = "hev.sockstun.CONNECT"
    const val ACTION_DISCONNECT = "hev.sockstun.DISCONNECT"
    const val ACTION_VPN_STATE_CHANGED = "com.sivpn.ACTION_VPN_STATE_CHANGED"
    const val EXTRA_STATE = "extra_vpn_state"
}
