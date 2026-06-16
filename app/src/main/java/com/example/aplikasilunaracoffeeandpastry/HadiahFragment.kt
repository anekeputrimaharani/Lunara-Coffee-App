package com.example.aplikasilunaracoffeeandpastry

import android.content.Context
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

data class KategoriHadiah(val id: String, val text: String)

class HadiahFragment : Fragment() {

    private lateinit var hadiahAdapter: HadiahAdapter
    private lateinit var tvCategoryTitle: TextView

    //  LIST HADIAH
    private val allHadiah = listOf(
        // Kategori: Signature (id: "signature")
        HadiahModel(R.drawable.lunara_vanilla_cloud, R.string.lunara_vanilla_cloud, R.string.poin_lunara_vanilla_cloud, "signature"),
        HadiahModel(R.drawable.lunara_sunset_milk, R.string.lunara_sunset_milk, R.string.poin_lunara_sunset_milk, "signature"),
        HadiahModel(R.drawable.lunara_cocoa_cream, R.string.lunara_cocoa_cream, R.string.poin_lunara_cocoa_cream, "signature"),
        HadiahModel(R.drawable.lunara_matchago, R.string.lunara_matchago, R.string.poin_lunara_matchago, "signature"),
        HadiahModel(R.drawable.lunara_matcha_cheese, R.string.lunara_matcha_cheese, R.string.poin_lunara_matcha_cheese, "signature"),
        HadiahModel(R.drawable.lunara_coco_brew, R.string.lunara_coco_brew, R.string.poin_lunara_coco_brew, "signature"),
        HadiahModel(R.drawable.lunara_cinnamon_latte, R.string.lunara_cinnamon_latte, R.string.poin_lunara_cinnamon_latte, "signature"),
        HadiahModel(R.drawable.lunara_sea_salt_latte, R.string.lunara_sea_salt_latte, R.string.poin_lunara_sea_salt_latte, "signature"),

        // Kategori: Seri Kopi (id: "seri_kopi")
        HadiahModel(R.drawable.caffee_latte, R.string.caffe_latte, R.string.poin_caffe_katte, "seri_kopi"),
        HadiahModel(R.drawable.americano, R.string.americano, R.string.poin_americano, "seri_kopi"),
        HadiahModel(R.drawable.cappucino, R.string.cappucino, R.string.poin_cappucino, "seri_kopi"),
        HadiahModel(R.drawable.pistachio_latte, R.string.pistachio_latte, R.string.poin_pistachio_latte, "seri_kopi"),
        HadiahModel(R.drawable.tiramisu_latte, R.string.tiramisu_latte, R.string.poin_tiramisu_latte, "seri_kopi"),
        HadiahModel(R.drawable.espresso, R.string.espresso, R.string.poin_espresso, "seri_kopi"),
        HadiahModel(R.drawable.caramel_macchiato, R.string.caramel_macchiato, R.string.poin_caramel_macchiato, "seri_kopi"),
        HadiahModel(R.drawable.vanilla_latte, R.string.vanilla_latte, R.string.poin_vanilla_latte, "seri_kopi"),

        // Kategori: Seri Matcha (id: "seri_matcha")
        HadiahModel(R.drawable.matcha_latte, R.string.matcha_latte, R.string.poin_matcha_latte, "seri_matcha"),
        HadiahModel(R.drawable.pure_matcha, R.string.pure_matcha, R.string.poin_pure_matcha, "seri_matcha"),
        HadiahModel(R.drawable.strawberry_matcha_latte, R.string.strawberry_matcha_latte, R.string.poin_strawberry_matcha_latte, "seri_matcha"),
        HadiahModel(R.drawable.peach_matcha_latte, R.string.peach_matcha_latte, R.string.poin_peach_matcha_latte, "seri_matcha"),
        HadiahModel(R.drawable.matcha_caramel_latte, R.string.matcha_caramel_latte, R.string.poin_matcha_caramel_latte, "seri_matcha"),
        HadiahModel(R.drawable.lychee_matcha_latte, R.string.lychee_matcha_latte, R.string.poin_lychee_matcha_latte, "seri_matcha"),
        HadiahModel(R.drawable.matcha_ice_cream, R.string.matcha_ice_cream, R.string.poin_matcha_ice_cream, "seri_matcha"),
        HadiahModel(R.drawable.blueberry_matcha_latte, R.string.blueberry_matcha_latte, R.string.poin_blueberry_matcha_latte, "seri_matcha"),

        // Kategori: Seri Cokelat (id: "seri_cokelat")
        HadiahModel(R.drawable.choco_latte, R.string.choco_latte, R.string.poin_choco_latte, "seri_cokelat"),
        HadiahModel(R.drawable.choco_brownie_latte, R.string.choco_brownie_latte, R.string.poin_choco_brownie_latte, "seri_cokelat"),
        HadiahModel(R.drawable.strawberry_choco_latte, R.string.strawberry_choco_latte, R.string.poin_strawberry_choco_latte, "seri_cokelat"),
        HadiahModel(R.drawable.choco_caramel_almond, R.string.choco_caramel_almond, R.string.poin_choco_caramel_almond, "seri_cokelat"),
        HadiahModel(R.drawable.chocolate, R.string.chocolate, R.string.poin_chocolate, "seri_cokelat"),
        HadiahModel(R.drawable.choco_mint_latte, R.string.choco_mint_latte, R.string.poin_choco_mint_latte, "seri_cokelat"),
        HadiahModel(R.drawable.dark_choco_latte, R.string.dark_choco_latte, R.string.poin_dark_choco_latte, "seri_cokelat"),
        HadiahModel(R.drawable.choco_frappe, R.string.choco_frappe, R.string.poin_choco_frappe, "seri_cokelat"),

        // Kategori: Non-Kopi (id: "non_kopi")
        HadiahModel(R.drawable.strawberry_smoothie, R.string.strawberry_smoothie, R.string.poin_strawberry_smoothie, "non_kopi"),
        HadiahModel(R.drawable.lychee_tea, R.string.lychee_tea, R.string.poin_lychee_tea, "non_kopi"),
        HadiahModel(R.drawable.lemon_tea, R.string.lemon_tea, R.string.poin_lemon_tea, "non_kopi"),
        HadiahModel(R.drawable.blueberry_smoothie, R.string.blueberry_smoothie, R.string.poin_blueberry_smoothie, "non_kopi"),
        HadiahModel(R.drawable.peach_tea, R.string.peach_tea, R.string.poin_peach_tea, "non_kopi"),
        HadiahModel(R.drawable.banana_smoothie, R.string.banana_smoothie, R.string.poin_banana_smoothie, "non_kopi"),
        HadiahModel(R.drawable.infused_water, R.string.infused_water, R.string.poin_infused_water, "non_kopi"),
        HadiahModel(R.drawable.mix_berries_smoothie, R.string.mix_berries_smoothie, R.string.poin_mix_berries_smoothie, "non_kopi"),

        // Kategori: Paket Promo (id: "paket_promo")
        HadiahModel(R.drawable.choco_breakfast_set, R.string.choco_breakfast_set, R.string.poin_choco_breakfast_set, "paket_promo"),
        HadiahModel(R.drawable.matcha_fudgy_set, R.string.matcha_fudgy_set, R.string.poin_matcha_fudgy_set, "paket_promo"),
        HadiahModel(R.drawable.amecheese_set, R.string.amecheese_set, R.string.poin_amecheese_set, "paket_promo"),
        HadiahModel(R.drawable.pink_green_theory, R.string.pink_green_theory, R.string.poin_pink_green_theory, "paket_promo"),
        HadiahModel(R.drawable.cinnamon_combo, R.string.cinnamon_combo, R.string.poin_cinnamon_combo, "paket_promo"),
        HadiahModel(R.drawable.pie_darkchoco_combo, R.string.pie_darkchoco_combo, R.string.poin_pie_darkchoco_combo, "paket_promo"),
        HadiahModel(R.drawable.almond_combo, R.string.almond_combo, R.string.poin_almond_combo, "paket_promo"),
        HadiahModel(R.drawable.cookie_and_choco_cream, R.string.cookie_and_choco_cream, R.string.poin_cookie_and_choco_cream, "paket_promo"),

        // Kategori: Menu Ramah Anak (id: "menu_ramah_anak")
        HadiahModel(R.drawable.mixed_fruit_yogurt, R.string.mixed_fruit_yogurt, R.string.poin_mixed_fruit_yogurt, "menu_ramah_anak"),
        HadiahModel(R.drawable.mini_banana_smoothie, R.string.mini_banana_smoothie, R.string.poin_mini_banana_smoothie, "menu_ramah_anak"),
        HadiahModel(R.drawable.mix_fruits_smoothie, R.string.mix_fruit_smoothie, R.string.poin_mix_fruit_smoothie, "menu_ramah_anak"),
        HadiahModel(R.drawable.mini_fresh_milk, R.string.mini_fresh_milk, R.string.poin_mini_fresh_milk, "menu_ramah_anak"),
        HadiahModel(R.drawable.infused_healthy_water, R.string.infused_healthy_water, R.string.poin_infused_healthy_water, "menu_ramah_anak"),
        HadiahModel(R.drawable.mini_choco_frappe, R.string.mini_choco_frappe, R.string.poin_mini_choco_frappe, "menu_ramah_anak"),
        HadiahModel(R.drawable.mini_mango_smoothie, R.string.mini_mango_smoothie, R.string.poin_mini_mango_smoothie, "menu_ramah_anak"),
        HadiahModel(R.drawable.mini_berries_milk_layer, R.string.mini_berries_milk_layer, R.string.poin_mini_berries_milk_layer, "menu_ramah_anak"),

        // Kategori: Seri Kelapa (id: "seri_kelapa")
        HadiahModel(R.drawable.coconut_strawberry_milk, R.string.coconut_strawberry_milk, R.string.poin_coconut_strawberry_milk, "seri_kelapa"),
        HadiahModel(R.drawable.coconut_milk_original, R.string.coconut_milk_original, R.string.poin_coconut_milk_original, "seri_kelapa"),
        HadiahModel(R.drawable.coconut_ice_cream_milk, R.string.coconut_ice_cream_milk, R.string.poin_coconut_ice_cream_milk, "seri_kelapa"),
        HadiahModel(R.drawable.coconut_blueberry_milk, R.string.coconut_blueberry_milk, R.string.poin_coconut_blueberry_milk, "seri_kelapa"),
        HadiahModel(R.drawable.coconut_caramel, R.string.coconut_caramel, R.string.poin_coconut_caramel, "seri_kelapa"),
        HadiahModel(R.drawable.pistachio_coconut_latte, R.string.pistachio_coconut_latte, R.string.poin_pistachio_coconut_latte, "seri_kelapa"),
        HadiahModel(R.drawable.choco_coconut, R.string.choco_coconut, R.string.poin_choco_coconut, "seri_kelapa"),
        HadiahModel(R.drawable.coco_green, R.string.coco_green, R.string.poin_coco_green, "seri_kelapa"),

        // Kategori: Seri Pastri (id: "seri_pastri")
        HadiahModel(R.drawable.plain_croissant, R.string.plain_croissant, R.string.poin_plain_croissant, "seri_pastri"),
        HadiahModel(R.drawable.choco_cromboloni, R.string.choco_cromboloni, R.string.poin_choco_cromboloni, "seri_pastri"),
        HadiahModel(R.drawable.apple_pie_with_ice_cream, R.string.apple_pie_with_ice_cream, R.string.poin_apple_pie_with_ice_cream, "seri_pastri"),
        HadiahModel(R.drawable.choco_eclair, R.string.choco_eclair, R.string.poin_choco_eclair, "seri_pastri"),
        HadiahModel(R.drawable.pistachio_croissant, R.string.pistachio_croissant, R.string.poin_pistachio_croissant, "seri_pastri"),
        HadiahModel(R.drawable.almond_donut, R.string.almond_donut, R.string.poin_almond_donut, "seri_pastri"),
        HadiahModel(R.drawable.cinnamon_roll, R.string.cinnamon_roll, R.string.poin_cinnamon_roll, "seri_pastri"),
        HadiahModel(R.drawable.choco_chunk_cookie, R.string.choco_chunk_cookie, R.string.poin_choco_chunk_cookie, "seri_pastri"),

        // Kategori: Seri Kue (id:"seri_kue")
        HadiahModel(R.drawable.brownies, R.string.brownies, R.string.poin_brownies, "seri_kue"),
        HadiahModel(R.drawable.red_velvet_cake_slice, R.string.red_velvet_cake_slice, R.string.poin_red_velvet_cake_slice, "seri_kue"),
        HadiahModel(R.drawable.choco_mint_cake_slice, R.string.choco_mint_cake_slice, R.string.poin_choco_mint_cake_slice, "seri_kue"),
        HadiahModel(R.drawable.strawberry_matcha_cake_slice, R.string.strawberry_matcha_cake_slice, R.string.poin_strawberry_matcha_cake_slice, "seri_kue"),
        HadiahModel(R.drawable.caramel_cheesecake, R.string.caramel_cheesecake, R.string.poin_caramel_cheesecake, "seri_kue"),
        HadiahModel(R.drawable.tiramisu_cake, R.string.tiramisu_cake, R.string.poin_tiramisu_cake, "seri_kue"),
        HadiahModel(R.drawable.blueberry_cake_slice, R.string.blueberry_cake_slice, R.string.poin_blueberry_cake_slice, "seri_kue"),
        HadiahModel(R.drawable.choco_drizzle_berries_cupcake, R.string.choco_drizzle_berries_cupcake, R.string.poin_choco_drizzle_berries_cupcake, "seri_kue")
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_hadiah, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvCategoryTitle = view.findViewById(R.id.tv_category_title)
        val rvHadiah = view.findViewById<RecyclerView>(R.id.rv_hadiah)
        val tvPoinUser = view.findViewById<TextView>(R.id.tv_poin_user)

        val sharedPref = requireActivity().getSharedPreferences("USER_DATA", Context.MODE_PRIVATE)
        val noHpUser = sharedPref.getString("no_hp", "") ?: ""

        hadiahAdapter = HadiahAdapter(allHadiah.filter { it.kategori == "signature" }, 0) { hadiah, harga ->
            val db = FirebaseFirestore.getInstance()
            if (noHpUser.isNotEmpty()) {
                db.collection("users").document(noHpUser)
                    .update("poin", FieldValue.increment(-harga.toLong()))
                    .addOnSuccessListener { showCustomToast("Berhasil menukar ${getString(hadiah.nama)}! 🎊") }
                    .addOnFailureListener { showCustomToast("Gagal menukar poin. Coba lagi.") }
            }
        }

        rvHadiah.layoutManager = GridLayoutManager(context, 2)
        rvHadiah.adapter = hadiahAdapter

        if (noHpUser.isNotEmpty()) {
            val db = FirebaseFirestore.getInstance()
            db.collection("users").document(noHpUser)
                .addSnapshotListener { snapshot, e ->
                    if (e != null) return@addSnapshotListener
                    if (snapshot != null && snapshot.exists()) {
                        val poinReal = snapshot.getLong("poin")?.toInt() ?: 0
                        tvPoinUser.text = "$poinReal Poin"
                        hadiahAdapter.updatePoin(poinReal)
                    }
                }
        }

        setupDynamicChips(view)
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

    private fun setupDynamicChips(view: View) {
        val chipGroup = view.findViewById<ChipGroup>(R.id.chip_group_kategori)

        val listKategori = listOf(
            KategoriHadiah("signature", "Signature Lunara"),
            KategoriHadiah("seri_kopi", "Seri Kopi"),
            KategoriHadiah("seri_matcha", "Seri Matcha"),
            KategoriHadiah("seri_cokelat", "Seri Cokelat"),
            KategoriHadiah("non_kopi", "Non-Kopi"),
            KategoriHadiah("paket_promo", "Paket Promo"),
            KategoriHadiah("menu_ramah_anak", "Menu Ramah Anak"),
            KategoriHadiah("seri_kelapa", "Seri Kelapa"),
            KategoriHadiah("seri_pastri", "Seri Pastri"),
            KategoriHadiah("seri_kue", "Seri Kue")
        )

        for (kategori in listKategori) {
            val chip = LayoutInflater.from(context)
                .inflate(R.layout.item_chip_kategori, chipGroup, false) as Chip
            chip.text = kategori.text
            chip.tag = kategori.id
            chip.id = View.generateViewId()
            if (kategori.id == "signature") chip.isChecked = true
            chipGroup.addView(chip)
        }

        chipGroup.setOnCheckedChangeListener { group, checkedId ->
            val chipTerpilih = group.findViewById<Chip>(checkedId)
            if (chipTerpilih != null) {
                val kategoriId = chipTerpilih.tag.toString()
                tvCategoryTitle.text = chipTerpilih.text.toString()
                hadiahAdapter.updateData(allHadiah.filter { it.kategori == kategoriId })
            }
        }
    }
}