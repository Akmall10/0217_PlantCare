# 0217_API_PlantCare — Backend REST API & PostgreSQL Database

Repositori resmi proyek akhir mata kuliah **Pengembangan Aplikasi Mobile (PAM) 2026** — Universitas Muhammadiyah Yogyakarta, dikembangkan berdasarkan **Software Requirement Specification (SRS) PlantCare v1.1**.

Repositori ini khusus berisi implementasi **Backend REST API dan Basis Data PostgreSQL**.

---

## Arsitektur & Teknologi

| Komponen | Teknologi | Status |
| --- | --- | --- |
| **Backend REST API** | Node.js, Express.js, JWT (`jsonwebtoken`), `bcrypt`, `pg`, `cors`, `dotenv` | Selesai |
| **Basis Data** | PostgreSQL dengan relasi Foreign Key & `ON DELETE CASCADE` | Selesai |

---

## Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek PlantCare yang direkonstruksi secara riil berdasarkan riwayat git commit:

📅 **Minggu 1 (29 Mei 2026 - 2 Juni 2026)**

- **Inisialisasi & Setup Lingkungan** ( `6d82b3b` , `b7f7cb4` , `3f33d1b` ): Inisialisasi `package.json`, konfigurasi environment `.env.example`, izin jaringan, dan setup modul Express.
- **Pondasi Kode & Middleware Global** ( `13cd80c` , `df622ff` , `303bd69` ): Integrasi error handling, pembuatan utilitas formatting tanggal WIB, middleware autentikasi JWT (`authenticateToken`), dan otorisasi peran (`requireAdmin`, `adminReadOnly`).
- **Skema Basis Data PostgreSQL & Seeding Awal** ( `95b1218` , `8700eb7` , `2f069cc` , `c0c150f` , `058a502` , `829f55d` ): Pembuatan relasi tabel `users`, `refresh_tokens`, `kategori`, `jenis_perawatan`, `tanaman`, `jadwal_perawatan`, `jurnal_pertumbuhan`, serta seeding akun admin (`AUTH-08`) dan master data awal (`JNS-06`).

📅 **Minggu 2 (6 Juni 2026 - 13 Juni 2026)**

- **Implementasi Fitur Autentikasi & Kategori** ( `81ad638` , `3574272` , `594b514` ): Manajemen login, logout, sesi pengguna dengan JWT, serta CRUD Master Data Kategori Tanaman dengan proteksi relasi `409` (`KAT-01`..`06`).
- **Manajemen Tanaman & Jenis Perawatan** ( `f5853b5` , `eb9bdc9` , `a2a8126` ): Implementasi CRUD Tanaman, detail lengkap beserta jadwal dan jurnal terkait, serta manajemen master jenis perawatan (`TAN-01`..`07`, `JNS-01`..`06`).

📅 **Minggu 3 (13 Juni 2026 - 20 Juni 2026)**

- **Manajemen Jadwal Perawatan & Jurnal Pertumbuhan** ( `9682bd0` , `7c187fb` , `4fccd2e` ): Implementasi CRUD Jadwal Perawatan, fitur Tandai Selesai dengan kalkulasi tanggal berbasis WIB (`JDW-01`..`07`), CRUD Jurnal Pertumbuhan beserta kolom `foto_path` (`JRN-01`..`06`), serta skrip verifikasi otomatis `verify-backend.js`.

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
