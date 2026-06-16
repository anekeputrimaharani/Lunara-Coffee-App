package com.example.aplikasilunaracoffeeandpastry

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class MenuAdapter(
    private val listMenu: List<MenuModel>,
    private val onItemClick: (MenuModel) -> Unit
) : RecyclerView.Adapter<MenuAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        val imgMenu: ImageView = view.findViewById(R.id.iv_menu_image)
        val tvNama: TextView = view.findViewById(R.id.tv_menu_name)
        val tvHarga: TextView = view.findViewById(R.id.tv_menu_price)

        fun bind(item: MenuModel) {
            imgMenu.setImageResource(item.image)
            tvNama.setText(item.nama)
            tvHarga.setText(item.harga)

            itemView.setOnClickListener { onItemClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        // Memanggil layout item_menu_laris.xml
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_menu_laris, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(listMenu[position])
    }

    override fun getItemCount(): Int = listMenu.size
}