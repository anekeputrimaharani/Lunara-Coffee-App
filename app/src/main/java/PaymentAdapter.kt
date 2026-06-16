package com.example.aplikasilunaracoffeeandpastry

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PaymentAdapter(
    private val listPayment: List<PaymentModel>,
    private var selectedId: Int = -1,
    private val onPaymentSelected: (PaymentModel) -> Unit
) : RecyclerView.Adapter<PaymentAdapter.PaymentViewHolder>() {

    class PaymentViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgLogo: ImageView = view.findViewById(R.id.iv_payment_logo)
        val tvNama: TextView = view.findViewById(R.id.tv_payment_name)
        val tvDesc: TextView = view.findViewById(R.id.tv_payment_desc)
        val radioButton: RadioButton = view.findViewById(R.id.rb_payment)
        val rootLayout: View = view.findViewById(R.id.root_layout_payment)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PaymentViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_payment, parent, false)
        return PaymentViewHolder(view)
    }

    override fun onBindViewHolder(holder: PaymentViewHolder, position: Int) {
        val item = listPayment[position]

        holder.imgLogo.setImageResource(item.image)
        holder.tvNama.text = item.nama

        if (item.deskripsi.isNotEmpty()) {
            holder.tvDesc.visibility = View.VISIBLE
            holder.tvDesc.text = item.deskripsi
        } else {
            holder.tvDesc.visibility = View.GONE
        }

        holder.radioButton.isChecked = (item.id == selectedId)

        // Logika Klik pada Layout
        holder.rootLayout.setOnClickListener {
            handleSelection(item)
        }

        // Logika Klik pada Radio Button
        holder.radioButton.setOnClickListener {
            handleSelection(item)
        }
    }

    // Fungsi bantuan agar kode tidak duplikat
    private fun handleSelection(item: PaymentModel) {
        selectedId = item.id
        notifyDataSetChanged() // Refresh tampilan agar centang pindah
        onPaymentSelected(item) // Kirim data kembali ke Activity
    }

    override fun getItemCount(): Int = listPayment.size
}