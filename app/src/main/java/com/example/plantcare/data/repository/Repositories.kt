package com.example.plantcare.data.repository

import android.content.Context
import com.example.plantcare.data.model.*
import com.example.plantcare.data.network.ApiService
import com.example.plantcare.data.network.RetrofitClient
import com.example.plantcare.data.network.TokenManager

class PlantCareRepository(context: Context) {
    private val api: ApiService = RetrofitClient.getApiService(context)
    val tokenManager: TokenManager = TokenManager(context)

    // Auth
    suspend fun register(nama: String, email: String, pass: String) =
        api.register(mapOf("nama" to nama, "email" to email, "password" to pass))

    suspend fun login(email: String, pass: String) =
        api.login(mapOf("email" to email, "password" to pass))

    suspend fun logout(refreshToken: String) =
        api.logout(mapOf("refreshToken" to refreshToken))

    // Kategori
    suspend fun getKategori(search: String? = null) = api.getKategori(search)
    suspend fun createKategori(nama: String, deskripsi: String, kebutuhanCahaya: String) =
        api.createKategori(mapOf("nama" to nama, "deskripsi" to deskripsi, "kebutuhan_cahaya" to kebutuhanCahaya))
    suspend fun updateKategori(id: Int, nama: String, deskripsi: String, kebutuhanCahaya: String) =
        api.updateKategori(id, mapOf("nama" to nama, "deskripsi" to deskripsi, "kebutuhan_cahaya" to kebutuhanCahaya))
    suspend fun deleteKategori(id: Int) = api.deleteKategori(id)

    // Jenis Perawatan
    suspend fun getJenisPerawatan(search: String? = null) = api.getJenisPerawatan(search)
    suspend fun createJenisPerawatan(nama: String, satuan: String, deskripsi: String) =
        api.createJenisPerawatan(mapOf("nama" to nama, "satuan" to satuan, "deskripsi" to deskripsi))
    suspend fun updateJenisPerawatan(id: Int, nama: String, satuan: String, deskripsi: String) =
        api.updateJenisPerawatan(id, mapOf("nama" to nama, "satuan" to satuan, "deskripsi" to deskripsi))
    suspend fun deleteJenisPerawatan(id: Int) = api.deleteJenisPerawatan(id)

    // Tanaman
    suspend fun getTanaman(search: String? = null, kategoriId: Int? = null) = api.getTanaman(search, kategoriId)
    suspend fun getTanamanById(id: Int) = api.getTanamanById(id)
    suspend fun createTanaman(body: Map<String, Any?>) = api.createTanaman(body)
    suspend fun updateTanaman(id: Int, body: Map<String, Any?>) = api.updateTanaman(id, body)
    suspend fun deleteTanaman(id: Int) = api.deleteTanaman(id)

    // Jadwal
    suspend fun getJadwal(search: String? = null, status: String? = null) = api.getJadwal(search, status)
    suspend fun createJadwal(body: Map<String, Any?>) = api.createJadwal(body)
    suspend fun updateJadwal(id: Int, body: Map<String, Any?>) = api.updateJadwal(id, body)
    suspend fun deleteJadwal(id: Int) = api.deleteJadwal(id)
    suspend fun tandaiSelesaiJadwal(id: Int) = api.tandaiSelesaiJadwal(id)

    // Jurnal
    suspend fun getJurnal(tanamanId: Int? = null, search: String? = null, kondisi: String? = null) =
        api.getJurnal(tanamanId, search, kondisi)
    suspend fun createJurnal(body: Map<String, Any?>) = api.createJurnal(body)
    suspend fun updateJurnal(id: Int, body: Map<String, Any?>) = api.updateJurnal(id, body)
    suspend fun deleteJurnal(id: Int) = api.deleteJurnal(id)
}
