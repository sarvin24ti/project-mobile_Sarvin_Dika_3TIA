package com.example.sarvin_tia.latihan_custom

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sarvin_tia.R
import com.example.sarvin_tia.data.api.RetrofitClient
import com.example.sarvin_tia.data.model.LatihanCustom
import com.example.sarvin_tia.databinding.FragmentLatihanCustomBinding
import kotlinx.coroutines.launch

class LatihanCustomFragment : Fragment() {

    private var _binding: FragmentLatihanCustomBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: LatihanCustomAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLatihanCustomBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationIcon(R.drawable.ic_arrow_back)
        binding.toolbar.setNavigationOnClickListener { requireActivity().finish() }

        adapter = LatihanCustomAdapter(
            onEdit = { latihan -> openForm(latihan) },
            onDelete = { latihan -> confirmDelete(latihan) }
        )

        binding.rvLatihanCustom.layoutManager = LinearLayoutManager(requireContext())
        binding.rvLatihanCustom.adapter = adapter
        binding.fabAddLatihan.setOnClickListener { openForm() }
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) loadLatihan()
    }

    private fun openForm(latihan: LatihanCustom? = null) {
        val intent = Intent(requireContext(), LatihanCustomFormActivity::class.java)
        if (latihan != null) {
            intent.putExtra("id", latihan.id)
            intent.putExtra("nama_gerakan", latihan.namaGerakan)
            intent.putExtra("kategori", latihan.kategori)
            intent.putExtra("detail_latihan", latihan.detailLatihan)
            intent.putExtra("xp", latihan.xp)
        }
        startActivity(intent)
    }

    private fun loadLatihan() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val list = RetrofitClient.service.getLatihan(RetrofitClient.API_KEY)
                if (_binding == null) return@launch
                adapter.updateData(list)
                binding.tvEmpty.isVisible = list.isEmpty()
            } catch (e: Exception) {
                Log.e("REST_API", "Gagal load latihan", e)
                if (_binding != null) {
                    Toast.makeText(
                        requireContext(),
                        "Gagal memuat daftar latihan",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun confirmDelete(latihan: LatihanCustom) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus latihan")
            .setMessage("Hapus gerakan '${latihan.namaGerakan}'?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        val response = RetrofitClient.service.deleteLatihan(
                            RetrofitClient.API_KEY,
                            "eq.${latihan.id}"
                        )
                        if (response.isSuccessful) {
                            loadLatihan()
                        } else {
                            Toast.makeText(
                                requireContext(),
                                "Gagal: ${response.code()}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    } catch (e: Exception) {
                        Log.e("REST_API", "Gagal hapus latihan", e)
                        Toast.makeText(
                            requireContext(),
                            "Koneksi gagal",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
            .show()
    }

    override fun onDestroyView() {
        binding.rvLatihanCustom.adapter = null
        _binding = null
        super.onDestroyView()
    }
}