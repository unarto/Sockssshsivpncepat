import re

with open("PROGRESS.md", "r") as f:
    content = f.read()

content = content.replace("- Mengintegrasikan Badvpn jika ingin menambah dukungan `udpgw` ke depannya.", "- Menunggu instruksi selanjutnya mengenai integrasi badvpn (udpgw) atau module lain.")

with open("PROGRESS.md", "w") as f:
    f.write(content)
