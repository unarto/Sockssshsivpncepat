import re

with open("feature/home/src/main/java/com/sivpn/feature/home/HevSocksConfigScreen.kt", "r") as f:
    content = f.read()

# Replace DNS fields
old_dns = """                    SectionTitle(stringResource(R.string.section_dns))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = config.dnsIpv4,
                            onValueChange = { str -> viewModel.updateConfig(context) { it.copy(dnsIpv4 = str) } },
                            label = { Text(stringResource(R.string.label_dns_address)) },
                            modifier = Modifier.weight(0.7f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = config.dnsPort.toString(),
                            onValueChange = { str ->
                                val port = str.toIntOrNull() ?: 53
                                viewModel.updateConfig(context) { it.copy(dnsPort = port) }
                            },
                            label = { Text(stringResource(R.string.label_dns_port)) },
                            modifier = Modifier.weight(0.3f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }
                    OutlinedTextField(
                        value = config.fallbackDns,
                        onValueChange = { str -> viewModel.updateConfig(context) { it.copy(fallbackDns = str) } },
                        label = { Text(stringResource(R.string.label_fallback_dns)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )"""

new_dns = """                    SectionTitle("MapDNS")
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = config.dnsIpv4,
                            onValueChange = { str -> viewModel.updateConfig(context) { it.copy(dnsIpv4 = str) } },
                            label = { Text(stringResource(R.string.label_dns_address)) },
                            modifier = Modifier.weight(0.7f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = config.dnsPort.toString(),
                            onValueChange = { str ->
                                val port = str.toIntOrNull() ?: 53
                                viewModel.updateConfig(context) { it.copy(dnsPort = port) }
                            },
                            label = { Text(stringResource(R.string.label_dns_port)) },
                            modifier = Modifier.weight(0.3f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }
                    if (isAdvancedMode) {
                        OutlinedTextField(
                            value = config.mapDnsNetwork,
                            onValueChange = { str -> viewModel.updateConfig(context) { it.copy(mapDnsNetwork = str) } },
                            label = { Text("Network") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = config.mapDnsNetmask,
                                onValueChange = { str -> viewModel.updateConfig(context) { it.copy(mapDnsNetmask = str) } },
                                label = { Text("Netmask") },
                                modifier = Modifier.weight(0.5f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = config.mapDnsCache.toString(),
                                onValueChange = { str ->
                                    val cache = str.toIntOrNull() ?: 10000
                                    viewModel.updateConfig(context) { it.copy(mapDnsCache = cache) }
                                },
                                label = { Text("Cache Size") },
                                modifier = Modifier.weight(0.5f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true
                            )
                        }
                    }"""

content = content.replace(old_dns, new_dns)

# Replace UDP Relay mode logic
old_udp_relay = """                    Text(stringResource(R.string.title_udp_relay_mode), style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val modes = listOf("udpgw", "udp", "none")
                        modes.forEach { mode ->
                            Button(
                                onClick = { viewModel.updateConfig(context) { it.copy(socksUdpMode = mode) } },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (config.socksUdpMode == mode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (config.socksUdpMode == mode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(mode)
                            }
                        }
                    }
                    if (config.socksUdpMode == "udpgw") {
                        OutlinedTextField(
                            value = config.socksUdpAddress,
                            onValueChange = { str -> viewModel.updateConfig(context) { it.copy(socksUdpAddress = str) } },
                            label = { Text(stringResource(R.string.label_udpgw_address)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }"""

new_udp_relay = """                    Text(stringResource(R.string.title_udp_relay_mode), style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val modes = listOf("tcp", "udp")
                        modes.forEach { mode ->
                            Button(
                                onClick = { viewModel.updateConfig(context) { it.copy(socksUdpMode = mode) } },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (config.socksUdpMode == mode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (config.socksUdpMode == mode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(mode.uppercase())
                            }
                        }
                    }
                    if (isAdvancedMode) {
                        OutlinedTextField(
                            value = config.socksUdpAddress,
                            onValueChange = { str -> viewModel.updateConfig(context) { it.copy(socksUdpAddress = str) } },
                            label = { Text("Override UDP Address (Optional)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }"""

content = content.replace(old_udp_relay, new_udp_relay)

with open("feature/home/src/main/java/com/sivpn/feature/home/HevSocksConfigScreen.kt", "w") as f:
    f.write(content)
