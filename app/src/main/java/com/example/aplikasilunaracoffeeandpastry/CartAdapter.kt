package com.example.aplikasilunaracoffeeandpastry

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.Locale

class CartAdapter(
    private var listPesanan: MutableList<KeranjangManager.ItemKeranjang>,
    // parameter callback untuk Edit
    private val onEditClick: (KeranjangManager.ItemKeranjang, Int) -> Unit,
    private val onUpdate: () -> Unit // Callback untuk update total harga saat +/-
) : RecyclerView.Adapter<CartAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val img: ImageView = view.findViewById(R.id.iv_item_img)
        val nama: TextView = view.findViewById(R.id.tv_item_name)
        val desc: TextView = view.findViewById(R.id.tv_item_desc)
        val harga: TextView = view.findViewById(R.id.tv_item_price)
        val qty: TextView = view.findViewById(R.id.tv_qty)
        val btnPlus: ImageView = view.findViewById(R.id.btn_plus)
        val btnMinus: ImageView = view.findViewById(R.id.btn_minus)

        // ID untuk teks "Ubah"
        val tvUbah: TextView = view.findViewById(R.id.tv_ubah_item)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_keranjang, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = listPesanan[position]

        holder.img.setImageResource(item.menu.image)
        holder.nama.text = holder.itemView.context.getString(item.menu.nama)

        if (item.catatan.isNotEmpty()) {
            holder.desc.text = item.catatan
            holder.desc.visibility = View.VISIBLE
        } else {
            holder.desc.visibility = View.GONE
        }

        holder.qty.text = item.jumlah.toString()

        // Hitung total harga item ini (Harga satuan x Jumlah)
        val totalItemPrice = item.hargaFinalSatuan * item.jumlah
        holder.harga.text = formatRupiah(totalItemPrice)

        // Listener di teks "Ubah"
        holder.tvUbah.setOnClickListener {
            onEditClick(item, position)
        }

        // LOGIKA TOMBOL PLUS
        holder.btnPlus.setOnClickListener {
            val newQty = item.jumlah + 1
            KeranjangManager.updateQty(item, newQty)
            notifyItemChanged(position)
            onUpdate()
        }

        // LOGIKA TOMBOL MINUS
        holder.btnMinus.setOnClickListener {
            if (item.jumlah > 1) {
                val newQty = item.jumlah - 1
                KeranjangManager.updateQty(item, newQty)
                notifyItemChanged(position)
            } else {
                KeranjangManager.updateQty(item, 0)
                notifyDataSetChanged() // Refresh karena ada item yang hilang
            }
            onUpdate()
        }
    }

    override fun getItemCount() = listPesanan.size

    private fun formatRupiah(number: Int): String {
        val localeID = Locale("in", "ID")
        val formatRupiah = NumberFormat.getCurrencyInstance(localeID)
        formatRupiah.maximumFractionDigits = 0
        return formatRupiah.format(number)
    }
}