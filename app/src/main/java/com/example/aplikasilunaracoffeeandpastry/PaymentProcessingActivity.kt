package com.example.aplikasilunaracoffeeandpastry

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeEncoder
import java.text.NumberFormat
import java.util.Locale

class PaymentProcessingActivity : AppCompatActivity() {

    private var countDownTimer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment_processing)

        val metodeBayar = intent.getStringExtra("METODE_BAYAR") ?: "CASH"
        val totalBayar = intent.getIntExtra("TOTAL_BAYAR", 0)
        val tipePesanan = intent.getStringExtra("TIPE_PESANAN") ?: "PICKUP"

        // AMBIL NAMA TOKO DARI FRAGMENT
        val namaToko = intent.getStringExtra("NAMA_TOKO") ?: "Lunara Coffee - Blahbatuh"
        val orderId = intent.getStringExtra("ORDER_ID") ?: ""

        // PENANGANAN TOMBOL BACK
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                backToHomeWithPending()
            }
        })

        // Init View
        val layoutQris = findViewById<View>(R.id.layout_qris)
        val layoutLoading = findViewById<LinearLayout>(R.id.layout_loading)
        val tvTotalQris = findViewById<TextView>(R.id.tv_total_bayar_qris)
        val tvLoadingStatus = findViewById<TextView>(R.id.tv_loading_status)
        val btnConfirmQris = findViewById<View>(R.id.btn_confirm_qris)
        val btnBack = findViewById<View>(R.id.btn_back_payment)
        val ivQrCode = findViewById<ImageView>(R.id.iv_qr_code)
        val tvTimer = findViewById<TextView>(R.id.tv_timer_qris)

        btnBack.setOnClickListener {
            backToHomeWithPending()
        }

        if (metodeBayar == "QRIS") {
            layoutQris.visibility = View.VISIBLE
            layoutLoading.visibility = View.GONE
            tvTotalQris.text = formatRupiah(totalBayar)

            // Generate QR
            val contentQr = "LUNARA-${System.currentTimeMillis()}-${totalBayar}"
            try {
                val barcodeEncoder = BarcodeEncoder()
                val bitmap = barcodeEncoder.encodeBitmap(contentQr, BarcodeFormat.QR_CODE, 400, 400)
                ivQrCode.setImageBitmap(bitmap)
            } catch (e: Exception) { e.printStackTrace() }

            // LOGIKA TIMER SINKRON
            val sharedPref = getSharedPreferences("USER_DATA", Context.MODE_PRIVATE)
            val startTime = sharedPref.getLong("pending_order_time", System.currentTimeMillis())

            val limitWaktu = 60000L
            val waktuSudahJalan = System.currentTimeMillis() - startTime
            val sisaWaktu = limitWaktu - waktuSudahJalan

            if (sisaWaktu > 0) {
                countDownTimer = object : CountDownTimer(sisaWaktu, 1000) {
                    override fun onTick(millisUntilFinished: Long) {
                        val detik = millisUntilFinished / 1000
                        tvTimer.text = String.format("Sisa waktu bayar: 00:%02d", detik)
                    }

                    override fun onFinish() {
                        Toast.makeText(this@PaymentProcessingActivity, "Waktu Pembayaran Habis!", Toast.LENGTH_LONG).show()
                        finish()
                    }
                }.start()
            } else {
                tvTimer.text = "Sisa waktu bayar: 00:00"
                Toast.makeText(this, "Waktu Pembayaran Habis!", Toast.LENGTH_SHORT).show()
                finish()
            }

            btnConfirmQris.setOnClickListener {
                countDownTimer?.cancel()
                // Kirim juga nama toko ke fungsi selanjutnya
                menujuStatusPesanan(tipePesanan, metodeBayar, namaToko)
            }

        } else {
            layoutQris.visibility = View.GONE
            layoutLoading.visibility = View.VISIBLE

            if (metodeBayar == "TUNAI" || metodeBayar == "CASH" || metodeBayar == "BAYAR DI TEMPAT") {
                tvLoadingStatus.text = "Sedang Memproses Pesanan..."
                Handler(Looper.getMainLooper()).postDelayed({
                    menujuStatusPesanan(tipePesanan, metodeBayar, namaToko)
                }, 1500)
            } else {
                tvLoadingStatus.text = "Menghubungkan ke $metodeBayar..."
                simulasiLoading(tipePesanan, metodeBayar, namaToko)
            }
        }
    }

    private fun backToHomeWithPending() {
        countDownTimer?.cancel()
        val intent = Intent(this, MainActivity::class.java)
        intent.putExtra("PENDING_PAYMENT", true)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }

    private fun simulasiLoading(tipe: String, metode: String, toko: String) {
        val tvLoadingStatus = findViewById<TextView>(R.id.tv_loading_status)
        Handler(Looper.getMainLooper()).postDelayed({
            tvLoadingStatus.text = "Pembayaran Berhasil!"
            Handler(Looper.getMainLooper()).postDelayed({
                menujuStatusPesanan(tipe, metode, toko)
            }, 1000)
        }, 3000)
    }

    // TERIMA DATA TOKO & HAPUS PENDING
    private fun menujuStatusPesanan(tipe: String, metode: String, toko: String) {
        // Ambil ID dari Intent yang masuk ke Activity ini
        val orderIdId = intent.getStringExtra("ORDER_ID") ?: ""

        // Hapus data pending di memori (SharedPref)
        val sharedPref = getSharedPreferences("USER_DATA", Context.MODE_PRIVATE)
        sharedPref.edit().remove("pending_order_id").remove("pending_order_time").apply()

        // PINDAH KE STATUS
        val intent = Intent(this, OrderStatusActivity::class.java)
        intent.putExtra("TIPE_PESANAN", tipe)
        intent.putExtra("METODE_BAYAR_FINAL", metode)
        intent.putExtra("NAMA_TOKO", toko)
        intent.putExtra("ORDER_ID", orderIdId) // <--- INI WAJIB ADA!

        val totalNya = this.intent.getIntExtra("TOTAL_BAYAR", 0)
        intent.putExtra("TOTAL_BAYAR_FINAL", totalNya)

        startActivity(intent)
        finishAffinity()
    }

    private fun formatRupiah(number: Int): String {
        val localeID = Locale("in", "ID")
        val formatRupiah = NumberFormat.getCurrencyInstance(localeID)
        formatRupiah.maximumFractionDigits = 0
        return formatRupiah.format(number)
    }
}