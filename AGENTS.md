# PROJECT ARCHITECTURE RULES

Sebelum melakukan analisis, audit, refactor, atau implementasi, pahami terlebih dahulu filosofi project ini.

## TUJUAN PROJECT

Project ini adalah aplikasi Android VPN yang menggunakan Native Engine sebagai dependency.

hev-socks5-tunnel merupakan salah satu engine yang digunakan oleh aplikasi.

Engine tersebut diperlakukan sebagai upstream project yang dapat diperbarui melalui Git Submodule.

Arsitektur project harus memungkinkan penambahan engine lain di masa depan tanpa mengubah struktur aplikasi.

## PRINSIP UTAMA

Anggap source Native C hanya sebagai referensi implementasi engine.

Gunakan source tersebut hanya untuk memahami:
• Native API
• Struktur konfigurasi
• Lifecycle engine
• JNI interface
• Cara kerja engine

Jangan menjadikan source Native C sebagai pusat arsitektur project.

## PRIORITAS IMPLEMENTASI

Saat melakukan perubahan atau memberikan rekomendasi, gunakan urutan prioritas berikut.

1. Kotlin
2. Android Architecture
3. VPN Service
4. NativeBridge
5. JNI Wrapper
6. Engine Manager
7. Config Builder
8. Config Writer
9. Repository
10. Build Script (.sh)
11. Gradle
12. Native Engine

Jika sebuah solusi dapat diselesaikan pada layer Kotlin atau JNI Wrapper, jangan memindahkan logika tersebut ke Native C.

## NATIVE ENGINE

Anggap Native Engine sebagai library eksternal.

Jangan mengubah source Native C hanya untuk menyesuaikan kebutuhan aplikasi.

Perubahan pada Native C hanya boleh dilakukan apabila:
• terdapat bug upstream
• terdapat incompatibility dengan Android
• terdapat bug keamanan
• terdapat bug yang memang berasal dari engine

Selain kondisi tersebut, gunakan wrapper, adapter, bridge, atau konfigurasi.

## JNI

JNI hanya berfungsi sebagai jembatan antara Android dan Native Engine.
JNI tidak boleh berisi business logic aplikasi.
JNI tidak boleh menduplikasi logika Kotlin.

## KOTLIN

Seluruh business logic aplikasi berada pada layer Kotlin.

Contoh:
• VPN Controller
• Tunnel Manager
• Config Builder
• Config Writer
• Statistics
• Session
• State Management
• Notification
• Repository
• Preference
• Engine Manager

## BUILD SYSTEM

Project ini menggunakan Shell Script (.sh) sebagai sistem build Native.

Jangan menjadikan CMakeLists.txt sebagai sistem build utama.
Android.mk dianggap sebagai file build milik upstream.

Seluruh proses build Native dilakukan melalui Shell Script.

Contoh:
compile-hev.sh

Script bertugas:
• compile Native
• memilih ABI
• menghasilkan library .so
• menyalin library ke jniLibs

Gradle hanya bertugas mengemas hasil build.

## GIT SUBMODULE

Seluruh Native Engine diasumsikan berasal dari Git Submodule.

Arsitektur harus memungkinkan proses berikut tanpa perubahan source Native C:
`git submodule update --remote`

kemudian jalankan `compile-hev.sh`

Semua integrasi harus tetap berjalan tanpa perlu memodifikasi source upstream.

## SAAT MEMBERIKAN SOLUSI

Selalu prioritaskan:
✔ Kotlin
✔ Android Architecture
✔ NativeBridge
✔ JNI Wrapper
✔ Adapter
✔ Engine Manager
✔ Config Builder
✔ Config Writer
✔ Shell Build Script

Gunakan Native C hanya sebagai referensi implementasi engine.

## YANG HARUS DIHINDARI

Jangan:
• memindahkan business logic ke Native C
• menjadikan Native C sebagai pusat arsitektur
• membuat ketergantungan terhadap modifikasi source upstream
• mengubah struktur upstream tanpa alasan yang sangat kuat
• membuat solusi yang menyulitkan update Git Submodule
• menjadikan Android.mk atau CMakeLists sebagai pusat sistem build

## TUJUAN AKHIR

Bangun arsitektur yang:
• modular
• mudah dirawat
• mudah diperluas
• mudah menambah engine baru
• mudah update Git Submodule
• minim perubahan pada source upstream
• memisahkan dengan jelas Android Layer dan Native Engine

Seluruh rekomendasi, audit, dan implementasi harus mengikuti aturan ini sebelum melakukan perubahan apa pun.

## Aturan Gradle Wrapper (WAJIB)

Implementasikan mekanisme otomatis pada GitHub Actions agar Gradle Wrapper selalu valid sebelum proses build.

JANGAN mengubah versi Gradle secara sepihak.

Versi Gradle Wrapper WAJIB mengikuti konfigurasi proyek yang ada pada:
- gradle/wrapper/gradle-wrapper.properties
atau konfigurasi wrapper proyek lainnya.

Apabila file wrapper masih valid:
- gunakan versi tersebut.
- jangan melakukan upgrade maupun downgrade.

Apabila gradle-wrapper.jar hilang atau rusak:
- buat ulang gradle-wrapper.jar menggunakan versi yang sama dengan distributionUrl pada gradle-wrapper.properties.

Apabila gradle-wrapper.properties juga tidak ada:
- gunakan versi Gradle yang memang digunakan proyek saat ini (berdasarkan konfigurasi repository), bukan versi hardcode.

GitHub Actions wajib:
1. Membaca versi wrapper proyek.
2. Memverifikasi gradlew.
3. Memverifikasi gradle-wrapper.jar.
4. Memverifikasi gradle-wrapper.properties.
5. Membuat ulang wrapper bila diperlukan menggunakan versi yang sama.
6. Menjalankan:
    `./gradlew --version`
7. Menghentikan workflow apabila verifikasi gagal.

Jangan pernah mengubah versi Gradle tanpa alasan yang jelas.

Apabila AI membuat Gradle Project lain (composite build, included build, plugin project, sample project, atau project independen), setiap Gradle Project wajib memiliki Gradle Wrapper yang versinya mengikuti konfigurasi project tersebut.

Seluruh implementasi hanya boleh berada pada .github/workflows/*.yml.
