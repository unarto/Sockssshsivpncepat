package com.sivpn.core.config

object ConfigValidator {

    fun validate(config: TunnelConfig): Result<Unit> {
        if (config.dnsIpv4.isBlank()) {
            return Result.failure(IllegalArgumentException("DNS Address tidak boleh kosong."))
        }
        if (config.dnsPort !in 1..65535) {
            return Result.failure(IllegalArgumentException("DNS Port harus antara 1 dan 65535."))
        }
        if (config.socksAddress.isBlank()) {
            return Result.failure(IllegalArgumentException("SOCKS Host tidak boleh kosong."))
        }
        if (config.socksPort !in 1..65535) {
            return Result.failure(IllegalArgumentException("SOCKS Port harus antara 1 dan 65535."))
        }
        if (config.socksUdpMode == "udpgw") {
            if (config.socksUdpAddress.isBlank()) {
                return Result.failure(IllegalArgumentException("UDPGW Address tidak boleh kosong saat mode udpgw."))
            }
            val parts = config.socksUdpAddress.split(":")
            if (parts.size != 2 || parts[0].isBlank() || parts[1].toIntOrNull() !in 1..65535) {
                return Result.failure(IllegalArgumentException("UDPGW Address harus berupa host:port (misal 127.0.0.1:7300)."))
            }
        }
        if (config.mtu !in 1200..9000) {
            return Result.failure(IllegalArgumentException("MTU harus antara 1200 dan 9000."))
        }
        if (config.connectTimeout < 1000) {
            return Result.failure(IllegalArgumentException("Connect Timeout minimal 1000 ms."))
        }
        if (config.tcpRwTimeout < 10000) {
            return Result.failure(IllegalArgumentException("TCP Timeout minimal 10000 ms."))
        }
        if (config.udpRwTimeout < 1000) {
            return Result.failure(IllegalArgumentException("UDP Timeout minimal 1000 ms."))
        }
        if (config.tcpBufferSize < 4096) {
            return Result.failure(IllegalArgumentException("TCP Buffer minimal 4096 bytes."))
        }
        if (config.udpRecvBufferSize < 4096) {
            return Result.failure(IllegalArgumentException("UDP Buffer minimal 4096 bytes."))
        }
        val validLogLevels = listOf("trace", "debug", "info", "warn", "error")
        if (config.logLevel.lowercase() !in validLogLevels) {
            return Result.failure(IllegalArgumentException("Log Level harus salah satu dari: ${validLogLevels.joinToString(", ")}."))
        }
        return Result.success(Unit)
    }
}
