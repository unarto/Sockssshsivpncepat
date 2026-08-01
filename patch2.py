import re

with open("feature/settings/build.gradle", "r") as f:
    content = f.read()

if "lifecycle-viewmodel-compose" not in content:
    content = content.replace("implementation 'androidx.activity:activity-compose:1.9.0'", "implementation 'androidx.activity:activity-compose:1.9.0'\n    implementation 'androidx.lifecycle:lifecycle-viewmodel-compose:2.8.2'")

with open("feature/settings/build.gradle", "w") as f:
    f.write(content)
