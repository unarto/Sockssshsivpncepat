import re

with open("feature/settings/src/main/java/com/sivpn/feature/settings/AppPickerScreen.kt", "r") as f:
    content = f.read()

# Remove the data class AppItem and the loadInstalledApps/toBitmap functions
content = re.sub(r'data class AppItem\(.*?\)\n', '', content, flags=re.DOTALL)
content = re.sub(r'private suspend fun loadInstalledApps.*?return bitmap\n}', '', content, flags=re.DOTALL)

# Add import for viewmodel
content = content.replace("import androidx.compose.ui.unit.sp", "import androidx.compose.ui.unit.sp\nimport androidx.lifecycle.viewmodel.compose.viewModel")

# Update AppPickerScreen signature
content = content.replace("fun AppPickerScreen(onNavigateBack: () -> Unit) {", "fun AppPickerScreen(onNavigateBack: () -> Unit, viewModel: SettingsViewModel = viewModel()) {")

# Replace load logic with ViewModel collection
old_load = """    var allApps by remember { mutableStateOf<List<AppItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    
    LaunchedEffect(Unit) {
        allApps = loadInstalledApps(context)
        isLoading = false
    }"""
new_load = """    val allApps by viewModel.installedApps.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    
    LaunchedEffect(Unit) {
        viewModel.loadInstalledApps()
    }"""
content = content.replace(old_load, new_load)

with open("feature/settings/src/main/java/com/sivpn/feature/settings/AppPickerScreen.kt", "w") as f:
    f.write(content)
