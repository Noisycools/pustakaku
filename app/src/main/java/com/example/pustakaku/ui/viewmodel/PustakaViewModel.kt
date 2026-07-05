package com.example.pustakaku.ui.viewmodel

import androidx.lifecycle.*
import com.example.pustakaku.data.entity.Buku
import com.example.pustakaku.data.entity.Kategori
import com.example.pustakaku.data.repository.PustakaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class PustakaViewModel(private val repository: PustakaRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _filterStatus = MutableStateFlow("Semua")

    val allKategori: LiveData<List<Kategori>> = repository.allKategori.asLiveData()

    val filteredBuku: LiveData<List<Buku>> = combine(
        repository.allBuku,
        _searchQuery,
        _filterStatus
    ) { list, query, status ->
        var filteredList = list
        
        if (query.isNotEmpty()) {
            filteredList = filteredList.filter { 
                it.judul.contains(query, ignoreCase = true) 
            }
        }
        
        if (status != "Semua") {
            filteredList = filteredList.filter { 
                it.status_baca == status 
            }
        }
        
        filteredList
    }.asLiveData()

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilterStatus(status: String) {
        _filterStatus.value = status
    }

    fun insertBuku(buku: Buku) = viewModelScope.launch {
        repository.insertBuku(buku)
    }

    fun updateBuku(buku: Buku) = viewModelScope.launch {
        repository.updateBuku(buku)
    }

    fun deleteBuku(buku: Buku) = viewModelScope.launch {
        repository.deleteBuku(buku)
    }

    suspend fun getBukuById(id: Int): Buku? {
        return repository.getBukuById(id)
    }
}

class PustakaViewModelFactory(private val repository: PustakaRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PustakaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PustakaViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
