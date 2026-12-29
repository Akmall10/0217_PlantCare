# 0217_PlantCare — Aplikasi Perawatan Tanaman Hias

Repositori resmi proyek akhir mata kuliah **Pengembangan Aplikasi Mobile (PAM) 2026** — Universitas Muhammadiyah Yogyakarta, dikembangkan berdasarkan **Software Requirement Specification (SRS) PlantCare v1.1**.

PlantCare membantu pengguna mencatat koleksi tanaman hias, menjadwalkan perawatan berulang, serta mendokumentasikan perkembangan tanaman melalui jurnal pertumbuhan bergambar.

---

## Arsitektur & Teknologi

| Komponen | Teknologi | Status |
| --- | --- | --- |
| **Backend REST API** | Node.js, Express.js, JWT (`jsonwebtoken`), `bcrypt`, `pg`, `cors`, `dotenv` | Selesai |
| **Basis Data** | PostgreSQL dengan relasi Foreign Key & `ON DELETE CASCADE` | Selesai |
| **Aplikasi Android** | Kotlin, Jetpack Compose, Navigation Compose, MVVM, Retrofit | Selesai |
| **Penyimpanan Foto Jurnal** | Penyimpanan internal Android (`filesDir/jurnal/`) dengan kompresi | Selesai |

---

## Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek PlantCare yang direkonstruksi secara riil berdasarkan riwayat git commit:

📅 **Minggu 1 (29 Mei 2026 - 2 Juni 2026)**

- **Konfigurasi Repositori & Fondasi Server Express** ( `6d82b3b` , `b7f7cb4` , `3f33d1b` , `f030687` , `2c0e569` , `44b5a75` ): Setup `.gitignore`, inisialisasi `package.json` & `package-lock.json`, templat `.env.example`, kerangka `server.js`, endpoint `/api/health`, serta handler 404 & error global.
- **Skema Basis Data PostgreSQL & Seeding Awal** ( `95b1218` , `8700eb7` , `2f069cc` , `c0c150f` , `058a502` , `829f55d` , `35a171b` , `2095158` ): Pembuatan `db.js`, skema tabel `users`, `refresh_tokens`, `kategori`, `jenis_perawatan`, `tanaman`, `jadwal_perawatan`, `jurnal_pertumbuhan`, serta seeding akun admin (`AUTH-08`) dan master data awal (`JNS-06`).
- **Middleware Autentikasi, Otorisasi & Utilitas WIB** ( `13cd80c` , `df622ff` , `303bd69` ): Implementasi `authenticateToken`, `requireAdmin`, `adminReadOnly`, dan helper zona waktu WIB (`todayWIB`, `addDaysFromTodayWIB`).
- **Implementasi Endpoint CRUD & Relasi Bisnis** ( `81ad638` .. `d99cb86` ): Penyelesaian modul Auth (`AUTH-01`..`08`), Kategori (`KAT-01`..`06`), Jenis Perawatan (`JNS-01`..`06`), Tanaman (`TAN-01`..`07`), Jadwal Perawatan (`JDW-01`..`07`), dan Jurnal Pertumbuhan (`JRN-01`..`06`).
- **Verifikasi Otomatis & Dokumentasi Awal** ( `4fccd2e` , `83f0de3` ): Pembuatan skrip `verify-backend.js` dan penyusunan dokumentasi awal `README.md`.

📅 **Minggu 2 (6 Juni 2026 - 13 Juni 2026)**

- **Aplikasi Android, Autentikasi & Manajemen Data**: Implementasi arsitektur MVVM, Navigation Compose, Retrofit client dengan interceptor JWT, serta layar Login/Register, Koleksi Tanaman, Jadwal Perawatan, dan Manajemen Master Admin (`ROL-02`).
- **Fitur Penyimpanan Foto Lokal** (`FIL-01`..`FIL-05`, `JRN-07`):
  - Pembuatan utilitas `PhotoUtils` untuk kompresi foto JPEG (resolusi maksimal 1280px, kualitas 80).
  - Implementasi alur penyimpanan foto jurnal ke internal storage perangkat (`filesDir/jurnal/`).
  - Integrasi pemilih foto galeri pada dialog Tambah Entri Jurnal.
  - Pembersihan otomatis file foto lokal di penyimpanan internal saat entri jurnal dihapus (`JRN-07`).
- **Detail Tanaman, Perawatan & Perbaikan Komponen Jurnal**:
  - Pembuatan tabel grid 2-kolom pada layar Detail Tanaman untuk menampilkan informasi tanaman secara ringkas dan rapi.
  - Pembaruan DatePicker berbasis UTC untuk mencegah pergeseran tanggal pada entri jurnal.
  - Perbaikan komponen FilterChip kondisi jurnal (Sehat, Perhatian, Sakit).
  - Implementasi fitur penandaan jadwal perawatan selesai beserta kalkulasi otomatis tanggal berikutnya berdasarkan interval hari (`JDW-04`).
- **Penataan Layar Profil & Penyempurnaan UI/UX**:
  - Penataan ulang layar Profil dengan header avatar dan informasi akun pengguna.
  - Penyempurnaan UI/UX menggunakan palet tema hijau tanaman dan animasi transisi antar-layar.

📅 **Minggu 3 (13 Juni 2026 - 20 Juni 2026)**

- **Pemisahan File Layar Autentikasi & Dialog Logout**:
  - Pemisahan kode `LoginScreen` dan `RegisterScreen` ke dalam file terpisah (`LoginScreen.kt`, `RegisterScreen.kt`) untuk keterbacaan kode (*clean code*).
  - Penambahan dialog konfirmasi Ya/Tidak saat pengguna melakukan Logout pada layar Profil Pengguna.
- **Perbaikan Picker, Validasi Form & Estetika Antarmuka**:
  - Perbaikan komponen DatePicker dan TimePicker agar langsung terbuka saat diketuk tanpa memunculkan popup *"Select all"*.
  - Perbaikan form Tambah/Ubah Jadwal Perawatan yang mewajibkan pemilihan tanaman dan jenis perawatan sebelum disimpan.
  - Penyesuaian warna header `TopAppBar` menjadi hijau hutan yang serasi dengan tema aplikasi serta perbaikan label navigasi bawah *"Kategori & Perawatan"* menjadi 2 baris agar tampil utuh tanpa terpotong.

---

## Skema Basis Data PostgreSQL

Skema didefinisikan pada `backend/src/schema.sql` mengikuti ERD dan Kamus Data SRS PlantCare v1.1 (Lampiran B.2 & B.3):

1. `users` — akun pengguna dengan `role` (`admin` / `user`) dan `password_hash` (`bcrypt`).
2. `refresh_tokens` — penyimpanan refresh token berumur 7 hari dengan status `revoked` (`ON DELETE CASCADE` ke `users`).
3. `kategori` — master kategori tanaman dengan `kebutuhan_cahaya` (`rendah`, `sedang`, `tinggi`).
4. `jenis_perawatan` — master jenis perawatan (contoh: `Menyiram`, `Memupuk`, `Memangkas`, `Mengganti Media Tanam`).
5. `tanaman` — koleksi tanaman milik pengguna (`user_id` `ON DELETE CASCADE`, `kategori_id` `ON DELETE RESTRICT`).
6. `jadwal_perawatan` — aturan perawatan berulang per tanaman (`tanaman_id` `ON DELETE CASCADE`, `jenis_perawatan_id` `ON DELETE RESTRICT`).
7. `jurnal_pertumbuhan` — catatan pertumbuhan dan `foto_path` per tanaman (`tanaman_id` `ON DELETE CASCADE`).

---

## Panduan Instalasi & Menjalankan Backend

### 1. Prasyarat
- Node.js versi LTS (disarankan v18+)
- PostgreSQL (cloud seperti Supabase/Neon atau instance lokal)

### 2. Instalasi Dependensi
```bash
cd backend
npm install
```

### 3. Konfigurasi Variabel Lingkungan
Salin `backend/.env.example` menjadi `backend/.env` lalu sesuaikan nilainya (file `.env` diabaikan oleh `.gitignore` sehingga kredensial tidak ikut ter-commit):

```env
PORT=5000
NODE_ENV=development
DATABASE_URL=postgresql://postgres:password_anda@localhost:5432/plantcare_db
JWT_SECRET=ganti_dengan_kunci_rahasia_access_token
JWT_REFRESH_SECRET=ganti_dengan_kunci_rahasia_refresh_token
```

### 4. Inisialisasi Skema, Seeding, dan Menjalankan Server
```bash
# Menjalankan seeding mandiri (opsional, juga otomatis berjalan saat server start)
npm run seed

# Menjalankan server mode pengembangan (auto-reload)
npm run dev

# Menjalankan verifikasi struktur skema, route, dan utilitas backend
npm run verify
```
