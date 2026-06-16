package com.example.aplikasilunaracoffeeandpastry

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.aplikasilunaracoffeeandpastry.databinding.ActivityAkunBerhasilBinding

class AkunBerhasilActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAkunBerhasilBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAkunBerhasilBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // pas tombol lanjut diklik, baru masuk ke beranda utama
        binding.btnLanjut.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)

            // kirim sinyal ke mainactivity kalau user ini barusan sukses login/daftar
            intent.putExtra("SUDAH_LOGIN", true)


            // hapus semua history halaman sebelumnya (daftar, pin, dll) biar user gak bisa back
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }
}