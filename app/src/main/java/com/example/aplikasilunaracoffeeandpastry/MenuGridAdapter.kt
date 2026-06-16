package com.example.aplikasilunaracoffeeandpastry

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView

class MenuGridAdapter(
    private var listMenu: List<MenuModel>,
    private val onItemClick: (MenuModel) -> Unit
) : RecyclerView.Adapter<MenuGridAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val img: ImageView = view.findViewById(R.id.iv_menu_img)
        val nama: TextView = view.findViewById(R.id.tv_menu_name)
        val harga: TextView = view.findViewById(R.id.tv_menu_price)

        // Komponen Keranjang
        val btnAdd: ImageView = view.findViewById(R.id.btn_add_item)
        val badgeQtyCard: CardView = view.findViewById(R.id.cv_badge_qty)
        val badgeQtyText: TextView = view.findViewById(R.id.tv_badge_qty)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_menu_grid, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = listMenu[position]

        // 1. Set Data
        holder.img.setImageResource(item.image)
        holder.nama.setText(item.nama)
        holder.harga.setText(item.harga)

        // 2. Cek Badge Keranjang (Tetap tampilkan kalau user sudah beli sebelumnya)
        val qty = KeranjangManager.getTotalQtyPerMenu(item.nama)
        if (qty > 0) {
            holder.badgeQtyCard.visibility = View.VISIBLE
            holder.badgeQtyText.text = "${qty}X"
        } else {
            holder.badgeQtyCard.visibility = View.GONE
        }

        // Listener Klik ITEM (Buka Detail)
        holder.itemView.setOnClickListener {
            onItemClick(item)
        }

        // Listener Tombol PLUS (Buka Detail Juga)
        // agar TIDAK langsung add to cart, tapi buka detail dulu
        // biar user bisa pilih Size, Gula, Es, dll.
        holder.btnAdd.setOnClickListener {
            onItemClick(item)
        }
    }

    override fun getItemCount() = listMenu.size

    fun updateData(newList: List<MenuModel>) {
        listMenu = newList
        notifyDataSetChanged()
    }
}