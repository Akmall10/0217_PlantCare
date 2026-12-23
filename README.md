```markdown
# 0217_PlantCare — Aplikasi Perawatan Tanaman Hias

Repositori resmi proyek akhir mata kuliah **Pengembangan Aplikasi Mobile (PAM) 2026** — Universitas Muhammadiyah Yogyakarta, dikembangkan berdasarkan *Software Requirement Specification (SRS) PlantCare v1.1*.

PlantCare membantu pengguna mencatat koleksi tanaman hias, menjadwalkan perawatan berulang, serta mendokumentasikan perkembangan tanaman melalui jurnal pertumbuhan bergambar.

**Cakupan Minggu Ini:** Fokus pengerjaan minggu ini adalah penyelesaian penuh **Aplikasi Android (Kotlin, Jetpack Compose, Navigation Compose, MVVM)** serta fitur **Penyimpanan Foto Lokal (`FIL-01..FIL-05`, `JRN-07`)** dan penyempurnaan UI/UX. Seluruh fitur inti dari *backend* hingga *mobile client* kini telah terintegrasi.

---

## Arsitektur & Teknologi

| Komponen | Teknologi | Status |
| :--- | :--- | :--- |
| **Backend REST API** | Node.js, Express.js, JWT (`jsonwebtoken`), `bcrypt`, `pg`, `cors`, `dotenv` | Selesai (Minggu 1) |
| **Basis Data** | PostgreSQL (Cloud / Lokal) dengan relasi Foreign Key & `ON DELETE CASCADE` | Selesai (Minggu 1) |
| **Aplikasi Android** | Kotlin, Jetpack Compose (Material 3), Navigation Compose, MVVM, Retrofit | Selesai (Minggu 2) |
| **Penyimpanan Foto Jurnal** | Penyimpanan internal Android (`filesDir/jurnal/`), kompresi JPEG via `PhotoUtils` | Selesai (Minggu 2) |

---

## Struktur Direktori

```text
0217_PlantCare/
├── .gitignore
├── README.md
├── backend/
│   ├── .env.example
│   ├── package.json
│   ├── package-lock.json
│   ├── server.js
│   ├── scripts/
│   │   └── verify-backend.js
│   └── src/
│       ├── db.js
│       ├── schema.sql
│       ├── seed.js
│       ├── controllers/
│       │   ├── authController.js
│       │   ├── jadwalController.js
│       │   ├── jenisPerawatanController.js
│       │   ├── jurnalController.js
│       │   ├── kategoriController.js
│       │   └── tanamanController.js
│       ├── middleware/
│       │   └── auth.js
│       ├── routes/
│       │   ├── authRoutes.js
│       │   ├── jadwalRoutes.js
│       │   ├── jenisPerawatanRoutes.js
│       │   ├── jurnalRoutes.js
│       │   ├── kategoriRoutes.js
│       │   └── tanamanRoutes.js
│       └── utils/
│           └── helpers.js
└── app/                          # Modul Aplikasi Android (Kotlin + Jetpack Compose)
    └── src/main/java/.../
        ├── data/                 # Model, Retrofit API Service, Repository
        ├── ui/                   # Screen (Auth, Tanaman, Jadwal, Jurnal, Profil, Admin) & Theme
        ├── viewmodel/            # StateFlow ViewModel per fitur
        └── utils/
            └── PhotoUtils.kt     # Utilitas kompresi & penyimpanan foto lokal

```

---

## Skema Basis Data PostgreSQL

Skema didefinisikan pada `backend/src/schema.sql` mengikuti ERD dan Kamus Data SRS PlantCare v1.1 (Lampiran B.2 & B.3):

1. `users` — akun pengguna dengan `role` (`admin` / `user`) dan `password_hash` (`bcrypt`).
2. `refresh_tokens` — penyimpanan refresh token berumur 7 hari dengan status `revoked` (`ON DELETE CASCADE` ke `users`).
3. `kategori` — master kategori tanaman dengan `kebutuhan_cahaya` (`rendah`, `sedang`, `tinggi`).
4. `jenis_perawatan` — master jenis perawatan (contoh: Menyiram, Memupuk, Memangkas, Mengganti Media Tanam).
5. `tanaman` — koleksi tanaman milik pengguna (`user_id ON DELETE CASCADE`, `kategori_id ON DELETE RESTRICT`).
6. `jadwal_perawatan` — aturan perawatan berulang per tanaman (`tanaman_id ON DELETE CASCADE`, `jenis_perawatan_id ON DELETE RESTRICT`).
7. `jurnal_pertumbuhan` — catatan pertumbuhan dan `foto_path` per tanaman (`tanaman_id ON DELETE CASCADE`).

---

## Panduan Instalasi & Menjalankan Proyek

### A. Backend REST API

1. **Prasyarat:** Node.js versi LTS (disarankan v18+) dan PostgreSQL (cloud seperti Supabase/Neon atau lokal).
2. **Instalasi Dependensi:**
```bash
cd backend
npm install

```


3. **Konfigurasi Variabel Lingkungan:** Salin `backend/.env.example` menjadi `backend/.env` lalu sesuaikan nilainya:
```env
PORT=5000
NODE_ENV=development
DATABASE_URL=postgresql://postgres:password_anda@localhost:5432/plantcare
JWT_SECRET=ganti_dengan_kunci_rahasia_access_token
JWT_REFRESH_SECRET=ganti_dengan_kunci_rahasia_refresh_token

```


4. **Inisialisasi Skema, Seeding, dan Menjalankan Server:**
```bash
npm run seed     # Menjalankan seeding mandiri (juga otomatis berjalan saat server start)
npm start        # Menjalankan server standar
npm run dev      # Menjalankan server mode pengembangan (auto-reload)
npm run verify   # Verifikasi struktur skema, route, dan utilitas backend

```


* **Akun admin awal (`AUTH-08`):** `admin@plantcare.com` (role `admin`).
* **Data master awal (`JNS-06`):** Jenis Perawatan (*Menyiram, Memupuk, Memangkas, Mengganti Media Tanam*) & Kategori Awal (*Tanaman Hias Daun, Tanaman Hias Bunga*).



### B. Aplikasi Android

1. Buka folder proyek Android di **Android Studio** (versi Hedgehog/Iguana atau lebih baru).
2. Pastikan URL *backend* pada konfigurasi Retrofit mengarah ke server aktif (gunakan `http://10.0.2.2:5000/` jika menjalankan *backend* lokal melalui Emulator Android).
3. Lakukan *Sync Project with Gradle Files* dan jalankan aplikasi pada emulator atau perangkat fisik (Android 8.0 / API 26+).

---

## Dokumentasi Endpoint REST API

Seluruh endpoint mengembalikan format respons JSON seragam (SRS Bagian 4.4):

```json
{
  "success": true,
  "message": "Deskripsi hasil operasi",
  "data": {}
}

```

Endpoint terlindungi mewajibkan header `Authorization: Bearer <access_token>`.

| Method | Endpoint | Deskripsi | Hak Akses | ID SRS |
| --- | --- | --- | --- | --- |
| `GET` | `/` | Status ringkas layanan API | Publik | - |
| `GET` | `/api/health` | Pemeriksaan kesehatan layanan backend | Publik | - |
| `POST` | `/api/auth/register` | Registrasi akun baru (otomatis peran user, password di-hash bcrypt) | Publik | AUTH-01..AUTH-03, AUTH-08 |
| `POST` | `/api/auth/login` | Login dan penerbitan `accessToken` (15m) & `refreshToken` (7d) | Publik | AUTH-04, ROL-01 |
| `POST` | `/api/auth/refresh` | Memperbarui `accessToken` memakai `refreshToken` aktif | Publik | AUTH-06 |
| `POST` | `/api/auth/logout` | Mencabut `refreshToken` (`revoked = TRUE`) di database | Login | AUTH-07 |
| `GET` | `/api/kategori?search=` | Daftar dan pencarian kategori case-insensitive terurut nama | Login | KAT-02, KAT-05 |
| `POST` | `/api/kategori` | Tambah kategori baru (validasi nama unik maks. 50 karakter & cahaya) | Admin | KAT-01, KAT-06, ROL-04 |
| `PUT` | `/api/kategori/:id` | Ubah data kategori | Admin | KAT-03, KAT-06, ROL-04 |
| `DELETE` | `/api/kategori/:id` | Hapus kategori (menolak 409 bila masih dipakai tanaman) | Admin | KAT-04, KAT-06, ROL-04 |
| `GET` | `/api/jenis-perawatan?search=` | Daftar dan pencarian jenis perawatan | Login | JNS-02, JNS-05 |
| `POST` | `/api/jenis-perawatan` | Tambah master jenis perawatan | Admin | JNS-01, ROL-04 |
| `PUT` | `/api/jenis-perawatan/:id` | Ubah master jenis perawatan | Admin | JNS-03, ROL-04 |
| `DELETE` | `/api/jenis-perawatan/:id` | Hapus jenis perawatan (menolak 409 bila masih dipakai jadwal) | Admin | JNS-04, ROL-04 |
| `GET` | `/api/tanaman?search=&kategori_id=` | Daftar tanaman milik user (atau seluruh tanaman mode baca untuk admin) | Login | TAN-02, TAN-06, ROL-04 |
| `GET` | `/api/tanaman/:id` | Detail tanaman lengkap beserta daftar jadwal dan jurnal terkait | Login (Pemilik / Admin) | TAN-03, TAN-07 |
| `POST` | `/api/tanaman` | Tambah tanaman baru (validasi tanggal tanam WIB & jumlah >= 1) | User | TAN-01, ROL-03 |
| `PUT` | `/api/tanaman/:id` | Ubah data tanaman milik sendiri | User (Pemilik) | TAN-04, TAN-07 |
| `DELETE` | `/api/tanaman/:id` | Hapus tanaman beserta jadwal & jurnal terkait secara CASCADE | User (Pemilik) | TAN-05, TAN-07 |
| `GET` | `/api/jadwal?search=&status=` | Daftar jadwal perawatan terurut `tanggal_berikutnya ASC` | Login | JDW-02, JDW-03, JDW-07 |
| `POST` | `/api/jadwal` | Tambah jadwal perawatan baru untuk tanaman milik sendiri | User | JDW-01, ROL-03 |
| `PUT` | `/api/jadwal/:id` | Ubah jadwal perawatan milik sendiri | User (Pemilik) | JDW-05, ROL-03 |
| `DELETE` | `/api/jadwal/:id` | Hapus jadwal perawatan milik sendiri | User (Pemilik) | JDW-06, ROL-03 |
| `PATCH` | `/api/jadwal/:id/selesai` | Tandai selesai dan hitung ulang `tanggal_berikutnya` (hari ini WIB + `interval_hari`) | User (Pemilik) | JDW-04, ROL-03 |
| `GET` | `/api/jurnal?tanaman_id=&search=&kondisi=` | Daftar entri jurnal pertumbuhan terurut dari tanggal terbaru | Login | JRN-02, JRN-03, JRN-06 |
| `POST` | `/api/jurnal` | Tambah entri jurnal pertumbuhan (validasi nilai non-negatif & tanggal WIB) | User | JRN-01, ROL-03 |
| `PUT` | `/api/jurnal/:id` | Ubah entri jurnal termasuk pembaruan/penghapusan `foto_path` | User (Pemilik) | JRN-04, ROL-03 |
| `DELETE` | `/api/jurnal/:id` | Hapus entri jurnal milik sendiri | User (Pemilik) | JRN-05, ROL-03 |

Kode status HTTP yang digunakan: `200`, `201`, `400` (validasi), `401` (belum login / token tidak valid), `403` (tidak berhak / pelanggaran peran & kepemilikan), `404` (tidak ditemukan), `409` (konflik data / relasi aktif), dan `500` (kesalahan server).

---

## Progress Mingguan

Berikut adalah linimasa pengembangan proyek **PlantCare** yang direkonstruksi secara riil berdasarkan riwayat *git commit*:

### 📅 Minggu 1 — Backend REST API, Skema Database PostgreSQL, dan Seeding

Pengerjaan difokuskan pada seluruh lapisan server, basis data PostgreSQL, otorisasi peran, dan dokumentasi API.

* **Konfigurasi Repositori & Fondasi Server Express** (`6d82b3b`, `b7f7cb4`, `3f33d1b`, `f030687`, `2c0e569`, `44b5a75`): Setup `.gitignore`, inisialisasi `package.json` & `package-lock.json`, templat `.env.example`, kerangka `server.js`, endpoint `/api/health`, serta handler 404 & error global.
* **Skema Basis Data PostgreSQL & Seeding Awal** (`95b1218`, `8700eb7`, `2f069cc`, `c0c150f`, `058a502`, `829f55d`, `35a171b`, `2095158`): Pembuatan `db.js`, skema tabel `users`, `refresh_tokens`, `kategori`, `jenis_perawatan`, `tanaman`, `jadwal_perawatan`, `jurnal_pertumbuhan`, serta seeding akun admin (`AUTH-08`) dan data master awal (`JNS-06`).
* **Middleware Autentikasi, Otorisasi & Utilitas WIB** (`13cd80c`, `df622ff`, `303bd69`): Implementasi `authenticateToken`, `requireAdmin`, `adminReadOnly`, dan helper zona waktu WIB (`todayWIB`, `addDaysFromTodayWIB`).
* **Implementasi Endpoint CRUD & Relasi Bisnis** (`81ad638`..`d99cb86`): Penyelesaian modul Auth (`AUTH-01..08`), Kategori (`KAT-01..06`), Jenis Perawatan (`JNS-01..JNS-06`), Tanaman (`TAN-01..TAN-07`), Jadwal Perawatan (`JDW-01..JDW-07`), dan Jurnal Pertumbuhan (`JRN-01..JRN-06`).
* **Verifikasi Otomatis & Dokumentasi Awal** (`4fccd2e`, `83f0de3`): Pembuatan skrip `verify-backend.js` dan penyusunan dokumentasi awal `README.md`.

### 📅 Minggu 2  — Aplikasi Android, Fitur Penyimpanan Foto Lokal & Penyempurnaan UI/UX

Pengerjaan difokuskan pada pengembangan *client* Android berbasis Kotlin & Jetpack Compose, penyimpanan foto jurnal di perangkat, serta penyempurnaan antarmuka.

* **Fondasi Aplikasi Android, Autentikasi & Manajemen Data**: Implementasi arsitektur MVVM, Navigation Compose, Retrofit client dengan interceptor JWT, serta layar Login/Register, Koleksi Tanaman, Jadwal Perawatan, dan Manajemen Master Admin (`ROL-02`).
* **Fitur Penyimpanan Foto Lokal (`FIL-01..FIL-05`, `JRN-07`)**:
* Pembuatan utilitas `PhotoUtils` untuk kompresi foto JPEG (resolusi maksimal `1280px`, kualitas `80`).
* Implementasi alur penyimpanan foto jurnal ke *internal storage* perangkat (`filesDir/jurnal/`).
* Integrasi pemilih foto galeri pada dialog *Tambah Entri Jurnal*.
* Pembersihan otomatis file foto lokal di penyimpanan internal saat entri jurnal dihapus (`JRN-07`).


* **Detail Tanaman, Perawatan & Perbaikan Komponen Jurnal**:
* Pembuatan tabel *grid* 2-kolom pada layar *Detail Tanaman* untuk menampilkan informasi tanaman secara ringkas dan rapi.
* Pembaruan `DatePicker` berbasis UTC untuk mencegah pergeseran tanggal pada entri jurnal.
* Perbaikan komponen `FilterChip` kondisi jurnal (*Sehat*, *Perhatian*, *Sakit*).
* Implementasi fitur penandaan jadwal perawatan selesai beserta kalkulasi otomatis tanggal berikutnya berdasarkan interval hari (`JDW-04`).


* **Penataan Layar Profil & Penyempurnaan UI/UX**:
* Penataan ulang layar *Profil* dengan *header* avatar dan informasi akun pengguna.
* Penyempurnaan UI/UX menggunakan palet tema hijau tanaman dan animasi transisi antar-layar.

### 📅 Minggu 3  — File Screen, Perbaikan Validasi
**pemisahan file login register, perbaikan date/time picker, dan dialog konfirmasi logout**
* perbaikan komponen DatePicker/TimePicker agar langsung terbuka saat diketuk tanpa muncul popup "Select all", serta penambahan dialog konfirmasi Ya/Tidak saat Logout)

**Perbaikan validasi jadwal form, top app bar hijau, dan label navigasi bawah**
* Mencakup perbaikan form Tambah Jadwal yang tidak bisa disimpan jika belum lengkap, pewarnaan header TopAppBar menjadi hijau hutan yang serasi, serta perbaikan label navigasi bawah "Kategori & Perawatan" menjadi 2 baris tanpa terpotong


## Status Fitur (SRS PlantCare v1.1)

| Fitur SRS | ID Kebutuhan | Backend REST API & DB | Aplikasi Android (Compose/MVVM) | Catatan |
| --- | --- | --- | --- | --- |
| **3.1 Autentikasi Pengguna** | `AUTH-01..AUTH-08` | Selesai | Selesai | Register, login, JWT 15m, refresh 7d, logout revoke, bcrypt, dan seed admin terintegrasi. |
| **3.2 Manajemen Kategori Tanaman** | `KAT-01..KAT-06` | Selesai | Selesai | CRUDS penuh, validasi nama unik/cahaya, proteksi 409 bila dipakai tanaman, dan guard admin 403. |
| **3.3 Manajemen Tanaman** | `TAN-01..TAN-07` | Selesai | Selesai | CRUDS penuh, filter kategori, detail lengkap (tabel grid 2-kolom, jadwal & jurnal), validasi kepemilikan 403, cascade delete. |
| **3.4 Manajemen Jenis Perawatan** | `JNS-01..JNS-06` | Selesai | Selesai | CRUDS penuh, proteksi 409 bila dipakai jadwal, dan seeding 4 jenis perawatan wajib (`JNS-06`). |
| **3.5 Manajemen Jadwal Perawatan** | `JDW-01..JDW-07` | Selesai | Selesai | CRUDS penuh, urutan `tanggal_berikutnya ASC`, filter status, serta penandaan selesai dengan kalkulasi interval WIB. |
| **3.6 Manajemen Jurnal Pertumbuhan** | `JRN-01..JRN-07` | Selesai | Selesai | CRUDS penuh, filter kondisi (`FilterChip`), `DatePicker` UTC, pencarian catatan, dan integrasi foto galeri (`JRN-07`). |
| **3.7 Otorisasi Berbasis Peran** | `ROL-01..ROL-04` | Selesai | Selesai | Verifikasi klaim role JWT, `requireAdmin`, `adminReadOnly`, pemeriksaan `user_id`, dan penyesuaian menu UI (`ROL-02`). |
| **3.8 Penyimpanan File Lokal** | `FIL-01..FIL-05` | Selesai (`foto_path`) | Selesai | Kompresi JPEG via `PhotoUtils` (max 1280px, quality 80), simpan ke `filesDir/jurnal/`, dan hapus file otomatis saat jurnal dihapus. |

```

```
