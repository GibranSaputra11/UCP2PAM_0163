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