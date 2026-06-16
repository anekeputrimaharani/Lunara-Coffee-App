package com.example.aplikasilunaracoffeeandpastry

object KeranjangManager {

    //DATA MASTER VOUCHER
    // Disimpan di sini agar bisa diakses oleh Checkout (untuk rekomendasi)
    // dan PilihVoucherActivity (untuk list pilihan).
    val daftarVoucherGlobal = listOf(
        DiskonModel(
            id = 1,
            image = R.drawable.diskon_30_persen,
            title = "Diskon Semua Menu 30%",
            desc = "Min. belanja 90rb, Max. diskon 43rb",
            footer = "Berlaku untuk semua menu",
            tipe = "ALL_MENU",
            persen = 30,
            minBelanja = 90000,
            maxDiskon = 43000
        ),
        DiskonModel(
            id = 2,
            image = R.drawable.diskon_20_persen,
            title = "Diskon Signature 20%",
            desc = "Khusus menu Lunara Signature. Min 35rb, Max. diskon 10rb",
            footer = "Maksimal diskon 10rb",
            tipe = "SIGNATURE",
            persen = 20,
            minBelanja = 35000,
            maxDiskon = 10000
        ),
        DiskonModel(
            id = 3,
            image = R.drawable.diskon_15_persen,
            title = "Promo Akhir Bulan 15%",
            desc = "Berlaku tgl 25-29. Min 50rb, Max. diskon 20rb",
            footer = "Maksimal diskon 20rb",
            tipe = "DATE_SPECIAL",
            persen = 15,
            minBelanja = 50000,
            maxDiskon = 20000
        )
    )

    // LOGIKA KERANJANG BELANJA

    // Model Data Item Keranjang
    data class ItemKeranjang(
        val menu: MenuModel,
        val jumlah: Int,
        val hargaFinalSatuan: Int, // Harga setelah topping/size
        val catatan: String // Penting: Untuk membedakan varian
    )

    // List Penyimpanan Utama (Private)
    private val daftarPesanan = mutableListOf<ItemKeranjang>()

    // Fungsi Tambah Item
    fun tambahItem(itemBaru: ItemKeranjang) {
        // Cek apakah ada menu yang SAMA PERSIS (Nama, Harga, DAN Catatan)
        val itemSama = daftarPesanan.find {
            it.menu.nama == itemBaru.menu.nama &&
                    it.hargaFinalSatuan == itemBaru.hargaFinalSatuan &&
                    it.catatan == itemBaru.catatan
        }

        if (itemSama != null) {
            // Kalau sudah ada, update jumlahnya saja
            val index = daftarPesanan.indexOf(itemSama)
            val qtyBaru = itemSama.jumlah + itemBaru.jumlah
            daftarPesanan[index] = itemSama.copy(jumlah = qtyBaru)
        } else {
            // Kalau beda, masukkan sebagai item baru
            daftarPesanan.add(itemBaru)
        }
    }

    // Fungsi Update Qty (Dipakai di BottomSheet)
    fun updateQty(item: ItemKeranjang, newQty: Int) {
        val index = daftarPesanan.indexOf(item)
        if (index != -1) {
            if (newQty > 0) {
                // Update jumlah baru
                daftarPesanan[index] = item.copy(jumlah = newQty)
            } else {
                // Kalau jumlah jadi 0, hapus item dari list
                daftarPesanan.removeAt(index)
            }
        }
    }

    // Getter List (Dipakai oleh Adapter)
    fun getListPesanan(): MutableList<ItemKeranjang> {
        return daftarPesanan
    }

    // Hitung Total Qty per Menu (Untuk Badge "1X")
    fun getTotalQtyPerMenu(namaMenuId: Int): Int {
        return daftarPesanan.filter { it.menu.nama == namaMenuId }.sumOf { it.jumlah }
    }

    // Hitung Total Harga Belanja
    fun getTotalBelanja(): Int {
        return daftarPesanan.sumOf { it.hargaFinalSatuan * it.jumlah }
    }

    // Hitung Total Item (Untuk Badge Icon Tas)
    fun getTotalItemCount(): Int {
        return daftarPesanan.sumOf { it.jumlah }
    }

    // Hapus Semua
    fun hapusSemua() {
        daftarPesanan.clear()
    }
    fun updateItem(index: Int, itemBaru: ItemKeranjang) {
        if (index in daftarPesanan.indices) {
            daftarPesanan[index] = itemBaru
        }
    }
}