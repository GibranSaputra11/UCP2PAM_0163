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

    var isSudahTerjual by mutableStateOf(false)
        private set

    private val idHewan: Int = checkNotNull(savedStateHandle[DestinasiEdit.itemIdArg])

    init {
        viewModelScope.launch {
            try {
                val response = repositoryTernak.getSatuHewan(idHewan)
                val hewan = response.body()?.data
                if (response.isSuccessful && hewan != null) {
                    uiStateHewan = hewan.toUiStateHewan(true)
                    isSudahTerjual = hewan.status.equals("terjual", ignoreCase = true)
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
        errorMessage = cekPesanError(detailHewan)
        uiStateHewan = UIStateHewan(
            detailHewan = detailHewan,
            isEntryValid = validasiInput(detailHewan)
        )
    }

    private fun cekPesanError(uiState: DetailHewan): String? {
        val regexNama = Regex("^[a-zA-Z0-9 ]+$")
        val regexJenis = Regex("^[a-zA-Z ]+$")
        val regexTanggal = Regex("^\\d{4}-\\d{2}-\\d{2}$")

        return with(uiState) {
            when {
                nama.isNotBlank() && !regexNama.matches(nama.trim()) ->
                    "Nama hewan hanya boleh berisi huruf, angka, dan spasi"
                jenis.isNotBlank() && !regexJenis.matches(jenis.trim()) ->
                    "Jenis hewan hanya boleh berisi huruf dan spasi"
                harga.isNotBlank() && harga.length > 10 ->
                    "Harga maksimal 10 digit"
                harga.isNotBlank() && harga.toIntOrNull() == null ->
                    "Harga maksimal Rp 2.147.483.647"
                harga.isNotBlank() && (harga.toIntOrNull() ?: 0) <= 0 ->
                    "Harga harus lebih dari 0"
                tanggalLahir.isNotBlank() && !regexTanggal.matches(tanggalLahir.trim()) ->
                    "Format tanggal lahir harus YYYY-MM-DD"
                else -> null
            }
        }
    }

    private fun validasiInput(uiState: DetailHewan = uiStateHewan.detailHewan): Boolean {
        return with(uiState) {
            nama.isNotBlank() &&
                    jenis.isNotBlank() &&
                    (harga.toIntOrNull() ?: 0) > 0 &&
                    cekPesanError(this) == null
        }
    }

    suspend fun editSatuHewan(): Boolean {
        if (isSudahTerjual && uiStateHewan.detailHewan.status.equals("tersedia", ignoreCase = true)) {
            errorMessage = "Hewan yang sudah terjual tidak dapat diubah ke tersedia"
            return false
        }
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