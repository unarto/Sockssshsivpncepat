# Laporan Audit Menyeluruh Source Code

Dokumen ini berisi hasil audit menyeluruh terhadap source code proyek berdasarkan instruksi yang diberikan, tanpa melakukan perubahan pada kode sumber.

## 1. Placeholder
- **Tingkat Prioritas**: Low
- **Lokasi File**: `feature/settings/src/main/java/com/sivpn/feature/settings/AppPickerScreen.kt`
- **Nama**: Placeholder String ("Cari nama/package...")
- **Jenis Masalah**: Placeholder UI
- **Penyebab**: Terdapat parameter `placeholder` pada komponen TextField pencarian yang menggunakan string resource `R.string.placeholder_search_apps`.
- **Dampak**: Tidak berdampak negatif. Ini adalah standar UI yang valid di Jetpack Compose untuk memandu user.
- **Bukti Referensi**: Kode `placeholder = { Text(stringResource(R.string.placeholder_search_apps)) }`.
- **Rekomendasi**: Pertahankan (ini adalah implementasi UI normal).

*(Tidak ditemukan placeholder code lain seperti `TODO`, `FIXME`, atau kerangka kosong di seluruh file Kotlin).*

## 2. Mock / Dummy / Stub
- Berdasarkan hasil audit otomatis (grep dan script analysis), **tidak ditemukan** implementasi mock, dummy, stub, fake, maupun kode simulasi sementara pada source code Kotlin yang digunakan. Seluruh logika (seperti VPN interface, penyimpanan MMKV, dan Native Bridge) menggunakan implementasi aslinya.

## 3. Dead Code
- **Tidak ditemukan** kode mati (*dead code*) yang signifikan pada codebase Kotlin. Seluruh *BroadcastReceiver* (`ServiceReceiver`, `VpnStateReceiver`), *Service*, dan *Activity* diregistrasikan di dalam `AndroidManifest.xml` (sehingga dipanggil oleh OS, bukan dead code).

## 4. Unused
- **Tingkat Prioritas**: Medium
- **Lokasi File**: `core/storage/src/main/java/com/sivpn/core/storage/StorageKey.kt`
- **Nama**: `PROFILE_COUNT` dan `AUTO_REFRESH_IP`
- **Jenis Masalah**: Unused Constant
- **Penyebab**: Konstanta dideklarasikan di dalam file `StorageKey.kt` (sebagai sisa rancangan struktur MMKV) tetapi tidak pernah digunakan oleh kelas *Preferences* manapun (`ProfilePreferences` maupun `AppPreferences`).
- **Dampak**: Menambah kompleksitas dan membingungkan jika pengembang mencoba mencari fungsionalitas terkait namun tidak diimplementasikan.
- **Bukti Referensi**: Hasil grep pada codebase Kotlin menunjukkan tidak ada satupun pemanggilan/referensi ke `StorageKey.PROFILE_COUNT` atau `StorageKey.AUTO_REFRESH_IP`.
- **Rekomendasi**: Hapus jika fitur tersebut memang tidak digunakan, atau biarkan jika direncanakan untuk digunakan pada masa mendatang.

## 5. Duplicate
- Tidak ditemukan class, function, atau module duplikat. (Logika `Math.log` sebelumnya pernah duplikat namun sudah dibersihkan ke dalam `FormatUtils.kt` pada sesi refactor sebelumnya).

## 6. Legacy
- **Tingkat Prioritas**: Low
- **Lokasi File**: `app/src/main/res/values/strings.xml`
- **Nama**: Legacy String Resources (contoh: `profile_prev`, `profile_next`, `profile_rename`, `profile_limit`, `socks_addr`, `socks_udp_addr`, dsb.)
- **Jenis Masalah**: String resource yang sudah tidak dipakai (Legacy).
- **Penyebab**: Merupakan sisa string dari repositori upstream atau iterasi aplikasi versi sebelumnya yang menggunakan sistem UI XML lama / mendukung banyak profil, sementara UI Jetpack Compose saat ini tidak menggunakannya.
- **Dampak**: Membuat file terjemahan dan resource membesar; memicu peringatan Linter (seperti *MissingTranslation* untuk bahasa lain) meski teks tidak pernah ditampilkan.
- **Bukti Referensi**: Tidak ada referensi `R.string.profile_rename`, `R.string.socks_addr` (dan lainnya) dalam file Kotlin/Compose UI mana pun.
- **Rekomendasi**: Hapus string resource yang sudah benar-benar tidak terpakai dari `strings.xml`.

## 7. AI Generated
- **Tidak ditemukan** kode sisa hasil AI (seperti kelas yang tidak terintegrasi atau belum digunakan) di dalam pohon folder source yang ada. Modul sebelumnya yang tidak terpakai sudah terhapus.

## 8. Architecture (CRITICAL)
- **Tingkat Prioritas**: High
- **Lokasi File**: `core/nativebridge/src/main/java/com/sivpn/cepat/TProxyService.kt` dan `core/vpnservice/src/main/java/com/sivpn/cepat/QSTileService.kt`
- **Nama**: Package Name Violation
- **Jenis Masalah**: Pelanggaran Clean Architecture (Struktur Folder vs Package)
- **Penyebab**: Class yang diletakkan di dalam modul *library core* (yaitu `core:nativebridge` dan `core:vpnservice`) namun mendefinisikan dirinya berada di package `com.sivpn.cepat` (yang merupakan namespace utama *app*).
- **Dampak**: Menimbulkan *tight coupling*, menyebabkan kebingungan modularisasi (module *core* seharusnya tidak mengatasnamakan dirinya sebagai module aplikasi), dan tidak merepresentasikan struktur direktori secara tepat.
- **Bukti Referensi**: Struktur folder `core/nativebridge/src/main/java/com/sivpn/cepat/TProxyService.kt` dengan baris pertama `package com.sivpn.cepat`.
- **Rekomendasi**: Pindahkan kelas tersebut ke package yang sesuai (misal `com.sivpn.core.nativebridge`), atau pindahkan file tersebut ke direktori modul `app`. (Khusus `TProxyService`, pastikan JNI signature pada file C diperbarui jika nama package diubah).

- **Tingkat Prioritas**: High
- **Lokasi File**: `feature/settings/src/main/java/com/sivpn/feature/settings/AppPickerScreen.kt`
- **Nama**: UI mengakses PackageManager langsung
- **Jenis Masalah**: UI memiliki Business Logic (Pelanggaran Clean Architecture)
- **Penyebab**: Composable screen mengimpor `android.content.pm.PackageManager` dan mengeksekusi logika pencarian daftar aplikasi secara langsung pada fungsi `LaunchedEffect`.
- **Dampak**: Komponen UI tidak bisa dites (*untestable*), kaku, dan lambat merender UI ketika mengambil daftar aplikasi berat. Logika ini seharusnya berada di *background thread* melalui `ViewModel`.
- **Bukti Referensi**: `val packages = pm.getInstalledApplications(PackageManager.GET_META_DATA)` dijalankan di Composable UI.
- **Rekomendasi**: Pindahkan logika ini ke dalam kelas `SettingsViewModel` (atau buatkan repository/use case khusus untuk mengambil daftar aplikasi).

- **Tingkat Prioritas**: Medium
- **Lokasi File**: `feature/home/src/main/java/com/sivpn/feature/home/HomeViewModel.kt`
- **Nama**: ViewModel menggunakan Parameter `Context`
- **Jenis Masalah**: Pelanggaran arsitektur ViewModel
- **Penyebab**: Banyak fungsi (seperti `toggleVpn(context: Context)`, `loadConfig(context: Context)`, dll) membutuhkan `Context` dari View.
- **Dampak**: Meski `Context` dilempar via parameter dan tidak disimpan, hal ini melanggar *Separation of Concerns* dimana ViewModel idealnya independen dari Android Framework murni atau minimal menggunakan Dependency Injection untuk Repository yang sudah diinisialisasi Context-nya.
- **Bukti Referensi**: Pemanggilan `context: Context` pada parameter fungsi bisnis ViewModel.
- **Rekomendasi**: Gunakan Dependency Injection / Singleton Repository yang sudah memegang `AppContext`, agar ViewModel terbebas dari import UI Context.

- **Tingkat Prioritas**: High
- **Lokasi File**: `feature/statistics/src/main/java/com/sivpn/feature/statistics/StatisticsScreen.kt`
- **Nama**: Import `com.sivpn.core.nativebridge.StatsMonitor`
- **Jenis Masalah**: UI Bypass ViewModel
- **Penyebab**: UI (Compose) langsung membaca instance Object/Singleton dari layer infrastruktur native bridge.
- **Dampak**: Ketergantungan (tight coupling) dari UI ke core framework. Layar tidak dapat dirender tanpa native interface.
- **Bukti Referensi**: Terdapat `import com.sivpn.core.nativebridge.StatsMonitor`.
- **Rekomendasi**: Statistik harus diekspos melalui state flow dari `ViewModel`, bukan diakses secara langsung oleh Screen UI.

## 9. Native
- **Tingkat Prioritas**: Low
- **Lokasi File**: Direktori `app/src/main/jni/hev-socks5-tunnel/src/` dan aplikasinya
- **Nama**: C/C++ Files yang tidak terkait Android
- **Jenis Masalah**: Kode native tidak digunakan oleh sistem
- **Penyebab**: Proyek mengambil *Git Submodule* upstream yang mendukung sistem multi-platform (Windows, macOS, FreeBSD, NetBSD, dll). File-file tersebut otomatis terbawa, seperti `hev-tunnel-windows.c`.
- **Dampak**: Tidak ada dampak negatif ke Android APK karena file-file tersebut *tidak* dilibatkan dalam skrip kompilasi `.sh` atau `Android.mk`.
- **Bukti Referensi**: Adanya file dengan sufiks sistem operasi lain di folder `jni`.
- **Rekomendasi**: PERTAHANKAN. Berdasarkan prinsip arsitektur yang dikunci (aturan pengguna), Native Engine harus diperlakukan sebagai library eksternal via git submodule, sehingga modifikasi dan penghapusan struktural hulu (upstream) dilarang.

## 10. Build
- Tidak ditemukan masalah di bagian Build. File konfigurasi di luar *source set* Gradle (seperti `.github`, `Makefile`, `.gitlab-ci.yml` dari submodule native) memang wajar ada dan diabaikan dengan baik oleh proses kompilasi. Gradle wrapper dan script setup lainnya berfungsi normal.
