package com.example.aplikasilunaracoffeeandpastry

import android.content.Intent
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.StyleSpan
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.aplikasilunaracoffeeandpastry.databinding.ActivityDetailMenuBinding
import java.text.NumberFormat
import java.util.Locale

class DetailMenuActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailMenuBinding
    private var menuData: MenuModel? = null

    private var jumlahOrder = 1
    private var hargaDasar = 0
    private var hargaTambahanSize = 0
    private var hargaTambahanSusu = 0
    private var hargaTambahanSirup = 0
    private var totalBelanja = 0

    private var isEditMode = false
    private var editPosition = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        menuData = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra("extra_menu", MenuModel::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra("extra_menu")
        }

        isEditMode = intent.getBooleanExtra("is_edit_mode", false)
        editPosition = intent.getIntExtra("edit_position", -1)

        if (menuData != null) {
            setupTampilanAwal()

            if (isEditMode) {
                loadDataEdit()
            }

            setupListenerHarga()
        } else {
            showCustomToast("Data Menu Error")
            finish()
        }

        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun loadDataEdit() {
        val qtyLama = intent.getIntExtra("current_qty", 1)
        val noteLama = intent.getStringExtra("current_notes") ?: ""

        jumlahOrder = qtyLama
        binding.tvJumlahOrder.text = jumlahOrder.toString()
        binding.btnAddToCart.text = "Simpan Perubahan"

        restoreUiFromNotes(noteLama)
        updateTotalBayar()
    }

    private fun restoreUiFromNotes(catatan: String) {
        if (binding.chipGroupSize.visibility == View.VISIBLE) {
            if (catatan.contains("Gelas Besar", ignoreCase = true)) {
                binding.chipGroupSize.check(R.id.chipSizeLarge)
                hargaTambahanSize = 11000
            } else if (catatan.contains("Gelas Sedang", ignoreCase = true)) {
                binding.chipGroupSize.check(R.id.chipSizeMedium)
                hargaTambahanSize = 7000
            } else {
                binding.chipGroupSize.check(R.id.chipSizeSmall)
                hargaTambahanSize = 0
            }
        }

        if (catatan.contains("Gula Sedikit", ignoreCase = true)) binding.chipGroupSugar.check(R.id.chipSugarLess)
        else if (catatan.contains("Tanpa Gula", ignoreCase = true)) binding.chipGroupSugar.check(R.id.chipSugarNone)
        else binding.chipGroupSugar.check(R.id.chipSugarNormal)

        if (catatan.contains("Es Lebih Sedikit", ignoreCase = true)) binding.chipGroupIce.check(R.id.chipIceLess)
        else if (catatan.contains("Tanpa Es", ignoreCase = true)) binding.chipGroupIce.check(R.id.chipIceNone)
        else binding.chipGroupIce.check(R.id.chipIceNormal)

        if (catatan.contains("Panas", ignoreCase = true) && binding.chipHot.isEnabled) {
            binding.chipHot.isChecked = true
        } else {
            binding.chipCold.isChecked = true
        }

        if (binding.rgMilk.visibility == View.VISIBLE) {
            if (catatan.contains("Susu Oat", ignoreCase = true)) {
                binding.rgMilk.check(R.id.rbMilkOat)
                hargaTambahanSusu = 7000
            } else if (catatan.contains("Susu Almond", ignoreCase = true)) {
                binding.rgMilk.check(R.id.rbMilkAlmond)
                hargaTambahanSusu = 7000
            } else if (catatan.contains("Susu Kelapa", ignoreCase = true)) {
                binding.rgMilk.check(R.id.rbMilkCoconut)
                hargaTambahanSusu = 7000
            } else {
                binding.rgMilk.check(R.id.rbMilkFresh)
                hargaTambahanSusu = 0
            }
        }

        if (binding.layoutOptions.visibility == View.VISIBLE) {
            binding.cbSyrupVanilla.isChecked = catatan.contains("Sirup Vanilla", ignoreCase = true)
            binding.cbSyrupCaramel.isChecked = catatan.contains("Sirup Karamel", ignoreCase = true)
            binding.cbSyrupHazelnut.isChecked = catatan.contains("Sirup Hazelnut", ignoreCase = true)

            var totalSirup = 0
            if (binding.cbSyrupVanilla.isChecked) totalSirup += 6000
            if (binding.cbSyrupCaramel.isChecked) totalSirup += 7000
            if (binding.cbSyrupHazelnut.isChecked) totalSirup += 8000
            hargaTambahanSirup = totalSirup
        }
    }

    private fun setupTampilanAwal() {
        val menu = menuData!!
        try {
            // Ambil nama sama deskripsi terus gabungin buat dicek kata kuncinya
            val namaMenu = getString(menu.nama)
            val descMenu = try { getString(menu.desc) } catch (e: Exception) { "" }
            val infoMenuLengkap = "$namaMenu $descMenu"

            // Pasang teks ke UI
            binding.tvToolbarTitle.text = namaMenu
            binding.tvDetailNama.text = namaMenu
            binding.tvDetailDeskripsi.text = descMenu

            // Cek menu yang wajib dingin, nggak boleh panas
            val isAlwaysCold = infoMenuLengkap.contains("Smoothie", ignoreCase = true) ||
                    infoMenuLengkap.contains("Infused", ignoreCase = true) ||
                    infoMenuLengkap.contains("Yogurt", ignoreCase = true) ||
                    infoMenuLengkap.contains("Frappe", ignoreCase = true) ||
                    infoMenuLengkap.contains("Ice Cream", ignoreCase = true) ||
                    infoMenuLengkap.contains("Americano", ignoreCase = true) ||
                    infoMenuLengkap.contains("Ame", ignoreCase = true)

            // Kalo masuk kategori wajib dingin, matiin tombol panasnya
            if (isAlwaysCold) {
                binding.chipHot.isEnabled = false
                binding.chipHot.alpha = 0.4f
                binding.chipCold.isChecked = true
            } else {
                binding.chipHot.isEnabled = true
                binding.chipHot.alpha = 1.0f
                binding.chipCold.isChecked = true
            }

            // Filter buat kopi hitam atau teh yang emang gapake susu sama sirup
            // Ditambah pengecualian biar Latte sama Macchiato pilihannya nggak ikut ilang
            val isBlackOrTea = (infoMenuLengkap.contains("Americano", ignoreCase = true) ||
                    infoMenuLengkap.contains("Ame", ignoreCase = true) ||
                    infoMenuLengkap.contains("Espresso", ignoreCase = true) ||
                    infoMenuLengkap.contains("Pure Matcha", ignoreCase = true) ||
                    infoMenuLengkap.contains("Tea", ignoreCase = true) ||
                    infoMenuLengkap.contains("Infused", ignoreCase = true)) &&
                    !infoMenuLengkap.contains("Latte", ignoreCase = true) &&
                    !infoMenuLengkap.contains("Macchiato", ignoreCase = true)

            // Cek apakah ini menu kelapa atau bukan
            val isCoconutSeries = menu.kategori == "seri_kelapa"

            // Atur sembunyiin susu: Kalo kopi hitam/teh ATAU seri kelapa
            val hideSusu = isBlackOrTea || isCoconutSeries
            val visibilitasSusu = if (hideSusu) View.GONE else View.VISIBLE
            binding.tvLabelSusu.visibility = visibilitasSusu
            binding.ketSusu.visibility = visibilitasSusu
            binding.rgMilk.visibility = visibilitasSusu

            // Atur sembunyiin sirup: Cuma buat kopi hitam atau teh aja, seri kelapa masih boleh pake
            val hideSirup = isBlackOrTea && !isCoconutSeries
            val visibilitasSirup = if (hideSirup) View.GONE else View.VISIBLE
            binding.tvLabelSirup.visibility = visibilitasSirup
            binding.ketSirup.visibility = visibilitasSirup
            binding.lineSirup.visibility = visibilitasSirup
            binding.cbSyrupVanilla.visibility = visibilitasSirup
            binding.lineSirupVanilla.visibility = visibilitasSirup
            binding.cbSyrupCaramel.visibility = visibilitasSirup
            binding.lineSirupCaramel.visibility = visibilitasSirup
            binding.cbSyrupHazelnut.visibility = visibilitasSirup

            // Cek kalo menu buat anak-anak, pilihan ukurannya diilangin
            val isKidFriendly = menu.kategori == "menu_ramah_anak"
            val visibilitasUkuran = if (isKidFriendly) View.GONE else View.VISIBLE
            binding.tvLabelUkuran.visibility = visibilitasUkuran
            binding.chipGroupSize.visibility = visibilitasUkuran

            // Setup harga awal dari strings.xml
            binding.tvDetailHarga.text = getString(menu.harga)
            hargaDasar = getString(menu.harga).replace("[^0-9]".toRegex(), "").toIntOrNull() ?: 0

        } catch (e: Exception) {
            binding.tvToolbarTitle.text = "Detail Menu"
        }

        // Pasang gambar yang versi detail
        binding.ivDetailGambar.setImageResource(menu.imageDetail)

        // Kalo makanan (pastri/kue), ilangin semua opsi minumannya
        val kategoriTanpaOpsi = listOf("seri_pastri", "seri_kue")
        if (kategoriTanpaOpsi.contains(menu.kategori)) {
            binding.layoutOptions.visibility = View.GONE
        } else {
            binding.layoutOptions.visibility = View.VISIBLE
        }

        // Update total harga paling bawah
        updateTotalBayar()
    }

    // menangani semua interaksi user di halaman detail
    private fun setupListenerHarga() {
        binding.chipGroupSize.setOnCheckedChangeListener { _, checkedId ->
            if (binding.chipGroupSize.visibility == View.VISIBLE) {
                hargaTambahanSize = when (checkedId) {
                    R.id.chipSizeMedium -> 7000
                    R.id.chipSizeLarge -> 11000
                    else -> 0
                }
                updateTotalBayar()
            }
        }

        binding.rgMilk.setOnCheckedChangeListener { _, checkedId ->
            hargaTambahanSusu = when (checkedId) {
                R.id.rbMilkOat, R.id.rbMilkAlmond, R.id.rbMilkCoconut -> 7000
                else -> 0
            }
            updateTotalBayar()
        }

        val listenerSirup = View.OnClickListener {
            var total = 0
            if (binding.cbSyrupVanilla.isChecked) total += 6000
            if (binding.cbSyrupCaramel.isChecked) total += 7000
            if (binding.cbSyrupHazelnut.isChecked) total += 8000
            hargaTambahanSirup = total
            updateTotalBayar()
        }

        binding.cbSyrupVanilla.setOnClickListener(listenerSirup)
        binding.cbSyrupCaramel.setOnClickListener(listenerSirup)
        binding.cbSyrupHazelnut.setOnClickListener(listenerSirup)

        binding.btnPlus.setOnClickListener {
            jumlahOrder++
            binding.tvJumlahOrder.text = jumlahOrder.toString()
            updateTotalBayar()
        }

        binding.btnMinus.setOnClickListener {
            if (jumlahOrder > 1) {
                jumlahOrder--
                binding.tvJumlahOrder.text = jumlahOrder.toString()
                updateTotalBayar()
            }
        }

        binding.btnAddToCart.setOnClickListener {
            val sharedPref = getSharedPreferences("USER_DATA", MODE_PRIVATE)
            val noHp = sharedPref.getString("no_hp", "")

            if (noHp.isNullOrEmpty()) {
                showCustomToast("Yuk, login dulu untuk mulai memesan! ☕")
                val intent = Intent(this@DetailMenuActivity, WelcomeActivity::class.java)
                startActivity(intent)
            } else {
                var hargaFinalSatuan = hargaDasar
                if (binding.layoutOptions.visibility == View.VISIBLE) {
                    if (binding.chipGroupSize.visibility == View.GONE) {
                        hargaTambahanSize = 0
                    }
                    hargaFinalSatuan += hargaTambahanSize + hargaTambahanSusu + hargaTambahanSirup
                }

                val detailPesanan = ArrayList<String>()

                if (binding.layoutOptions.visibility == View.VISIBLE) {
                    if (binding.chipGroupSize.visibility == View.VISIBLE) {
                        val ukuran = when (binding.chipGroupSize.checkedChipId) {
                            R.id.chipSizeLarge -> "Gelas Besar"
                            R.id.chipSizeMedium -> "Gelas Sedang"
                            else -> "Gelas Kecil"
                        }
                        detailPesanan.add(ukuran)
                    }

                    val gula = when (binding.chipGroupSugar.checkedChipId) {
                        R.id.chipSugarLess -> "Gula Sedikit"
                        R.id.chipSugarNone -> "Tanpa Gula"
                        else -> "Gula Normal"
                    }
                    detailPesanan.add(gula)

                    val es = when (binding.chipGroupIce.checkedChipId) {
                        R.id.chipIceLess -> "Es Lebih Sedikit"
                        R.id.chipIceNone -> "Tanpa Es"
                        else -> "Normal Es"
                    }
                    detailPesanan.add(es)

                    if (binding.chipHot.isChecked && binding.chipHot.isEnabled) {
                        detailPesanan.add("Panas")
                    } else {
                        detailPesanan.add("Dingin")
                    }

                    if (binding.rgMilk.visibility == View.VISIBLE) {
                        when (binding.rgMilk.checkedRadioButtonId) {
                            R.id.rbMilkFresh -> detailPesanan.add("Susu Segar")
                            R.id.rbMilkOat -> detailPesanan.add("Susu Oat")
                            R.id.rbMilkAlmond -> detailPesanan.add("Susu Almond")
                            R.id.rbMilkCoconut -> detailPesanan.add("Susu Kelapa")
                        }
                    }

                    if (binding.cbSyrupVanilla.visibility == View.VISIBLE) {
                        if (binding.cbSyrupVanilla.isChecked) detailPesanan.add("Sirup Vanilla")
                        if (binding.cbSyrupCaramel.isChecked) detailPesanan.add("Sirup Karamel")
                        if (binding.cbSyrupHazelnut.isChecked) detailPesanan.add("Sirup Hazelnut")
                    }
                }

                val catatanLengkap = detailPesanan.joinToString(", ")

                val itemBaru = KeranjangManager.ItemKeranjang(
                    menu = menuData!!,
                    jumlah = jumlahOrder,
                    hargaFinalSatuan = hargaFinalSatuan,
                    catatan = catatanLengkap
                )

                if (isEditMode) {
                    KeranjangManager.updateItem(editPosition, itemBaru)
                    showCustomToast("Pesanan berhasil diubah!")
                } else {
                    KeranjangManager.tambahItem(itemBaru)
                    showCustomToast("Berhasil masuk keranjang!")
                }
                finish()
            }
        }
    }

    private fun updateTotalBayar() {
        if (binding.chipGroupSize.visibility == View.GONE) {
            hargaTambahanSize = 0
        }

        val hargaPerItem = if (binding.layoutOptions.visibility == View.GONE) {
            hargaDasar
        } else {
            hargaDasar + hargaTambahanSize + hargaTambahanSusu + hargaTambahanSirup
        }

        totalBelanja = hargaPerItem * jumlahOrder
        binding.tvTotalBayar.text = formatRupiah(totalBelanja)

        val potensiPoin = (totalBelanja / 50000) * 3
        val teksLengkap = "Kamu berpotensi mendapatkan $potensiPoin Lunara Poin"
        val spannable = SpannableString(teksLengkap)
        val startBold = teksLengkap.indexOf(potensiPoin.toString())
        if (startBold != -1) {
            spannable.setSpan(StyleSpan(Typeface.BOLD), startBold, teksLengkap.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        binding.tvPointInfo.text = spannable
    }

    private fun showCustomToast(message: String) {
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

    private fun formatRupiah(number: Int): String {
        val localeID = Locale("in", "ID")
        val formatRupiah = NumberFormat.getCurrencyInstance(localeID)
        formatRupiah.maximumFractionDigits = 0
        return formatRupiah.format(number)
    }
}