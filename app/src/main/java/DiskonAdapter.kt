package com.example.aplikasilunaracoffeeandpastry

import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import java.util.Calendar

class DiskonAdapter(
    private val listDiskon: List<DiskonModel>,
    private val isCekSyarat: Boolean, // FALSE = Beranda, TRUE = Checkout
    private val onItemClick: (DiskonModel) -> Unit
) : RecyclerView.Adapter<DiskonAdapter.DiskonViewHolder>() {

    class DiskonViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val container: ConstraintLayout = view.findViewById(R.id.container_voucher)
        val imgBg: ImageView = view.findViewById(R.id.iv_voucher_bg)
        val tvTitle: TextView = view.findViewById(R.id.tv_diskon_title)
        val tvDesc: TextView = view.findViewById(R.id.tv_diskon_desc)
        val tvFooter: TextView = view.findViewById(R.id.tv_diskon_footer)
        // Root Layout untuk dimanipulasi ukurannya
        val rootLayout: LinearLayout = view.findViewById(R.id.root_layout_voucher)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DiskonViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_diskon, parent, false)
        return DiskonViewHolder(view)
    }

    override fun onBindViewHolder(holder: DiskonViewHolder, position: Int) {
        val item = listDiskon[position]

        holder.imgBg.setImageResource(item.image)
        holder.tvTitle.text = item.title
        holder.tvDesc.text = item.desc
        holder.tvFooter.text = item.footer

        // MANIPULASI TAMPILAN (Beranda vs Checkout)
        val params = holder.rootLayout.layoutParams as RecyclerView.LayoutParams
        val context = holder.itemView.context
        val density = context.resources.displayMetrics.density

        if (isCekSyarat) {
            // MODE CHECKOUT (Vertical List)

            // Lebar Full (Match Parent)
            params.width = ViewGroup.LayoutParams.MATCH_PARENT

            // Margin Bawah  32
            params.bottomMargin = (32 * density).toInt()

            // Hapus Margin Kanan
            params.marginEnd = 0

            // Posisi Tengah
            holder.rootLayout.gravity = Gravity.CENTER

            // Logika Gelap/Terang
            val isEligible = cekKelayakanVoucher(item)
            holder.itemView.alpha = if (isEligible) 1.0f else 0.5f

        } else {
            // MODE BERANDA (Horizontal Scroll)
            params.width = ViewGroup.LayoutParams.WRAP_CONTENT
            params.bottomMargin = 0
            params.marginEnd = (16 * density).toInt()
            holder.rootLayout.gravity = Gravity.START
            holder.itemView.alpha = 1.0f
        }

        // Terapkan LayoutParams baru
        holder.rootLayout.layoutParams = params

        // Listener Klik
        holder.itemView.setOnClickListener {
            onItemClick(item)
        }
    }

    override fun getItemCount(): Int = listDiskon.size

    private fun cekKelayakanVoucher(voucher: DiskonModel): Boolean {
        val totalBelanja = KeranjangManager.getTotalBelanja()
        if (totalBelanja < voucher.minBelanja) return false
        return when (voucher.tipe) {
            "ALL_MENU" -> true
            "SIGNATURE" -> KeranjangManager.getListPesanan().any { it.menu.kategori == "signature" }
            "DATE_SPECIAL" -> {
                val today = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
                today in 25..29
            }
            else -> false
        }
    }
}