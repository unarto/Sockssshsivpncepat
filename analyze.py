import os
import re

def find_kotlin_files(directory):
    files = []
    for root, _, filenames in os.walk(directory):
        for filename in filenames:
            if filename.endswith(".kt"):
                files.append(os.path.join(root, filename))
    return files

def extract_declarations(files):
    declarations = {} # name -> (type, file)
    decl_pattern = re.compile(r'\b(class|interface|object|fun|val|const val)\s+([A-Za-z0-9_]+)')
    for file in files:
        with open(file, 'r') as f:
            content = f.read()
            for match in decl_pattern.finditer(content):
                typ, name = match.groups()
                # Exclude standard lifecycle functions and main things
                if name not in ['onCreate', 'onStartListening', 'onClick', 'onBind', 'onStartCommand', 'onDestroy', 'onReceive']:
                    declarations[name] = (typ, file)
    return declarations

def find_usages(files, declarations):
    usages = {name: 0 for name in declarations}
    for file in files:
        with open(file, 'r') as f:
            content = f.read()
            for name in declarations:
                # count usages (basic string matching, not perfect but good enough for audit)
                count = len(re.findall(r'\b' + re.escape(name) + r'\b', content))
                # minus the declaration itself
                # Actually just regex match to see if used more than 1 times
                usages[name] += count
    return usages

files = find_kotlin_files(".")
decls = extract_declarations(files)
usages = find_usages(files, decls)

for name, count in usages.items():
    if count <= 1:
        print(f"Possible unused: {decls[name][0]} {name} in {decls[name][1]}")

