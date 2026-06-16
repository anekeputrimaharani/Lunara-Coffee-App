package com.example.aplikasilunaracoffeeandpastry

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.aplikasilunaracoffeeandpastry.databinding.ActivityLoginPinBinding
import com.google.firebase.firestore.FirebaseFirestore // [PENTING] Import Firestore

class LoginPinActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginPinBinding

    // Siapkan Database
    private val db = FirebaseFirestore.getInstance()

    // Variabel buat simpan ID User (bisa No HP atau Email)
    private var userId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginPinBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Ambil Data dari Intent
        val nomorHp = intent.getStringExtra("NOMOR_HP") ?: ""
        val email = intent.getStringExtra("EMAIL_USER") ?: ""
        val loginMethod = intent.getStringExtra("METODE_LOGIN") ?: "PHONE"

        // Tentukan User ID-nya siapa? (Kalau Google pake Email, kalau HP pake No HP)
        userId = if (loginMethod == "PHONE") nomorHp else email

        setupPinInputs()

        binding.btnBack.setOnClickListener { finish() }

        // LOGIKA TAMPILAN (GOOGLE vs HP)
        if (loginMethod == "GOOGLE") {
            // MODE GOOGLE: Sembunyikan OTP, Munculkan Link Gmail
            binding.tvUseOtp.visibility = View.GONE
            binding.tvSendLinkGmail.visibility = View.VISIBLE

            // Kalau diklik, pindah ke halaman Amplop Surat (LinkGmailSentActivity)
            binding.tvSendLinkGmail.setOnClickListener {
                val intent = Intent(this, LinkGmailSentActivity::class.java)
                startActivity(intent)
            }
        } else {
            // MODE HP: Munculkan OTP, Sembunyikan Link Gmail
            binding.tvUseOtp.visibility = View.VISIBLE
            binding.tvSendLinkGmail.visibility = View.GONE

            // Kalau diklik, pindah ke OTP
            binding.tvUseOtp.setOnClickListener {
                val intent = Intent(this, OtpActivity::class.java)
                intent.putExtra("NOMOR_HP", nomorHp)
                intent.putExtra("METODE_LOGIN", "PHONE")
                intent.putExtra("IS_LOGIN", true) // Bypass PIN lewat OTP
                startActivity(intent)
            }
        }
    }

    private fun setupPinInputs() {
        val edits = listOf(
            binding.etPin1, binding.etPin2, binding.etPin3,
            binding.etPin4, binding.etPin5, binding.etPin6
        )

        for (i in edits.indices) {
            edits[i].addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    if (s?.isNotEmpty() == true) {
                        binding.tvError.visibility = View.GONE
                    }

                    if (s?.length == 1 && i < edits.size - 1) {
                        edits[i + 1].requestFocus()
                    }

                    checkLogin()
                }
                override fun afterTextChanged(s: Editable?) {}
            })

            edits[i].setOnKeyListener { _, keyCode, event ->
                if (keyCode == KeyEvent.KEYCODE_DEL && event.action == KeyEvent.ACTION_DOWN) {
                    if (edits[i].text.isEmpty() && i > 0) {
                        edits[i - 1].requestFocus()
                        edits[i - 1].setSelection(edits[i - 1].text.length)
                        return@setOnKeyListener true
                    }
                }
                false
            }
        }
    }

    private fun checkLogin() {
        val inputPin = "${binding.etPin1.text}${binding.etPin2.text}${binding.etPin3.text}" +
                "${binding.etPin4.text}${binding.etPin5.text}${binding.etPin6.text}"

        // Kalau PIN sudah 6 digit, cek ke Firebase
        if (inputPin.length == 6) {
            verifikasiPinKeFirebase(inputPin)
        }
    }

    private fun verifikasiPinKeFirebase(inputPin: String) {
        // Matikan input biar user gak spam ngetik pas lagi loading
        binding.containerPin.isEnabled = false

        // Cek dokumen user di Firebase
        db.collection("users").document(userId).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    // Ambil PIN asli dari database
                    val realPin = document.getString("pin")

                    if (realPin == inputPin) {
                        //PIN BENAR
                        onLoginSuccess()
                    } else {
                        // PIN SALAH
                        onLoginFailure()
                    }
                } else {
                    //  User gak ketemu
                    showCustomToast("User tidak ditemukan!")
                    onLoginFailure()
                }
                // Nyalakan input lagi
                binding.containerPin.isEnabled = true
            }
            .addOnFailureListener {
                // Kalau internet mati atau error lain
                showCustomToast("Gagal cek PIN. Periksa koneksi internet.")
                onLoginFailure()
                binding.containerPin.isEnabled = true
            }
    }

    private fun onLoginSuccess() {
        showCustomToast("Selamat Datang Kembali!")

        //  SIMPAN IDENTITAS KE MEMORI HP
        // simpan userId (No HP ) agar Activity lain bisa kenal siapa yang login
        val sharedPref = getSharedPreferences("USER_DATA", MODE_PRIVATE)
        val editor = sharedPref.edit()
        editor.putString("no_hp", userId) // userId ini berisi nomor HP atau Email tadi
        editor.putBoolean("is_logged_in", true)
        editor.apply() // simpan

        val intent = Intent(this, MainActivity::class.java)
        intent.putExtra("SUDAH_LOGIN", true)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }

    private fun onLoginFailure() {
        binding.tvError.visibility = View.VISIBLE
        binding.etPin1.setText(""); binding.etPin2.setText(""); binding.etPin3.setText("")
        binding.etPin4.setText(""); binding.etPin5.setText(""); binding.etPin6.setText("")
        binding.etPin1.requestFocus()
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