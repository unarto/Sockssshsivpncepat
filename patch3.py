import re

with open("feature/settings/src/main/java/com/sivpn/feature/settings/AppPickerScreen.kt", "r") as f:
    content = f.read()

# Update the AppPickerScreen parameter correctly this time
content = re.sub(r'fun AppPickerScreen\(\n\s*onNavigateBack: \(\) -> Unit = \{\}\n.*?\{', 'fun AppPickerScreen(\n    onNavigateBack: () -> Unit = {},\n    viewModel: SettingsViewModel = viewModel()\n) {', content, flags=re.DOTALL)

with open("feature/settings/src/main/java/com/sivpn/feature/settings/AppPickerScreen.kt", "w") as f:
    f.write(content)
