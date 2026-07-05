package com.example.pustakaku.ui.adapter

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.pustakaku.R
import com.example.pustakaku.data.entity.Buku
import com.example.pustakaku.databinding.ItemBukuBinding

class BukuAdapter(private val onItemClick: (Buku) -> Unit) :
    ListAdapter<Buku, BukuAdapter.BukuViewHolder>(BukuDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BukuViewHolder {
        val binding = ItemBukuBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BukuViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BukuViewHolder, position: Int) {
        val buku = getItem(position)
        holder.bind(buku)
    }

    inner class BukuViewHolder(private val binding: ItemBukuBinding) :
        RecyclerView.ViewHolder(binding.root) {

        private val bookIcons = arrayOf(
            android.R.drawable.ic_menu_agenda,
            android.R.drawable.ic_menu_gallery,
            android.R.drawable.ic_menu_slideshow,
            android.R.drawable.ic_menu_today,
            android.R.drawable.ic_menu_myplaces,
            android.R.drawable.ic_menu_sort_by_size,
            android.R.drawable.ic_menu_view
        )

        private val iconBackgrounds = arrayOf(
            "#E8EAF6", // Indigo 50
            "#E1F5FE", // Light Blue 50
            "#E0F2F1", // Teal 50
            "#F1F8E9", // Light Green 50
            "#FFF3E0", // Orange 50
            "#F3E5F5", // Purple 50
            "#EFEBE9"  // Brown 50
        )

        fun bind(buku: Buku) {
            binding.apply {
                tvTitle.text = buku.judul
                tvAuthor.text = buku.penulis
                chipStatus.text = buku.status_baca
                
                val context = root.context
                
                // Consistency: Use book ID to determine icon and color
                val iconIndex = Math.abs(buku.id_buku) % bookIcons.size
                val colorIndex = Math.abs(buku.id_buku) % iconBackgrounds.size
                
                ivBookIcon.setImageResource(bookIcons[iconIndex])
                cardIcon.setCardBackgroundColor(ColorStateList.valueOf(Color.parseColor(iconBackgrounds[colorIndex])))
                
                val statusColor = when (buku.status_baca) {
                    "Selesai" -> ContextCompat.getColor(context, R.color.status_selesai)
                    "Membaca" -> ContextCompat.getColor(context, R.color.status_membaca)
                    else -> ContextCompat.getColor(context, R.color.status_wishlist)
                }
                
                chipStatus.chipBackgroundColor = ColorStateList.valueOf(statusColor)
                chipStatus.setTextColor(Color.WHITE)
                
                root.setOnClickListener {
                    onItemClick(buku)
                }
            }
        }
    }

    class BukuDiffCallback : DiffUtil.ItemCallback<Buku>() {
        override fun areItemsTheSame(oldItem: Buku, newItem: Buku): Boolean {
            return oldItem.id_buku == newItem.id_buku
        }

        override fun areContentsTheSame(oldItem: Buku, newItem: Buku): Boolean {
            return oldItem == newItem
        }
    }
}
