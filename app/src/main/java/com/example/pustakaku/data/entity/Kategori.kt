package com.example.pustakaku.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "Kategori")
data class Kategori(
    @PrimaryKey(autoGenerate = true)
    val id_kategori: Int = 0,
    val nama_kategori: String
)
