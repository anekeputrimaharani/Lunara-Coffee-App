package com.example.aplikasilunaracoffeeandpastry

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class DiskonModel(
    // Data visual
    val image: Int,
    val title: String,
    val desc: String,
    val footer: String,

    // Data logic
    val id: Int,
    val tipe: String, // "ALL_MENU", "SIGNATURE", "DATE_SPECIAL"
    val persen: Int,
    val minBelanja: Int,
    val maxDiskon: Int
) : Parcelable