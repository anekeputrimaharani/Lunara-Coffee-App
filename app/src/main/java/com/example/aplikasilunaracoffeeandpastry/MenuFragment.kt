package com.example.aplikasilunaracoffeeandpastry

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.core.view.updateLayoutParams
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.button.MaterialButton
import java.text.NumberFormat
import java.util.Locale
import com.google.firebase.firestore.FirebaseFirestore

class MenuFragment : Fragment() {

    private lateinit var rvKategori: RecyclerView
    private lateinit var rvMenu: RecyclerView
    private lateinit var menuAdapter: MenuGridAdapter

    private lateinit var adapterKategori: KategoriAdapter

    private lateinit var layoutFloatingCart: LinearLayout
    private lateinit var tvCartTotal: TextView
    private lateinit var tvCartCount: TextView
    private lateinit var btnProses: MaterialButton

    private lateinit var bottomSheetLayout: View
    private lateinit var bottomSheetBehavior: BottomSheetBehavior<View>
    private lateinit var dimOverlay: View

    private lateinit var rvKeranjangSheet: RecyclerView
    private lateinit var tvSheetHeader: TextView
    private lateinit var btnHapusSemua: LinearLayout

    private lateinit var cartSheetAdapter: CartAdapter

    // LIST MENU
    private val allMenus = listOf(
        MenuModel(R.drawable.lunara_vanilla_cloud, R.drawable.detail_vanilla_cloud, R.string.lunara_vanilla_cloud, R.string.hrg_lunara_vanilla_cloud, R.string.desc_lunara_vanilla_cloud, "signature"),
        MenuModel(R.drawable.lunara_sunset_milk, R.drawable.detail_sunset_milk, R.string.lunara_sunset_milk, R.string.hrg_lunara_sunset_milk, R.string.desc_lunara_sunset_milk, "signature"),
        MenuModel(R.drawable.lunara_cocoa_cream, R.drawable.detail_lunara_cocoa_cream, R.string.lunara_cocoa_cream, R.string.hrg_lunara_cocoa_cream, R.string.desc_lunara_cocoa_cream, "signature"),
        MenuModel(R.drawable.lunara_matchago, R.drawable.detail_matchago, R.string.lunara_matchago, R.string.hrg_lunara_matchago, R.string.desc_lunara_matchago, "signature"),
        MenuModel(R.drawable.lunara_matcha_cheese, R.drawable.detail_matcha_cheese, R.string.lunara_matcha_cheese, R.string.hrg_lunara_matcha_cheese, R.string.desc_lunara_matcha_cheese, "signature"),
        MenuModel(R.drawable.lunara_coco_brew, R.drawable.detail_coco_brew, R.string.lunara_coco_brew, R.string.hrg_lunara_coco_brew, R.string.desc_lunara_coco_brew, "signature"),
        MenuModel(R.drawable.lunara_cinnamon_latte, R.drawable.detail_cinnamon_latte, R.string.lunara_cinnamon_latte, R.string.hrg_lunara_cinnamon_latte, R.string.desc_lunara_cinnamon_latte, "signature"),
        MenuModel(R.drawable.lunara_sea_salt_latte, R.drawable.detail_sea_salt_latte, R.string.lunara_sea_salt_latte, R.string.hrg_lunara_sea_salt_latte, R.string.desc_lunara_sea_salt_latte, "signature"),

        MenuModel(R.drawable.caffee_latte, R.drawable.detail_caffee_latte, R.string.caffe_latte, R.string.hrg_caffe_katte, R.string.desc_caffe_latte, "seri_kopi"),
        MenuModel(R.drawable.americano, R.drawable.detail_americano, R.string.americano, R.string.hrg_americano, R.string.desc_americano, "seri_kopi"),
        MenuModel(R.drawable.cappucino, R.drawable.detail_cappucino, R.string.cappucino, R.string.hrg_cappucino, R.string.desc_cappucino, "seri_kopi"),
        MenuModel(R.drawable.pistachio_latte, R.drawable.detail_pistachio_latte, R.string.pistachio_latte, R.string.hrg_pistachio_latte, R.string.desc_pistachio_latte, "seri_kopi"),
        MenuModel(R.drawable.tiramisu_latte, R.drawable.detail_tiramisu_latte, R.string.tiramisu_latte, R.string.hrg_tiramisu_latte, R.string.desc_tiramisu_latte, "seri_kopi"),
        MenuModel(R.drawable.espresso, R.drawable.detail_espresso, R.string.espresso, R.string.hrg_espresso, R.string.desc_espresso, "seri_kopi"),
        MenuModel(R.drawable.caramel_macchiato, R.drawable.detail_caramel_macchiato, R.string.caramel_macchiato, R.string.hrg_caramel_macchiato, R.string.desc_caramel_macchiato, "seri_kopi"),
        MenuModel(R.drawable.vanilla_latte, R.drawable.detail_vanilla_latte, R.string.vanilla_latte, R.string.hrg_vanilla_latte, R.string.desc_vanilla_latte, "seri_kopi"),

        MenuModel(R.drawable.matcha_latte, R.drawable.detail_matcha_latte, R.string.matcha_latte, R.string.hrg_matcha_latte, R.string.desc_matcha_latte, "seri_matcha"),
        MenuModel(R.drawable.pure_matcha, R.drawable.detail_pure_matcha, R.string.pure_matcha, R.string.hrg_pure_matcha, R.string.desc_pure_matcha, "seri_matcha"),
        MenuModel(R.drawable.strawberry_matcha_latte, R.drawable.detail_strawberry_matcha_latte, R.string.strawberry_matcha_latte, R.string.hrg_strawberry_matcha_latte, R.string.desc_strawberry_matcha_latte, "seri_matcha"),
        MenuModel(R.drawable.peach_matcha_latte, R.drawable.detail_peach_matcha_latte, R.string.peach_matcha_latte, R.string.hrg_peach_matcha_latte, R.string.desc_peach_matcha_latte, "seri_matcha"),
        MenuModel(R.drawable.matcha_caramel_latte, R.drawable.detail_matcha_caramel_latte, R.string.matcha_caramel_latte, R.string.hrg_matcha_caramel_latte, R.string.desc_matcha_caramel_latte, "seri_matcha"),
        MenuModel(R.drawable.lychee_matcha_latte, R.drawable.detail_lychee_matcha_latte, R.string.lychee_matcha_latte, R.string.hrg_lychee_matcha_latte, R.string.desc_lychee_matcha_latte, "seri_matcha"),
        MenuModel(R.drawable.matcha_ice_cream, R.drawable.detail_matcha_ice_cream, R.string.matcha_ice_cream, R.string.hrg_matcha_ice_cream, R.string.desc_matcha_ice_cream, "seri_matcha"),
        MenuModel(R.drawable.blueberry_matcha_latte, R.drawable.detail_blueberry_matcha_latte, R.string.blueberry_matcha_latte, R.string.hrg_blueberry_matcha_latte, R.string.desc_blueberry_matcha_latte, "seri_matcha"),

        MenuModel(R.drawable.choco_latte, R.drawable.detail_choco_latte, R.string.choco_latte, R.string.hrg_choco_latte, R.string.desc_choco_latte, "seri_cokelat"),
        MenuModel(R.drawable.choco_brownie_latte, R.drawable.detail_choco_brownie_latte, R.string.choco_brownie_latte, R.string.hrg_choco_brownie_latte, R.string.desc_choco_brownie_latte, "seri_cokelat"),
        MenuModel(R.drawable.strawberry_choco_latte, R.drawable.detail_strawberry_choco_latte, R.string.strawberry_choco_latte, R.string.hrg_strawberry_choco_latte, R.string.desc_strawberry_choco_latte, "seri_cokelat"),
        MenuModel(R.drawable.choco_caramel_almond, R.drawable.detail_choco_caramel_almond, R.string.choco_caramel_almond, R.string.hrg_choco_caramel_almond, R.string.desc_choco_caramel_almond, "seri_cokelat"),
        MenuModel(R.drawable.chocolate, R.drawable.detail_chocolate, R.string.chocolate, R.string.hrg_chocolate, R.string.desc_chocolate, "seri_cokelat"),
        MenuModel(R.drawable.choco_mint_latte, R.drawable.detail_choco_mint_latte, R.string.choco_mint_latte, R.string.hrg_choco_mint_latte, R.string.desc_choco_mint_latte, "seri_cokelat"),
        MenuModel(R.drawable.dark_choco_latte, R.drawable.detail_dark_choco_latte, R.string.dark_choco_latte, R.string.hrg_dark_choco_latte, R.string.desc_dark_choco_latte, "seri_cokelat"),
        MenuModel(R.drawable.choco_frappe, R.drawable.detail_choco_frappe, R.string.choco_frappe, R.string.hrg_choco_frappe, R.string.desc_choco_frappe, "seri_cokelat"),

        MenuModel(R.drawable.strawberry_smoothie, R.drawable.detail_strawberry_smoothie, R.string.strawberry_smoothie, R.string.hrg_strawberry_smoothie, R.string.desc_strawberry_smoothie, "non_kopi"),
        MenuModel(R.drawable.lychee_tea, R.drawable.detail_lychee_tea, R.string.lychee_tea, R.string.hrg_lychee_tea, R.string.desc_lychee_tea, "non_kopi"),
        MenuModel(R.drawable.lemon_tea, R.drawable.detail_lemon_tea, R.string.lemon_tea, R.string.hrg_lemon_tea, R.string.desc_lemon_tea, "non_kopi"),
        MenuModel(R.drawable.blueberry_smoothie, R.drawable.detail_blueberry_smoothie, R.string.blueberry_smoothie, R.string.hrg_blueberry_smoothie, R.string.desc_blueberry_smoothie, "non_kopi"),
        MenuModel(R.drawable.peach_tea, R.drawable.detail_peach_tea, R.string.peach_tea, R.string.hrg_peach_tea, R.string.desc_peach_tea, "non_kopi"),
        MenuModel(R.drawable.banana_smoothie, R.drawable.detail_banana_smoothie, R.string.banana_smoothie, R.string.hrg_banana_smoothie, R.string.desc_banana_smoothie, "non_kopi"),
        MenuModel(R.drawable.infused_water, R.drawable.detail_infused_water, R.string.infused_water, R.string.hrg_infused_water, R.string.desc_infused_water, "non_kopi"),
        MenuModel(R.drawable.mix_berries_smoothie, R.drawable.detail_mix_berries_smoothie, R.string.mix_berries_smoothie, R.string.hrg_mix_berries_smoothie, R.string.desc_mix_berries_smoothie, "non_kopi"),

        MenuModel(R.drawable.choco_breakfast_set, R.drawable.detail_choco_breakfast_set, R.string.choco_breakfast_set, R.string.hrg_choco_breakfast_set, R.string.desc_choco_breakfast_set, "paket_promo"),
        MenuModel(R.drawable.matcha_fudgy_set, R.drawable.detail_matcha_fudgy_set, R.string.matcha_fudgy_set, R.string.hrg_matcha_fudgy_set, R.string.desc_matcha_fudgy_set, "paket_promo"),
        MenuModel(R.drawable.amecheese_set, R.drawable.detail_amecheese_set, R.string.amecheese_set, R.string.hrg_amecheese_set, R.string.desc_amecheese_set, "paket_promo"),
        MenuModel(R.drawable.pink_green_theory, R.drawable.detail_pink_green_theory, R.string.pink_green_theory, R.string.hrg_pink_green_theory, R.string.desc_pink_green_theory, "paket_promo"),
        MenuModel(R.drawable.cinnamon_combo, R.drawable.detail_cinnamon_combo, R.string.cinnamon_combo, R.string.hrg_cinnamon_combo, R.string.desc_cinnamon_combo, "paket_promo"),
        MenuModel(R.drawable.pie_darkchoco_combo, R.drawable.detail_pie_darkchoco_combo, R.string.pie_darkchoco_combo, R.string.hrg_pie_darkchoco_combo, R.string.desc_pie_darkchoco_combo, "paket_promo"),
        MenuModel(R.drawable.almond_combo, R.drawable.detail_almond_combo, R.string.almond_combo, R.string.hrg_almond_combo, R.string.desc_almond_combo, "paket_promo"),
        MenuModel(R.drawable.cookie_and_choco_cream, R.drawable.detail_cookie_and_choco_cream, R.string.cookie_and_choco_cream, R.string.hrg_cookie_and_choco_cream, R.string.desc_cookie_and_choco_cream, "paket_promo"),

        MenuModel(R.drawable.mixed_fruit_yogurt, R.drawable.detail_mixed_fruit_yogurt, R.string.mixed_fruit_yogurt, R.string.hrg_mixed_fruit_yogurt, R.string.desc_mixed_fruit_yogurt, "menu_ramah_anak"),
        MenuModel(R.drawable.mini_banana_smoothie, R.drawable.detail_mini_banana_smoothie, R.string.mini_banana_smoothie, R.string.hrg_mini_banana_smoothie, R.string.desc_mini_banana_smoothie, "menu_ramah_anak"),
        MenuModel(R.drawable.mix_fruits_smoothie, R.drawable.detail_mix_fruit_smoothie, R.string.mix_fruit_smoothie, R.string.hrg_mix_fruit_smoothie, R.string.desc_mix_fruit_smoothie, "menu_ramah_anak"),
        MenuModel(R.drawable.mini_fresh_milk, R.drawable.detail_mini_fresh_milk, R.string.mini_fresh_milk, R.string.hrg_mini_fresh_milk, R.string.desc_mini_fresh_milk, "menu_ramah_anak"),
        MenuModel(R.drawable.infused_healthy_water, R.drawable.detail_infused_healthy_water, R.string.infused_healthy_water, R.string.hrg_infused_healthy_water, R.string.desc_infused_healthy_water, "menu_ramah_anak"),
        MenuModel(R.drawable.mini_choco_frappe, R.drawable.detail_mini_choco_frappe, R.string.mini_choco_frappe, R.string.hrg_mini_choco_frappe, R.string.desc_mini_choco_frappe, "menu_ramah_anak"),
        MenuModel(R.drawable.mini_mango_smoothie, R.drawable.detail_mini_mango_smoothie, R.string.mini_mango_smoothie, R.string.hrg_mini_mango_smoothie, R.string.desc_mini_mango_smoothie, "menu_ramah_anak"),
        MenuModel(R.drawable.mini_berries_milk_layer, R.drawable.detail_mini_berries_milk_layer, R.string.mini_berries_milk_layer, R.string.hrg_mini_berries_milk_layer, R.string.desc_mini_berries_milk_layer, "menu_ramah_anak"),

        MenuModel(R.drawable.coconut_strawberry_milk, R.drawable.detail_coconut_strawberry_milk, R.string.coconut_strawberry_milk, R.string.hrg_coconut_strawberry_milk, R.string.desc_coconut_strawberry_milk, "seri_kelapa"),
        MenuModel(R.drawable.coconut_milk_original, R.drawable.detail_coconut_milk_original, R.string.coconut_milk_original, R.string.hrg_coconut_milk_original, R.string.desc_coconut_milk_original, "seri_kelapa"),
        MenuModel(R.drawable.coconut_ice_cream_milk, R.drawable.detail_coconut_ice_cream_milk, R.string.coconut_ice_cream_milk, R.string.hrg_coconut_ice_cream_milk, R.string.desc_coconut_ice_cream_milk, "seri_kelapa"),
        MenuModel(R.drawable.coconut_blueberry_milk, R.drawable.detail_coconut_blueberry_milk, R.string.coconut_blueberry_milk, R.string.hrg_coconut_blueberry_milk, R.string.desc_coconut_blueberry_milk, "seri_kelapa"),
        MenuModel(R.drawable.coconut_caramel, R.drawable.detail_coconut_caramel, R.string.coconut_caramel, R.string.hrg_coconut_caramel, R.string.desc_coconut_caramel, "seri_kelapa"),
        MenuModel(R.drawable.pistachio_coconut_latte, R.drawable.detail_pistachio_coconut_latte, R.string.pistachio_coconut_latte, R.string.hrg_pistachio_coconut_latte, R.string.desc_pistachio_coconut_latte, "seri_kelapa"),
        MenuModel(R.drawable.choco_coconut, R.drawable.detail_choco_coconut, R.string.choco_coconut, R.string.hrg_choco_coconut, R.string.desc_choco_coconut, "seri_kelapa"),
        MenuModel(R.drawable.coco_green, R.drawable.detail_coco_green, R.string.coco_green, R.string.hrg_coco_green, R.string.desc_coco_green, "seri_kelapa"),

        MenuModel(R.drawable.plain_croissant, R.drawable.detail_plain_croissant, R.string.plain_croissant, R.string.hrg_plain_croissant, R.string.desc_plain_croissant, "seri_pastri"),
        MenuModel(R.drawable.choco_cromboloni, R.drawable.detail_choco_cromboloni, R.string.choco_cromboloni, R.string.hrg_choco_cromboloni, R.string.desc_choco_cromboloni, "seri_pastri"),
        MenuModel(R.drawable.apple_pie_with_ice_cream, R.drawable.detail_apple_pie_with_ice_cream, R.string.apple_pie_with_ice_cream, R.string.hrg_apple_pie_with_ice_cream, R.string.desc_apple_pie_with_ice_cream, "seri_pastri"),
        MenuModel(R.drawable.choco_eclair, R.drawable.detail_choco_eclair, R.string.choco_eclair, R.string.hrg_choco_eclair, R.string.desc_choco_eclair, "seri_pastri"),
        MenuModel(R.drawable.pistachio_croissant, R.drawable.detail_pistachio_croissant, R.string.pistachio_croissant, R.string.hrg_pistachio_croissant, R.string.desc_pistachio_croissant, "seri_pastri"),
        MenuModel(R.drawable.almond_donut, R.drawable.detail_almond_donut, R.string.almond_donut, R.string.hrg_almond_donut, R.string.desc_almond_donut, "seri_pastri"),
        MenuModel(R.drawable.cinnamon_roll, R.drawable.detail_cinnamon_roll, R.string.cinnamon_roll, R.string.hrg_cinnamon_roll, R.string.desc_cinnamon_roll, "seri_pastri"),
        MenuModel(R.drawable.choco_chunk_cookie, R.drawable.detail_choco_chunk_cookie, R.string.choco_chunk_cookie, R.string.hrg_choco_chunk_cookie, R.string.desc_choco_chunk_cookie, "seri_pastri"),

        MenuModel(R.drawable.brownies, R.drawable.detail_brownies, R.string.brownies, R.string.hrg_brownies, R.string.desc_brownies, "seri_kue"),
        MenuModel(R.drawable.red_velvet_cake_slice, R.drawable.detail_red_velvet, R.string.red_velvet_cake_slice, R.string.hrg_red_velvet_cake_slice, R.string.desc_red_velvet_cake_slice, "seri_kue"),
        MenuModel(R.drawable.choco_mint_cake_slice, R.drawable.detail_choco_mint, R.string.choco_mint_cake_slice, R.string.hrg_choco_mint_cake_slice, R.string.desc_choco_mint_cake_slice, "seri_kue"),
        MenuModel(R.drawable.strawberry_matcha_cake_slice, R.drawable.detail_strawberry_matcha, R.string.strawberry_matcha_cake_slice, R.string.hrg_strawberry_matcha_cake_slice, R.string.desc_strawberry_matcha_cake_slice, "seri_kue"),
        MenuModel(R.drawable.caramel_cheesecake, R.drawable.detail_caramel_cheesecake, R.string.caramel_cheesecake, R.string.hrg_caramel_cheesecake, R.string.desc_caramel_cheesecake, "seri_kue"),
        MenuModel(R.drawable.tiramisu_cake, R.drawable.detail_tiramisu_cake, R.string.tiramisu_cake, R.string.hrg_tiramisu_cake, R.string.desc_tiramisu_cake, "seri_kue"),
        MenuModel(R.drawable.blueberry_cake_slice, R.drawable.detail_blueberry_cake, R.string.blueberry_cake_slice, R.string.hrg_blueberry_cake_slice, R.string.desc_blueberry_cake_slice, "seri_kue"),
        MenuModel(R.drawable.choco_drizzle_berries_cupcake, R.drawable.detail_choco_drizzle_berries_cupcake, R.string.choco_drizzle_berries_cupcake, R.string.hrg_choco_drizzle_berries_cupcake, R.string.desc_choco_drizzle_berries_cupcake, "seri_kue")
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_menu, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etSearch = view.findViewById<EditText>(R.id.et_search)
        val placeholder = view.findViewById<LinearLayout>(R.id.ll_search_placeholder)
        rvKategori = view.findViewById(R.id.rv_kategori)
        rvMenu = view.findViewById(R.id.rv_menu_grid)

        layoutFloatingCart = view.findViewById(R.id.layout_floating_cart)
        tvCartTotal = view.findViewById(R.id.tv_cart_total)
        tvCartCount = view.findViewById(R.id.tv_cart_count)
        btnProses = view.findViewById(R.id.btn_proses_pesanan)

        dimOverlay = view.findViewById(R.id.view_dim_overlay)
        bottomSheetLayout = view.findViewById(R.id.bottom_sheet_layout)

        rvKeranjangSheet = view.findViewById(R.id.rv_keranjang)
        tvSheetHeader = view.findViewById(R.id.tv_total_barang_header)
        btnHapusSemua = view.findViewById(R.id.btn_hapus_semua)

        bottomSheetBehavior = BottomSheetBehavior.from(bottomSheetLayout)
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
        bottomSheetBehavior.skipCollapsed = true
        bottomSheetLayout.elevation = 30f * resources.displayMetrics.density

        bottomSheetBehavior.addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                if (newState == BottomSheetBehavior.STATE_HIDDEN) dimOverlay.visibility = View.GONE
                else dimOverlay.visibility = View.VISIBLE
            }
            override fun onSlide(bottomSheet: View, slideOffset: Float) {
                if (slideOffset >= 0) dimOverlay.alpha = slideOffset
            }
        })

        dimOverlay.setOnClickListener {
            bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
        }

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (s.isNullOrEmpty()) placeholder.visibility = View.VISIBLE
                else placeholder.visibility = View.GONE
                filterMenu(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        setupDataKategori()

        // LOGIKA TANGKAP PESAN DARI BERANDA
        val sharedPrefNav = requireActivity().getSharedPreferences("NAV_DATA", android.content.Context.MODE_PRIVATE)
        val targetKategori = sharedPrefNav.getString("target_kategori", null)

        if (targetKategori != null) {
            // Inisialisasi adapter menu dengan kategori target (misal: paket_promo)
            val menuTerfilter = allMenus.filter { it.kategori == targetKategori }
            menuAdapter = MenuGridAdapter(menuTerfilter) { menuYangDiklik ->
                val intent = Intent(context, DetailMenuActivity::class.java)
                intent.putExtra("extra_menu", menuYangDiklik)
                startActivity(intent)
            }
            rvMenu.layoutManager = GridLayoutManager(context, 2)
            rvMenu.adapter = menuAdapter

            // Tandai Sidebar Kategori sebagai dipilih
            adapterKategori.pilihKategoriById(targetKategori)

            // Geser sidebar ke posisi kategori tersebut agar terlihat oleh user
            val pos = adapterKategori.getPositionById(targetKategori)
            if (pos != -1) rvKategori.scrollToPosition(pos)

            // Hapus titipan agar tidak terbuka otomatis lagi nanti
            sharedPrefNav.edit().remove("target_kategori").apply()
        } else {
            // Jika tidak ada titipan, jalankan menu awal (Signature) seperti biasa
            setupMenuAwal()
        }

        layoutFloatingCart.setOnClickListener {
            if (bottomSheetBehavior.state == BottomSheetBehavior.STATE_HIDDEN) {
                siapkanDataSheet()
                layoutFloatingCart.post {
                    val tinggiPanel = layoutFloatingCart.height
                    bottomSheetLayout.updateLayoutParams<CoordinatorLayout.LayoutParams> {
                        bottomMargin = if (tinggiPanel > 0) tinggiPanel else (80 * resources.displayMetrics.density).toInt()
                    }
                    bottomSheetBehavior.state = BottomSheetBehavior.STATE_EXPANDED
                }
            } else {
                bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
            }
        }

        btnHapusSemua.setOnClickListener {
            KeranjangManager.hapusSemua()
            updateUIKeranjang()
            siapkanDataSheet()
            showCustomToast("Keranjang dikosongkan")
            if (::menuAdapter.isInitialized) menuAdapter.notifyDataSetChanged()
            bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
        }

        btnProses.setOnClickListener {
            val sharedPref = requireActivity().getSharedPreferences("USER_DATA", android.content.Context.MODE_PRIVATE)
            val noHp = sharedPref.getString("no_hp", "")
            if (noHp.isNullOrEmpty()) {
                showCustomToast("Yuk, login dulu untuk memproses pesanan! ")
                startActivity(Intent(requireContext(), WelcomeActivity::class.java))
            } else {
                startActivity(Intent(context, CheckoutActivity::class.java))
            }
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (bottomSheetBehavior.state == BottomSheetBehavior.STATE_EXPANDED) {
                    bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
                } else {
                    isEnabled = false
                    requireActivity().onBackPressed()
                }
            }
        })

        updateUIKeranjang()
    }

    override fun onResume() {
        super.onResume()
        updateUIKeranjang()
        if (::menuAdapter.isInitialized) menuAdapter.notifyDataSetChanged()
        if (::cartSheetAdapter.isInitialized) cartSheetAdapter.notifyDataSetChanged()
        if (::tvSheetHeader.isInitialized) tvSheetHeader.text = "${KeranjangManager.getTotalItemCount()} Barang"
    }

    private fun siapkanDataSheet() {
        val totalItem = KeranjangManager.getTotalItemCount()
        tvSheetHeader.text = "$totalItem Barang"
        cartSheetAdapter = CartAdapter(
            listPesanan = KeranjangManager.getListPesanan(),
            onEditClick = { item, posisi ->
                val intent = Intent(context, DetailMenuActivity::class.java)
                intent.putExtra("extra_menu", item.menu)
                intent.putExtra("is_edit_mode", true)
                intent.putExtra("edit_position", posisi)
                intent.putExtra("current_qty", item.jumlah)
                intent.putExtra("current_notes", item.catatan)
                startActivity(intent)
            },
            onUpdate = {
                updateUIKeranjang()
                if (::menuAdapter.isInitialized) menuAdapter.notifyDataSetChanged()
                tvSheetHeader.text = "${KeranjangManager.getTotalItemCount()} Barang"
                if (KeranjangManager.getTotalItemCount() == 0) bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
            }
        )
        rvKeranjangSheet.layoutManager = LinearLayoutManager(context)
        rvKeranjangSheet.adapter = cartSheetAdapter
    }

    private fun setupDataKategori() {
        val listKategori = listOf(
            KategoriModel("signature", "Signature Lunara", R.drawable.icon_signature_active, R.drawable.icon_signature_inactive, true),
            KategoriModel("seri_kopi", "Seri Kopi", R.drawable.icon_serikopi_active, R.drawable.icon_serikopi_inactive),
            KategoriModel("seri_matcha", "Seri\nMatcha", R.drawable.icon_serimatcha_active, R.drawable.icon_serimatcha_inactive),
            KategoriModel("seri_cokelat", "Seri\nCokelat", R.drawable.icon_sericokelat_active, R.drawable.icon_sericokelat_inactive),
            KategoriModel("non_kopi", "Non-Kopi", R.drawable.icon_nonkopi_active, R.drawable.icon_nonkopi_inactive),
            KategoriModel("paket_promo", "Paket\nPromo", R.drawable.icon_paketpromo_active, R.drawable.icon_paketpromo_inactive),
            KategoriModel("menu_ramah_anak", "Menu\nRamah Anak", R.drawable.icon_menuramahanak_active, R.drawable.icon_menuramahanak_inactive),
            KategoriModel("seri_kelapa", "Seri\nKelapa", R.drawable.icon_serikelapa_active, R.drawable.icon_serikelapa_inactive),
            KategoriModel("seri_pastri", "Seri\nPastri", R.drawable.icon_seripastri_active, R.drawable.icon_seripastri_inactive),
            KategoriModel("seri_kue", "Seri Kue", R.drawable.icon_serikue_active, R.drawable.icon_serikue_inactive)
        )

        // Simpan ke variabel global
        adapterKategori = KategoriAdapter(listKategori) { kategoriDipilih ->
            val menuTerfilter = allMenus.filter { it.kategori == kategoriDipilih.id }
            menuAdapter.updateData(menuTerfilter)
        }

        rvKategori.layoutManager = LinearLayoutManager(context)
        rvKategori.adapter = adapterKategori
    }

    private fun setupMenuAwal() {
        val menuAwal = allMenus.filter { it.kategori == "signature" }
        menuAdapter = MenuGridAdapter(menuAwal) { menuYangDiklik ->
            val intent = Intent(context, DetailMenuActivity::class.java)
            intent.putExtra("extra_menu", menuYangDiklik)
            startActivity(intent)
        }
        rvMenu.layoutManager = GridLayoutManager(context, 2)
        rvMenu.adapter = menuAdapter
    }

    //  Logika Smart Search Navigasi
    private fun filterMenu(query: String) {
        if (query.isEmpty()) {
            // Jika hapus pencarian, balikkan ke kategori default (Signature)
            val menuDefault = allMenus.filter { it.kategori == "signature" }
            menuAdapter.updateData(menuDefault)
            adapterKategori.pilihKategoriById("signature")
            rvKategori.smoothScrollToPosition(0)
            return
        }

        val filteredList = allMenus.filter {
            getString(it.nama).contains(query, ignoreCase = true)
        }

        if (::menuAdapter.isInitialized) {
            menuAdapter.updateData(filteredList)

            // LOGIKA PINDAH KATEGORI OTOMATIS
            if (filteredList.isNotEmpty()) {
                val kategoriIdTerdeteksi = filteredList[0].kategori

                // Pindahkan seleksi di Sidebar Kategori
                adapterKategori.pilihKategoriById(kategoriIdTerdeteksi)

                // Scroll otomatis biar user tau kategorinya berubah
                val index = adapterKategori.getPositionById(kategoriIdTerdeteksi)
                if (index != -1) {
                    rvKategori.smoothScrollToPosition(index)
                }
            }
        }
    }

    private fun updateUIKeranjang() {
        val totalItem = KeranjangManager.getTotalItemCount()
        val totalHarga = KeranjangManager.getTotalBelanja()
        if (totalItem > 0) {
            layoutFloatingCart.visibility = View.VISIBLE
            tvCartCount.text = totalItem.toString()
            tvCartTotal.text = formatRupiah(totalHarga)
        } else {
            layoutFloatingCart.visibility = View.GONE
            if (::bottomSheetBehavior.isInitialized && bottomSheetBehavior.state == BottomSheetBehavior.STATE_EXPANDED) {
                bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
            }
        }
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

    private fun formatRupiah(number: Int): String {
        val localeID = Locale("in", "ID")
        val formatRupiah = NumberFormat.getCurrencyInstance(localeID)
        formatRupiah.maximumFractionDigits = 0
        return formatRupiah.format(number)
    }
}