package com.example.pustakaku.data.dao

import androidx.room.*
import com.example.pustakaku.data.entity.Buku
import com.example.pustakaku.data.entity.Kategori
import kotlinx.coroutines.flow.Flow

@Dao
interface PustakaDao {
    // Kategori CRUD
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKategori(kategori: Kategori)

    @Query("SELECT * FROM Kategori")
    fun getAllKategori(): Flow<List<Kategori>>

    // Buku CRUD
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBuku(buku: Buku)

    @Update
    suspend fun updateBuku(buku: Buku)

    @Delete
    suspend fun deleteBuku(buku: Buku)

    @Query("SELECT * FROM Buku WHERE id_buku = :id")
    suspend fun getBukuById(id: Int): Buku?

    @Query("SELECT * FROM Buku")
    fun getAllBuku(): Flow<List<Buku>>

    @Query("SELECT * FROM Buku WHERE judul LIKE '%' || :query || '%'")
    fun searchBuku(query: String): Flow<List<Buku>>

    @Query("SELECT * FROM Buku WHERE status_baca = :status")
    fun filterBuku(status: String): Flow<List<Buku>>
}
