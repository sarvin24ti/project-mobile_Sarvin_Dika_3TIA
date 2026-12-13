package com.example.sarvin_tia.riwayat

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sarvin_tia.data.AppDatabase
import com.example.sarvin_tia.data.entity.Riwayat
import com.example.sarvin_tia.data.entity.gambarResId
import com.example.sarvin_tia.databinding.FragmentListBinding
import com.example.sarvin_tia.latihan.DetailActivity

class RiwayatFragment : Fragment() {

    private var _binding: FragmentListBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: RiwayatAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = RiwayatAdapter(
            emptyList(),
            onItemClick = { item ->
                // Ketuk: buka timer latihan
                val intent = Intent(requireContext(), DetailActivity::class.java).apply {
                    putExtra("EXTRA_NAMA", item.nama)
                    putExtra("EXTRA_DURASI", item.durasiDetik)
                    putExtra("EXTRA_GAMBAR", item.gambarResId(requireContext()))
                }
                startActivity(intent)
            },
            onItemLongClick = { item ->
                // Tekan lama: ubah nama, ubah status, atau hapus
                val opsi = arrayOf(
                    "Ubah nama",
                    if (item.selesai) "Tandai belum selesai" else "Tandai selesai",
                    "Hapus"
                )
                AlertDialog.Builder(requireContext())
                    .setTitle(item.nama)
                    .setItems(opsi) { _, which ->
                        when (which) {
                            0 -> dialogUbahNama(item)
                            1 -> ubahStatus(item)
                            else -> dialogHapus(item)
                        }
                    }
                    .show()
            }
        )

        binding.rvList.layoutManager = LinearLayoutManager(requireContext())
        binding.rvList.adapter = adapter
    }

    // Dimuat ulang setiap kembali ke layar ini (misalnya setelah selesai latihan)
    override fun onResume() {
        super.onResume()
        muatData()
    }

    // READ: ambil semua data dari Room
    private fun muatData() {
        val ctx = requireContext().applicationContext
        AppDatabase.dbExecutor.execute {
            val data = AppDatabase.getInstance(ctx).riwayatDao().getAll()
            activity?.runOnUiThread {
                if (_binding == null) return@runOnUiThread
                adapter.submitList(data)
                binding.tvKosong.visibility = if (data.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }

    // UPDATE: ubah status selesai / belum selesai
    private fun ubahStatus(item: Riwayat) {
        val ctx = requireContext().applicationContext
        AppDatabase.dbExecutor.execute {
            AppDatabase.getInstance(ctx).riwayatDao().update(item.copy(selesai = !item.selesai))
            activity?.runOnUiThread { muatData() }
        }
    }

    // UPDATE: ubah nama latihan
    private fun dialogUbahNama(item: Riwayat) {
        val input = EditText(requireContext()).apply {
            setText(item.nama)
            setSelection(text.length)
        }
        val wadah = FrameLayout(requireContext()).apply {
            setPadding(56, 24, 56, 0)
            addView(input)
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Ubah nama latihan")
            .setView(wadah)
            .setPositiveButton("Simpan") { _, _ ->
                val namaBaru = input.text.toString().trim()
                if (namaBaru.isEmpty()) {
                    Toast.makeText(requireContext(), "Nama tidak boleh kosong", Toast.LENGTH_SHORT).show()
                } else {
                    val ctx = requireContext().applicationContext
                    AppDatabase.dbExecutor.execute {
                        AppDatabase.getInstance(ctx).riwayatDao().update(item.copy(nama = namaBaru))
                        activity?.runOnUiThread { muatData() }
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    // DELETE: hapus satu riwayat
    private fun dialogHapus(item: Riwayat) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus riwayat")
            .setMessage("Hapus \"${item.nama}\" dari riwayat?")
            .setPositiveButton("Hapus") { _, _ ->
                val ctx = requireContext().applicationContext
                AppDatabase.dbExecutor.execute {
                    AppDatabase.getInstance(ctx).riwayatDao().delete(item)
                    activity?.runOnUiThread {
                        muatData()
                        Toast.makeText(ctx, "Riwayat dihapus", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}