package com.sivpn.feature.home

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sivpn.core.common.R
import com.sivpn.core.common.VpnState
import com.sivpn.core.common.FormatUtils.formatBytes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToSettings: () -> Unit = {},
    onNavigateToLogs: () -> Unit = {},
    onNavigateToStats: () -> Unit = {},
    onNavigateToAppPicker: () -> Unit = {},
    viewModel: HomeViewModel = viewModel()
) {
    val context = LocalContext.current
    val vpnState by viewModel.vpnState.collectAsState()
    val config by viewModel.configState.collectAsState()
    val isAdvancedMode by viewModel.isAdvancedMode.collectAsState()
    val duration by viewModel.connectedDurationSeconds.collectAsState()
    val pingResult by viewModel.pingResult.collectAsState()
    val isPinging by viewModel.isPinging.collectAsState()

    var isHevConfigExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadConfig(context)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                        Text(
                            text = stringResource(R.string.engine_subtitle),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToAppPicker) {
                        Icon(Icons.Default.Apps, contentDescription = stringResource(R.string.cd_split_tunneling))
                    }
                    IconButton(onClick = onNavigateToLogs) {
                        Icon(Icons.Default.Terminal, contentDescription = stringResource(R.string.cd_logs))
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.cd_settings))
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 3.dp,
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Status text on bottom left
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                viewModel.pingHttp()
                            }
                    ) {
                        val statusTitle = when (vpnState) {
                            VpnState.CONNECTED -> {
                                if (isPinging) {
                                    "Pinging..."
                                } else if (pingResult != null) {
                                    "Connected - Ping: $pingResult"
                                } else {
                                    stringResource(R.string.status_connected_tap)
                                }
                            }
                            VpnState.CONNECTING -> stringResource(R.string.status_connecting)
                            VpnState.DISCONNECTING -> stringResource(R.string.status_disconnecting)
                            VpnState.ERROR -> stringResource(R.string.status_error)
                            else -> {
                                if (isPinging) {
                                    "Pinging..."
                                } else if (pingResult != null) {
                                    "Not Connected - Ping: $pingResult"
                                } else {
                                    stringResource(R.string.status_not_connected) + " (Tap to ping)"
                                }
                            }
                        }
                        Text(
                            text = statusTitle,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = when (vpnState) {
                                VpnState.CONNECTED -> MaterialTheme.colorScheme.primary
                                VpnState.ERROR -> MaterialTheme.colorScheme.error
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                        )
                        if (vpnState == VpnState.CONNECTED && duration > 0) {
                            Text(
                                text = stringResource(R.string.duration_format, formatDuration(duration)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // Start/Stop Floating Action Button on bottom right
                    val isConnecting = vpnState == VpnState.CONNECTING || vpnState == VpnState.DISCONNECTING
                    val isConnected = vpnState == VpnState.CONNECTED

                    FloatingActionButton(
                        onClick = {
                            if (!isConnecting) {
                                viewModel.toggleVpn(context)
                            }
                        },
                        shape = RoundedCornerShape(18.dp),
                        containerColor = when (vpnState) {
                            VpnState.CONNECTED -> MaterialTheme.colorScheme.primary
                            VpnState.CONNECTING, VpnState.DISCONNECTING -> MaterialTheme.colorScheme.secondaryContainer
                            VpnState.ERROR -> MaterialTheme.colorScheme.errorContainer
                            else -> MaterialTheme.colorScheme.primaryContainer
                        },
                        contentColor = when (vpnState) {
                            VpnState.CONNECTED -> MaterialTheme.colorScheme.onPrimary
                            VpnState.CONNECTING, VpnState.DISCONNECTING -> MaterialTheme.colorScheme.onSecondaryContainer
                            VpnState.ERROR -> MaterialTheme.colorScheme.onErrorContainer
                            else -> MaterialTheme.colorScheme.onPrimaryContainer
                        },
                        elevation = FloatingActionButtonDefaults.elevation(4.dp)
                    ) {
                        if (isConnecting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Icon(
                                imageVector = if (isConnected) Icons.Default.Stop else Icons.Default.PlayArrow,
                                contentDescription = if (isConnected) stringResource(R.string.cd_stop_vpn) else stringResource(R.string.cd_start_vpn),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {


            item {
                HevSocksConfigScreen(
                    context = context,
                    config = config,
                    isAdvancedMode = isAdvancedMode,
                    viewModel = viewModel,
                    isExpanded = isHevConfigExpanded,
                    onExpandedChange = { isHevConfigExpanded = it }
                )
            }

            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}


fun formatDuration(seconds: Long): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return if (h > 0) {
        String.format("%02d:%02d:%02d", h, m, s)
    } else {
        String.format("%02d:%02d", m, s)
    }
}
