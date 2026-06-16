package com.example.aplikasilunaracoffeeandpastry

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.StyleSpan
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.TimeZone
import java.util.Locale
import java.util.Calendar
import com.google.firebase.firestore.FirebaseFirestore

class CheckoutDeliveryFragment : Fragment(R.layout.fragment_checkout_delivery) {

    private lateinit var cartAdapter: CartAdapter
    private var selectedVoucher: DiskonModel? = null
    private var bestRecommendation: DiskonModel? = null
    private var selectedPaymentMethod: PaymentModel? = null

    private val paymentLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val payment = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                result.data?.getParcelableExtra("EXTRA_PAYMENT", PaymentModel::class.java)
            } else {
                @Suppress("DEPRECATION")
                result.data?.getParcelableExtra("EXTRA_PAYMENT")
            }

            if (payment != null) {
                updatePaymentUI(payment)
                showCustomToast("Metode pembayaran: ${payment.nama}")
            }
        }
    }

    private val voucherLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val voucher = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                result.data?.getParcelableExtra("EXTRA_VOUCHER", DiskonModel::class.java)
            } else {
                @Suppress("DEPRECATION")
                result.data?.getParcelableExtra("EXTRA_VOUCHER")
            }
            if (voucher != null) {
                selectedVoucher = voucher
                updateSummary(requireView())
                showCustomToast("Voucher ${voucher.title} dipasang!")
            }
        }
    }

    private val listRekomendasi = listOf(
        MenuModel(R.drawable.pistachio_croissant, R.drawable.detail_pistachio_croissant, R.string.pistachio_croissant, R.string.hrg_pistachio_croissant, R.string.desc_pistachio_croissant, "seri_pastri"),
        MenuModel(R.drawable.apple_pie_with_ice_cream, R.drawable.detail_apple_pie_with_ice_cream, R.string.apple_pie_with_ice_cream, R.string.hrg_apple_pie_with_ice_cream, R.string.desc_apple_pie_with_ice_cream, "seri_pastri"),
        MenuModel(R.drawable.choco_cromboloni, R.drawable.detail_choco_cromboloni, R.string.choco_cromboloni, R.string.hrg_choco_cromboloni, R.string.desc_choco_cromboloni, "seri_pastri"),
        MenuModel(R.drawable.cinnamon_roll, R.drawable.detail_cinnamon_roll, R.string.cinnamon_roll, R.string.hrg_cinnamon_roll, R.string.desc_cinnamon_roll, "seri_pastri"),
        MenuModel(R.drawable.red_velvet_cake_slice, R.drawable.detail_red_velvet, R.string.red_velvet_cake_slice, R.string.hrg_red_velvet_cake_slice, R.string.desc_red_velvet_cake_slice, "seri_kue")
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rvItems = view.findViewById<RecyclerView>(R.id.rv_checkout_items)
        val listPesanan = KeranjangManager.getListPesanan()

        cartAdapter = CartAdapter(
            listPesanan = listPesanan,
            onEditClick = { item, posisi ->
                val intent = Intent(requireContext(), DetailMenuActivity::class.java)
                intent.putExtra("extra_menu", item.menu)
                intent.putExtra("is_edit_mode", true)
                intent.putExtra("edit_position", posisi)
                intent.putExtra("current_qty", item.jumlah)
                intent.putExtra("current_notes", item.catatan)
                startActivity(intent)
            },
            onUpdate = { updateSummary(view) }
        )

        rvItems.layoutManager = LinearLayoutManager(context)
        rvItems.adapter = cartAdapter

        val rvRec = view.findViewById<RecyclerView>(R.id.rv_recommendations)
        val recAdapter = RecommendationAdapter(listRekomendasi) { itemDipilih ->
            val hargaInt = getString(itemDipilih.harga).replace("[^0-9]".toRegex(), "").toIntOrNull() ?: 0
            val itemBaru = KeranjangManager.ItemKeranjang(itemDipilih, 1, hargaInt, "")
            KeranjangManager.tambahItem(itemBaru)
            cartAdapter.notifyDataSetChanged()
            updateSummary(view)
            showCustomToast("${getString(itemDipilih.nama)} ditambahkan!")
        }
        rvRec.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        rvRec.adapter = recAdapter

        val cardVoucher = view.findViewById<View>(R.id.card_input_voucher)
        cardVoucher.setOnClickListener {
            val intent = Intent(requireContext(), PilihVoucherActivity::class.java)
            voucherLauncher.launch(intent)
        }

        view.findViewById<MaterialButton>(R.id.btn_apply_promo).setOnClickListener {
            if (bestRecommendation != null) {
                selectedVoucher = bestRecommendation
                updateSummary(view)
                showCustomToast("Voucher berhasil dipasang!")
            }
        }

        view.findViewById<ImageView>(R.id.iv_remove_voucher).setOnClickListener {
            selectedVoucher = null
            updateSummary(view)
            showCustomToast("Penggunaan voucher dibatalkan")
        }

        val btnPayment = view.findViewById<View>(R.id.btn_pilih_pembayaran)
        btnPayment.setOnClickListener {
            val intent = Intent(requireContext(), PilihPembayaranActivity::class.java)
            if (selectedPaymentMethod != null) {
                intent.putExtra("SELECTED_ID", selectedPaymentMethod!!.id)
            }
            paymentLauncher.launch(intent)
        }

        view.findViewById<MaterialButton>(R.id.btn_add_more).setOnClickListener { requireActivity().finish() }

        // TOMBOL PESAN SEKARANG
        view.findViewById<MaterialButton>(R.id.btn_place_order).setOnClickListener {
            if (selectedPaymentMethod == null) {
                showCustomToast("Mohon pilih metode pembayaran dulu!")
                return@setOnClickListener
            }

            val totalBelanja = KeranjangManager.getTotalBelanja()
            val biayaLayanan = 2000
            val biayaTas = 3000
            val biayaKirim = 14000

            var nilaiDiskon = 0
            selectedVoucher?.let { v ->
                if (totalBelanja >= v.minBelanja) {
                    val basisDiskon = if (v.tipe == "SIGNATURE") {
                        KeranjangManager.getListPesanan().filter { it.menu.kategori == "signature" }
                            .sumOf { it.hargaFinalSatuan * it.jumlah }
                    } else { totalBelanja }
                    val hitunganPersen = basisDiskon * (v.persen / 100.0)
                    nilaiDiskon = if (hitunganPersen > v.maxDiskon) v.maxDiskon else hitunganPersen.toInt()
                }
            }

            val totalFinal = (totalBelanja + biayaLayanan + biayaTas + biayaKirim) - nilaiDiskon

            // FORMAT ID PESANAN LNR-YYYYMMDD-XXX
            val currentDate = Date()
            val dateFormatId = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
            val randomNum = (100..999).random()
            val orderIdSimulasi = "LNR-${dateFormatId.format(currentDate)}-$randomNum"

            val startTime = System.currentTimeMillis()
            val namaTokoFix = "Lunara Coffee - Blahbatuh"

            // SIMPAN KE FIRESTORE SEBAGAI DRAFT
            simpanPesananPending(orderIdSimulasi, "DELIVERY", totalFinal, namaTokoFix)

            // 3. SIMPAN KE SHARED PREF
            val sharedPref = requireActivity().getSharedPreferences("USER_DATA", Context.MODE_PRIVATE)
            val editor = sharedPref.edit()
            editor.putString("pending_order_id", orderIdSimulasi)
            editor.putLong("pending_order_time", startTime)
            editor.putInt("pending_total", totalFinal)
            editor.putString("pending_tipe", "DELIVERY")
            editor.putString("pending_metode", selectedPaymentMethod!!.nama.uppercase())
            editor.putString("pending_toko", namaTokoFix)
            editor.apply()

            // 4. PINDAH KE PAYMENT
            val intent = Intent(requireContext(), PaymentProcessingActivity::class.java)
            intent.putExtra("TIPE_PESANAN", "DELIVERY")
            intent.putExtra("METODE_BAYAR", selectedPaymentMethod!!.nama.uppercase())
            intent.putExtra("TOTAL_BAYAR", totalFinal)
            intent.putExtra("ORDER_ID", orderIdSimulasi)
            intent.putExtra("NAMA_TOKO", namaTokoFix)
            startActivity(intent)
        }

        if (selectedPaymentMethod == null) {
            val defaultPayment = PaymentModel(1, "QRIS", R.drawable.logo_qris)
            updatePaymentUI(defaultPayment)
        }

        updateSummary(view)
    }

    // FUNGSI SIMPAN DRAFT
    private fun simpanPesananPending(orderId: String, tipe: String, total: Int, toko: String) {
        val db = FirebaseFirestore.getInstance()
        val noHp = requireActivity().getSharedPreferences("USER_DATA", Context.MODE_PRIVATE).getString("no_hp", "") ?: ""
        if (noHp.isEmpty()) return

        val listPesanan = KeranjangManager.getListPesanan()
        if (listPesanan.isEmpty()) return

        val itemPertama = listPesanan[0]

        // mengunci zona waktunya ke GMT+08:00 (WITA)
        val timeFormat = SimpleDateFormat("dd MMM yyyy, HH.mm", Locale("id", "ID"))
        timeFormat.timeZone = TimeZone.getTimeZone("GMT+08:00")
        val waktuWita = "${timeFormat.format(Date())} WITA"

        val dataDraft = hashMapOf(
            "order_id" to orderId,
            "tanggal" to waktuWita,
            "tipeLayanan" to when(tipe) {
                "DELIVERY" -> "Pesan Antar"
                "PICKUP" -> "Ambil di Toko"
                else -> "Makan di Tempat"
            },
            "status" to "Menunggu Pembayaran",
            "namaToko" to toko,
            "namaProduk" to (getString(itemPertama.menu.nama) + if(listPesanan.size > 1) " ..." else ""),
            "totalHarga" to formatRupiah(total),
            "jumlahItem" to "${listPesanan.sumOf { it.jumlah }} Produk",
            "image" to itemPertama.menu.image,
            "dibuat_pada" to com.google.firebase.Timestamp.now()
        )

        db.collection("users").document(noHp)
            .collection("riwayat_pesanan").document(orderId)
            .set(dataDraft)
    }

    private fun updatePaymentUI(payment: PaymentModel) {
        selectedPaymentMethod = payment
        val ivIcon = view?.findViewById<ImageView>(R.id.iv_payment_method_icon)
        val tvName = view?.findViewById<TextView>(R.id.tv_payment_method_name)
        ivIcon?.imageTintList = null
        ivIcon?.setImageResource(payment.image)
        tvName?.text = payment.nama
    }

    override fun onResume() {
        super.onResume()
        if (::cartAdapter.isInitialized) {
            cartAdapter.notifyDataSetChanged()
            view?.let { updateSummary(it) }
        }
    }

    private fun updateSummary(view: View) {
        if (KeranjangManager.getListPesanan().isEmpty()) {
            showCustomToast("Keranjang kosong, kembali ke menu...")
            requireActivity().finish()
            return
        }

        val totalBelanja = KeranjangManager.getTotalBelanja()
        val biayaLayanan = 2000
        val biayaTas = 3000
        val biayaKirim = 14000

        bestRecommendation = null
        if (selectedVoucher == null) {
            var maxDiskonVal = 0
            for (v in KeranjangManager.daftarVoucherGlobal) {
                var isEligible = false
                if (totalBelanja >= v.minBelanja) {
                    when (v.tipe) {
                        "ALL_MENU" -> isEligible = true
                        "SIGNATURE" -> if (KeranjangManager.getListPesanan().any { it.menu.kategori == "signature" }) isEligible = true
                        "DATE_SPECIAL" -> {
                            val today = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
                            if (today in 25..29) isEligible = true
                        }
                    }
                }
                if (isEligible) {
                    val basis = if (v.tipe == "SIGNATURE") {
                        KeranjangManager.getListPesanan().filter { it.menu.kategori == "signature" }.sumOf { it.hargaFinalSatuan * it.jumlah }
                    } else totalBelanja
                    val diskonVal = basis * (v.persen / 100.0)
                    val diskonFix = if (diskonVal > v.maxDiskon) v.maxDiskon else diskonVal.toInt()
                    if (diskonFix > maxDiskonVal) {
                        maxDiskonVal = diskonFix
                        bestRecommendation = v
                    }
                }
            }
        }

        var nilaiDiskon = 0
        selectedVoucher?.let { v ->
            if (totalBelanja >= v.minBelanja) {
                val basisDiskon = if (v.tipe == "SIGNATURE") {
                    KeranjangManager.getListPesanan().filter { it.menu.kategori == "signature" }
                        .sumOf { it.hargaFinalSatuan * it.jumlah }
                } else { totalBelanja }
                val hitunganPersen = basisDiskon * (v.persen / 100.0)
                nilaiDiskon = if (hitunganPersen > v.maxDiskon) v.maxDiskon else hitunganPersen.toInt()
            } else {
                selectedVoucher = null
                showCustomToast("Voucher dilepas karena total belanja kurang")
            }
        }

        updateVoucherCardUI(view, nilaiDiskon)

        val totalFinal = (totalBelanja + biayaLayanan + biayaTas + biayaKirim) - nilaiDiskon
        view.findViewById<TextView>(R.id.tv_summary_price).text = formatRupiah(totalBelanja)
        view.findViewById<TextView>(R.id.tv_summary_total).text = formatRupiah(totalFinal)

        val layoutDiskon = view.findViewById<View>(R.id.layout_summary_discount)
        val tvDiskon = view.findViewById<TextView>(R.id.tv_summary_discount)
        if (nilaiDiskon > 0) {
            layoutDiskon.visibility = View.VISIBLE
            tvDiskon.text = "-${formatRupiah(nilaiDiskon)}"
        } else {
            layoutDiskon.visibility = View.GONE
        }

        val tvPoint = view.findViewById<TextView>(R.id.tvPointInfo)
        val poin = (totalBelanja / 50000) * 3
        val teksPoin = "Kamu berpotensi mendapatkan $poin Lunara Poin"
        val spannable = SpannableString(teksPoin)
        val startBold = teksPoin.indexOf(poin.toString())
        if (startBold != -1) {
            spannable.setSpan(StyleSpan(Typeface.BOLD), startBold, teksPoin.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        tvPoint.text = spannable
    }

    private fun updateVoucherCardUI(view: View, nilaiDiskonApplied: Int) {
        val cardVoucher = view.findViewById<com.google.android.material.card.MaterialCardView>(R.id.card_input_voucher)
        val layoutContent = view.findViewById<LinearLayout>(R.id.layout_voucher_content_bg)
        val tvTitle = view.findViewById<TextView>(R.id.tv_voucher_title)
        val tvSubtitle = view.findViewById<TextView>(R.id.tv_voucher_subtitle)
        val btnPakai = view.findViewById<MaterialButton>(R.id.btn_apply_promo)
        val arrow = view.findViewById<ImageView>(R.id.iv_voucher_arrow)
        val btnHapus = view.findViewById<ImageView>(R.id.iv_remove_voucher)
        val footerLink = view.findViewById<TextView>(R.id.tv_voucher_footer_link)

        val totalBelanjaSekarang = KeranjangManager.getTotalBelanja()

        cardVoucher.setCardBackgroundColor(Color.WHITE)
        cardVoucher.background = null
        cardVoucher.cardElevation = 4 * resources.displayMetrics.density
        layoutContent.setBackgroundColor(Color.TRANSPARENT)

        if (selectedVoucher != null) {
            cardVoucher.setBackgroundResource(R.drawable.bg_gradient_green_white)
            cardVoucher.setCardBackgroundColor(Color.TRANSPARENT)
            tvTitle.text = "Voucher berhasil dipakai"
            tvSubtitle.text = "Dapat diskon ${formatRupiah(nilaiDiskonApplied)} 🎊"
            tvSubtitle.setTextColor(Color.parseColor("#5D4037"))
            btnPakai.visibility = View.GONE
            arrow.visibility = View.GONE
            btnHapus.visibility = View.VISIBLE
            footerLink.visibility = View.GONE
        } else if (bestRecommendation != null) {
            cardVoucher.setCardBackgroundColor(Color.WHITE)
            layoutContent.setBackgroundResource(R.drawable.bg_gradient_green_white)

            val v = bestRecommendation!!
            val basis = if (v.tipe == "SIGNATURE") {
                KeranjangManager.getListPesanan().filter { it.menu.kategori == "signature" }.sumOf { it.hargaFinalSatuan * it.jumlah }
            } else totalBelanjaSekarang

            val pot = (basis * (v.persen / 100.0)).toInt().coerceAtMost(v.maxDiskon)
            tvTitle.text = "Voucher terbaik untukmu"
            tvSubtitle.text = "Dapat diskon ${formatRupiah(pot)} 🎊"
            tvSubtitle.setTextColor(Color.parseColor("#5D4037"))
            btnPakai.visibility = View.VISIBLE
            arrow.visibility = View.GONE
            btnHapus.visibility = View.GONE
            footerLink.visibility = View.GONE
        } else {
            cardVoucher.setCardBackgroundColor(Color.WHITE)
            layoutContent.setBackgroundColor(Color.WHITE)
            tvTitle.text = "Voucher Diskon Buat Kamu"
            tvSubtitle.text = "Lebih hemat pakai voucher diskon"
            tvSubtitle.setTextColor(Color.GRAY)
            btnPakai.visibility = View.GONE
            arrow.visibility = View.VISIBLE
            btnHapus.visibility = View.GONE
            footerLink.visibility = View.GONE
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