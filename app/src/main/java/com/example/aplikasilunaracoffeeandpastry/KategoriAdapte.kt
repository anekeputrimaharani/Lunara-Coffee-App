package com.example.aplikasilunaracoffeeandpastry

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class KategoriAdapter(
    private val listKategori: List<KategoriModel>,
    private val onClick: (KategoriModel) -> Unit
) : RecyclerView.Adapter<KategoriAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val container: View = view.findViewById(R.id.item_container)
        val bar: View = view.findViewById(R.id.view_indicator_bar)
        val icon: ImageView = view.findViewById(R.id.iv_icon_signature)
        val text: TextView = view.findViewById(R.id.tv_nama)

        fun bind(item: KategoriModel) {
            text.text = item.nama

            // LOGIKA GANTI GAMBAR & WARNA
            if (item.isSelected) {
                icon.setImageResource(item.iconActive)
                icon.clearColorFilter()
                bar.visibility = View.VISIBLE
                text.setTextColor(Color.parseColor("#5D3B1E"))
                container.setBackgroundColor(Color.parseColor("#FFFFFF"))
            } else {
                icon.setImageResource(item.iconInactive)
                icon.clearColorFilter()
                bar.visibility = View.INVISIBLE
                text.setTextColor(Color.parseColor("#A0A0A0"))
                container.setBackgroundColor(Color.TRANSPARENT)
            }

            itemView.setOnClickListener {
                listKategori.forEach { it.isSelected = false }
                item.isSelected = true
                notifyDataSetChanged()
                onClick(item)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_kategori, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(listKategori[position])
    }

    override fun getItemCount() = listKategori.size

    //untuk search

    // Fungsi untuk mengubah kategori terpilih berdasarkan ID
    fun pilihKategoriById(id: String) {
        listKategori.forEach { it.isSelected = (it.id == id) }
        notifyDataSetChanged() // Refresh tampilan agar warna/ikon berubah
    }

    // Fungsi untuk mencari posisi index kategori berdasarkan ID
    fun getPositionById(id: String): Int {
        return listKategori.indexOfFirst { it.id == id } //  untuk auto-scroll
    }
}