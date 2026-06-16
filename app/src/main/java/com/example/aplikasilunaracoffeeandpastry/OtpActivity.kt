package com.example.aplikasilunaracoffeeandpastry

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class OtpActivity : AppCompatActivity() {

    private lateinit var countDownTimer: CountDownTimer

    private lateinit var et1: EditText
    private lateinit var et2: EditText
    private lateinit var et3: EditText
    private lateinit var et4: EditText
    private lateinit var et5: EditText
    private lateinit var et6: EditText

    private lateinit var tvOtpError: TextView

    // Variable untuk cek status: Apakah ini Login atau Daftar?
    private var isLoginMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_otp)

        val btnBack = findViewById<ImageView>(R.id.btn_back)
        val tvSubtitle = findViewById<TextView>(R.id.tv_subtitle)
        val tvTimer = findViewById<TextView>(R.id.tv_timer)
        val tvResendLabel = findViewById<TextView>(R.id.tv_resend_label)
        tvOtpError = findViewById(R.id.tv_otp_error)

        et1 = findViewById(R.id.et_otp_1)
        et2 = findViewById(R.id.et_otp_2)
        et3 = findViewById(R.id.et_otp_3)
        et4 = findViewById(R.id.et_otp_4)
        et5 = findViewById(R.id.et_otp_5)
        et6 = findViewById(R.id.et_otp_6)

        val nomorHp = intent.getStringExtra("NOMOR_HP") ?: ""
        // Cek apakah dikirim sinyal LOGIN
        isLoginMode = intent.getBooleanExtra("IS_LOGIN", false)

        tvSubtitle.text = getString(R.string.otp_subtitle_format, nomorHp)

        startTimer(tvTimer, tvResendLabel)

        btnBack.setOnClickListener { finish() }

        setupOtpInputs()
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

    private fun startTimer(tvTimer: TextView, tvResendLabel: TextView) {
        tvTimer.setOnClickListener(null)
        tvTimer.setTextColor(Color.parseColor("#757373"))
        tvResendLabel.text = getString(R.string.msg_wait_resend_otp)

        countDownTimer = object : CountDownTimer(60000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val minutes = millisUntilFinished / 1000 / 60
                val seconds = millisUntilFinished / 1000 % 60
                tvTimer.text = String.format("%02d.%02d", minutes, seconds)
            }

            override fun onFinish() {
                tvResendLabel.text = getString(R.string.msg_not_received_otp)
                tvTimer.text = getString(R.string.action_resend)
                tvTimer.setTextColor(Color.parseColor("#5D3B1E"))

                tvTimer.setOnClickListener {
                    tvOtpError.visibility = View.GONE
                    showCustomToast(getString(R.string.msg_otp_sent))
                    startTimer(tvTimer, tvResendLabel)
                }
            }
        }.start()
    }

    private fun setupOtpInputs() {
        et1.addTextChangedListener(GenericTextWatcher(et1, et2))
        et2.addTextChangedListener(GenericTextWatcher(et2, et3))
        et3.addTextChangedListener(GenericTextWatcher(et3, et4))
        et4.addTextChangedListener(GenericTextWatcher(et4, et5))
        et5.addTextChangedListener(GenericTextWatcher(et5, et6))
        et6.addTextChangedListener(GenericTextWatcher(et6, null))
    }

    inner class GenericTextWatcher(private val currentView: EditText, private val nextView: EditText?) : TextWatcher {
        override fun afterTextChanged(editable: Editable?) {
            val text = editable.toString()

            if (tvOtpError.visibility == View.VISIBLE) {
                tvOtpError.visibility = View.GONE
            }

            if (text.length == 1 && nextView != null) {
                nextView.requestFocus()
            }

            // Cek setiap kali ngetik
            verifikasiOtp()
        }
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
    }

    private fun verifikasiOtp() {
        val otpCode = "${et1.text}${et2.text}${et3.text}${et4.text}${et5.text}${et6.text}"
        tvOtpError.visibility = View.GONE

        if (otpCode.length == 6) {
            val nomorHp = intent.getStringExtra("NOMOR_HP") ?: ""
            // Ambil Status Intent
            val isLogin = intent.getBooleanExtra("IS_LOGIN", false)
            val isRegister = intent.getBooleanExtra("IS_REGISTER", false)

            if (isRegister) {
                // USER BARU (Dari LoginPhoneActivity yang gak nemu user)
                showCustomToast("Verifikasi Berhasil! Silakan lengkapi data.")

                val intent = Intent(this, DaftarAkunActivity::class.java)
                intent.putExtra("METODE_LOGIN", "PHONE")
                intent.putExtra("USER_DATA", nomorHp)
                startActivity(intent)
                finish()
            }
            else if (isLogin) {
                //  LUPA PIN (Dari LoginPinActivity)
                showCustomToast("Login Berhasil! Selamat Datang.")

                val intent = Intent(this, MainActivity::class.java)
                intent.putExtra("SUDAH_LOGIN", true)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::countDownTimer.isInitialized) {
            countDownTimer.cancel()
        }
    }
}