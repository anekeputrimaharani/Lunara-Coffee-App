package com.example.aplikasilunaracoffeeandpastry

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.google.firebase.firestore.FirebaseFirestore // [PENTING] Import Firestore

class WelcomeActivity : AppCompatActivity() {

    // Variable handler untuk mengatur waktu
    private lateinit var sliderHandler: Handler
    private lateinit var sliderRunnable: Runnable

    // database untuk pengecekan
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_welcome)

        //  Data Slider
        val sliderData = listOf(
            OnboardingData(
                imageRes = R.drawable.onboarding_1,
                title = R.string.onboard_title_1,
                subtitle = R.string.onboard_sub_1,
                desc = R.string.onboard_desc_1
            ),
            OnboardingData(
                imageRes = R.drawable.onboarding_2,
                title = R.string.onboard_title_2,
                subtitle = R.string.onboard_sub_2,
                desc = R.string.onboard_desc_2
            ),
            OnboardingData(
                imageRes = R.drawable.onboarding_3,
                title = R.string.onboard_title_3,
                subtitle = R.string.onboard_sub_3,
                desc = R.string.onboard_desc_3
            )
        )

        // Setting Slider
        val viewPager = findViewById<ViewPager2>(R.id.viewPager)
        val tabLayout = findViewById<TabLayout>(R.id.tabLayout)
        val btnLoginPhone = findViewById<LinearLayout>(R.id.btn_login_phone)
        val btnLoginGoogle = findViewById<LinearLayout>(R.id.btn_login_google)

        val adapter = OnboardingAdapter(sliderData)
        viewPager.adapter = adapter

        TabLayoutMediator(tabLayout, viewPager) { _, _ -> }.attach()

        // LOGIKA AUTO SLIDE
        sliderHandler = Handler(Looper.getMainLooper())
        sliderRunnable = object : Runnable {
            override fun run() {
                val currentItem = viewPager.currentItem
                val totalItem = adapter.itemCount
                val nextItem = if (currentItem == totalItem - 1) 0 else currentItem + 1
                viewPager.setCurrentItem(nextItem, true)
                sliderHandler.postDelayed(this, 5000)
            }
        }
        sliderHandler.postDelayed(sliderRunnable, 5000)


        //  AKSI KLIK TOMBOL

        // MASUK DENGAN NO HP
        btnLoginPhone.setOnClickListener {
            val intent = Intent(this, LoginPhoneActivity::class.java)
            startActivity(intent)
        }

        // MASUK DENGAN GOOGLE
        btnLoginGoogle.setOnClickListener {
            showCustomToast("Menghubungkan ke Google...")

            // Simulasi Delay seolah-olah lagi login ke Google beneran
            Handler(Looper.getMainLooper()).postDelayed({

                // Ceritanya kita dapat email ini dari Google (Simulasi)
                val emailSimulasi = "aneke_7777@gmail.com"

                // CEK KE FIREBASE: APAKAH EMAIL INI SUDAH ADA?
                db.collection("users").document(emailSimulasi).get()
                    .addOnSuccessListener { document ->
                        if (document.exists()) {
                            // USER LAMA (Sudah Punya Akun)
                            // Suruh Masukkan PIN
                            val intent = Intent(this, LoginPinActivity::class.java)
                            intent.putExtra("METODE_LOGIN", "GOOGLE")
                            intent.putExtra("EMAIL_USER", emailSimulasi)
                            startActivity(intent)
                        } else {
                            // USER BARU (Belum Punya Akun)
                            // Langsung ke Form Pendaftaran
                            val intent = Intent(this, DaftarAkunActivity::class.java)
                            intent.putExtra("METODE_LOGIN", "GOOGLE")
                            intent.putExtra("USER_DATA", emailSimulasi)
                            startActivity(intent)
                        }
                    }
                    .addOnFailureListener { e ->
                        showCustomToast("Gagal koneksi: ${e.message}")
                    }

            }, 1500) // Jeda 1.5 detik
        }
    }

    // FUNGSI CUSTOM TOAST (PESAN DI ATAS)
    private fun showCustomToast(message: String) {
        val inflater = LayoutInflater.from(this)
        val layout = inflater.inflate(R.layout.layout_custom_toast, null)
        val text: TextView = layout.findViewById(R.id.toast_text)
        text.text = message

        val toast = Toast(applicationContext)
        toast.duration = Toast.LENGTH_SHORT
        // Setting Gravity ke TOP biar muncul di atas
        toast.setGravity(Gravity.TOP or Gravity.CENTER_HORIZONTAL, 0, 120)
        toast.view = layout
        toast.show()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::sliderHandler.isInitialized && ::sliderRunnable.isInitialized) {
            sliderHandler.removeCallbacks(sliderRunnable)
        }
    }
}

// DATA CLASS & ADAPTER
data class OnboardingData(
    val imageRes: Int,
    val title: Int,
    val subtitle: Int,
    val desc: Int
)

class OnboardingAdapter(private val items: List<OnboardingData>) :
    RecyclerView.Adapter<OnboardingAdapter.OnboardingViewHolder>() {

    inner class OnboardingViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val img = view.findViewById<ImageView>(R.id.iv_onboarding_bg)
        val title = view.findViewById<TextView>(R.id.tv_title)
        val subtitle = view.findViewById<TextView>(R.id.tv_subtitle)
        val desc = view.findViewById<TextView>(R.id.tv_desc)

        fun bind(data: OnboardingData) {
            img.setImageResource(data.imageRes)
            title.setText(data.title)
            subtitle.setText(data.subtitle)
            desc.setText(data.desc)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OnboardingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_onboarding, parent, false)
        return OnboardingViewHolder(view)
    }

    override fun onBindViewHolder(holder: OnboardingViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}