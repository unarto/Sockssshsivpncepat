import re

with open("feature/settings/src/main/java/com/sivpn/feature/settings/AppPickerScreen.kt", "r") as f:
    content = f.read()

# Completely remove loadInstalledApps reference inside LaunchedEffect
# Let's replace the whole state logic
old_logic = """    var isLoading by remember { mutableStateOf(true) }
    var allApps by remember { mutableStateOf<List<AppItem>>(emptyList()) }
    var selectedApps by remember { mutableStateOf<Set<String>>(emptySet()) }
    var isGlobalMode by remember { mutableStateOf(false) }
    
    var searchQuery by remember { mutableStateOf("") }
    var isSearching by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf(AppFilterTab.ALL) }
    var showMenu by remember { mutableStateOf(false) }

    // Load installed apps and preferences
    LaunchedEffect(Unit) {
        selectedApps = repo.getApps()
        isGlobalMode = com.sivpn.core.storage.TunnelPreferences(context).getGlobal()
        allApps = loadInstalledApps(context)
        isLoading = false
    }"""

new_logic = """    val isLoading by viewModel.isLoading.collectAsState()
    val allApps by viewModel.installedApps.collectAsState()
    
    var selectedApps by remember { mutableStateOf<Set<String>>(emptySet()) }
    var isGlobalMode by remember { mutableStateOf(false) }
    
    var searchQuery by remember { mutableStateOf("") }
    var isSearching by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf(AppFilterTab.ALL) }
    var showMenu by remember { mutableStateOf(false) }

    // Load installed apps and preferences
    LaunchedEffect(Unit) {
        selectedApps = repo.getApps()
        isGlobalMode = com.sivpn.core.storage.TunnelPreferences(context).getGlobal()
        viewModel.loadInstalledApps()
    }"""

content = content.replace(old_logic, new_logic)

with open("feature/settings/src/main/java/com/sivpn/feature/settings/AppPickerScreen.kt", "w") as f:
    f.write(content)
