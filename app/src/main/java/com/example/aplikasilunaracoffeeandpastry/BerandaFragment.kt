package com.example.aplikasilunaracoffeeandpastry

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.MarginPageTransformer
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.google.firebase.firestore.FirebaseFirestore

class BerandaFragment : Fragment() {

    private val sliderHandler = Handler(Looper.getMainLooper())
    private lateinit var sliderRunnable: Runnable

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_beranda, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Logika update poin
        listenPoinUser(view)

        // (AUTO SLIDE)
        val daftarPromo = listOf(
            R.drawable.promo_4_beranda,
            R.drawable.promo_1_beranda,
            R.drawable.promo_3_beranda,
            R.drawable.promo_2_beranda
        )

        val viewPager = view.findViewById<ViewPager2>(R.id.vp_promo_banner)
        val tabLayout = view.findViewById<TabLayout>(R.id.tab_indicator)

        val adapter = PromoAdapter(daftarPromo)
        viewPager.adapter = adapter
        viewPager.setPageTransformer(MarginPageTransformer(40))

        TabLayoutMediator(tabLayout, viewPager) { _, _ -> }.attach()

        sliderRunnable = Runnable {
            val currentItem = viewPager.currentItem
            val totalItem = adapter.itemCount
            val nextItem = if (currentItem == totalItem - 1) 0 else currentItem + 1
            viewPager.setCurrentItem(nextItem, true)
            sliderHandler.postDelayed(sliderRunnable, 5000)
        }
        sliderHandler.postDelayed(sliderRunnable, 5000)

        // data menu terlaris
        val daftarMenu = listOf(
            MenuModel(R.drawable.caffee_latte, R.drawable.detail_caffee_latte, R.string.caffe_latte, R.string.hrg_caffe_katte, R.string.desc_caffe_latte),
            MenuModel(R.drawable.matcha_latte, R.drawable.detail_matcha_latte, R.string.matcha_latte, R.string.hrg_matcha_latte, R.string.desc_matcha_latte),
            MenuModel(R.drawable.choco_latte, R.drawable.detail_choco_latte, R.string.choco_latte, R.string.hrg_choco_latte, R.string.desc_choco_latte),
            MenuModel(R.drawable.lunara_matchago, R.drawable.detail_matchago, R.string.lunara_matchago, R.string.hrg_lunara_matchago, R.string.desc_lunara_matchago),
            MenuModel(R.drawable.lunara_cocoa_cream, R.drawable.detail_lunara_cocoa_cream, R.string.lunara_cocoa_cream, R.string.hrg_lunara_cocoa_cream, R.string.desc_lunara_cocoa_cream)
        )

        val rvMenu = view.findViewById<RecyclerView>(R.id.rv_menu_laris)
        rvMenu.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)


        rvMenu.adapter = MenuAdapter(daftarMenu) { menuTerpilih ->
            val intent = Intent(requireContext(), DetailMenuActivity::class.java)
            intent.putExtra("extra_menu", menuTerpilih)
            startActivity(intent)
        }

        // data diskon
        val daftarDiskon = listOf(
            DiskonModel(R.drawable.diskon_30_persen, "Diskon Semua Menu 30%", "Min. pembelian 90rb. Diskon maks. 43rb.", "Persediaan terbatas", 1, "ALL_MENU", 30, 90000, 43000),
            DiskonModel(R.drawable.diskon_20_persen, "Diskon Menu Signature", "Min. pembelian 35rb. Diskon maks. 10rb", "Berlaku s/d 25 Februari", 2, "SIGNATURE", 20, 35000, 10000),
            DiskonModel(R.drawable.diskon_15_persen, "Diskon Tiap Akhir Bulan", "Berlaku tiap 25–29. Min 50rb", "Unlimited", 3, "DATE_SPECIAL", 15, 50000, 20000)
        )

        val rvDiskon = view.findViewById<RecyclerView>(R.id.rv_diskon)
        rvDiskon.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        rvDiskon.adapter = DiskonAdapter(daftarDiskon, false) { showCustomToast("Gunakan voucher ini saat Checkout!") }

        // data rekomendasi paket
        val daftarPaket = listOf(
            PaketModel(
                R.drawable.choco_breakfast_set,
                R.drawable.detail_choco_breakfast_set,
                R.string.choco_breakfast_set,
                R.string.desc_choco_breakfast_set,
                R.string.hrg_choco_breakfast_set
            ),
            PaketModel(
                R.drawable.matcha_fudgy_set,
                R.drawable.detail_matcha_fudgy_set,
                R.string.matcha_fudgy_set,
                R.string.desc_matcha_fudgy_set,
                R.string.hrg_matcha_fudgy_set
            ),
            PaketModel(
                R.drawable.amecheese_set,
                R.drawable.detail_amecheese_set,
                R.string.amecheese_set,
                R.string.desc_amecheese_set,
                R.string.hrg_amecheese_set
            )
        )

        val rvPaket = view.findViewById<RecyclerView>(R.id.rv_paket_rekomen)
        rvPaket.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)

        // klik untuk menu_paket
        rvPaket.adapter = PaketAdapter(daftarPaket) { paketTerpilih ->
            val intent = Intent(requireContext(), DetailMenuActivity::class.java)

            // Bungkus data paket ke MenuModel secara lengkap
            val menuModelPaket = MenuModel(
                paketTerpilih.image,
                paketTerpilih.imageDetail,
                paketTerpilih.nama,
                paketTerpilih.harga,
                paketTerpilih.desc,
                "paket_promo"
            )

            intent.putExtra("extra_menu", menuModelPaket)
            startActivity(intent)
        }

        // data promo bank
        val daftarBank = listOf(
            BankPromoModel(R.drawable.bca_promo, R.string.debit_bca, R.string.periode_promo_bank),
            BankPromoModel(R.drawable.mandiri_promo, R.string.debit_mandiri, R.string.periode_promo_bank),
            BankPromoModel(R.drawable.jago_promo, R.string.debit_bank_jago, R.string.periode_promo_bank)
        )

        val rvBank = view.findViewById<RecyclerView>(R.id.rv_bank_promo)
        rvBank.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        rvBank.adapter = BankPromoAdapter(daftarBank)

        // LOGIKA NAVIGASI DENGAN CEK LOGIN

        // 1. Klik Kontainer Poin -> Cek Login & Pindah Tab
        view.findViewById<View>(R.id.card_poin_section).setOnClickListener {
            val sharedPrefUser = requireActivity().getSharedPreferences("USER_DATA", Context.MODE_PRIVATE)
            val noHp = sharedPrefUser.getString("no_hp", "")

            if (noHp.isNullOrEmpty()) {
                // Skenario Belum Login: Bawa ke WelcomeActivity
                showCustomToast("Yuk, login dulu untuk melihat hadiah menarik! 🎁")
                startActivity(Intent(requireContext(), WelcomeActivity::class.java))
            } else {
                // Skenario Sudah Login: Pindah ke Tab Hadiah di MainActivity
                val bottomNav = (activity as? MainActivity)?.findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottom_navigation)

                bottomNav?.selectedItemId = R.id.nav_hadiah
            }
        }

        // 2. Klik Lihat Semua Paket -> Ke MenuFragment (Kategori paket_promo)
        view.findViewById<TextView>(R.id.tv_lihat_semua_rekomenPaket).setOnClickListener {
            val sharedPref = requireActivity().getSharedPreferences("NAV_DATA", Context.MODE_PRIVATE)
            sharedPref.edit().putString("target_kategori", "paket_promo").apply()
            (activity as? MainActivity)?.navigasiKeMenu()
        }
    }

    private fun listenPoinUser(view: View) {
        val sharedPref = requireActivity().getSharedPreferences("USER_DATA", Context.MODE_PRIVATE)
        val noHp = sharedPref.getString("no_hp", "") ?: ""

        if (noHp.isNotEmpty()) {
            val db = FirebaseFirestore.getInstance()
            db.collection("users").document(noHp)
                .addSnapshotListener { snapshot, e ->
                    if (e != null) return@addSnapshotListener

                    if (snapshot != null && snapshot.exists()) {
                        val poinSekarang = snapshot.getLong("poin") ?: 0
                        val namaUser = snapshot.getString("nama_panggilan") ?: "Tamu"

                        view.findViewById<TextView>(R.id.jumlah_poin)?.text = "$poinSekarang"
                        view.findViewById<TextView>(R.id.tv_greeting)?.text = "Hi, $namaUser!"
                    }
                }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        sliderHandler.removeCallbacks(sliderRunnable)
    }

    private fun showCustomToast(message: String) {
        if (context == null) return
        val inflater = LayoutInflater.from(requireContext())
        val layout = inflater.inflate(R.layout.layout_custom_toast, null)
        layout.findViewById<TextView>(R.id.toast_text).text = message
        val toast = Toast(requireContext())
        toast.duration = Toast.LENGTH_SHORT
        toast.setGravity(Gravity.TOP or Gravity.CENTER_HORIZONTAL, 0, 120)
        toast.view = layout
        toast.show()
    }
}