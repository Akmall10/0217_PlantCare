package com.example.plantcare.data.model

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: T?
)

data class User(
    @SerializedName("id") val id: Int,
    @SerializedName("nama") val nama: String,
    @SerializedName("email") val email: String,
    @SerializedName("role") val role: String, // "admin" or "user"
    @SerializedName("created_at") val createdAt: String?
)

data class AuthData(
    @SerializedName("user") val user: User,
    @SerializedName("accessToken") val accessToken: String,
    @SerializedName("refreshToken") val refreshToken: String
)

data class Kategori(
    @SerializedName("id") val id: Int,
    @SerializedName("nama") val nama: String,
    @SerializedName("deskripsi") val deskripsi: String?,
    @SerializedName("kebutuhan_cahaya") val kebutuhanCahaya: String // "rendah" | "sedang" | "tinggi"
)

data class JenisPerawatan(
    @SerializedName("id") val id: Int,
    @SerializedName("nama") val nama: String,
    @SerializedName("satuan") val satuan: String?,
    @SerializedName("deskripsi") val deskripsi: String?
)

data class Tanaman(
    @SerializedName("id") val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("kategori_id") val kategoriId: Int,
    @SerializedName("nama") val nama: String,
    @SerializedName("nama_latin") val namaLatin: String?,
    @SerializedName("tanggal_tanam") val tanggalTanam: String,
    @SerializedName("lokasi") val lokasi: String?,
    @SerializedName("jumlah") val jumlah: Int,
    @SerializedName("catatan") val catatan: String?,
    @SerializedName("created_at") val createdAt: String?,
    @SerializedName("kategori_nama") val kategoriNama: String?,
    @SerializedName("owner_nama") val ownerNama: String?,
    @SerializedName("kebutuhan_cahaya") val kebutuhanCahaya: String?,
    @SerializedName("jadwal") val jadwal: List<JadwalPerawatan>?,
    @SerializedName("jurnal") val jurnal: List<JurnalPertumbuhan>?
)

data class JadwalPerawatan(
    @SerializedName("id") val id: Int,
    @SerializedName("tanaman_id") val tanamanId: Int,
    @SerializedName("jenis_perawatan_id") val jenisPerawatanId: Int,
    @SerializedName("interval_hari") val intervalHari: Int,
    @SerializedName("tanggal_berikutnya") val tanggalBerikutnya: String,
    @SerializedName("jam_perawatan") val jamPerawatan: String?,
    @SerializedName("status") val status: String, // "aktif" | "nonaktif"
    @SerializedName("catatan") val catatan: String?,
    @SerializedName("tanaman_nama") val tanamanNama: String?,
    @SerializedName("jenis_perawatan_nama") val jenisPerawatanNama: String?,
    @SerializedName("satuan") val satuan: String?
)

data class JurnalPertumbuhan(
    @SerializedName("id") val id: Int,
    @SerializedName("tanaman_id") val tanamanId: Int,
    @SerializedName("tanggal") val tanggal: String,
    @SerializedName("tinggi_cm") val tinggiCm: Float?,
    @SerializedName("jumlah_daun") val jumlahDaun: Int?,
    @SerializedName("kondisi") val kondisi: String, // "sehat" | "perlu perhatian" | "sakit"
    @SerializedName("catatan") val catatan: String?,
    @SerializedName("foto_path") val fotoPath: String?,
    @SerializedName("created_at") val createdAt: String?,
    @SerializedName("tanaman_nama") val tanamanNama: String?
)
