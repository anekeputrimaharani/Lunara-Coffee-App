package com.example.aplikasilunaracoffeeandpastry

import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.google.android.material.imageview.ShapeableImageView

class HadiahAdapter(
    private var listHadiah: List<HadiahModel>,
    private val poinUser: Int,
    private val onTukarClick: (HadiahModel, Int) -> Unit
) : RecyclerView.Adapter<HadiahAdapter.HadiahViewHolder>() {

    private var currentPoinUser: Int = poinUser

    class HadiahViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cardContainer: MaterialCardView = view.findViewById(R.id.card_hadiah_container)
        val img: ShapeableImageView = view.findViewById(R.id.iv_hadiah_img)
        val tvNama: TextView = view.findViewById(R.id.tv_hadiah_name)
        val tvPoin: TextView = view.findViewById(R.id.tv_hadiah_poin)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HadiahViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_hadiah, parent, false)
        return HadiahViewHolder(view)
    }

    override fun onBindViewHolder(holder: HadiahViewHolder, position: Int) {
        val item = listHadiah[position]

        holder.img.setImageResource(item.image)
        holder.tvNama.setText(item.nama)
        holder.tvPoin.setText(item.poin)

        val stringPoin = holder.itemView.context.getString(item.poin)
        val hargaBarang = stringPoin.filter { it.isDigit() }.toIntOrNull() ?: 0

        // LOGIKA PENGECEKAN POIN REAL-TIME
        if (currentPoinUser >= hargaBarang) {
            holder.cardContainer.setCardBackgroundColor(Color.WHITE)
            holder.img.clearColorFilter()
            holder.img.imageAlpha = 255
            holder.tvNama.setTextColor(Color.BLACK)
            holder.tvPoin.setTextColor(Color.parseColor("#888888"))

            // Aktifkan klik hanya jika poin cukup
            holder.itemView.setOnClickListener {
                onTukarClick(item, hargaBarang)
            }
        } else {
            holder.cardContainer.setCardBackgroundColor(Color.parseColor("#F6F6F6"))

            val matrix = ColorMatrix().apply { setSaturation(0f) }
            holder.img.colorFilter = ColorMatrixColorFilter(matrix)
            holder.img.imageAlpha = 255

            holder.tvNama.setTextColor(Color.GRAY)
            holder.tvPoin.setTextColor(Color.GRAY)

            // Matikan klik jika poin kurang
            holder.itemView.setOnClickListener(null)
        }
    }

    override fun getItemCount(): Int = listHadiah.size

    fun updateData(newList: List<HadiahModel>) {
        listHadiah = newList
        notifyDataSetChanged()
    }

    // Update tampilan saat poin di database berubah
    fun updatePoin(newPoin: Int) {
        this.currentPoinUser = newPoin
        notifyDataSetChanged()
    }
}