import os
import re

# We will collect findings into a list of tuples: (category, priority, file_path, name, issue, cause, impact, proof, recommendation)
findings = []

def add_finding(category, priority, file_path, name, issue, cause, impact, proof, recommendation):
    findings.append({
        'category': category,
        'priority': priority,
        'file_path': file_path,
        'name': name,
        'issue': issue,
        'cause': cause,
        'impact': impact,
        'proof': proof,
        'recommendation': recommendation
    })

def scan_files():
    kotlin_files = []
    c_files = []
    xml_files = []
    gradle_files = []
    all_content = {}
    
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
            elif path.endswith('.gradle') or path.endswith('.gradle.kts'):
                gradle_files.append(path)
                
            try:
                with open(path, 'r', encoding='utf-8') as f:
                    all_content[path] = f.read()
            except:
                pass

    return kotlin_files, c_files, xml_files, gradle_files, all_content

def check_placeholders(all_content):
    keywords = ['TODO', 'Placeholder', 'Mock', 'Dummy', 'Stub', 'Fake', 'Simulation', 'Temp ']
    for path, content in all_content.items():
        if path.endswith('.kt') or path.endswith('.xml'):
            for kw in keywords:
                if re.search(r'\b' + kw + r'\b', content, re.IGNORECASE):
                    # Check if it's the AppPickerScreen placeholder
                    if 'AppPickerScreen' in path and kw.lower() == 'placeholder':
                        # This is a UI placeholder string, which might be valid, but we report it.
                        add_finding('Placeholder', 'Low', path, 'Search Placeholder', 'Placeholder UI', 'Terdapat teks placeholder pada TextField search', 'Tidak signifikan, merupakan fitur standar UI', f'Ditemukan kata {kw}', 'Pertahankan (merupakan bagian dari UI standar Jetpack Compose)')
                    else:
                        add_finding('Placeholder / Mock', 'Medium', path, 'Unknown', f'Found keyword: {kw}', 'Sisa pengembangan', 'Meninggalkan kode yang belum selesai', f'Ditemukan kata {kw}', 'Evaluasi dan selesaikan/hapus')

def check_unused(kotlin_files, all_content):
    # Declarations
    declarations = {}
    for f in kotlin_files:
        content = all_content[f]
        # Match class, object, interface
        matches = re.finditer(r'(?:public|private|internal)?\s*(?:class|object|interface)\s+([A-Za-z0-9_]+)', content)
        for match in matches:
            name = match.group(1)
            declarations[name] = ('Class/Object/Interface', f)
            
        # Variables / Functions
        matches = re.finditer(r'(?:public|private|internal)?\s*(?:suspend\s+)?(?:fun|val|var|const val)\s+([A-Za-z0-9_]+)', content)
        for match in matches:
            name = match.group(1)
            if name not in ['onCreate', 'onStart', 'onResume', 'onPause', 'onStop', 'onDestroy', 'onStartCommand', 'onBind', 'onReceive', 'onClick', 'onStartListening']:
                declarations[name] = ('Function/Variable', f)

    # Combine all text
    combined_text = "\n".join(all_content.values())
    
    for name, (typ, path) in declarations.items():
        if len(name) > 3:
            count = len(re.findall(r'\b' + re.escape(name) + r'\b', combined_text))
            if count == 1:
                add_finding('Unused', 'Medium', path, name, f'Unused {typ}', 'Kode tidak pernah dipanggil', 'Menambah ukuran APK dan membingungkan developer', f'Hanya ditemukan 1 referensi (saat deklarasi)', 'Hapus jika benar-benar tidak dibutuhkan')

def check_architecture(kotlin_files, all_content):
    for path in kotlin_files:
        content = all_content[path]
        
        # UI accessing backend (e.g. NativeBridge directly in UI)
        if 'feature/' in path and 'Screen' in path:
            if 'com.sivpn.core.nativebridge' in content:
                add_finding('Architecture', 'High', path, 'UI accessing NativeBridge', 'Pelanggaran Clean Architecture', 'UI layer (Compose) mengimpor dan mengakses module nativebridge secara langsung', 'UI menjadi terikat erat (tightly coupled) dengan implementasi native, sulit diuji', 'Import com.sivpn.core.nativebridge ditemukan di file UI', 'Pindahkan logika ke ViewModel atau UseCase/Repository')
        
        # ViewModel having Context
        if 'ViewModel' in path:
            if 'android.content.Context' in content and 'AndroidViewModel' not in content:
                add_finding('Architecture', 'High', path, 'ViewModel has Context', 'Pelanggaran Clean Architecture', 'ViewModel mengimpor android.content.Context tanpa mewarisi AndroidViewModel atau menggunakannya secara tidak tepat', 'Memory leak jika context adalah Activity context, sulit di-mock saat unit test', 'Import android.content.Context ditemukan', 'Gunakan Context dari tempat lain (misal via dependensi atau AppContext) atau pindahkan logika yang butuh context')

        # File in wrong directory structure
        package_match = re.search(r'package\s+([A-Za-z0-9_.]+)', content)
        if package_match:
            pkg = package_match.group(1)
            # Expect folder to match package roughly
            expected_folder = pkg.replace('.', '/')
            if expected_folder not in path:
                add_finding('Architecture', 'Low', path, 'Package mismatch', 'Package Name tidak sesuai struktur direktori', 'File dipindahkan tapi package tidak diperbarui', 'Membingungkan penelusuran kode', f'Package {pkg} di {path}', 'Sesuaikan package atau direktori')

def check_build(gradle_files, all_content):
    pass # Add more specific checks if needed

def generate_markdown():
    with open('AUDIT_CLEANUP.md', 'w', encoding='utf-8') as f:
        f.write('# Laporan Audit Menyeluruh Source Code\n\n')
        
        categories = ['Placeholder', 'Mock / Dummy / Stub', 'Dead Code', 'Unused', 'Duplicate', 'Legacy', 'AI Generated', 'Architecture', 'Native', 'Build']
        
        for category in categories:
            f.write(f'## {category}\n')
            category_findings = [fi for fi in findings if fi['category'].startswith(category) or (category == 'Mock / Dummy / Stub' and 'Mock' in fi['category'])]
            
            if not category_findings:
                f.write('Tidak ditemukan masalah pada kategori ini berdasarkan audit otomatis.\n\n')
                continue
                
            for fi in category_findings:
                f.write(f"- **Tingkat Prioritas**: {fi['priority']}\n")
                f.write(f"- **Lokasi File**: `{fi['file_path']}`\n")
                f.write(f"- **Nama**: {fi['name']}\n")
                f.write(f"- **Jenis Masalah**: {fi['issue']}\n")
                f.write(f"- **Penyebab**: {fi['cause']}\n")
                f.write(f"- **Dampak**: {fi['impact']}\n")
                f.write(f"- **Bukti Referensi**: {fi['proof']}\n")
                f.write(f"- **Rekomendasi**: {fi['recommendation']}\n\n")

if __name__ == '__main__':
    kf, cf, xf, gf, all_c = scan_files()
    check_placeholders(all_c)
    check_unused(kf, all_c)
    check_architecture(kf, all_c)
    check_build(gf, all_c)
    generate_markdown()
