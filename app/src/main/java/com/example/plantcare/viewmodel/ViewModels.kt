package com.example.plantcare.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.plantcare.data.model.*
import com.example.plantcare.data.network.ErrorUtils
import com.example.plantcare.data.repository.PlantCareRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    val repository = PlantCareRepository(application)

    // Auth State
    private val _isLoggedIn = MutableStateFlow(repository.tokenManager.getAccessToken() != null)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _userRole = MutableStateFlow(repository.tokenManager.getUserRole())
    val userRole: StateFlow<String> = _userRole.asStateFlow()

    private val _userName = MutableStateFlow(repository.tokenManager.getUserName() ?: "")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Lists State
    private val _kategoriList = MutableStateFlow<List<Kategori>>(emptyList())
    val kategoriList: StateFlow<List<Kategori>> = _kategoriList.asStateFlow()

    private val _jenisPerawatanList = MutableStateFlow<List<JenisPerawatan>>(emptyList())
    val jenisPerawatanList: StateFlow<List<JenisPerawatan>> = _jenisPerawatanList.asStateFlow()

    private val _tanamanList = MutableStateFlow<List<Tanaman>>(emptyList())
    val tanamanList: StateFlow<List<Tanaman>> = _tanamanList.asStateFlow()

    private val _selectedTanaman = MutableStateFlow<Tanaman?>(null)
    val selectedTanaman: StateFlow<Tanaman?> = _selectedTanaman.asStateFlow()

    private val _jadwalList = MutableStateFlow<List<JadwalPerawatan>>(emptyList())
    val jadwalList: StateFlow<List<JadwalPerawatan>> = _jadwalList.asStateFlow()

    private val _jurnalList = MutableStateFlow<List<JurnalPertumbuhan>>(emptyList())
    val jurnalList: StateFlow<List<JurnalPertumbuhan>> = _jurnalList.asStateFlow()

    fun clearError() {
        _errorMessage.value = null
    }

    fun clearSuccessMessage() {
        _successMessage.value = null
    }

    // Auth Actions
    fun login(email: String, pass: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = repository.login(email, pass)
                if (res.isSuccessful && res.body()?.success == true) {
                    val authData = res.body()?.data
                    if (authData != null) {
                        repository.tokenManager.saveTokens(authData.accessToken, authData.refreshToken)
                        repository.tokenManager.saveUserInfo(
                            authData.user.id,
                            authData.user.nama,
                            authData.user.email,
                            authData.user.role
                        )
                        _isLoggedIn.value = true
                        _userRole.value = authData.user.role
                        _userName.value = authData.user.nama
                        _successMessage.value = "Selamat datang, ${authData.user.nama}!"
                        fetchKategori()
                        fetchJenisPerawatan()
                        onSuccess()
                    }
                } else {
                    _errorMessage.value = ErrorUtils.parseErrorMessage(res)
                }
            } catch (e: Exception) {
                _errorMessage.value = ErrorUtils.parseErrorMessage(null, e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun register(nama: String, email: String, pass: String, onSuccess: (String) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = repository.register(nama, email, pass)
                if (res.isSuccessful && res.body()?.success == true) {
                    _successMessage.value = "Registrasi berhasil, silakan masuk"
                    onSuccess(email)
                } else {
                    _errorMessage.value = ErrorUtils.parseErrorMessage(res)
                }
            } catch (e: Exception) {
                _errorMessage.value = ErrorUtils.parseErrorMessage(null, e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                val refToken = repository.tokenManager.getRefreshToken()
                if (refToken != null) {
                    repository.logout(refToken)
                }
            } catch (_: Exception) {}
            repository.tokenManager.clear()
            _isLoggedIn.value = false
            _userRole.value = "user"
            _userName.value = ""
            _kategoriList.value = emptyList()
            _jenisPerawatanList.value = emptyList()
            _tanamanList.value = emptyList()
            _jadwalList.value = emptyList()
            _jurnalList.value = emptyList()
            _selectedTanaman.value = null
            _successMessage.value = "Berhasil keluar (logout)"
            _errorMessage.value = null
        }
    }

    // Kategori Actions
    fun fetchKategori(search: String? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = repository.getKategori(search)
                Log.d("PlantCareKategori", "fetchKategori response code=${res.code()}, count=${res.body()?.data?.size}")
                if (res.isSuccessful && res.body()?.success == true) {
                    _kategoriList.value = res.body()?.data ?: emptyList()
                } else {
                    _errorMessage.value = ErrorUtils.parseErrorMessage(res)
                }
            } catch (e: Exception) {
                Log.e("PlantCareKategori", "fetchKategori exception", e)
                _errorMessage.value = ErrorUtils.parseErrorMessage(null, e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun createKategori(nama: String, deskripsi: String, kebutuhanCahaya: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = repository.createKategori(nama, deskripsi, kebutuhanCahaya)
                if (res.isSuccessful && res.body()?.success == true) {
                    _successMessage.value = "Kategori berhasil ditambahkan"
                    fetchKategori()
                    onSuccess()
                } else {
                    _errorMessage.value = ErrorUtils.parseErrorMessage(res)
                }
            } catch (e: Exception) {
                _errorMessage.value = ErrorUtils.parseErrorMessage(null, e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateKategori(id: Int, nama: String, deskripsi: String, kebutuhanCahaya: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = repository.updateKategori(id, nama, deskripsi, kebutuhanCahaya)
                if (res.isSuccessful && res.body()?.success == true) {
                    _successMessage.value = "Kategori berhasil diubah"
                    fetchKategori()
                    onSuccess()
                } else {
                    _errorMessage.value = ErrorUtils.parseErrorMessage(res)
                }
            } catch (e: Exception) {
                _errorMessage.value = ErrorUtils.parseErrorMessage(null, e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteKategori(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = repository.deleteKategori(id)
                if (res.isSuccessful && res.body()?.success == true) {
                    _successMessage.value = "Kategori berhasil dihapus"
                    fetchKategori()
                } else {
                    _errorMessage.value = ErrorUtils.parseErrorMessage(res)
                }
            } catch (e: Exception) {
                _errorMessage.value = ErrorUtils.parseErrorMessage(null, e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Jenis Perawatan Actions
    fun fetchJenisPerawatan(search: String? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = repository.getJenisPerawatan(search)
                if (res.isSuccessful && res.body()?.success == true) {
                    _jenisPerawatanList.value = res.body()?.data ?: emptyList()
                } else {
                    _errorMessage.value = ErrorUtils.parseErrorMessage(res)
                }
            } catch (e: Exception) {
                _errorMessage.value = ErrorUtils.parseErrorMessage(null, e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun createJenisPerawatan(nama: String, satuan: String, deskripsi: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = repository.createJenisPerawatan(nama, satuan, deskripsi)
                if (res.isSuccessful && res.body()?.success == true) {
                    _successMessage.value = "Jenis perawatan berhasil ditambahkan"
                    fetchJenisPerawatan()
                    onSuccess()
                } else {
                    _errorMessage.value = ErrorUtils.parseErrorMessage(res)
                }
            } catch (e: Exception) {
                _errorMessage.value = ErrorUtils.parseErrorMessage(null, e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateJenisPerawatan(id: Int, nama: String, satuan: String, deskripsi: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = repository.updateJenisPerawatan(id, nama, satuan, deskripsi)
                if (res.isSuccessful && res.body()?.success == true) {
                    _successMessage.value = "Jenis perawatan berhasil diubah"
                    fetchJenisPerawatan()
                    onSuccess()
                } else {
                    _errorMessage.value = ErrorUtils.parseErrorMessage(res)
                }
            } catch (e: Exception) {
                _errorMessage.value = ErrorUtils.parseErrorMessage(null, e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteJenisPerawatan(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = repository.deleteJenisPerawatan(id)
                if (res.isSuccessful && res.body()?.success == true) {
                    _successMessage.value = "Jenis perawatan berhasil dihapus"
                    fetchJenisPerawatan()
                } else {
                    _errorMessage.value = ErrorUtils.parseErrorMessage(res)
                }
            } catch (e: Exception) {
                _errorMessage.value = ErrorUtils.parseErrorMessage(null, e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Tanaman Actions
    fun fetchTanaman(search: String? = null, kategoriId: Int? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = repository.getTanaman(search, kategoriId)
                if (res.isSuccessful && res.body()?.success == true) {
                    _tanamanList.value = res.body()?.data ?: emptyList()
                } else {
                    _errorMessage.value = ErrorUtils.parseErrorMessage(res)
                }
            } catch (e: Exception) {
                _errorMessage.value = ErrorUtils.parseErrorMessage(null, e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun fetchTanamanById(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = repository.getTanamanById(id)
                if (res.isSuccessful && res.body()?.success == true) {
                    _selectedTanaman.value = res.body()?.data
                } else {
                    _errorMessage.value = ErrorUtils.parseErrorMessage(res)
                }
            } catch (e: Exception) {
                _errorMessage.value = ErrorUtils.parseErrorMessage(null, e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun createTanaman(body: Map<String, Any?>, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                Log.d("PlantCareSave", "createTanaman payload: $body")
                val res = repository.createTanaman(body)
                Log.d("PlantCareSave", "createTanaman res code=${res.code()}, body=${res.body()}")
                if (res.isSuccessful && res.body()?.success == true) {
                    _successMessage.value = "Tanaman berhasil ditambahkan"
                    fetchTanaman()
                    onSuccess()
                } else {
                    _errorMessage.value = ErrorUtils.parseErrorMessage(res)
                }
            } catch (e: Exception) {
                Log.e("PlantCareSave", "createTanaman exception", e)
                _errorMessage.value = ErrorUtils.parseErrorMessage(null, e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateTanaman(id: Int, body: Map<String, Any?>, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                Log.d("PlantCareSave", "updateTanaman payload: $body")
                val res = repository.updateTanaman(id, body)
                Log.d("PlantCareSave", "updateTanaman res code=${res.code()}, body=${res.body()}")
                if (res.isSuccessful && res.body()?.success == true) {
                    _successMessage.value = "Tanaman berhasil diubah"
                    fetchTanaman()
                    fetchTanamanById(id)
                    onSuccess()
                } else {
                    _errorMessage.value = ErrorUtils.parseErrorMessage(res)
                }
            } catch (e: Exception) {
                Log.e("PlantCareSave", "updateTanaman exception", e)
                _errorMessage.value = ErrorUtils.parseErrorMessage(null, e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteTanaman(id: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = repository.deleteTanaman(id)
                if (res.isSuccessful && res.body()?.success == true) {
                    _successMessage.value = "Tanaman berhasil dihapus"
                    fetchTanaman()
                    onSuccess()
                } else {
                    _errorMessage.value = ErrorUtils.parseErrorMessage(res)
                }
            } catch (e: Exception) {
                _errorMessage.value = ErrorUtils.parseErrorMessage(null, e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Jadwal Actions
    fun fetchJadwal(search: String? = null, status: String? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = repository.getJadwal(search, status)
                if (res.isSuccessful && res.body()?.success == true) {
                    _jadwalList.value = res.body()?.data ?: emptyList()
                } else {
                    _errorMessage.value = ErrorUtils.parseErrorMessage(res)
                }
            } catch (e: Exception) {
                _errorMessage.value = ErrorUtils.parseErrorMessage(null, e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun createJadwal(body: Map<String, Any?>, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = repository.createJadwal(body)
                if (res.isSuccessful && res.body()?.success == true) {
                    _successMessage.value = "Jadwal perawatan berhasil ditambahkan"
                    fetchJadwal()
                    onSuccess()
                } else {
                    _errorMessage.value = ErrorUtils.parseErrorMessage(res)
                }
            } catch (e: Exception) {
                _errorMessage.value = ErrorUtils.parseErrorMessage(null, e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateJadwal(id: Int, body: Map<String, Any?>, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = repository.updateJadwal(id, body)
                if (res.isSuccessful && res.body()?.success == true) {
                    _successMessage.value = "Jadwal perawatan berhasil diubah"
                    fetchJadwal()
                    onSuccess()
                } else {
                    _errorMessage.value = ErrorUtils.parseErrorMessage(res)
                }
            } catch (e: Exception) {
                _errorMessage.value = ErrorUtils.parseErrorMessage(null, e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteJadwal(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = repository.deleteJadwal(id)
                if (res.isSuccessful && res.body()?.success == true) {
                    _successMessage.value = "Jadwal perawatan berhasil dihapus"
                    fetchJadwal()
                } else {
                    _errorMessage.value = ErrorUtils.parseErrorMessage(res)
                }
            } catch (e: Exception) {
                _errorMessage.value = ErrorUtils.parseErrorMessage(null, e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun tandaiSelesaiJadwal(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = repository.tandaiSelesaiJadwal(id)
                if (res.isSuccessful && res.body()?.success == true) {
                    _successMessage.value = "Jadwal berhasil ditandai selesai"
                    fetchJadwal()
                } else {
                    _errorMessage.value = ErrorUtils.parseErrorMessage(res)
                }
            } catch (e: Exception) {
                _errorMessage.value = ErrorUtils.parseErrorMessage(null, e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Jurnal Actions
    fun fetchJurnal(tanamanId: Int? = null, search: String? = null, kondisi: String? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = repository.getJurnal(tanamanId, search, kondisi)
                if (res.isSuccessful && res.body()?.success == true) {
                    _jurnalList.value = res.body()?.data ?: emptyList()
                } else {
                    _errorMessage.value = ErrorUtils.parseErrorMessage(res)
                }
            } catch (e: Exception) {
                _errorMessage.value = ErrorUtils.parseErrorMessage(null, e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun createJurnal(body: Map<String, Any?>, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                Log.d("PlantCareSave", "createJurnal payload: $body")
                val res = repository.createJurnal(body)
                Log.d("PlantCareSave", "createJurnal res code=${res.code()}, body=${res.body()}")
                if (res.isSuccessful && res.body()?.success == true) {
                    _successMessage.value = "Entri jurnal berhasil ditambahkan"
                    fetchJurnal()
                    onSuccess()
                } else {
                    _errorMessage.value = ErrorUtils.parseErrorMessage(res)
                }
            } catch (e: Exception) {
                Log.e("PlantCareSave", "createJurnal exception", e)
                _errorMessage.value = ErrorUtils.parseErrorMessage(null, e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteJurnal(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val res = repository.deleteJurnal(id)
                if (res.isSuccessful && res.body()?.success == true) {
                    _successMessage.value = "Entri jurnal berhasil dihapus"
                    fetchJurnal()
                } else {
                    _errorMessage.value = ErrorUtils.parseErrorMessage(res)
                }
            } catch (e: Exception) {
                _errorMessage.value = ErrorUtils.parseErrorMessage(null, e)
            } finally {
                _isLoading.value = false
            }
        }
    }
}
