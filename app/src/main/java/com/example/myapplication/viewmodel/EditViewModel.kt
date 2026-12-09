package com.example.myapplication.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.modeldata.DetailHewan
import com.example.myapplication.modeldata.UIStateHewan
import com.example.myapplication.modeldata.toHewanRequest
import com.example.myapplication.modeldata.toUiStateHewan
import com.example.myapplication.repositori.RepositoryTernak
import com.example.myapplication.uicontroller.route.DestinasiEdit
import kotlinx.coroutines.launch
import java.io.IOException

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryTernak: RepositoryTernak
) : ViewModel() {

    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    private val idHewan: Int = checkNotNull(savedStateHandle[DestinasiEdit.itemIdArg])

    init {
        viewModelScope.launch {
            try {
                val response = repositoryTernak.getSatuHewan(idHewan)
                val hewan = response.body()?.data
                if (response.isSuccessful && hewan != null) {
                    uiStateHewan = hewan.toUiStateHewan(true)
                } else {
                    errorMessage = "Gagal memuat data hewan (${response.code()})"
                }
            } catch (e: IOException) {
                errorMessage = "Gagal terhubung ke server"
            } catch (e: Exception) {
                errorMessage = e.message ?: "Terjadi kesalahan"
            }
        }
    }

    fun updateUiState(detailHewan: DetailHewan) {
        errorMessage = null
        uiStateHewan = UIStateHewan(
            detailHewan = detailHewan,
            isEntryValid = validasiInput(detailHewan)
        )
    }

    private fun validasiInput(uiState: DetailHewan = uiStateHewan.detailHewan): Boolean {
        return with(uiState) {
            nama.isNotBlank() &&
                    jenis.isNotBlank() &&
                    (harga.toIntOrNull() ?: 0) > 0
        }
    }

    suspend fun editSatuHewan(): Boolean {
        if (!validasiInput()) {
            errorMessage = "Nama, jenis, dan harga (> 0) wajib diisi"
            return false
        }
        return try {
            val response = repositoryTernak.editHewan(
                id = idHewan,
                request = uiStateHewan.detailHewan.toHewanRequest()
            )
            if (response.isSuccessful) {
                errorMessage = null
                true
            } else {
                errorMessage = "Gagal update data (${response.code()})"
                false
            }
        } catch (e: IOException) {
            errorMessage = "Gagal terhubung ke server"
            false
        } catch (e: Exception) {
            errorMessage = e.message ?: "Terjadi kesalahan"
            false
        }
    }
}