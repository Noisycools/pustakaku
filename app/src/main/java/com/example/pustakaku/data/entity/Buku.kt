package com.example.pustakaku.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "Buku",
    foreignKeys = [
        ForeignKey(
            entity = Kategori::class,
            parentColumns = ["id_kategori"],
            childColumns = ["id_kategori"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["id_kategori"])]
)
data class Buku(
    @PrimaryKey(autoGenerate = true)
    val id_buku: Int = 0,
    val judul: String,
    val penulis: String,
    val tahun_terbit: Int,
    val status_baca: String, // "Wishlist", "Membaca", "Selesai"
    val id_kategori: Int
)
