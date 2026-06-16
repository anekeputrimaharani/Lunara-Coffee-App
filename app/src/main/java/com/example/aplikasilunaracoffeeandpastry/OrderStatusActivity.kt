package com.example.aplikasilunaracoffeeandpastry

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeEncoder
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue

class OrderStatusActivity : AppCompatActivity() {

    // View Components
    private lateinit var tvStatusTitle: TextView
    private lateinit var tvStatusDesc: TextView
    private lateinit var ivStatusImage: ImageView
    private lateinit var layoutDelivery: LinearLayout
    private lateinit var layoutPickup: LinearLayout
    private lateinit var layoutDineIn: LinearLayout
    private lateinit var btnSelesai: MaterialButton
    private lateinit var ivQrPickup: ImageView

    // View Baru (Struk Bawah)
    private lateinit var containerMenuItems: LinearLayout
    private lateinit var tvTotalFinal: TextView
    private lateinit var tvPoinDapat: TextView
    private lateinit var tvOrderId: TextView
    private lateinit var tvOrderTime: TextView
    private lateinit var tvPaymentMethod: TextView

    // Khusus Delivery
    private lateinit var tvDriverName: TextView
    private lateinit var tvDriverPlate: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_status)

        // 1. Ambil Data
        val tipePesanan = intent.getStringExtra("TIPE_PESANAN") ?: "PICKUP"
        val metodeBayar = intent.getStringExtra("METODE_BAYAR_FINAL") ?: "QRIS"

        // 2. Init View
        tvStatusTitle = findViewById(R.id.tv_status_title)
        tvStatusDesc = findViewById(R.id.tv_status_desc)
        ivStatusImage = findViewById(R.id.iv_status_image)

        layoutDelivery = findViewById(R.id.layout_info_delivery)
        layoutPickup = findViewById(R.id.layout_info_pickup)
        layoutDineIn = findViewById(R.id.layout_info_dinein)
        btnSelesai = findViewById(R.id.btn_selesai)
        ivQrPickup = findViewById(R.id.iv_qr_pickup)
        tvDriverName = findViewById(R.id.tv_driver_name)
        tvDriverPlate = findViewById(R.id.tv_driver_plate)

        // View Struk
        containerMenuItems = findViewById(R.id.container_menu_items)
        tvTotalFinal = findViewById(R.id.tv_total_final)
        tvPoinDapat = findViewById(R.id.tv_poin_dapat)
        tvOrderId = findViewById(R.id.tv_order_id)
        tvOrderTime = findViewById(R.id.tv_order_time)
        tvPaymentMethod = findViewById(R.id.tv_payment_method)

        // 3. Setup Awal & Jalankan Drama
        setupTampilanAwal(tipePesanan)
        jalankanSimulasiStatus(tipePesanan)
        tampilkanDataStruk(metodeBayar)

        // 4. Tombol Selesai
        btnSelesai.setOnClickListener {
            KeranjangManager.hapusSemua()
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun setupTampilanAwal(tipe: String) {
        layoutDelivery.visibility = View.GONE
        layoutPickup.visibility = View.GONE
        layoutDineIn.visibility = View.GONE

        if (tipe.equals("DELIVERY", ignoreCase = true)) {
            layoutDelivery.visibility = View.VISIBLE
        }
        else if (tipe.equals("PICKUP", ignoreCase = true)) {
            layoutPickup.visibility = View.VISIBLE
            ivQrPickup.visibility = View.GONE
        }
        else { // DINE_IN
            layoutDineIn.visibility = View.VISIBLE
        }
    }

    private fun jalankanSimulasiStatus(tipe: String) {
        val handler = Handler(Looper.getMainLooper())

        updateUIStatus(
            "Pesanan Diterima",
            "Restoran sedang mengonfirmasi pesananmu",
            R.drawable.ic_receipt
        )

        handler.postDelayed({
            updateUIStatus(
                "Sedang Disiapkan",
                "Barista kami sedang meracik kopi terbaik untukmu ",
                R.drawable.ic_cooking
            )
        }, 4000)

        if (tipe.equals("DELIVERY", ignoreCase = true)) {
            handler.postDelayed({
                updateUIStatus("Mencari Driver...", "Sistem sedang mencarikan driver terdekat", R.drawable.ic_search_driver)
            }, 8000)

            handler.postDelayed({
                updateUIStatus("Driver Menuju Resto", "Driver sedang mengambil pesananmu", R.drawable.ic_pick_order)
                tvDriverName.text = "Budi Santoso"
                tvDriverPlate.text = "DK 1234 XX • Vario Hitam"
            }, 12000)

            handler.postDelayed({
                updateUIStatus("Sedang Mengantar", "Driver sedang menuju ke lokasimu ", R.drawable.ic_delivery)
            }, 18000)

            handler.postDelayed({
                updateUIStatus("Pesanan Tiba!", "Selamat menikmati kopimu!", R.drawable.ic_arrive_home)
                btnSelesai.text = "Kembali Ke Beranda"
                simpanPesananKeRiwayat(tipe)
            }, 25000)

        } else if (tipe.equals("PICKUP", ignoreCase = true)) {
            handler.postDelayed({
                updateUIStatus(
                    "Pesanan Siap!",
                    "Silakan tunjukkan QR Code ini ke kasir",
                    R.drawable.ic_store
                )
                btnSelesai.text = "Kembali Ke Beranda"
                ivQrPickup.visibility = View.VISIBLE
                generateQrCode("PICKUP-${System.currentTimeMillis()}")
                simpanPesananKeRiwayat(tipe)
            }, 10000)

        } else {
            handler.postDelayed({
                updateUIStatus(
                    "Pesanan Diantar",
                    "Pramusaji sedang menuju ke Meja No. 05",
                    R.drawable.ic_restaurant
                )
            }, 10000)

            handler.postDelayed({
                updateUIStatus(
                    "Selamat Menikmati",
                    "Semoga harimu menyenangkan!",
                    R.drawable.ic_selamat_menikmati
                )
                btnSelesai.text = "Kembali Ke Beranda"
                simpanPesananKeRiwayat(tipe)
            }, 15000)
        }
    }

    private fun updateUIStatus(judul: String, deskripsi: String, gambarResId: Int) {
        tvStatusTitle.text = judul
        tvStatusDesc.text = deskripsi
        try {
            ivStatusImage.setImageResource(gambarResId)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun generateQrCode(isi: String) {
        try {
            val barcodeEncoder = BarcodeEncoder()
            val bitmap = barcodeEncoder.encodeBitmap(isi, BarcodeFormat.QR_CODE, 400, 400)
            ivQrPickup.setImageBitmap(bitmap)
        } catch (e: Exception) { e.printStackTrace() }
    }

    //  UPDATE STATUS DRAFT & TAMBAH POIN
    private fun simpanPesananKeRiwayat(tipe: String) {
        val db = FirebaseFirestore.getInstance()
        val sharedPref = getSharedPreferences("USER_DATA", MODE_PRIVATE)
        val noHpUser = sharedPref.getString("no_hp", "")
        val orderId = intent.getStringExtra("ORDER_ID") ?: ""

        if (noHpUser.isNullOrEmpty() || orderId.isEmpty()) return

        // pake orderId dari Intent agar sinkron dengan draft di Firestore
        val docRef = db.collection("users")
            .document(noHpUser)
            .collection("riwayat_pesanan")
            .document(orderId)

        docRef.update("status", "Selesai")
            .addOnSuccessListener {
                val totalBelanja = KeranjangManager.getTotalBelanja()
                val poinBaru = (totalBelanja / 50000) * 3

                if (poinBaru > 0) {
                    // Update field poin di profil utama user
                    db.collection("users").document(noHpUser)
                        .update("poin", FieldValue.increment(poinBaru.toLong()))
                        .addOnSuccessListener {
                            showCustomToast("Yey! +$poinBaru Poin Lunara berhasil masuk! 🎊")
                        }
                }
            }
    }

    private fun showCustomToast(message: String) {
        val inflater = LayoutInflater.from(this)
        val layout = inflater.inflate(R.layout.layout_custom_toast, null)
        val text: TextView = layout.findViewById(R.id.toast_text)
        text.text = message

        val toast = Toast(this)
        toast.duration = Toast.LENGTH_LONG
        toast.setGravity(Gravity.TOP or Gravity.CENTER_HORIZONTAL, 0, 120)
        toast.view = layout
        toast.show()
    }

    private fun tampilkanDataStruk(metodeBayar: String) {
        val listPesanan = KeranjangManager.getListPesanan()
        containerMenuItems.removeAllViews()

        for (item in listPesanan) {
            val rowLayout = LinearLayout(this)
            rowLayout.orientation = LinearLayout.HORIZONTAL
            rowLayout.setPadding(0, 0, 0, 16)

            val tvNama = TextView(this)
            tvNama.text = "${item.jumlah}x ${getString(item.menu.nama)}"
            tvNama.setTextColor(resources.getColor(R.color.black))
            tvNama.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)

            val tvHarga = TextView(this)
            tvHarga.text = formatRupiah(item.hargaFinalSatuan * item.jumlah)
            tvHarga.setTextColor(resources.getColor(R.color.black))

            rowLayout.addView(tvNama)
            rowLayout.addView(tvHarga)
            containerMenuItems.addView(rowLayout)
        }

        val totalBelanja = KeranjangManager.getTotalBelanja()
        val totalEstimasi = totalBelanja + 2000
        tvTotalFinal.text = formatRupiah(totalEstimasi)

        val poin = (totalBelanja / 50000) * 3
        tvPoinDapat.text = "+$poin Poin"

        // waktu dan id pesanan
        val currentDate = Date()

        // jam wita
        val timeFormat = SimpleDateFormat("dd MMM yyyy, HH.mm", Locale("id", "ID"))
        timeFormat.timeZone = java.util.TimeZone.getTimeZone("GMT+08:00") // WITA
        tvOrderTime.text = "${timeFormat.format(currentDate)} WITA"

        // Format ID Pesanan: LNR-YYYYMMDD-XXX
        val idDariIntent = intent.getStringExtra("ORDER_ID") ?: ""

        //Regex/Regular Expression untuk memvalidasi format ID Pesanan.
        val regexCekFormat = Regex("^LNR-\\d{8}-\\d{3}$")

        if (regexCekFormat.matches(idDariIntent)) {
            // Kalau sudah benar, tampilkan apa adanya
            tvOrderId.text = idDariIntent
        } else {
            // Kalau berantakan ,dirapiin formatnya
            val dateFormatId = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
            val randomNum = (100..999).random()
            val idRapi = "LNR-${dateFormatId.format(currentDate)}-$randomNum"
            tvOrderId.text = idRapi
        }

        tvPaymentMethod.text = metodeBayar
    }

    private fun formatRupiah(number: Int): String {
        val localeID = Locale("in", "ID")
        val formatRupiah = NumberFormat.getCurrencyInstance(localeID)
        formatRupiah.maximumFractionDigits = 0
        return formatRupiah.format(number)
    }
}