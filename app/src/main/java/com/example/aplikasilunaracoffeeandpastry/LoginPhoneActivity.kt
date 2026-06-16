package com.example.aplikasilunaracoffeeandpastry

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.firebase.firestore.FirebaseFirestore // Import Firestore

class LoginPhoneActivity : AppCompatActivity() {

    // Siapkan Database
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login_phone)

        val btnBack = findViewById<ImageView>(R.id.btn_back)
        val etPhone = findViewById<EditText>(R.id.et_phone_number)
        val btnMasuk = findViewById<MaterialButton>(R.id.btn_login_action)
        val tvError = findViewById<TextView>(R.id.tv_error_msg)

        btnBack.setOnClickListener { finish() }

        btnMasuk.setOnClickListener {
            var nomorHp = etPhone.text.toString().trim()
            if (nomorHp.startsWith("0")) nomorHp = nomorHp.substring(1)

            tvError.visibility = View.GONE

            if (nomorHp.isEmpty()) {
                tvError.visibility = View.VISIBLE
                tvError.text = getString(R.string.error_phone_empty)
            } else {
                // LOGIKA CEK SISTEM
                cekStatusUser(nomorHp)
            }
        }
    }

    private fun cekStatusUser(nomorHp: String) {
        showCustomToast("Mengecek nomor...")

        // Cari dokumen dengan ID nomorHp di koleksi "users"
        db.collection("users").document(nomorHp).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    // USER LAMA (Sudah Terdaftar)
                    // Langsung minta PIN
                    val intent = Intent(this, LoginPinActivity::class.java)
                    intent.putExtra("NOMOR_HP", nomorHp)
                    intent.putExtra("METODE_LOGIN", "PHONE")
                    startActivity(intent)
                } else {
                    // USER BARU (Belum Terdaftar)
                    // Arahkan ke OTP dulu buat verifikasi nomor
                    val intent = Intent(this, OtpActivity::class.java)
                    intent.putExtra("NOMOR_HP", nomorHp)
                    // Kasih tanda kalau ini mau DAFTAR
                    intent.putExtra("IS_REGISTER", true)
                    startActivity(intent)
                }
            }
            .addOnFailureListener {
                showCustomToast("Gagal mengecek: ${it.message}")
            }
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
}