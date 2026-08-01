import re

with open("feature/home/src/main/java/com/sivpn/feature/home/HomeViewModel.kt", "r") as f:
    content = f.read()

content = content.replace("if (_isPinging.value || vpnState.value != VpnState.CONNECTED) return", "if (_isPinging.value) return")

with open("feature/home/src/main/java/com/sivpn/feature/home/HomeViewModel.kt", "w") as f:
    f.write(content)
