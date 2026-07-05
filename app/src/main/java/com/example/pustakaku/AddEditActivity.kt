package com.example.pustakaku

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.pustakaku.data.entity.Buku
import com.example.pustakaku.data.entity.Kategori
import com.example.pustakaku.databinding.ActivityAddEditBinding
import com.example.pustakaku.ui.viewmodel.PustakaViewModel
import com.example.pustakaku.ui.viewmodel.PustakaViewModelFactory
import kotlinx.coroutines.launch

class AddEditActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditBinding
    private val viewModel: PustakaViewModel by viewModels {
        PustakaViewModelFactory((application as PustakaApplication).repository)
    }

    private var bookId: Int = 0
    private var isEditMode = false
    private var kategoriList: List<Kategori> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        bookId = intent.getIntExtra(EXTRA_BUKU_ID, 0)
        isEditMode = bookId != 0

        binding.toolbar.title = if (isEditMode) "Edit Buku" else "Tambah Buku"
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupKategoriSpinner()
        
        if (isEditMode) {
            loadBookData()
        }

        binding.btnSave.setOnClickListener {
            saveBook()
        }
    }

    private fun setupKategoriSpinner() {
        viewModel.allKategori.observe(this) { list ->
            kategoriList = list
            val adapter = ArrayAdapter(
                this,
                android.R.layout.simple_spinner_item,
                list.map { it.nama_kategori }
            )
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerCategory.adapter = adapter
        }
    }

    private fun loadBookData() {
        lifecycleScope.launch {
            val buku = viewModel.getBukuById(bookId)
            buku?.let {
                binding.etTitle.setText(it.judul)
                binding.etAuthor.setText(it.penulis)
                binding.etYear.setText(it.tahun_terbit.toString())
                
                when (it.status_baca) {
                    "Wishlist" -> binding.chipWishlist.isChecked = true
                    "Membaca" -> binding.chipReading.isChecked = true
                    "Selesai" -> binding.chipFinished.isChecked = true
                }
                
                val categoryIndex = kategoriList.indexOfFirst { k -> k.id_kategori == it.id_kategori }
                if (categoryIndex != -1) {
                    binding.spinnerCategory.setSelection(categoryIndex)
                }
            }
        }
    }

    private fun saveBook() {
        val title = binding.etTitle.text.toString()
        val author = binding.etAuthor.text.toString()
        val yearStr = binding.etYear.text.toString()
        
        val status = when (binding.chipGroupStatus.checkedChipId) {
            R.id.chipReading -> "Membaca"
            R.id.chipFinished -> "Selesai"
            else -> "Wishlist"
        }
        
        val selectedKategoriPos = binding.spinnerCategory.selectedItemPosition
        if (selectedKategoriPos == -1 || title.isEmpty() || author.isEmpty() || yearStr.isEmpty()) {
            Toast.makeText(this, "Mohon lengkapi data", Toast.LENGTH_SHORT).show()
            return
        }

        val year = try { yearStr.toInt() } catch (e: Exception) { 0 }
        val kategoriId = kategoriList[selectedKategoriPos].id_kategori

        val buku = Buku(
            id_buku = if (isEditMode) bookId else 0,
            judul = title,
            penulis = author,
            tahun_terbit = year,
            status_baca = status,
            id_kategori = kategoriId
        )

        if (isEditMode) {
            viewModel.updateBuku(buku)
        } else {
            viewModel.insertBuku(buku)
        }

        finish()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        const val EXTRA_BUKU_ID = "extra_buku_id"
    }
}
