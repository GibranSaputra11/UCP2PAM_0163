package com.example.myapplication.repositori

import com.example.myapplication.apiservice.ServiceApiTernak
import com.example.myapplication.modeldata.HewanDetailResponse
import com.example.myapplication.modeldata.HewanListResponse
import com.example.myapplication.modeldata.HewanMessageResponse
import com.example.myapplication.modeldata.HewanRequest
import com.example.myapplication.modeldata.LoginRequest
import com.example.myapplication.modeldata.LoginResponse
import com.example.myapplication.modeldata.RegisterRequest
import com.example.myapplication.modeldata.RegisterResponse
import retrofit2.Response

interface RepositoryTernak {
    // Auth & Token
    suspend fun register(request: RegisterRequest): Response<RegisterResponse>
    suspend fun login(request: LoginRequest): Response<LoginResponse>
    fun saveToken(token: String)
    fun logout()
    fun isLoggedIn(): Boolean

    // CRUDS Hewan
    suspend fun getHewan(search: String? = null, status: String? = null): Response<HewanListResponse>
    suspend fun getSatuHewan(id: Int): Response<HewanDetailResponse>
    suspend fun tambahHewan(request: HewanRequest): Response<HewanDetailResponse>
    suspend fun editHewan(id: Int, request: HewanRequest): Response<HewanDetailResponse>
    suspend fun hapusHewan(id: Int): Response<HewanMessageResponse>
}

class JaringanRepositoryTernak(
    private val serviceApiTernak: ServiceApiTernak,
    private val tokenManager: TokenManager
) : RepositoryTernak {

    override suspend fun register(request: RegisterRequest): Response<RegisterResponse> =
        serviceApiTernak.register(request)

    override suspend fun login(request: LoginRequest): Response<LoginResponse> =
        serviceApiTernak.login(request)

    override fun saveToken(token: String) = tokenManager.saveToken(token)

    override fun logout() = tokenManager.clearToken()

    override fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()

    override suspend fun getHewan(search: String?, status: String?): Response<HewanListResponse> =
        serviceApiTernak.getHewan(search = search, status = status)

    override suspend fun getSatuHewan(id: Int): Response<HewanDetailResponse> =
        serviceApiTernak.getSatuHewan(id)

    override suspend fun tambahHewan(request: HewanRequest): Response<HewanDetailResponse> =
        serviceApiTernak.tambahHewan(request)

    override suspend fun editHewan(id: Int, request: HewanRequest): Response<HewanDetailResponse> =
        serviceApiTernak.editHewan(id, request)

    override suspend fun hapusHewan(id: Int): Response<HewanMessageResponse> =
        serviceApiTernak.hapusHewan(id)
}