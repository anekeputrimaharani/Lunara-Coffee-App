package com.example.aplikasilunaracoffeeandpastry

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class RiwayatAdapter(private val listRiwayat: List<RiwayatModel>) :
    RecyclerView.Adapter<RiwayatAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgProduk: ImageView = view.findViewById(R.id.iv_produk_img)

        // Inisialisasi Icon Tipe Layanan
        val imgIconTipe: ImageView = view.findViewById(R.id.iv_icon_tipe)

        val layer2: View = view.findViewById(R.id.view_layer_2)
        val layer3: View = view.findViewById(R.id.view_layer_3)

        val tvTanggal: TextView = view.findViewById(R.id.tv_tanggal)
        val tvTipe: TextView = view.findViewById(R.id.tv_tipe_layanan)
        val tvStatus: TextView = view.findViewById(R.id.tv_status)
        val tvToko: TextView = view.findViewById(R.id.tv_nama_toko)
        val tvProduk: TextView = view.findViewById(R.id.tv_nama_produk)
        val tvHarga: TextView = view.findViewById(R.id.tv_total_harga)
        val tvJml: TextView = view.findViewById(R.id.tv_jumlah_item)
        val btnPesanLagi: TextView = view.findViewById(R.id.btn_pesan_lagi)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_riwayat_pesanan, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = listRiwayat[position]

        // Set Data Text & Image Produk
        holder.imgProduk.setImageResource(item.image)
        holder.tvTanggal.text = item.tanggal
        holder.tvTipe.text = item.tipeLayanan
        holder.tvStatus.text = item.status
        holder.tvToko.text = item.namaToko
        holder.tvProduk.text = item.namaProduk
        holder.tvHarga.text = item.totalHarga
        holder.tvJml.text = item.jumlahItem

        // LOGIKA GANTI ICON SESUAI TIPE LAYANAN
        when (item.tipeLayanan) {
            "Pesan Antar" -> {
                holder.imgIconTipe.setImageResource(R.drawable.pesan_antar_logo)
            }
            "Ambil di Toko" -> {
                holder.imgIconTipe.setImageResource(R.drawable.ambil_ditoko_logo)
            }
            "Makan di Tempat" -> {
                holder.imgIconTipe.setImageResource(R.drawable.makan_ditempat_logo)
            }
            else -> {
                // Default kalau tidak ada yang cocok
                holder.imgIconTipe.setImageResource(R.drawable.pesan_antar_logo)
            }
        }

        // LOGIKA TUMPUKAN (STACK)
        val jumlah = item.jumlahItem.filter { it.isDigit() }.toIntOrNull() ?: 1
        if (jumlah > 1) {
            holder.layer2.visibility = View.VISIBLE
            holder.layer3.visibility = View.VISIBLE
        } else {
            holder.layer2.visibility = View.GONE
            holder.layer3.visibility = View.GONE
        }

        // LOGIKA WARNA STATUS
        when (item.status) {
            "Diproses" -> holder.tvStatus.setTextColor(Color.parseColor("#5995FE"))
            "Selesai" -> holder.tvStatus.setTextColor(Color.parseColor("#2CC361"))
            "Dibatalkan Otomatis" -> holder.tvStatus.setTextColor(Color.parseColor("#D00C0C"))
            else -> holder.tvStatus.setTextColor(Color.BLACK)
        }
    }

    override fun getItemCount(): Int = listRiwayat.size
}