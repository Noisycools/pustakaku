package com.example.pustakaku.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.pustakaku.data.dao.PustakaDao
import com.example.pustakaku.data.entity.Buku
import com.example.pustakaku.data.entity.Kategori
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Kategori::class, Buku::class], version = 1, exportSchema = false)
abstract class PustakaDatabase : RoomDatabase() {

    abstract fun pustakaDao(): PustakaDao

    companion object {
        @Volatile
        private var INSTANCE: PustakaDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): PustakaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PustakaDatabase::class.java,
                    "pustaka_database"
                )
                    .addCallback(PustakaDatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class PustakaDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    val dao = database.pustakaDao()
                    // Pre-populate Kategori
                    dao.insertKategori(Kategori(nama_kategori = "Fiksi"))
                    dao.insertKategori(Kategori(nama_kategori = "Non-Fiksi"))
                    dao.insertKategori(Kategori(nama_kategori = "Pendidikan"))
                    dao.insertKategori(Kategori(nama_kategori = "Sejarah"))
                }
            }
        }
    }
}
