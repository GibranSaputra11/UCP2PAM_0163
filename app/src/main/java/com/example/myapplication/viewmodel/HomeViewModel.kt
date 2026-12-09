package com.example.myapplication.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.modeldata.DataHewan
import com.example.myapplication.repositori.RepositoryTernak
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface StatusUiHewan {
    data class Success(val hewan: List<DataHewan> = emptyList()) : StatusUiHewan
    data class Error(val message: String, val isUnauthorized: Boolean = false) : StatusUiHewan
    object Loading : StatusUiHewan
}

class HomeViewModel(private val repositoryTernak: RepositoryTernak) : ViewModel() {

    var statusUiHewan: StatusUiHewan by mutableStateOf(StatusUiHewan.Loading)
        private set

    var searchQuery: String by mutableStateOf("")
        private set

    init {
        loadHewan()
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
        loadHewan(query)
    }

    fun loadHewan(search: String = searchQuery) {
        viewModelScope.launch {
            statusUiHewan = StatusUiHewan.Loading
            statusUiHewan = try {
                val response = repositoryTernak.getHewan(
                    search = search.trim().ifBlank { null }
                )
                when {
                    response.isSuccessful -> {
                        val list = response.body()?.data ?: emptyList()
                        StatusUiHewan.Success(list)
                    }
                    response.code() == 401 || response.code() == 403 -> {
                        repositoryTernak.logout()
                        StatusUiHewan.Error(
                            message = "Sesi berakhir, silakan login ulang",
                            isUnauthorized = true
                        )
                    }
                    else -> {
                        StatusUiHewan.Error("Gagal mengambil data (${response.code()})")
                    }
                }
            } catch (e: IOException) {
                StatusUiHewan.Error("Tidak dapat terhubung ke server")
            } catch (e: Exception) {
                StatusUiHewan.Error(e.message ?: "Terjadi kesalahan")
            }
        }
    }

    fun logout() {
        repositoryTernak.logout()
    }
}