import re

with open("core/config/src/main/java/com/sivpn/core/config/ConfigBuilder.kt", "r") as f:
    content = f.read()

# Replace the dns generation logic
old_dns = """        sb.append("\ndns:\n")
        sb.append("  port: ").append(config.dnsPort).append("\n")
        sb.append("  address: ").append(config.dnsIpv4).append("\n")"""

new_mapdns = """        sb.append("\nmapdns:\n")
        sb.append("  port: ").append(config.dnsPort).append("\n")
        sb.append("  address: '").append(config.dnsIpv4).append("'\n")
        sb.append("  network: '").append(config.mapDnsNetwork).append("'\n")
        sb.append("  netmask: '").append(config.mapDnsNetmask).append("'\n")
        sb.append("  cache-size: ").append(config.mapDnsCache).append("\n")"""

content = content.replace(old_dns, new_mapdns)

# Replace socks udp generation logic
old_udp = """        when (config.socksUdpMode) {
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
        }"""

new_udp = """        if (config.socksUdpMode == "udp") {
            sb.append("  udp: 'udp'\n")
        } else {
            sb.append("  udp: 'tcp'\n")
        }
        if (config.socksUdpAddress.isNotBlank()) {
            sb.append("  udp-address: '").append(config.socksUdpAddress).append("'\n")
        }"""

content = content.replace(old_udp, new_udp)

with open("core/config/src/main/java/com/sivpn/core/config/ConfigBuilder.kt", "w") as f:
    f.write(content)
