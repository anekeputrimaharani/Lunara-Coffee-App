package com.example.aplikasilunaracoffeeandpastry

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class PilihPembayaranActivity : AppCompatActivity() {

    private lateinit var adapter: PaymentAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pilih_pembayaran)

        // Tombol Back
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                finish()
            }
        })
        findViewById<ImageView>(R.id.btn_back_payment).setOnClickListener {
            finish()
        }

        // Data Pembayaran
        val listPayment = listOf(
            PaymentModel(1, "QRIS", R.drawable.logo_qris),
            PaymentModel(2, "Debit Online", R.drawable.debit_card_logo, "Minimal pembayaran Rp 100.000..."),
            PaymentModel(3, "ShopeePay", R.drawable.shopeepay_logo),
            PaymentModel(4, "DANA", R.drawable.dana_logo),
            PaymentModel(5, "blu", R.drawable.blu_logo),
            PaymentModel(6, "GoPay", R.drawable.gopay_logo),
            PaymentModel(7, "Bayar di Tempat", R.drawable.cod_logo)
        )

        val rv = findViewById<RecyclerView>(R.id.rv_list_payment)

        // Ambil ID yang dikirim dari Fragment
        val incomingId = intent.getIntExtra("SELECTED_ID", -1)

        //  Tentukan ID mana yang harus dicentang:
        // Jika incomingId adalah -1 (artinya baru pertama kali buka checkout),
        // maka PAKSA pilih ID 1 (QRIS).
        // Jika sudah ada pilihan sebelumnya (misal DANA), maka gunakan incomingId tersebut.
        val idToSelect = if (incomingId == -1) 1 else incomingId

        //Masukkan idToSelect ke Adapter
        adapter = PaymentAdapter(listPayment, idToSelect) { paymentDipilih ->
            val intent = Intent()
            intent.putExtra("EXTRA_PAYMENT", paymentDipilih)
            setResult(Activity.RESULT_OK, intent)
            finish()
        }

        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter
    }
}