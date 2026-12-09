package com.example.myapplication.apiservice

import com.example.myapplication.modeldata.HewanDetailResponse
import com.example.myapplication.modeldata.HewanListResponse
import com.example.myapplication.modeldata.HewanMessageResponse
import com.example.myapplication.modeldata.HewanRequest
import com.example.myapplication.modeldata.LoginRequest
import com.example.myapplication.modeldata.LoginResponse
import com.example.myapplication.modeldata.RegisterRequest
import com.example.myapplication.modeldata.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ServiceApiTernak {

    // AUTH
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    // HEWAN (CRUDS)
    @GET("hewan")
    suspend fun getHewan(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): Response<HewanListResponse>

    @GET("hewan/{id}")
    suspend fun getSatuHewan(@Path("id") id: Int): Response<HewanDetailResponse>

    @POST("hewan")
    suspend fun tambahHewan(@Body request: HewanRequest): Response<HewanDetailResponse>

    @PUT("hewan/{id}")
    suspend fun editHewan(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): Response<HewanDetailResponse>

    @DELETE("hewan/{id}")
    suspend fun hapusHewan(@Path("id") id: Int): Response<HewanMessageResponse>
}