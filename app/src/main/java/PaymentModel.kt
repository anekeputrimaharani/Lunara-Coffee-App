package com.example.aplikasilunaracoffeeandpastry

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class PaymentModel(
    val id: Int,
    val nama: String,
    val image: Int,
    val deskripsi: String = "" //  untuk "Minimal pembayaran..."
) : Parcelable