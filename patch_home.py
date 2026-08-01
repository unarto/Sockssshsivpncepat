import re

with open("feature/home/src/main/java/com/sivpn/feature/home/HomeScreen.kt", "r") as f:
    content = f.read()

# 1. Remove TrafficStatsCard composable definition completely
content = re.sub(r'@Composable\nfun TrafficStatsCard\(.*?\}\n\}\n', '', content, flags=re.DOTALL)

# 2. Remove its usage inside LazyColumn
usage_to_remove = """            item {
                TrafficStatsCard(
                    txBytes = stats.txBytes,
                    rxBytes = stats.rxBytes,
                    onClick = onNavigateToStats
                )
            }"""
content = content.replace(usage_to_remove, "")

with open("feature/home/src/main/java/com/sivpn/feature/home/HomeScreen.kt", "w") as f:
    f.write(content)
