# 0217_PlantCare — Aplikasi Android Perawatan Tanaman Hias

Repositori aplikasi Android proyek akhir mata kuliah **Pengembangan Aplikasi Mobile (PAM) 2026** — Universitas Muhammadiyah Yogyakarta, dikembangkan berdasarkan **Software Requirement Specification (SRS) PlantCare v1.1**.

PlantCare membantu pengguna mencatat koleksi tanaman hias, menjadwalkan perawatan berulang, serta mendokumentasikan perkembangan tanaman melalui jurnal pertumbuhan bergambar.

> **Backend REST API** berada di repositori terpisah: [`0217_API_PlantCare`](https://github.com/Akmall10/0217_API_PlantCare). Aplikasi ini memerlukan backend tersebut agar dapat dijalankan.

---

## Arsitektur & Teknologi

| Komponen | Teknologi | Status |
| :--- | :--- | :--- |
| **Aplikasi Android** | Kotlin, Jetpack Compose (Material 3), Navigation Compose, MVVM (ViewModel + StateFlow) | Selesai |
| **Klien Jaringan** | Retrofit, OkHttp, konversi JSON (Gson), `TokenAuthenticator` untuk refresh token otomatis | Selesai |
| **Penyimpanan Token** | `TokenManager` (SharedPreferences) | Selesai |
| **Penyimpanan Foto Jurnal** | Penyimpanan internal Android (`filesDir/jurnal/`), kompresi JPEG via `PhotoUtils` | Selesai |
| **Backend & Basis Data** | Express.js + PostgreSQL cloud (repositori [`0217_API_PlantCare`](https://github.com/Akmall10/0217_API_PlantCare)) | Repositori terpisah |

---

## Struktur Direktori

```text
0217_PlantCare/
├── .gitignore
├── README.md
├── build.gradle.kts
├── settings.gradle.kts
├── gradle/                           # Version catalog dan Gradle wrapper
└── app/
    ├── build.gradle.kts
    └── src/main/
        ├── AndroidManifest.xml
        └── java/com/example/plantcare/
            ├── MainActivity.kt       # Navigation Compose, bottom navigation, transisi layar
            ├── data/
            │   ├── model/            # Model data (User, Tanaman, Jadwal, Jurnal, dll.)
            │   ├── network/          # ApiService, RetrofitClient, TokenManager, TokenAuthenticator, ErrorUtils
            │   └── repository/       # Repository pemanggil API
            ├── ui/
            │   ├── components/       # Komponen bersama (kartu, chip, dialog, field)
            │   ├── screens/          # Login, Register, Beranda, Tanaman, Jadwal, Jurnal, Master Data, Profil
            │   ├── theme/            # Warna, bentuk, tipografi, tema hijau
            │   └── utils/            # DateUtils (format tanggal WIB), PhotoUtils (kompresi foto)
            └── viewmodel/            # ViewModel berbasis StateFlow
```

---

## Panduan Menjalankan Aplikasi

1. **Jalankan backend lebih dulu** mengikuti README repositori [`0217_API_PlantCare`](https://github.com/Akmall10/0217_API_PlantCare) (database PostgreSQL cloud, `npm run seed`, `npm start`).
2. Buka folder proyek ini di **Android Studio** (versi Hedgehog/Iguana atau lebih baru).
3. Pastikan `BASE_URL` pada `data/network/RetrofitClient.kt` mengarah ke backend yang aktif. Gunakan `http://10.0.2.2:5000/` bila backend berjalan di komputer yang sama dengan Emulator Android.
4. Lakukan **Sync Project with Gradle Files**, lalu jalankan aplikasi pada emulator atau perangkat fisik (Android 8.0 / API 26+ sesuai SRS).
5. Akun uji: akun admin awal `admin@plantcare.com` dibuat oleh seeding backend; akun pengguna biasa dibuat lewat layar Register.

---

## Progress Mingguan

Berikut adalah linimasa pengembangan aplikasi PlantCare berdasarkan riwayat *git commit* repositori ini (tanggal sesuai commit):

### 📅 Minggu 1 (7 Des 2026 - 13 Des 2026) — Persiapan Repositori dan Dokumentasi Awal

* **Konfigurasi repositori & dokumentasi awal** (`6d82b3b`, `83f0de3`, `7333734`): aturan `.gitignore` untuk melindungi `.env` dan berkas build, serta README awal berisi arsitektur dan panduan instalasi.
* Backend REST API dikembangkan pada minggu yang sama, dan kini berada di repositori terpisah `0217_API_PlantCare`.

### 📅 Minggu 2 (14 Des 2026 - 20 Des 2026) — Aplikasi Android, Fitur Foto Lokal, dan Penyempurnaan UI/UX

Commit aplikasi Android dibuat pada **16 Des 2026**.

* **Fondasi aplikasi** (`ab49f38`..`590481c`, `daa69d7`): struktur proyek MVVM, konfigurasi Jetpack Compose Material 3, model data, `TokenManager`, `ApiService` Retrofit dengan OkHttp, repository, dan `MainViewModel` berbasis StateFlow.
* **Tema dan navigasi** (`9fe69f5`, `56b9973`, `a0e6355`, `bbd5bd4`): tema hijau tanaman, komponen bersama (`PlantCareCard`, `StatusChip`, `FormTextField`), Navigation Compose, dan pembatasan menu berdasarkan peran.
* **Autentikasi** (`d39b216`, `0323c71`, `7a66bbf`, `7082060`, `8749de3`, `373d19c`): layar Login dan Register dengan validasi email dan password, refresh token otomatis lewat `TokenAuthenticator`, penanganan pesan error backend dengan snackbar, sesi login otomatis, dan dialog konfirmasi logout.
* **Otorisasi peran** (`c59255b`, `e5455af`, `0ab0620`): Admin hanya-baca pada data tanaman (`ROL-02`), penggabungan Kategori dan Jenis Perawatan menjadi menu Master Data, serta penanganan respons 403.
* **Penyimpanan foto lokal** (`b1d615f`, `4a560dc`, `e1e8a28`, `6bba4cf`; `FIL-01..FIL-05`, `JRN-07`): `PhotoUtils` untuk kompresi JPEG (maks. 1280px, kualitas 80), penyimpanan ke `filesDir/jurnal/`, pemilih foto galeri pada entri jurnal, dan penghapusan file foto saat jurnal dihapus.
* **Detail tanaman, jadwal, dan jurnal** (`1748a94`, `79cca2d`, `acd0833`, `4999807`, `62db93b`, `5944f00`): tabel grid 2 kolom pada Detail Tanaman, DatePicker berbasis UTC agar tanggal tidak bergeser, `FilterChip` kondisi jurnal (Sehat, Perhatian, Sakit), tandai jadwal selesai dengan kalkulasi interval (`JDW-04`), penataan layar Profil, dan animasi transisi antar-layar.

### 📅 Minggu 3 (21 Des 2026 - 27 Des 2026) — Pemisahan File Layar dan Perbaikan Picker

* **Pemisahan layar autentikasi** (`091a8f4`, 23 Des): `LoginScreen.kt` dan `RegisterScreen.kt` dipisah menjadi berkas sendiri agar kode lebih mudah dibaca.
* **Perbaikan picker dan dialog** (`091a8f4`): `DatePicker` dan `TimePicker` langsung terbuka saat diketuk, serta dialog konfirmasi Ya/Tidak saat Logout.

### 📅 Minggu 4 (28 Des 2026 - 3 Jan 2027) — Pemisahan Backend dan Dokumentasi

* **Pemisahan repositori:** backend REST API dipindah ke repositori mandiri [`0217_API_PlantCare`](https://github.com/Akmall10/0217_API_PlantCare) dengan riwayat commit utuh.
* **Dokumentasi:** README repositori ini difokuskan pada aplikasi Android dan menaut ke repositori backend.

---

## Status Fitur Aplikasi (SRS PlantCare v1.1)

| Fitur SRS | ID Kebutuhan | Aplikasi Android (Compose/MVVM) | Catatan |
| --- | --- | --- | --- |
| **3.1 Autentikasi Pengguna** | `AUTH-01..AUTH-08` | Selesai | Layar Register (kembali ke Login setelah berhasil), Login, refresh token otomatis, dan Logout dengan konfirmasi. |
| **3.2 Manajemen Kategori Tanaman** | `KAT-01..KAT-06` | Selesai | CRUDS penuh untuk Admin dengan dialog konfirmasi hapus; User hanya-baca. Berada di menu Master Data. |
| **3.3 Manajemen Tanaman** | `TAN-01..TAN-07` | Selesai | CRUDS penuh untuk User, pencarian dan filter kategori, detail dengan jadwal dan jurnal; Admin melihat semua tanaman hanya-baca. |
| **3.4 Manajemen Jenis Perawatan** | `JNS-01..JNS-06` | Selesai | CRUDS penuh untuk Admin; User hanya-baca. Berada di menu Master Data. |
| **3.5 Manajemen Jadwal Perawatan** | `JDW-01..JDW-07` | Selesai | CRUDS penuh, penanda Terlambat, filter status, dan Tandai Selesai. |
| **3.6 Manajemen Jurnal Pertumbuhan** | `JRN-01..JRN-07` | Selesai | CRUDS penuh, filter kondisi, pencarian catatan, dan foto opsional. |
| **3.7 Otorisasi Berbasis Peran** | `ROL-01..ROL-04` | Selesai | Menu dan aksi pada UI menyesuaikan peran User atau Admin. |
| **3.8 Penyimpanan File Lokal** | `FIL-01..FIL-05` | Selesai | Kompresi JPEG (maks. 1280px, kualitas 80), simpan ke `filesDir/jurnal/`, dan hapus file saat jurnal dihapus. |
