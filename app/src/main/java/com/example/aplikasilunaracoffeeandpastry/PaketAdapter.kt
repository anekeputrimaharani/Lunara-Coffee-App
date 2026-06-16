package com.example.aplikasilunaracoffeeandpastry

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PaketAdapter(
    private val listPaket: List<PaketModel>,
    private val onItemClick: (PaketModel) -> Unit // --- [UPDATE: Tambahkan Parameter Klik] ---
) : RecyclerView.Adapter<PaketAdapter.PaketViewHolder>() {

    class PaketViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgPaket: ImageView = view.findViewById(R.id.iv_paket_image)
        val tvNama: TextView = view.findViewById(R.id.tv_paket_name)
        val tvHarga: TextView = view.findViewById(R.id.tv_paket_price)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PaketViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_paket_rekomen, parent, false)
        return PaketViewHolder(view)
    }

    override fun onBindViewHolder(holder: PaketViewHolder, position: Int) {
        val item = listPaket[position]

        // Pasang Gambar
        holder.imgPaket.setImageResource(item.image)

        // setText() karena datanya int
        holder.tvNama.setText(item.nama)
        holder.tvHarga.setText(item.harga)

        // Logika Klik Item
        holder.itemView.setOnClickListener {
            onItemClick(item)
        }
    }

    override fun getItemCount(): Int = listPaket.size
}