import re

with open("feature/home/src/main/java/com/sivpn/feature/home/HomeScreen.kt", "r") as f:
    content = f.read()

content = content.replace("    val stats by viewModel.statsState.collectAsState()\n", "")

with open("feature/home/src/main/java/com/sivpn/feature/home/HomeScreen.kt", "w") as f:
    f.write(content)
