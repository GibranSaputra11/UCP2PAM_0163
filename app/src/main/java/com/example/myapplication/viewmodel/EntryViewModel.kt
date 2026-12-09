package com.example.myapplication.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.myapplication.modeldata.DetailHewan
import com.example.myapplication.modeldata.UIStateHewan
import com.example.myapplication.modeldata.toHewanRequest
import com.example.myapplication.repositori.RepositoryTernak
import java.io.IOException

class EntryViewModel(private val repositoryTernak: RepositoryTernak) : ViewModel() {

    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    private fun validasiInput(uiState: DetailHewan = uiStateHewan.detailHewan): Boolean {
        return with(uiState) {
            nama.isNotBlank() &&
                    jenis.isNotBlank() &&
                    (harga.toIntOrNull() ?: 0) > 0
        }
    }

    fun updateUiState(detailHewan: DetailHewan) {
        errorMessage = null
        uiStateHewan = UIStateHewan(
            detailHewan = detailHewan,
            isEntryValid = validasiInput(detailHewan)
        )
    }

    suspend fun addHewan(): Boolean {
        if (!validasiInput()) {
            errorMessage = "Nama, jenis, dan harga (> 0) wajib diisi"
            return false
        }
        return try {
            val response = repositoryTernak.tambahHewan(
                uiStateHewan.detailHewan.toHewanRequest()
            )
            if (response.isSuccessful) {
                errorMessage = null
                true
            } else {
                errorMessage = "Gagal menyimpan data (${response.code()})"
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