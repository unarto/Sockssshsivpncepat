package com.sivpn.feature.home

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sivpn.core.common.R
import com.sivpn.core.config.TunnelConfig

@Composable
fun HevSocksConfigScreen(
    context: Context,
    config: TunnelConfig,
    isAdvancedMode: Boolean,
    viewModel: HomeViewModel,
    isExpanded: Boolean,
    onExpandedChange: (Boolean) -> Unit
) {
    val errorMessage by viewModel.errorMessage.collectAsState()

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onExpandedChange(!isExpanded) },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Settings,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.hev_config_title),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = stringResource(R.string.hev_config_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!errorMessage.isNullOrBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage!!,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(onClick = { viewModel.resetToNativeDefault(context) }) {
                            Text(stringResource(R.string.btn_native_params), fontSize = 12.sp)
                        }
                        TextButton(onClick = { viewModel.resetToNativeDefault(context) }) {
                            Text(stringResource(R.string.btn_reset_default), fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        FilterChip(
                            selected = !isAdvancedMode,
                            onClick = { viewModel.setAdvancedMode(false) },
                            label = { Text(stringResource(R.string.mode_basic)) },
                            shape = RoundedCornerShape(50)
                        )
                        FilterChip(
                            selected = isAdvancedMode,
                            onClick = { viewModel.setAdvancedMode(true) },
                            label = { Text(stringResource(R.string.mode_advanced)) },
                            shape = RoundedCornerShape(50)
                        )
                    }

                    SectionTitle(stringResource(R.string.section_dns))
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
                    )

                    SectionTitle(stringResource(R.string.section_socks5))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = config.socksAddress,
                            onValueChange = { str -> viewModel.updateConfig(context) { it.copy(socksAddress = str) } },
                            label = { Text(stringResource(R.string.label_socks5_host)) },
                            modifier = Modifier.weight(0.7f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = config.socksPort.toString(),
                            onValueChange = { str ->
                                val port = str.toIntOrNull() ?: 1080
                                viewModel.updateConfig(context) { it.copy(socksPort = port) }
                            },
                            label = { Text(stringResource(R.string.label_socks5_port)) },
                            modifier = Modifier.weight(0.3f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }

                    Text(stringResource(R.string.title_udp_relay_mode), style = MaterialTheme.typography.labelMedium)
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
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(stringResource(R.string.label_pipeline), fontWeight = FontWeight.SemiBold)
                        Switch(
                            checked = config.socksPipeline,
                            onCheckedChange = { checked ->
                                viewModel.updateConfig(context) { it.copy(socksPipeline = checked) }
                            }
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = config.socksUsername,
                            onValueChange = { str -> viewModel.updateConfig(context) { it.copy(socksUsername = str) } },
                            label = { Text(stringResource(R.string.label_username)) },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = config.socksPassword,
                            onValueChange = { str -> viewModel.updateConfig(context) { it.copy(socksPassword = str) } },
                            label = { Text(stringResource(R.string.label_password)) },
                            modifier = Modifier.weight(1f),
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true
                        )
                    }

                    if (isAdvancedMode) {
                        SectionTitle(stringResource(R.string.section_tunnel_config))
                        OutlinedTextField(
                            value = config.mtu.toString(),
                            onValueChange = { str ->
                                val v = str.toIntOrNull() ?: 8500
                                viewModel.updateConfig(context) { it.copy(mtu = v) }
                            },
                            label = { Text(stringResource(R.string.label_mtu)) },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(stringResource(R.string.title_multi_queue), fontWeight = FontWeight.SemiBold)
                                Text(
                                    stringResource(R.string.desc_multi_queue),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = config.multiQueue,
                                onCheckedChange = { checked ->
                                    viewModel.updateConfig(context) { it.copy(multiQueue = checked) }
                                }
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = config.ipv4Address,
                                onValueChange = { str -> viewModel.updateConfig(context) { it.copy(ipv4Address = str) } },
                                label = { Text(stringResource(R.string.label_ipv4_address)) },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = config.ipv6Address,
                                onValueChange = { str -> viewModel.updateConfig(context) { it.copy(ipv6Address = str) } },
                                label = { Text(stringResource(R.string.label_ipv6_address)) },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }

                        OutlinedTextField(
                            value = config.socksMark.toString(),
                            onValueChange = { str ->
                                val mark = str.toIntOrNull() ?: 0
                                viewModel.updateConfig(context) { it.copy(socksMark = mark) }
                            },
                            label = { Text(stringResource(R.string.label_socks_mark)) },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )

                        SectionTitle(stringResource(R.string.section_performance))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = config.connectTimeout.toString(),
                                onValueChange = { str ->
                                    val v = str.toIntOrNull() ?: 10000
                                    viewModel.updateConfig(context) { it.copy(connectTimeout = v) }
                                },
                                label = { Text(stringResource(R.string.label_connect_timeout)) },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = config.tcpRwTimeout.toString(),
                                onValueChange = { str ->
                                    val v = str.toIntOrNull() ?: 300000
                                    viewModel.updateConfig(context) { it.copy(tcpRwTimeout = v) }
                                },
                                label = { Text(stringResource(R.string.label_tcp_timeout)) },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true
                            )
                        }

                        OutlinedTextField(
                            value = config.udpRwTimeout.toString(),
                            onValueChange = { str ->
                                val v = str.toIntOrNull() ?: 60000
                                viewModel.updateConfig(context) { it.copy(udpRwTimeout = v) }
                            },
                            label = { Text(stringResource(R.string.label_udp_timeout)) },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = config.taskStackSize.toString(),
                                onValueChange = { str ->
                                    val v = str.toIntOrNull() ?: 86016
                                    viewModel.updateConfig(context) { it.copy(taskStackSize = v) }
                                },
                                label = { Text(stringResource(R.string.label_task_stack_size)) },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = config.tcpBufferSize.toString(),
                                onValueChange = { str ->
                                    val v = str.toIntOrNull() ?: 65536
                                    viewModel.updateConfig(context) { it.copy(tcpBufferSize = v) }
                                },
                                label = { Text(stringResource(R.string.label_tcp_buffer)) },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = config.udpRecvBufferSize.toString(),
                                onValueChange = { str ->
                                    val v = str.toIntOrNull() ?: 524288
                                    viewModel.updateConfig(context) { it.copy(udpRecvBufferSize = v) }
                                },
                                label = { Text(stringResource(R.string.label_udp_recv_buffer)) },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = config.udpCopyBufferNums.toString(),
                                onValueChange = { str ->
                                    val v = str.toIntOrNull() ?: 10
                                    viewModel.updateConfig(context) { it.copy(udpCopyBufferNums = v) }
                                },
                                label = { Text(stringResource(R.string.label_udp_copy_bufs)) },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true
                            )
                        }

                        OutlinedTextField(
                            value = config.maxSessionCount.toString(),
                            onValueChange = { str ->
                                val v = str.toIntOrNull() ?: 0
                                viewModel.updateConfig(context) { it.copy(maxSessionCount = v) }
                            },
                            label = { Text(stringResource(R.string.label_max_session_count)) },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )

                        SectionTitle(stringResource(R.string.section_logging))
                        OutlinedTextField(
                            value = config.logLevel,
                            onValueChange = { str -> viewModel.updateConfig(context) { it.copy(logLevel = str) } },
                            label = { Text(stringResource(R.string.label_log_level)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 8.dp)
    )
}
