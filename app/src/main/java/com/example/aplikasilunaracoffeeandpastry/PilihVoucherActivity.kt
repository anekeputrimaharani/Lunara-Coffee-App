package com.example.aplikasilunaracoffeeandpastry

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.Calendar

class PilihVoucherActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pilih_voucher)

        // Tombol Back
        val btnBack = findViewById<View>(R.id.btn_back_voucher)
        btnBack.setOnClickListener {
            finish()
        }

        // Setup Data Voucher (AMBIL DARI KERANJANG MANAGER)
        // Tidak perlu tulis ulang list voucher di sini
        val listData = KeranjangManager.daftarVoucherGlobal

        // Setup RecyclerView
        val rvVoucher = findViewById<RecyclerView>(R.id.rv_list_voucher)
        rvVoucher.layoutManager = LinearLayoutManager(this)

        // Pasang Adapter (isCekSyarat = true karena ini mode pilih voucher)
        rvVoucher.adapter = DiskonAdapter(listData, true) { voucherDipilih ->
            checkVoucherValidity(voucherDipilih)
        }
    }

    private fun checkVoucherValidity(voucher: DiskonModel) {
        val totalBelanja = KeranjangManager.getTotalBelanja()
        var isValid = false
        var pesanError = ""

        //  Cek Minimal Belanja
        if (totalBelanja < voucher.minBelanja) {
            showCustomToast("Minimal belanja Rp ${formatRupiah(voucher.minBelanja)}")
            return
        }

        // Cek Syarat Khusus (Tipe)
        when (voucher.tipe) {
            "ALL_MENU" -> isValid = true
            "SIGNATURE" -> {
                val adaSignature = KeranjangManager.getListPesanan().any { it.menu.kategori == "signature" }
                if (adaSignature) isValid = true else pesanError = "Keranjang belum ada menu Signature Lunara"
            }
            "DATE_SPECIAL" -> {
                val today = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
                if (today in 25..29) isValid = true else pesanError = "Promo hanya berlaku tgl 25-29 setiap bulan"
            }
        }

        if (isValid) {
            val resultIntent = Intent()
            resultIntent.putExtra("EXTRA_VOUCHER", voucher)
            setResult(Activity.RESULT_OK, resultIntent)
            finish()
        } else {
            showCustomToast(pesanError)
        }
    }

    private fun formatRupiah(number: Int): String {
        val localeID = java.util.Locale("in", "ID")
        val formatRupiah = java.text.NumberFormat.getCurrencyInstance(localeID)
        formatRupiah.maximumFractionDigits = 0
        return formatRupiah.format(number)
    }

    private fun showCustomToast(message: String) {
        if (applicationContext == null) return
        val inflater = LayoutInflater.from(this)
        val layout = inflater.inflate(R.layout.layout_custom_toast, null)
        val text: TextView = layout.findViewById(R.id.toast_text)
        text.text = message
        val toast = Toast(applicationContext)
        toast.duration = Toast.LENGTH_SHORT
        toast.setGravity(Gravity.TOP or Gravity.CENTER_HORIZONTAL, 0, 120)
        toast.view = layout
        toast.show()
    }
}