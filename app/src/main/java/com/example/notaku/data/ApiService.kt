package com.example.notaku.data

import com.example.notaku.data.model.ApiResponse
import com.example.notaku.data.model.AuthData
import com.example.notaku.data.model.Barang
import com.example.notaku.data.model.BarangRequest
import com.example.notaku.data.model.Kategori
import com.example.notaku.data.model.LoginRequest
import com.example.notaku.data.model.Nota
import com.example.notaku.data.model.NotaCreated
import com.example.notaku.data.model.NotaListData
import com.example.notaku.data.model.NotaRequest
import com.example.notaku.data.model.Pengaturan
import com.example.notaku.data.model.RegisterRequest
import com.example.notaku.data.model.Toko
import com.example.notaku.data.model.UpdatePengaturanRequest
import com.example.notaku.data.model.UpdateTokoRequest
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Setiap tombol di aplikasi berpasangan dengan satu method HTTP.
 * Fungsi suspend dipanggil dari coroutine.
 */
interface ApiService {

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): ApiResponse<AuthData>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): ApiResponse<AuthData>

    @GET("toko")
    suspend fun getToko(@Header("Authorization") auth: String): ApiResponse<Toko>

    @PUT("toko")
    suspend fun updateToko(
        @Header("Authorization") auth: String,
        @Body body: UpdateTokoRequest
    ): ApiResponse<Any?>

    @Multipart
    @POST("toko/upload")
    suspend fun uploadTokoImage(
        @Header("Authorization") auth: String,
        @Part("type") type: RequestBody,
        @Part file: MultipartBody.Part
    ): ApiResponse<Map<String, String>>

    @GET("pengaturan")
    suspend fun getPengaturan(@Header("Authorization") auth: String): ApiResponse<Pengaturan>

    @PUT("pengaturan")
    suspend fun updatePengaturan(
        @Header("Authorization") auth: String,
        @Body body: UpdatePengaturanRequest
    ): ApiResponse<Any?>

    @GET("kategori")
    suspend fun getKategori(@Header("Authorization") auth: String): ApiResponse<List<Kategori>>

    @GET("barang")
    suspend fun getBarang(
        @Header("Authorization") auth: String,
        @Query("id_kategori") idKategori: Int? = null,
        @Query("q") q: String? = null,
        @Query("stok_menipis") stokMenipis: Int? = null
    ): ApiResponse<List<Barang>>

    @POST("barang")
    suspend fun createBarang(
        @Header("Authorization") auth: String,
        @Body body: BarangRequest
    ): ApiResponse<Map<String, Int>>

    @PUT("barang/{id}")
    suspend fun updateBarang(
        @Header("Authorization") auth: String,
        @Path("id") id: Int,
        @Body body: BarangRequest
    ): ApiResponse<Any?>

    @DELETE("barang/{id}")
    suspend fun deleteBarang(
        @Header("Authorization") auth: String,
        @Path("id") id: Int
    ): ApiResponse<Any?>

    @POST("nota")
    suspend fun createNota(
        @Header("Authorization") auth: String,
        @Body body: NotaRequest
    ): ApiResponse<NotaCreated>

    @GET("nota")
    suspend fun getNotaList(
        @Header("Authorization") auth: String,
        @Query("periode") periode: String? = null,
        @Query("q") q: String? = null
    ): ApiResponse<NotaListData>

    @GET("nota/{id}")
    suspend fun getNota(
        @Header("Authorization") auth: String,
        @Path("id") id: Int
    ): ApiResponse<Nota>
}
