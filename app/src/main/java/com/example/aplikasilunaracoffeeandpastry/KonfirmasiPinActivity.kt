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
import com.example.aplikasilunaracoffeeandpastry.databinding.ActivityKonfirmasiPinBinding
import com.google.firebase.firestore.FirebaseFirestore // [BARU] Import Firestore

class KonfirmasiPinActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKonfirmasiPinBinding
    private val db = FirebaseFirestore.getInstance() // [BARU] Siapkan Database

    private var pinAwal: String = ""
    private var userId: String = "" // [BARU]

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityKonfirmasiPinBinding.inflate(layoutInflater)
        setContentView(binding.root)

        pinAwal = intent.getStringExtra("PIN_AWAL") ?: ""
        userId = intent.getStringExtra("USER_ID") ?: ""

        setupPinInputs()

        binding.btnBack.setOnClickListener { finish() }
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
                    checkAndValidate()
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

    private fun checkAndValidate() {
        val pinKonfirmasi = "${binding.etPin1.text}${binding.etPin2.text}${binding.etPin3.text}" +
                "${binding.etPin4.text}${binding.etPin5.text}${binding.etPin6.text}"

        if (pinKonfirmasi.length == 6) {
            if (pinKonfirmasi == pinAwal) {
                // [UBAH] Jangan langsung pindah, SIMPAN DULU!
                simpanPinKeDatabase(pinKonfirmasi)
            } else {
                onPinFailure()
            }
        }
    }

    // Fungsi Simpan ke Firebase
    private fun simpanPinKeDatabase(pinFix: String) {
        // Matikan input biar gak dipencet lagi
        binding.etPin1.isEnabled = false
        binding.etPin2.isEnabled = false
        binding.etPin3.isEnabled = false
        binding.etPin4.isEnabled = false
        binding.etPin5.isEnabled = false
        binding.etPin6.isEnabled = false

        showCustomToast("Menyimpan PIN...")

        // Update field "pin" di dokumen user yang sesuai ID
        db.collection("users").document(userId)
            .update("pin", pinFix)
            .addOnSuccessListener {
                // Sukses Simpan -> Pindah ke Akun Berhasil
                val intent = Intent(this, AkunBerhasilActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
            .addOnFailureListener { e ->
                // Gagal Simpan
                showCustomToast("Gagal simpan: ${e.message}")
                // Nyalain lagi inputnya
                binding.etPin1.isEnabled = true
                binding.etPin2.isEnabled = true
                binding.etPin3.isEnabled = true
                binding.etPin4.isEnabled = true
                binding.etPin5.isEnabled = true
                binding.etPin6.isEnabled = true
                onPinFailure() // Reset tampilan PIN
            }
    }

    private fun onPinFailure() {
        binding.tvError.text = "PIN tidak cocok, coba lagi"
        binding.etPin1.setText(""); binding.etPin2.setText("")
        binding.etPin3.setText(""); binding.etPin4.setText("")
        binding.etPin5.setText(""); binding.etPin6.setText("")
        binding.etPin1.requestFocus()
        binding.tvError.visibility = View.VISIBLE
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