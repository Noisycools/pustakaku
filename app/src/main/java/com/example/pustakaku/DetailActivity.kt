package com.example.pustakaku

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.pustakaku.data.entity.Buku
import com.example.pustakaku.databinding.ActivityDetailBinding
import com.example.pustakaku.ui.viewmodel.PustakaViewModel
import com.example.pustakaku.ui.viewmodel.PustakaViewModelFactory
import kotlinx.coroutines.launch

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    private val viewModel: PustakaViewModel by viewModels {
        PustakaViewModelFactory((application as PustakaApplication).repository)
    }

    private var bookId: Int = 0
    private var currentBuku: Buku? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        bookId = intent.getIntExtra(EXTRA_BUKU_ID, 0)

        loadBookData()
        setupListeners()
    }

    private fun loadBookData() {
        lifecycleScope.launch {
            currentBuku = viewModel.getBukuById(bookId)
            currentBuku?.let { buku ->
                binding.tvDetailTitle.text = buku.judul
                binding.tvDetailAuthor.text = "By: ${buku.penulis}"
                binding.tvDetailYear.text = buku.tahun_terbit.toString()
                binding.chipDetailStatus.text = buku.status_baca
                
                val statusColor = when (buku.status_baca) {
                    "Selesai" -> ContextCompat.getColor(this@DetailActivity, R.color.status_selesai)
                    "Membaca" -> ContextCompat.getColor(this@DetailActivity, R.color.status_membaca)
                    else -> ContextCompat.getColor(this@DetailActivity, R.color.status_wishlist)
                }
                binding.chipDetailStatus.chipBackgroundColor = ColorStateList.valueOf(statusColor)
                binding.chipDetailStatus.setTextColor(ContextCompat.getColor(this@DetailActivity, android.R.color.white))

                if (buku.status_baca == "Selesai") {
                    binding.btnMarkFinished.visibility = View.GONE
                } else {
                    binding.btnMarkFinished.visibility = View.VISIBLE
                }
                
                viewModel.allKategori.observe(this@DetailActivity) { kategoriList ->
                    val kategori = kategoriList.find { it.id_kategori == buku.id_kategori }
                    binding.tvDetailCategory.text = kategori?.nama_kategori ?: "Tanpa Kategori"
                }
            } ?: run {
                Toast.makeText(this@DetailActivity, "Buku tidak ditemukan", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun setupListeners() {
        binding.btnEdit.setOnClickListener {
            val intent = Intent(this, AddEditActivity::class.java).apply {
                putExtra(AddEditActivity.EXTRA_BUKU_ID, bookId)
            }
            startActivity(intent)
        }

        binding.btnDelete.setOnClickListener {
            showDeleteConfirmation()
        }

        binding.btnMarkFinished.setOnClickListener {
            currentBuku?.let {
                val updatedBuku = it.copy(status_baca = "Selesai")
                viewModel.updateBuku(updatedBuku)
                Toast.makeText(this, "Status diperbarui menjadi Selesai", Toast.LENGTH_SHORT).show()
                loadBookData()
            }
        }
    }

    private fun showDeleteConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Hapus Buku")
            .setMessage("Apakah Anda yakin ingin menghapus buku ini?")
            .setPositiveButton("Ya") { _, _ ->
                currentBuku?.let {
                    viewModel.deleteBuku(it)
                    Toast.makeText(this, "Buku berhasil dihapus", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .setNegativeButton("Tidak", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        loadBookData()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    companion object {
        const val EXTRA_BUKU_ID = "extra_buku_id"
    }
}
