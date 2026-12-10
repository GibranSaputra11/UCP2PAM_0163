package com.example.myapplication.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.modeldata.LoginRequest
import com.example.myapplication.modeldata.RegisterRequest
import com.example.myapplication.repositori.RepositoryTernak
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface StatusUiAuth {
    object Idle : StatusUiAuth
    object Loading : StatusUiAuth
    data class Success(val message: String) : StatusUiAuth
    data class Error(val message: String) : StatusUiAuth
}

class AuthViewModel(private val repositoryTernak: RepositoryTernak) : ViewModel() {

    var statusUiAuth: StatusUiAuth by mutableStateOf(StatusUiAuth.Idle)
        private set

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            statusUiAuth = StatusUiAuth.Error("Email dan password wajib diisi")
            return
        }

        viewModelScope.launch {
            statusUiAuth = StatusUiAuth.Loading
            statusUiAuth = try {
                val response = repositoryTernak.login(
                    LoginRequest(email = email.trim(), password = password)
                )
                if (response.isSuccessful) {
                    val body = response.body()
                    val token = body?.token.orEmpty()
                    if (token.isNotBlank()) {
                        repositoryTernak.saveToken(token)
                        StatusUiAuth.Success(body?.message ?: "Login berhasil")
                    } else {
                        StatusUiAuth.Error("Token tidak ditemukan dari server")
                    }
                } else {
                    StatusUiAuth.Error("Login gagal: email atau password salah (${response.code()})")
                }
            } catch (e: IOException) {
                StatusUiAuth.Error("Gagal terhubung ke server. Pastikan backend berjalan.")
            } catch (e: Exception) {
                StatusUiAuth.Error(e.message ?: "Terjadi kesalahan saat login")
            }
        }
    }

    fun register(username: String, email: String, password: String) {
        val cleanUser = username.trim()
        val cleanEmail = email.trim()
        val regexUsername = Regex("^[a-zA-Z0-9_]+$")

        when {
            cleanUser.length < 3 -> {
                statusUiAuth = StatusUiAuth.Error("Username minimal 3 karakter")
                return
            }
            !regexUsername.matches(cleanUser) -> {
                statusUiAuth = StatusUiAuth.Error("Username hanya boleh huruf, angka, dan underscore (_)")
                return
            }
            !cleanEmail.contains("@") -> {
                statusUiAuth = StatusUiAuth.Error("Format email tidak valid")
                return
            }
            password.length < 8 -> {
                statusUiAuth = StatusUiAuth.Error("Password minimal 8 karakter")
                return
            }
        }

        viewModelScope.launch {
            statusUiAuth = StatusUiAuth.Loading
            statusUiAuth = try {
                val response = repositoryTernak.register(
                    RegisterRequest(
                        username = cleanUser,
                        email = cleanEmail,
                        password = password
                    )
                )
                if (response.isSuccessful) {
                    StatusUiAuth.Success(response.body()?.message ?: "Registrasi berhasil, silakan login")
                } else {
                    StatusUiAuth.Error("Registrasi gagal: email/username mungkin sudah dipakai (${response.code()})")
                }
            } catch (e: IOException) {
                StatusUiAuth.Error("Gagal terhubung ke server. Pastikan backend berjalan.")
            } catch (e: Exception) {
                StatusUiAuth.Error(e.message ?: "Terjadi kesalahan saat registrasi")
            }
        }
    }

    fun resetStatus() {
        statusUiAuth = StatusUiAuth.Idle
    }
}