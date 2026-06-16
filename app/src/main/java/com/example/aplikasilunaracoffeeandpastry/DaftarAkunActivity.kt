package com.example.aplikasilunaracoffeeandpastry

import android.content.Context // Import tambahan untuk SharedPreferences
import android.content.Intent
import android.app.DatePickerDialog
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.aplikasilunaracoffeeandpastry.databinding.ActivityDaftarAkunBinding
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar

class DaftarAkunActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDaftarAkunBinding
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDaftarAkunBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val loginMethod = intent.getStringExtra("METODE_LOGIN") ?: "PHONE"
        val userData = intent.getStringExtra("USER_DATA") ?: ""

        if (loginMethod == "PHONE") {
            setupModePhone(userData)
        } else if (loginMethod == "GOOGLE") {
            setupModeGoogle(userData)
        }

        setupFooterText()

        binding.etDob.setOnClickListener {
            binding.etDob.error = null
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
                val date = "$selectedDay/${selectedMonth + 1}/$selectedYear"
                binding.etDob.setText(date)
            }, year, month, day).show()
        }

        binding.btnBack.setOnClickListener { finish() }

        binding.btnDaftar.setOnClickListener {
            if (cekValidasi()) {
                simpanKeFirestore()
            }
        }
    }

    private fun simpanKeFirestore() {
        showCustomToast("Menyimpan data...")
        binding.btnDaftar.isEnabled = false

        val nama = binding.etName.text.toString().trim()
        val tglLahir = binding.etDob.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val phone = binding.etPhoneNumber.text.toString().trim()
        val loginMethod = intent.getStringExtra("METODE_LOGIN") ?: "PHONE"

        //  poin awal 0 agar tidak kosong di database
        val userMap = hashMapOf(
            "nama_panggilan" to nama,
            "tanggal_lahir" to tglLahir,
            "email" to email,
            "no_hp" to phone,
            "metode_login" to loginMethod,
            "role" to "customer",
            "poin" to 0, // Inisialisasi poin ke 0
            "dibuat_pada" to com.google.firebase.Timestamp.now()
        )

        val documentId = if (loginMethod == "PHONE") phone else email

        db.collection("users").document(documentId)
            .set(userMap)
            .addOnSuccessListener {
                // SIMPAN SESSION LOGIN]
                val sharedPref = getSharedPreferences("USER_DATA", Context.MODE_PRIVATE)
                val editor = sharedPref.edit()
                editor.putString("no_hp", phone) // Simpan No HP ke memori lokal
                editor.apply()

                showCustomToast("Data berhasil disimpan! Silakan buat PIN.")

                val intent = Intent(this, BuatPinActivity::class.java)
                intent.putExtra("USER_ID", documentId)
                startActivity(intent)
                finish()
            }
            .addOnFailureListener { e ->
                showCustomToast("Gagal menyimpan: ${e.message}")
                binding.btnDaftar.isEnabled = true
            }
    }

    private fun cekValidasi(): Boolean {
        var isValid = true
        val nama = binding.etName.text.toString().trim()
        if (nama.isEmpty()) {
            binding.etName.error = "Nama Panggilan harus diisi"
            binding.etName.requestFocus()
            isValid = false
        }

        val email = binding.etEmail.text.toString().trim()
        val loginMethod = intent.getStringExtra("METODE_LOGIN") ?: "PHONE"

        if (loginMethod == "GOOGLE" && email.isEmpty()) {
            binding.etEmail.error = "Email wajib diisi"
            isValid = false
        } else if (email.isNotEmpty() && !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.error = "Format email tidak valid"
            isValid = false
        }
        return isValid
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

    private fun setupModePhone(phoneNumber: String) {
        binding.labelPhone.visibility = View.VISIBLE
        binding.etPhoneNumber.visibility = View.VISIBLE
        binding.etPhoneNumber.setText(phoneNumber)
        binding.etPhoneNumber.isEnabled = false
        binding.labelEmail.text = "Alamat Email (Opsional)"
        binding.etEmail.setText("")
        binding.etEmail.isEnabled = true
    }

    private fun setupModeGoogle(email: String) {
        binding.labelPhone.visibility = View.GONE
        binding.etPhoneNumber.visibility = View.GONE
        binding.labelEmail.text = "Alamat Email *"
        binding.etEmail.setText(email)
        binding.etEmail.isEnabled = false
    }

    private fun setupFooterText() {
        val fullText = "Dengan klik Daftar, kamu setuju dengan Syarat & Ketentuan serta Kebijakan Privasi Lunara."
        val spannableString = SpannableString(fullText)
        val brownColor = Color.parseColor("#5D4037")
        val target1 = "Syarat & Ketentuan"
        val startIndex1 = fullText.indexOf(target1)
        val endIndex1 = startIndex1 + target1.length
        if (startIndex1 >= 0) {
            spannableString.setSpan(ForegroundColorSpan(brownColor), startIndex1, endIndex1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
            spannableString.setSpan(StyleSpan(Typeface.BOLD), startIndex1, endIndex1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        val target2 = "Kebijakan Privasi"
        val startIndex2 = fullText.indexOf(target2)
        val endIndex2 = startIndex2 + target2.length
        if (startIndex2 >= 0) {
            spannableString.setSpan(ForegroundColorSpan(brownColor), startIndex2, endIndex2, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
            spannableString.setSpan(StyleSpan(Typeface.BOLD), startIndex2, endIndex2, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        binding.tvTerms.text = spannableString
    }
}