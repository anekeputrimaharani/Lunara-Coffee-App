package com.example.aplikasilunaracoffeeandpastry

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class BankPromoAdapter(private val listPromo: List<BankPromoModel>) :
    RecyclerView.Adapter<BankPromoAdapter.BankViewHolder>() {

    class BankViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgBank: ImageView = view.findViewById(R.id.iv_bank_image)
        val tvNama: TextView = view.findViewById(R.id.tv_bank_name)
        val tvTanggal: TextView = view.findViewById(R.id.tv_bank_date)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BankViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_bank_promo, parent, false)
        return BankViewHolder(view)
    }

    override fun onBindViewHolder(holder: BankViewHolder, position: Int) {
        val item = listPromo[position]

        holder.imgBank.setImageResource(item.image)
        holder.tvNama.setText(item.namaBank)
        holder.tvTanggal.setText(item.tanggal)
    }

    override fun getItemCount(): Int = listPromo.size
}