import re

with open("feature/home/src/main/java/com/sivpn/feature/home/HomeViewModel.kt", "r") as f:
    content = f.read()

# Add ping state
ping_state_code = """
    private val _pingResult = MutableStateFlow<String?>(null)
    val pingResult: StateFlow<String?> = _pingResult.asStateFlow()

    private val _isPinging = MutableStateFlow(false)
    val isPinging: StateFlow<Boolean> = _isPinging.asStateFlow()
"""

# Insert it after connectedDurationSeconds
content = content.replace("val connectedDurationSeconds: StateFlow<Long> = _connectedDurationSeconds.asStateFlow()", "val connectedDurationSeconds: StateFlow<Long> = _connectedDurationSeconds.asStateFlow()\n" + ping_state_code)

# Add pingHttp() function inside HomeViewModel
ping_http_function = """
    fun pingHttp() {
        if (_isPinging.value || vpnState.value != VpnState.CONNECTED) return
        _isPinging.value = true
        _pingResult.value = "Pinging..."
        
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val start = System.currentTimeMillis()
            var success = false
            try {
                val url = java.net.URL("http://clients3.google.com/generate_204")
                val connection = url.openConnection() as java.net.HttpURLConnection
                connection.connectTimeout = 3000
                connection.readTimeout = 3000
                connection.requestMethod = "GET"
                connection.connect()
                if (connection.responseCode == 204) {
                    success = true
                }
                connection.disconnect()
            } catch (e: Exception) {
                // Ignore exception
            }
            
            val end = System.currentTimeMillis()
            
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                _isPinging.value = false
                if (success) {
                    _pingResult.value = "${end - start} ms"
                } else {
                    _pingResult.value = "Failed"
                }
            }
        }
    }
"""

content = content.replace("fun toggleVpn(context: Context) {", ping_http_function + "\n    fun toggleVpn(context: Context) {")

with open("feature/home/src/main/java/com/sivpn/feature/home/HomeViewModel.kt", "w") as f:
    f.write(content)
