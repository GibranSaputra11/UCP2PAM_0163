package com.example.myapplication.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.modeldata.DataHewan
import com.example.myapplication.repositori.RepositoryTernak
import com.example.myapplication.uicontroller.route.DestinasiDetail
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface StatusUIDetail {
    data class Success(val satuHewan: DataHewan) : StatusUIDetail
    data class Error(val message: String) : StatusUIDetail
    object Loading : StatusUIDetail
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryTernak: RepositoryTernak
) : ViewModel() {

    private val idHewan: Int = checkNotNull(savedStateHandle[DestinasiDetail.itemIdArg])

    var statusUIDetail: StatusUIDetail by mutableStateOf(StatusUIDetail.Loading)
        private set

    init {
        getSatuHewan()
    }

    fun getSatuHewan() {
        viewModelScope.launch {
            statusUIDetail = StatusUIDetail.Loading
            statusUIDetail = try {
                val response = repositoryTernak.getSatuHewan(idHewan)
                val hewan = response.body()?.data
                if (response.isSuccessful && hewan != null) {
                    StatusUIDetail.Success(satuHewan = hewan)
                } else {
                    StatusUIDetail.Error("Data hewan tidak ditemukan (${response.code()})")
                }
            } catch (e: IOException) {
                StatusUIDetail.Error("Gagal terhubung ke server")
            } catch (e: Exception) {
                StatusUIDetail.Error(e.message ?: "Terjadi kesalahan")
            }
        }
    }

    suspend fun hapusSatuHewan(): Boolean {
        return try {
            val response = repositoryTernak.hapusHewan(idHewan)
            response.isSuccessful
        } catch (e: Exception) {
            false
        }
    }
}