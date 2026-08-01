import os
import re

def main():
    kotlin_files = []
    c_files = []
    xml_files = []
    gradle_files = []
    for root, dirs, files in os.walk('.'):
        if '.git' in root or 'build' in root or '.gradle' in root or 'third-part' in root:
            continue
        for file in files:
            path = os.path.join(root, file)
            if path.endswith('.kt'):
                kotlin_files.append(path)
            elif path.endswith('.c') or path.endswith('.h'):
                c_files.append(path)
            elif path.endswith('.xml'):
                xml_files.append(path)
            elif path.endswith('.gradle'):
                gradle_files.append(path)

    print(f"Found {len(kotlin_files)} Kotlin files, {len(c_files)} C/H files, {len(xml_files)} XML files, {len(gradle_files)} Gradle files.")

    # Parse declarations
    declarations = {}
    for f in kotlin_files:
        with open(f, 'r', encoding='utf-8') as file:
            content = file.read()
            # Match top level and class level functions and variables
            matches = re.finditer(r'(?:public|private|internal)?\s*(?:suspend\s+)?(?:fun|val|var|class|object|interface)\s+([A-Za-z0-9_]+)', content)
            for match in matches:
                name = match.group(1)
                if name not in declarations:
                    declarations[name] = set()
                declarations[name].add(f)

    # Check for usage
    all_content = ""
    for f in kotlin_files + xml_files + gradle_files:
        with open(f, 'r', encoding='utf-8') as file:
            all_content += file.read() + "\n"

    print("\n--- Potential Unused ---")
    for name, locations in declarations.items():
        if len(name) > 3 and name not in ['onCreate', 'onStart', 'onResume', 'onPause', 'onStop', 'onDestroy']:
            # count occurrences in all content
            count = len(re.findall(r'\b' + re.escape(name) + r'\b', all_content))
            # if count == len(locations) (meaning only declared, never used elsewhere)
            # Actually, let's just see if count is 1. If it's declared in multiple files, it might be an override.
            if count == 1:
                print(f"Unused: {name} in {list(locations)[0]}")

    print("\n--- Architecture Violations ---")
    for f in kotlin_files:
        with open(f, 'r', encoding='utf-8') as file:
            content = file.read()
            # UI importing backend directly (e.g. compose screen importing native bridge)
            if 'feature/' in f and 'Screen' in f:
                if 'com.sivpn.core.nativebridge' in content:
                    print(f"UI accesses NativeBridge directly: {f}")
            # ViewModel having Context
            if 'ViewModel' in f:
                if 'android.content.Context' in content:
                    print(f"ViewModel has Context: {f}")
            # Duplicate code (simple check)
            pass

if __name__ == '__main__':
    main()
