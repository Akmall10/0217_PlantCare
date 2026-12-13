# 0217_PlantCare — Aplikasi Perawatan Tanaman Hias

Repositori resmi proyek akhir mata kuliah **Pengembangan Aplikasi Mobile (PAM) 2026** — Universitas Muhammadiyah Yogyakarta, dikembangkan berdasarkan **Software Requirement Specification (SRS) PlantCare v1.1**.

PlantCare membantu pengguna mencatat koleksi tanaman hias, menjadwalkan perawatan berulang, serta mendokumentasikan perkembangan tanaman melalui jurnal pertumbuhan bergambar.

> **Cakupan Minggu Ini:** Fokus pengerjaan minggu ini adalah **Backend REST API (Node.js + Express), Skema Database PostgreSQL, dan Seeding Data Awal**. Implementasi antarmuka aplikasi Android (Jetpack Compose, MVVM, Navigation Compose) serta fitur penyimpanan foto lokal perangkat (`FIL-01..FIL-05`) belum dikerjakan minggu ini dan dijadwalkan pada tahap berikutnya.

---

## Arsitektur & Teknologi

| Komponen | Teknologi | Status |
| --- | --- | --- |
| **Backend REST API** | Node.js, Express.js, JWT (`jsonwebtoken`), `bcrypt`, `pg`, `cors`, `dotenv` | Selesai (Minggu 1) |
| **Basis Data** | PostgreSQL (Cloud / Lokal) dengan relasi Foreign Key & `ON DELETE CASCADE` | Selesai (Minggu 1) |
| **Aplikasi Android** | Kotlin, Jetpack Compose, Navigation Compose, MVVM, Retrofit | Menunggu giliran (Belum dikerjakan) |
| **Penyimpanan Foto Jurnal** | Penyimpanan internal Android (`filesDir/jurnal/`) | Menunggu giliran (Belum dikerjakan) |

---

## Struktur Direktori (Backend)

```text
0217_PlantCare/
├── .gitignore
├── README.md
└── backend/
    ├── .env.example
    ├── package.json
    ├── package-lock.json
    ├── server.js
    ├── scripts/
    │   └── verify-backend.js
    └── src/
        ├── db.js
        ├── schema.sql
        ├── seed.js
        ├── controllers/
        │   ├── authController.js
        │   ├── jadwalController.js
        │   ├── jenisPerawatanController.js
        │   ├── jurnalController.js
        │   ├── kategoriController.js
        │   └── tanamanController.js
        ├── middleware/
        │   └── auth.js
        ├── routes/
        │   ├── authRoutes.js
        │   ├── jadwalRoutes.js
        │   ├── jenisPerawatanRoutes.js
        │   ├── jurnalRoutes.js
        │   ├── kategoriRoutes.js
        │   └── tanamanRoutes.js
        └── utils/
            └── helpers.js
```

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
DATABASE_URL=postgresql://postgres:password_anda@localhost:5432/plantcare
JWT_SECRET=ganti_dengan_kunci_rahasia_access_token
JWT_REFRESH_SECRET=ganti_dengan_kunci_rahasia_refresh_token
```

### 4. Inisialisasi Skema, Seeding, dan Menjalankan Server
```bash
# Menjalankan seeding mandiri (opsional, juga otomatis berjalan saat server start)
npm run seed

# Menjalankan server produksi / standar
npm start

# Menjalankan server mode pengembangan (auto-reload)
npm run dev

# Menjalankan verifikasi struktur skema, route, dan utilitas backend
npm run verify
```

Akun admin awal yang dibuat oleh proses seeding (`AUTH-08`):
- **Email:** `admin@plantcare.com`
- **Role:** `admin`

Data master awal yang diisi otomatis oleh proses seeding (`JNS-06`):
- Jenis Perawatan: `Menyiram`, `Memupuk`, `Memangkas`, `Mengganti Media Tanam`.
- Kategori Awal: `Tanaman Hias Daun`, `Tanaman Hias Bunga`.
