package com.sivpn.core.config

import android.content.Context
import com.sivpn.core.storage.DnsPreferences
import com.sivpn.core.storage.PerformancePreferences
import com.sivpn.core.storage.SocksPreferences
import com.sivpn.core.storage.TunnelPreferences

object ConfigBuilder {
    fun build(context: Context): TunnelConfig {
        val socks = SocksPreferences(context)
        val dns = DnsPreferences(context)
        val tunnel = TunnelPreferences(context)
        val perf = PerformancePreferences(context)

        return TunnelConfig(
            socksAddress = socks.getSocksAddress(),
            socksPort = socks.getSocksPort(),
            socksUdpAddress = socks.getSocksUdpAddress(),
            socksUsername = socks.getSocksUsername(),
            socksPassword = socks.getSocksPassword(),
            udpInTcp = tunnel.getUdpInTcp(),
            remoteDns = tunnel.getRemoteDns(),
            mtu = tunnel.getTunnelMtu(),
            enableIpv4 = tunnel.getIpv4(),
            enableIpv6 = tunnel.getIpv6(),
            dnsIpv4 = dns.getDnsIpv4(),
            fallbackDns = dns.getFallbackDns(),
            dnsIpv6 = dns.getDnsIpv6(),
            ipv4Address = tunnel.getIpv4Address(),
            ipv4Prefix = tunnel.getIpv4Prefix(),
            ipv6Address = tunnel.getIpv6Address(),
            ipv6Prefix = tunnel.getIpv6Prefix(),
            mappedDns = dns.getMappedDns(),
            mapDnsNetwork = dns.getMapDnsNetwork(),
            mapDnsNetmask = dns.getMapDnsNetmask(),
            mapDnsCache = dns.getMapDnsCache(),
            tunnelIcmp = tunnel.getTunnelIcmp(),
            global = tunnel.getGlobal(),
            taskStackSize = perf.getTaskStackSize(),
            multiQueue = perf.getMultiQueue(),
            
            // Advanced Fields
            socksUdpMode = socks.getSocksUdpMode(),
            socksPipeline = socks.getSocksPipeline(),
            socksMark = socks.getSocksMark(),
            dnsPort = dns.getDnsPort(),
            connectTimeout = perf.getConnectTimeout(),
            tcpRwTimeout = perf.getTcpRwTimeout(),
            udpRwTimeout = perf.getUdpRwTimeout(),
            tcpBufferSize = perf.getTcpBufferSize(),
            udpRecvBufferSize = perf.getUdpRecvBufferSize(),
            udpCopyBufferNums = perf.getUdpCopyBufferNums(),
            maxSessionCount = perf.getMaxSessionCount(),
            logLevel = perf.getLogLevel()
        )
    }

    fun generateYamlContent(config: TunnelConfig): String {
        val sb = java.lang.StringBuilder()
        sb.append("tunnel:\n")
        sb.append("  name: tun0\n")
        sb.append("  mtu: ").append(config.mtu).append("\n")
        if (config.multiQueue) {
            sb.append("  multi-queue: true\n")
        }
        sb.append("  ipv4: '").append(config.ipv4Address).append("'\n")
        sb.append("  ipv6: '").append(config.ipv6Address).append("'\n")

        sb.append("\ndns:\n")
        sb.append("  port: ").append(config.dnsPort).append("\n")
        sb.append("  address: ").append(config.dnsIpv4).append("\n")
        
        sb.append("\nsocks5:\n")
        sb.append("  port: ").append(config.socksPort).append("\n")
        sb.append("  address: '").append(config.socksAddress).append("'\n")
        
        when (config.socksUdpMode) {
            "none" -> {
                sb.append("  udp: 'none'\n")
            }
            "udp" -> {
                sb.append("  udp: 'udp'\n")
            }
            "udpgw" -> {
                sb.append("  udp: 'udpgw'\n")
                if (config.socksUdpAddress.isNotBlank()) {
                    sb.append("  udp-address: '").append(config.socksUdpAddress).append("'\n")
                }
            }
            else -> {
                sb.append("  udp: 'udpgw'\n")
                if (config.socksUdpAddress.isNotBlank()) {
                    sb.append("  udp-address: '").append(config.socksUdpAddress).append("'\n")
                }
            }
        }
        if (config.socksPipeline) {
            sb.append("  pipeline: true\n")
        }
        if (config.socksMark > 0) {
            sb.append("  mark: ").append(config.socksMark).append("\n")
        }
        if (config.socksUsername.isNotBlank() && config.socksPassword.isNotBlank()) {
            sb.append("  username: '").append(config.socksUsername).append("'\n")
            sb.append("  password: '").append(config.socksPassword).append("'\n")
        }

        sb.append("\nmisc:\n")
        sb.append("  task-stack-size: ").append(config.taskStackSize).append("\n")
        sb.append("  tcp-buffer-size: ").append(config.tcpBufferSize).append("\n")
        sb.append("  udp-recv-buffer-size: ").append(config.udpRecvBufferSize).append("\n")
        sb.append("  udp-copy-buffer-nums: ").append(config.udpCopyBufferNums).append("\n")
        sb.append("  max-session-count: ").append(config.maxSessionCount).append("\n")
        sb.append("  connect-timeout: ").append(config.connectTimeout).append("\n")
        sb.append("  tcp-read-write-timeout: ").append(config.tcpRwTimeout).append("\n")
        sb.append("  udp-read-write-timeout: ").append(config.udpRwTimeout).append("\n")
        sb.append("  log-level: ").append(config.logLevel).append("\n")
        sb.append("  log-file: stderr\n")
        
        return sb.toString()
    }
}
