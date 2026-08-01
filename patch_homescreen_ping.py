import re

with open("feature/home/src/main/java/com/sivpn/feature/home/HomeScreen.kt", "r") as f:
    content = f.read()

# Add ping states
content = content.replace("val duration by viewModel.connectedDurationSeconds.collectAsState()", "val duration by viewModel.connectedDurationSeconds.collectAsState()\n    val pingResult by viewModel.pingResult.collectAsState()\n    val isPinging by viewModel.isPinging.collectAsState()")


# Replace the Column clickable and statusTitle logic
old_column = """                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                if (vpnState == VpnState.CONNECTED) {
                                    onNavigateToStats()
                                }
                            }
                    ) {
                        val statusTitle = when (vpnState) {
                            VpnState.CONNECTED -> stringResource(R.string.status_connected_tap)
                            VpnState.CONNECTING -> stringResource(R.string.status_connecting)
                            VpnState.DISCONNECTING -> stringResource(R.string.status_disconnecting)
                            VpnState.ERROR -> stringResource(R.string.status_error)
                            else -> stringResource(R.string.status_not_connected)
                        }"""

new_column = """                    Column(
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
                        }"""

content = content.replace(old_column, new_column)

with open("feature/home/src/main/java/com/sivpn/feature/home/HomeScreen.kt", "w") as f:
    f.write(content)
