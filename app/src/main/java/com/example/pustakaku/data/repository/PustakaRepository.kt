package com.example.pustakaku.data.repository

import com.example.pustakaku.data.dao.PustakaDao
import com.example.pustakaku.data.entity.Buku
import com.example.pustakaku.data.entity.Kategori
import kotlinx.coroutines.flow.Flow

class PustakaRepository(private val pustakaDao: PustakaDao) {

    val allBuku: Flow<List<Buku>> = pustakaDao.getAllBuku()
    val allKategori: Flow<List<Kategori>> = pustakaDao.getAllKategori()

    suspend fun insertBuku(buku: Buku) {
        pustakaDao.insertBuku(buku)
    }

    suspend fun updateBuku(buku: Buku) {
        pustakaDao.updateBuku(buku)
    }

    suspend fun deleteBuku(buku: Buku) {
        pustakaDao.deleteBuku(buku)
    }

    suspend fun getBukuById(id: Int): Buku? {
        return pustakaDao.getBukuById(id)
    }

    fun searchBuku(query: String): Flow<List<Buku>> {
        return pustakaDao.searchBuku(query)
    }

    fun filterBuku(status: String): Flow<List<Buku>> {
        return pustakaDao.filterBuku(status)
    }
}
