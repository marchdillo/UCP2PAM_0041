package com.example.ucp2ternakku.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2ternakku.model.Hewan
import com.example.ucp2ternakku.model.HewanRequest
import com.example.ucp2ternakku.repository.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class HewanViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TernakRepository(application.applicationContext)

    private val _hewanList = MutableStateFlow<List<Hewan>>(emptyList())
    val hewanList: StateFlow<List<Hewan>> = _hewanList.asStateFlow()

    private val _filteredHewanList = MutableStateFlow<List<Hewan>>(emptyList())
    val filteredHewanList: StateFlow<List<Hewan>> = _filteredHewanList.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _detailHewan = MutableStateFlow<Hewan?>(null)
    val detailHewan: StateFlow<Hewan?> = _detailHewan.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    init {
        viewModelScope.launch {
            combine(_hewanList, _searchQuery) { list, query ->
                if (query.isBlank()) {
                    list
                } else {
                    val q = query.lowercase()
                    list.filter {
                        it.nama.lowercase().contains(q) ||
                                it.jenis.lowercase().contains(q) ||
                                it.status.lowercase().contains(q)
                    }
                }
            }.collect { _filteredHewanList.value = it }
        }
    }

    fun loadHewanList() {
        _isLoading.value = true
        _errorMessage.value = null
        _successMessage.value = null
        viewModelScope.launch {
            val result = repository.getHewanList()
            result.onSuccess { list ->
                _hewanList.value = list
            }.onFailure { error ->
                _errorMessage.value = error.message
            }
            _isLoading.value = false
        }
    }

    fun loadHewanDetail(id: Int) {
        _isLoading.value = true
        _errorMessage.value = null
        _successMessage.value = null
        _detailHewan.value = null
        viewModelScope.launch {
            val result = repository.getHewanDetail(id)
            result.onSuccess { hewan ->
                _detailHewan.value = hewan
            }.onFailure { error ->
                _errorMessage.value = error.message
            }
            _isLoading.value = false
        }
    }

    fun createHewan(
        nama: String,
        jenis: String,
        tanggalLahir: String?,
        harga: String,
        status: String,
        onSuccess: () -> Unit
    ) {
        val parsedHarga = validateForm(nama, jenis, harga, status) ?: return
        _isLoading.value = true
        _errorMessage.value = null
        _successMessage.value = null
        viewModelScope.launch {
            val result = repository.createHewan(
                HewanRequest(nama, jenis, tanggalLahir, parsedHarga, status)
            )
            result.onSuccess {
                _successMessage.value = "Hewan berhasil ditambahkan"
                loadHewanList()
                onSuccess()
            }.onFailure { error ->
                _errorMessage.value = error.message
            }
            _isLoading.value = false
        }
    }

    fun updateHewan(
        id: Int,
        nama: String,
        jenis: String,
        tanggalLahir: String?,
        harga: String,
        status: String,
        onSuccess: () -> Unit
    ) {
        val parsedHarga = validateForm(nama, jenis, harga, status) ?: return
        _isLoading.value = true
        _errorMessage.value = null
        _successMessage.value = null
        viewModelScope.launch {
            val result = repository.updateHewan(
                id,
                HewanRequest(nama, jenis, tanggalLahir, parsedHarga, status)
            )
            result.onSuccess {
                _successMessage.value = "Hewan berhasil diperbarui"
                loadHewanList()
                onSuccess()
            }.onFailure { error ->
                _errorMessage.value = error.message
            }
            _isLoading.value = false
        }
    }

    fun deleteHewan(id: Int, onSuccess: () -> Unit) {
        _isLoading.value = true
        _errorMessage.value = null
        _successMessage.value = null
        viewModelScope.launch {
            val result = repository.deleteHewan(id)
            result.onSuccess { message ->
                _successMessage.value = message
                loadHewanList()
                onSuccess()
            }.onFailure { error ->
                _errorMessage.value = error.message
            }
            _isLoading.value = false
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun clearDetail() {
        _detailHewan.value = null
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }

    private fun validateForm(
        nama: String,
        jenis: String,
        harga: String,
        status: String
    ): Int? {
        if (nama.isBlank()) {
            _errorMessage.value = "Nama hewan wajib diisi"
            return null
        }
        if (jenis.isBlank()) {
            _errorMessage.value = "Jenis hewan wajib diisi"
            return null
        }
        if (status.isBlank()) {
            _errorMessage.value = "Status hewan wajib dipilih"
            return null
        }
        if (harga.isBlank()) {
            _errorMessage.value = "Harga wajib diisi"
            return null
        }
        val parsed = harga.toIntOrNull()
        if (parsed == null || parsed < 0) {
            _errorMessage.value = "Harga harus berupa angka positif"
            return null
        }
        return parsed
    }
}
