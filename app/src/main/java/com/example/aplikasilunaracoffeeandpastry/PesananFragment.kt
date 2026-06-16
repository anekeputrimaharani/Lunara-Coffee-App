package com.example.aplikasilunaracoffeeandpastry

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class PesananFragment : Fragment() {

    private lateinit var adapter: RiwayatAdapter
    private val listRiwayat = mutableListOf<RiwayatModel>()
    private lateinit var layoutEmpty: LinearLayout
    private lateinit var rvRiwayat: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_pesanan, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Inisialisasi Komponen UI
        layoutEmpty = view.findViewById(R.id.layout_empty_state)
        rvRiwayat = view.findViewById(R.id.rv_riwayat_pesanan)
        val btnMulaiPesan = view.findViewById<MaterialButton>(R.id.btn_mulai_pesan)

        // Setup RecyclerView
        adapter = RiwayatAdapter(listRiwayat)
        rvRiwayat.layoutManager = LinearLayoutManager(requireContext())
        rvRiwayat.adapter = adapter

        // Tarik Data Real-time dari Firestore
        loadRiwayatUser()

        btnMulaiPesan.setOnClickListener {
            val menuTab = requireActivity().findViewById<View>(R.id.nav_menu)
            menuTab.performClick()
        }
    }

    private fun loadRiwayatUser() {
        // Mengambil nomor HP user yang sedang login dari SharedPreferences
        val sharedPref = requireActivity().getSharedPreferences("USER_DATA", Context.MODE_PRIVATE)
        val noHpUser = sharedPref.getString("no_hp", "") ?: ""

        if (noHpUser.isNotEmpty()) {
            val db = FirebaseFirestore.getInstance()

            // users -> {no_hp_user} -> riwayat_pesanan
            db.collection("users").document(noHpUser)
                .collection("riwayat_pesanan")
                .orderBy("tanggal", Query.Direction.DESCENDING) // Pesanan terbaru tampil di atas
                .addSnapshotListener { snapshot, e ->
                    if (e != null) return@addSnapshotListener

                    if (snapshot != null) {
                        listRiwayat.clear()
                        for (doc in snapshot.documents) {
                            val data = doc.toObject(RiwayatModel::class.java)
                            if (data != null) {
                                listRiwayat.add(data)
                            }
                        }

                        // Update Tampilan Berdasarkan Jumlah Data
                        if (listRiwayat.isEmpty()) {
                            layoutEmpty.visibility = View.VISIBLE
                            rvRiwayat.visibility = View.GONE
                        } else {
                            layoutEmpty.visibility = View.GONE
                            rvRiwayat.visibility = View.VISIBLE
                            adapter.notifyDataSetChanged()
                        }
                    }
                }
        } else {
            // Jika no hp kosong (belum login), tampilkan empty state
            layoutEmpty.visibility = View.VISIBLE
            rvRiwayat.visibility = View.GONE
        }
    }
}