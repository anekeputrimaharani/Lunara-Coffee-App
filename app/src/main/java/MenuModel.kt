package com.example.aplikasilunaracoffeeandpastry

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

// MENU MODEL
@Parcelize
data class MenuModel(
    val image: Int,
    val imageDetail: Int,
    val nama: Int,
    val harga: Int,
    val desc: Int,
    val kategori: String = "umum"
) : Parcelable

// KATEGORI MENU
data class KategoriModel(
    val id: String,
    val nama: String,
    val iconActive: Int,
    val iconInactive: Int,
    var isSelected: Boolean = false
)