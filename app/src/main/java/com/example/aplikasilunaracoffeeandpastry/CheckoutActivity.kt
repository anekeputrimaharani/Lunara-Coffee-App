package com.example.aplikasilunaracoffeeandpastry

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.card.MaterialCardView

class CheckoutActivity : AppCompatActivity() {

    private lateinit var headerLayout: LinearLayout

    // Kartu Pickup
    private lateinit var tabPickupContainer: FrameLayout
    private lateinit var tabPickupShadow: MaterialCardView
    private lateinit var tabPickupMain: MaterialCardView
    private lateinit var tvPickupTitle: TextView
    private lateinit var tvPickupDesc: TextView

    // Kartu Dine In
    private lateinit var tabDineInContainer: FrameLayout
    private lateinit var tabDineInShadow: MaterialCardView
    private lateinit var tabDineInMain: MaterialCardView
    private lateinit var tvDineInTitle: TextView
    private lateinit var tvDineInDesc: TextView

    // Kartu Delivery
    private lateinit var tabDeliveryContainer: FrameLayout
    private lateinit var tabDeliveryShadow: MaterialCardView
    private lateinit var tabDeliveryMain: MaterialCardView
    private lateinit var tvDeliveryTitle: TextView
    private lateinit var tvDeliveryDesc: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_checkout)

        initViews()

        // Setup Klik
        tabPickupContainer.setOnClickListener { switchTab("PICKUP") }
        tabDineInContainer.setOnClickListener { switchTab("DINE_IN") }
        tabDeliveryContainer.setOnClickListener { switchTab("DELIVERY") }

        val btnBack = findViewById<ImageView>(R.id.btn_back)
        btnBack.setOnClickListener { finish() }

        // Default Load
        switchTab("PICKUP")
    }

    // proses inisialisasi seluruh komponen UI yang akan digunakan
    private fun initViews() {
        headerLayout = findViewById(R.id.header_layout)

        tabPickupContainer = findViewById(R.id.tab_pickup_container)
        tabPickupShadow = findViewById(R.id.tab_pickup_shadow)
        tabPickupMain = findViewById(R.id.tab_pickup_main)
        tvPickupTitle = findViewById(R.id.tv_pickup_title)
        tvPickupDesc = findViewById(R.id.tv_pickup_desc)

        tabDineInContainer = findViewById(R.id.tab_dinein_container)
        tabDineInShadow = findViewById(R.id.tab_dinein_shadow)
        tabDineInMain = findViewById(R.id.tab_dinein_main)
        tvDineInTitle = findViewById(R.id.tv_dinein_title)
        tvDineInDesc = findViewById(R.id.tv_dinein_desc)

        tabDeliveryContainer = findViewById(R.id.tab_delivery_container)
        tabDeliveryShadow = findViewById(R.id.tab_delivery_shadow)
        tabDeliveryMain = findViewById(R.id.tab_delivery_main)
        tvDeliveryTitle = findViewById(R.id.tv_delivery_title)
        tvDeliveryDesc = findViewById(R.id.tv_delivery_desc)
    }

    private fun switchTab(mode: String) {
        val selectedFragment: Fragment

        // Warna Background Header
        val bgYellow = Color.parseColor("#FFF9C4")
        val bgBlue = Color.parseColor("#E1F5FE")
        val bgGreen = Color.parseColor("#E8F5E9")

        // Warna Teks
        val textInactive = Color.parseColor("#9E9E9E")

        when (mode) {
            "PICKUP" -> {
                // 1. Ubah Warna Header Utama
                headerLayout.setBackgroundColor(bgYellow)

                // 2. Aktifkan Tab Pickup
                activateTab(
                    shadow = tabPickupShadow,
                    main = tabPickupMain,
                    title = tvPickupTitle,
                    desc = tvPickupDesc,
                    shadowColor = Color.parseColor("#F9E79F"), // Kuning Tua (Shadow)
                    textColor = Color.parseColor("#BCAA28") // Teks Kuning
                )

                // 3. Nonaktifkan Tab Lain (Tetap Putih)
                deactivateTab(tabDineInShadow, tabDineInMain, tvDineInTitle, tvDineInDesc, textInactive)
                deactivateTab(tabDeliveryShadow, tabDeliveryMain, tvDeliveryTitle, tvDeliveryDesc, textInactive)

                selectedFragment = CheckoutPickupFragment()
            }
            "DINE_IN" -> {
                headerLayout.setBackgroundColor(bgBlue)

                activateTab(
                    shadow = tabDineInShadow,
                    main = tabDineInMain,
                    title = tvDineInTitle,
                    desc = tvDineInDesc,
                    shadowColor = Color.parseColor("#B3E5FC"), // Biru Tua (Shadow)
                    textColor = Color.parseColor("#0288D1") // Teks Biru
                )

                deactivateTab(tabPickupShadow, tabPickupMain, tvPickupTitle, tvPickupDesc, textInactive)
                deactivateTab(tabDeliveryShadow, tabDeliveryMain, tvDeliveryTitle, tvDeliveryDesc, textInactive)

                selectedFragment = CheckoutDineInFragment()
            }
            "DELIVERY" -> {
                headerLayout.setBackgroundColor(bgGreen)

                activateTab(
                    shadow = tabDeliveryShadow,
                    main = tabDeliveryMain,
                    title = tvDeliveryTitle,
                    desc = tvDeliveryDesc,
                    shadowColor = Color.parseColor("#C8E6C9"), // Hijau Tua (Shadow)
                    textColor = Color.parseColor("#388E3C") // Teks Hijau
                )

                deactivateTab(tabPickupShadow, tabPickupMain, tvPickupTitle, tvPickupDesc, textInactive)
                deactivateTab(tabDineInShadow, tabDineInMain, tvDineInTitle, tvDineInDesc, textInactive)

                selectedFragment = CheckoutDeliveryFragment()
            }
            else -> return
        }

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, selectedFragment)
            .commit()
    }

    private fun activateTab(
        shadow: MaterialCardView,
        main: MaterialCardView,
        title: TextView,
        desc: TextView,
        shadowColor: Int,
        textColor: Int
    ) {
        // Kartu Belakang (Shadow) Muncul & Berwarna
        shadow.visibility = View.VISIBLE
        shadow.setCardBackgroundColor(shadowColor)

        // Kartu Depan: PUTIH & Lebih Tinggi (60dp)
        main.setCardBackgroundColor(Color.WHITE)
        val params = main.layoutParams
        params.height = dpToPx(60)
        main.layoutParams = params

        // Z-Index Tinggi (Supaya di atas shadow tab sebelah)
        (main.parent as View).translationZ = 10f

        title.setTextColor(textColor)
        desc.setTextColor(textColor)
    }

    private fun deactivateTab(
        shadow: MaterialCardView,
        main: MaterialCardView,
        title: TextView,
        desc: TextView,
        textColor: Int
    ) {
        // Kartu Belakang Hilang
        shadow.visibility = View.GONE
        main.setCardBackgroundColor(Color.WHITE)

        val params = main.layoutParams
        params.height = dpToPx(50)
        main.layoutParams = params

        // Z-Index Rendah
        (main.parent as View).translationZ = 0f

        title.setTextColor(textColor)
        desc.setTextColor(textColor)
    }

    private fun dpToPx(dp: Int): Int {
        val density = resources.displayMetrics.density
        return (dp * density).toInt()
    }
}