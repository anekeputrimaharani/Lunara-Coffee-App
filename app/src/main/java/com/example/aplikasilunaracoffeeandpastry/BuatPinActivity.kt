package com.example.aplikasilunaracoffeeandpastry

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.KeyEvent
import androidx.appcompat.app.AppCompatActivity
import com.example.aplikasilunaracoffeeandpastry.databinding.ActivityBuatPinBinding

class BuatPinActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBuatPinBinding
    private var userId: String = "" // Wadah buat nampung ID User

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBuatPinBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Tangkap ID dari halaman Daftar Akun
        userId = intent.getStringExtra("USER_ID") ?: ""

        setupPinInputs()

        binding.btnBack.setOnClickListener { finish() }

        binding.btnSkip.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra("SUDAH_LOGIN", true) // Anggap sudah login walau tanpa PIN
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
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
                    if (s?.length == 1 && i < edits.size - 1) {
                        edits[i + 1].requestFocus()
                    }
                    checkAndSubmit()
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

    private fun checkAndSubmit() {
        val pin = "${binding.etPin1.text}${binding.etPin2.text}${binding.etPin3.text}" +
                "${binding.etPin4.text}${binding.etPin5.text}${binding.etPin6.text}"

        if (pin.length == 6) {
            val intent = Intent(this, KonfirmasiPinActivity::class.java)
            intent.putExtra("PIN_AWAL", pin)
            intent.putExtra("USER_ID", userId) // [PENTING] Bawa ID-nya ke halaman konfirmasi
            startActivity(intent)
        }
    }
}