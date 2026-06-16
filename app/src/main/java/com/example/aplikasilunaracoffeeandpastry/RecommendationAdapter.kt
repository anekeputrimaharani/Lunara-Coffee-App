package com.example.aplikasilunaracoffeeandpastry

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.imageview.ShapeableImageView

class RecommendationAdapter(
    private val listMenu: List<MenuModel>,
    private val onAddClick: (MenuModel) -> Unit
) : RecyclerView.Adapter<RecommendationAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val img: ShapeableImageView = view.findViewById(R.id.iv_rec_image)
        val name: TextView = view.findViewById(R.id.tv_rec_name)
        val price: TextView = view.findViewById(R.id.tv_rec_price)
        val btnAdd: ImageView = view.findViewById(R.id.btn_add_rec)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recommendation, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = listMenu[position]

        // Set Data
        holder.img.setImageResource(item.image)
        holder.name.text = holder.itemView.context.getString(item.nama)
        holder.price.text = holder.itemView.context.getString(item.harga)

        // Klik Tombol Tambah (+)
        holder.btnAdd.setOnClickListener {
            onAddClick(item)
        }
    }

    override fun getItemCount() = listMenu.size
}