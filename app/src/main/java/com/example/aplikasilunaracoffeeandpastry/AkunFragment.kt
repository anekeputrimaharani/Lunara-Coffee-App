package com.example.aplikasilunaracoffeeandpastry

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.firestore.FirebaseFirestore

class AkunFragment : Fragment(R.layout.fragment_akun) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvUserInfo = view.findViewById<TextView>(R.id.tv_user_info)
        val tvUserName = view.findViewById<TextView>(R.id.tv_user_name)

        val sharedPref = requireActivity().getSharedPreferences("USER_DATA", Context.MODE_PRIVATE)
        val noHpUser = sharedPref.getString("no_hp", "") ?: ""

        // Load data user dari profil Firestore
        if (noHpUser.isNotEmpty()) {
            val db = FirebaseFirestore.getInstance()
            db.collection("users").document(noHpUser).get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        val namaReal = document.getString("nama") ?: "User Lunara"
                        tvUserName.text = namaReal
                        tvUserInfo.text = "+62$noHpUser"
                    }
                }
        }

        // Setup menu-menu Lunara Coffee & Pastry
        setupMenu(view.findViewById(R.id.menu_keamanan), "Keamanan Akun", R.drawable.keamanan_akun_logo)
        setupMenu(view.findViewById(R.id.menu_bahasa), "Ubah Bahasa Aplikasi", R.drawable.ubah_bahasa_aplikasi)
        setupMenu(view.findViewById(R.id.menu_pembayaran), "Metode Pembayaran", R.drawable.metode_pembayaran_logo)
        setupMenu(view.findViewById(R.id.menu_alamat), "Alamat Tersimpan", R.drawable.alamat_tersimpan)
        setupMenu(view.findViewById(R.id.menu_tentang), "Tentang Lunara", R.drawable.tentang_lunara_logo)
        setupMenu(view.findViewById(R.id.menu_kebijakan), "Kebijakan Privasi", R.drawable.kebijakan_privasi_logo)
        setupMenu(view.findViewById(R.id.menu_lapor), "Lapor Masalah", R.drawable.lapor_masalah_logo)
        setupMenu(view.findViewById(R.id.menu_pertanyaan), "Pertanyaan Umum", R.drawable.pertanyaan_umum_logo)

        // LOGIKA TOMBOL KELUAR, BERSIHKAN SESI
        val btnKeluar = view.findViewById<View>(R.id.btn_keluar)
        btnKeluar.setOnClickListener {
            // 1. Hapus nomor HP dan semua data login dari SharedPreferences
            val editor = sharedPref.edit()
            editor.clear()
            editor.apply()

            // 2. Lempar ke MainActivity dan hapus riwayat halaman
            val intent = Intent(requireContext(), MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)

            // 3. Matikan Activity saat ini agar tidak bisa diklik Back
            requireActivity().finish()

            showCustomToast("Kamu telah keluar.")
        }
    }

    private fun setupMenu(menuView: View, title: String, iconRes: Int) {
        val tvTitle = menuView.findViewById<TextView>(R.id.tv_menu_title)
        val ivIcon = menuView.findViewById<ImageView>(R.id.iv_menu_icon)
        tvTitle.text = title
        ivIcon.setImageResource(iconRes)
    }

    private fun showCustomToast(message: String) {
        val inflater = LayoutInflater.from(requireContext())
        val layout = inflater.inflate(R.layout.layout_custom_toast, null)
        layout.findViewById<TextView>(R.id.toast_text).text = message
        val toast = Toast(requireContext().applicationContext)
        toast.duration = Toast.LENGTH_SHORT
        toast.setGravity(Gravity.TOP or Gravity.CENTER_HORIZONTAL, 0, 120)
        toast.view = layout
        toast.show()
    }
}