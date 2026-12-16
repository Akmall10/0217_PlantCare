package com.example.plantcare.data.network

import com.example.plantcare.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @POST("api/auth/register")
    suspend fun register(@Body body: Map<String, String>): Response<ApiResponse<AuthData>>

    @POST("api/auth/login")
    suspend fun login(@Body body: Map<String, String>): Response<ApiResponse<AuthData>>

    @POST("api/auth/refresh")
    suspend fun refreshToken(@Body body: Map<String, String>): Response<ApiResponse<Map<String, String>>>

    @POST("api/auth/logout")
    suspend fun logout(@Body body: Map<String, String>): Response<ApiResponse<Unit>>

    // Kategori
    @GET("api/kategori")
    suspend fun getKategori(@Query("search") search: String? = null): Response<ApiResponse<List<Kategori>>>

    @POST("api/kategori")
    suspend fun createKategori(@Body body: Map<String, String>): Response<ApiResponse<Kategori>>

    @PUT("api/kategori/{id}")
    suspend fun updateKategori(@Path("id") id: Int, @Body body: Map<String, String>): Response<ApiResponse<Kategori>>

    @DELETE("api/kategori/{id}")
    suspend fun deleteKategori(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // Jenis Perawatan
    @GET("api/jenis-perawatan")
    suspend fun getJenisPerawatan(@Query("search") search: String? = null): Response<ApiResponse<List<JenisPerawatan>>>

    @POST("api/jenis-perawatan")
    suspend fun createJenisPerawatan(@Body body: Map<String, String>): Response<ApiResponse<JenisPerawatan>>

    @PUT("api/jenis-perawatan/{id}")
    suspend fun updateJenisPerawatan(@Path("id") id: Int, @Body body: Map<String, String>): Response<ApiResponse<JenisPerawatan>>

    @DELETE("api/jenis-perawatan/{id}")
    suspend fun deleteJenisPerawatan(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // Tanaman
    @GET("api/tanaman")
    suspend fun getTanaman(
        @Query("search") search: String? = null,
        @Query("kategori_id") kategoriId: Int? = null
    ): Response<ApiResponse<List<Tanaman>>>

    @GET("api/tanaman/{id}")
    suspend fun getTanamanById(@Path("id") id: Int): Response<ApiResponse<Tanaman>>

    @POST("api/tanaman")
    suspend fun createTanaman(@Body body: Map<String, @JvmSuppressWildcards Any?>): Response<ApiResponse<Tanaman>>

    @PUT("api/tanaman/{id}")
    suspend fun updateTanaman(@Path("id") id: Int, @Body body: Map<String, @JvmSuppressWildcards Any?>): Response<ApiResponse<Tanaman>>

    @DELETE("api/tanaman/{id}")
    suspend fun deleteTanaman(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // Jadwal Perawatan
    @GET("api/jadwal")
    suspend fun getJadwal(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<JadwalPerawatan>>>

    @POST("api/jadwal")
    suspend fun createJadwal(@Body body: Map<String, @JvmSuppressWildcards Any?>): Response<ApiResponse<JadwalPerawatan>>

    @PUT("api/jadwal/{id}")
    suspend fun updateJadwal(@Path("id") id: Int, @Body body: Map<String, @JvmSuppressWildcards Any?>): Response<ApiResponse<JadwalPerawatan>>

    @DELETE("api/jadwal/{id}")
    suspend fun deleteJadwal(@Path("id") id: Int): Response<ApiResponse<Unit>>

    @PATCH("api/jadwal/{id}/selesai")
    suspend fun tandaiSelesaiJadwal(@Path("id") id: Int): Response<ApiResponse<JadwalPerawatan>>

    // Jurnal Pertumbuhan
    @GET("api/jurnal")
    suspend fun getJurnal(
        @Query("tanaman_id") tanamanId: Int? = null,
        @Query("search") search: String? = null,
        @Query("kondisi") kondisi: String? = null
    ): Response<ApiResponse<List<JurnalPertumbuhan>>>

    @POST("api/jurnal")
    suspend fun createJurnal(@Body body: Map<String, @JvmSuppressWildcards Any?>): Response<ApiResponse<JurnalPertumbuhan>>

    @PUT("api/jurnal/{id}")
    suspend fun updateJurnal(@Path("id") id: Int, @Body body: Map<String, @JvmSuppressWildcards Any?>): Response<ApiResponse<JurnalPertumbuhan>>

    @DELETE("api/jurnal/{id}")
    suspend fun deleteJurnal(@Path("id") id: Int): Response<ApiResponse<Unit>>
}