package com.sivpn.core.vpnservice

import android.content.pm.PackageManager
import android.net.VpnService
import android.os.ParcelFileDescriptor
import com.sivpn.core.config.TunnelConfig
import com.sivpn.core.common.VpnLogger

object TunnelBuilder {

    fun establishTunnel(
        service: VpnService,
        config: TunnelConfig,
        selectedApps: Set<String>
    ): ParcelFileDescriptor? {
        val builder = service.Builder()
        builder.setBlocking(false)
        builder.setMtu(config.mtu)

        var sessionName = ""

        if (config.enableIpv4) {
            builder.addAddress(config.ipv4Address, config.ipv4Prefix)
            builder.addRoute("0.0.0.0", 0)
            if (!config.remoteDns && config.dnsIpv4.isNotEmpty()) {
                builder.addDnsServer(config.dnsIpv4)
            }
            sessionName += "IPv4"
        }

        if (config.enableIpv6) {
            builder.addAddress(config.ipv6Address, config.ipv6Prefix)
            builder.addRoute("::", 0)
            if (!config.remoteDns && config.dnsIpv6.isNotEmpty()) {
                builder.addDnsServer(config.dnsIpv6)
            }
            if (sessionName.isNotEmpty()) sessionName += " + "
            sessionName += "IPv6"
        }

        if (config.remoteDns) {
            builder.addDnsServer(config.mappedDns)
        }

        var disallowSelf = true
        if (config.global) {
            sessionName += "/Global"
        } else {
            for (appName in selectedApps) {
                try {
                    builder.addAllowedApplication(appName)
                    disallowSelf = false
                } catch (e: PackageManager.NameNotFoundException) {
                    VpnLogger.w("Package not found for split tunneling: $appName")
                }
            }
            sessionName += "/per-App"
        }

        if (disallowSelf) {
            val selfName = service.packageName
            try {
                builder.addDisallowedApplication(selfName)
            } catch (e: PackageManager.NameNotFoundException) {
                VpnLogger.w("Could not disallow self package: $selfName")
            }
        }

        builder.setSession(sessionName)
        return try {
            builder.establish()
        } catch (e: Exception) {
            VpnLogger.e("Failed to establish TUN interface", e)
            null
        }
    }
}
