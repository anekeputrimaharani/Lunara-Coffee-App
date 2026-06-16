package com.example.aplikasilunaracoffeeandpastry

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer // [BARU] Untuk hitung mundur
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.google.firebase.firestore.FirebaseFirestore // [BARU] Untuk akses database

class MainActivity : AppCompatActivity() {

    // Status Login Default
    private var isLoggedIn = false

    private var paymentTimer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            // CEK STATUS LOGIN DARI MEMORI HP (SharedPreferences)
            val sharedPref = getSharedPreferences("USER_DATA", MODE_PRIVATE)
            val noHpStored = sharedPref.getString("no_hp", "")

            // Cek apakah di (memori HP) sudah ada nomor HP
            if (!noHpStored.isNullOrEmpty()) {
                isLoggedIn = true
            }

            // Tetap cek sinyal dari Intent (untuk proses login yang baru saja sukses)
            val statusLoginDariIntent = intent.getBooleanExtra("SUDAH_LOGIN", false)
            if (statusLoginDariIntent) {
                isLoggedIn = true
            }
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // CEK SINYAL LOGIN
        val statusLoginDariIntent = intent.getBooleanExtra("SUDAH_LOGIN", false)
        if (statusLoginDariIntent) {
            isLoggedIn = true
        }

        //  CEK APAKAH ADA PEMBAYARAN PENDING
        setupPendingPaymentReminder()

        // INISIALISASI TAMPILAN AWAL
        if (savedInstanceState == null) {
            gantiFragment(BerandaFragment())
            ubahWarnaNavigasi("beranda")
        }

        // DEKLARASI TOMBOL
        val navBeranda = findViewById<LinearLayout>(R.id.nav_beranda)
        val navMenu = findViewById<LinearLayout>(R.id.nav_menu)
        val navHadiah = findViewById<LinearLayout>(R.id.nav_hadiah)
        val navPesanan = findViewById<LinearLayout>(R.id.nav_pesanan)
        val navAkun = findViewById<LinearLayout>(R.id.nav_akun)

        // AKSI KLIK
        navBeranda.setOnClickListener {
            gantiFragment(BerandaFragment())
            ubahWarnaNavigasi("beranda")
        }
        navMenu.setOnClickListener {
            gantiFragment(MenuFragment())
            ubahWarnaNavigasi("menu")
        }
        navHadiah.setOnClickListener {
            if (isLoggedIn) {
                gantiFragment(HadiahFragment())
                ubahWarnaNavigasi("hadiah")
            } else {
                keHalamanLogin()
            }
        }
        navPesanan.setOnClickListener {
            if (isLoggedIn) {
                gantiFragment(PesananFragment())
                ubahWarnaNavigasi("pesanan")
            } else {
                keHalamanLogin()
            }
        }
        navAkun.setOnClickListener {
            if (isLoggedIn) {
                gantiFragment(AkunFragment())
                ubahWarnaNavigasi("akun")
            } else {
                keHalamanLogin()
            }
        }

        // CEK PEMBAYARAN PENDING
        val isPending = intent.getBooleanExtra("PENDING_PAYMENT", false)
        if (isPending) {
            showCustomToast("⚠️Selesaikan pembayaranmu agar pesanan segera diproses!")
        }
    }
    override fun onResume() {
        super.onResume()
        // Setiap kali user balik ke Beranda, cek ulang:
        // "Masih ada pesanan pending gak? Kalau sudah dibayar, data di memori pasti sudah dihapus"
        setupPendingPaymentReminder()
    }

    override fun onPause() {
        super.onPause()
        // STOP TIMER saat user pindah halaman (ke QRIS atau Akun)
        // Biar MainActivity gak membatalkan pesanan
        paymentTimer?.cancel()
    }

    // LOGIKA PENGINGAT PEMBAYARAN
    private fun setupPendingPaymentReminder() {
        val containerPayment = findViewById<View>(R.id.container_pending_payment)
        val tvTimer = findViewById<TextView>(R.id.tv_timer_payment)
        val btnBayar = findViewById<View>(R.id.btn_bayar_sekarang)

        val sharedPref = getSharedPreferences("USER_DATA", MODE_PRIVATE)
        val orderIdPending = sharedPref.getString("pending_order_id", "")
        val startTime = sharedPref.getLong("pending_order_time", 0L)

        if (!orderIdPending.isNullOrEmpty() && startTime != 0L) {
            val limitWaktu = 60000L
            val sisaWaktu = limitWaktu - (System.currentTimeMillis() - startTime)

            if (sisaWaktu > 0) {
                containerPayment.visibility = View.VISIBLE
                startPaymentTimer(sisaWaktu, tvTimer, containerPayment, orderIdPending)

                // LOGIKA TOMBOL BAYAR (SHORTCUT KE QR)
                btnBayar.setOnClickListener {
                    val intent = Intent(this, PaymentProcessingActivity::class.java)
                    // Ambil data yang dititipkan tadi
                    intent.putExtra("ORDER_ID", orderIdPending)
                    intent.putExtra("TOTAL_BAYAR", sharedPref.getInt("pending_total", 0))
                    intent.putExtra("TIPE_PESANAN", sharedPref.getString("pending_tipe", "PICKUP"))
                    intent.putExtra("METODE_BAYAR", sharedPref.getString("pending_metode", "QRIS"))
                    startActivity(intent)
                }
            } else {
                handleOrderExpired(containerPayment, orderIdPending)
            }
        } else {
            containerPayment.visibility = View.GONE
        }
    }

    private fun startPaymentTimer(duration: Long, tv: TextView, container: View, orderId: String) {
        paymentTimer?.cancel()
        paymentTimer = object : CountDownTimer(duration, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val minutes = (millisUntilFinished / 1000) / 60
                val seconds = (millisUntilFinished / 1000) % 60
                tv.text = String.format("Sisa waktu: %02d:%02d", minutes, seconds)
            }

            override fun onFinish() {
                container.visibility = View.GONE

                // Update status di Firestore menjadi Dibatalkan Otomatis
                val noHp = getSharedPreferences("USER_DATA", MODE_PRIVATE).getString("no_hp", "") ?: ""
                if (noHp.isNotEmpty()) {
                    FirebaseFirestore.getInstance().collection("users").document(noHp)
                        .collection("riwayat_pesanan").document(orderId)
                        .update("status", "Dibatalkan Otomatis")
                }

                // Bersihkan ID pending dari memori HP
                getSharedPreferences("USER_DATA", MODE_PRIVATE).edit().remove("pending_order_id").apply()
                showCustomToast("Waktu pembayaran habis. Pesanan dibatalkan.")
            }
        }.start()
    }

    // Fungsi Custom Toast (LAMA)
    private fun showCustomToast(message: String) {
        val inflater = layoutInflater
        val layout = inflater.inflate(R.layout.layout_custom_toast, null)
        val textView = layout.findViewById<TextView>(R.id.toast_text)
        textView.text = message
        val toast = Toast(applicationContext)
        toast.duration = Toast.LENGTH_LONG
        toast.setGravity(Gravity.TOP or Gravity.CENTER_HORIZONTAL, 0, 150)
        toast.view = layout
        toast.show()
    }

    private fun keHalamanLogin() {
        val intent = Intent(this, WelcomeActivity::class.java)
        startActivity(intent)
    }

    private fun gantiFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    private fun ubahWarnaNavigasi(tombolYangDipilih: String) {
        val bgAktif = Color.parseColor("#5D3B1E")
        val iconAktif = Color.WHITE
        val bgMati = Color.parseColor("#EEEEEE")
        val iconMati = Color.parseColor("#9E9E9E")
        val textAktif = Color.parseColor("#5D3B1E")
        val textMati = Color.parseColor("#9E9E9E")

        val ivBeranda = findViewById<ImageView>(R.id.iv_beranda)
        val tvBeranda = findViewById<TextView>(R.id.tv_beranda)
        val ivMenu = findViewById<ImageView>(R.id.iv_menu)
        val tvMenu = findViewById<TextView>(R.id.tv_menu)
        val ivHadiah = findViewById<ImageView>(R.id.iv_hadiah)
        val tvHadiah = findViewById<TextView>(R.id.tv_hadiah)
        val ivPesanan = findViewById<ImageView>(R.id.iv_pesanan)
        val tvPesanan = findViewById<TextView>(R.id.tv_pesanan)
        val ivAkun = findViewById<ImageView>(R.id.iv_akun)
        val tvAkun = findViewById<TextView>(R.id.tv_akun)

        val listIcon = listOf(ivBeranda, ivMenu, ivHadiah, ivPesanan, ivAkun)
        val listText = listOf(tvBeranda, tvMenu, tvHadiah, tvPesanan, tvAkun)

        for (iv in listIcon) {
            if (iv.background != null) iv.background.setTint(bgMati)
            iv.setColorFilter(iconMati)
        }
        for (tv in listText) tv.setTextColor(textMati)

        // memberikan indikator aktif pada menu navigasi
        when (tombolYangDipilih) {
            "beranda" -> {
                if (ivBeranda.background != null) ivBeranda.background.setTint(bgAktif)
                ivBeranda.setColorFilter(iconAktif); tvBeranda.setTextColor(textAktif)
            }
            "menu" -> {
                if (ivMenu.background != null) ivMenu.background.setTint(bgAktif)
                ivMenu.setColorFilter(iconAktif); tvMenu.setTextColor(textAktif)
            }
            "hadiah" -> {
                if (ivHadiah.background != null) ivHadiah.background.setTint(bgAktif)
                ivHadiah.setColorFilter(iconAktif); tvHadiah.setTextColor(textAktif)
            }
            "pesanan" -> {
                if (ivPesanan.background != null) ivPesanan.background.setTint(bgAktif)
                ivPesanan.setColorFilter(iconAktif); tvPesanan.setTextColor(textAktif)
            }
            "akun" -> {
                if (ivAkun.background != null) ivAkun.background.setTint(bgAktif)
                ivAkun.setColorFilter(iconAktif); tvAkun.setTextColor(textAktif)
            }
        }
    }
    // FUNGSI UNTUK MEMBERSIHKAN PESANAN YANG EXPIRED
    private fun handleOrderExpired(container: View, orderId: String) {
        container.visibility = View.GONE
        val sharedPref = getSharedPreferences("USER_DATA", MODE_PRIVATE)
        val noHp = sharedPref.getString("no_hp", "") ?: ""

        if (noHp.isNotEmpty()) {
            FirebaseFirestore.getInstance().collection("users").document(noHp)
                .collection("riwayat_pesanan").document(orderId) // ID yang sama dengan di Fragment
                .update("status", "Dibatalkan Otomatis") // GANTI STATUSNYA SAJA
        }

        sharedPref.edit().remove("pending_order_id").remove("pending_order_time").apply()
        showCustomToast("Waktu habis! Pesanan dibatalkan otomatis.")
    }

    //langsung berpindah ke tab Menu, misalnya saat user menekan tombol Lihat Semua di halaman Beranda.
    fun navigasiKeMenu() {
        //  cari ID 'nav_menu' (LinearLayout) yang ada di dalam navigasi kamu
        val tabMenu = findViewById<LinearLayout>(R.id.nav_menu)

        // Perintahkan sistem untuk "klik" tab tersebut secara otomatis
        tabMenu.performClick()
    }
}