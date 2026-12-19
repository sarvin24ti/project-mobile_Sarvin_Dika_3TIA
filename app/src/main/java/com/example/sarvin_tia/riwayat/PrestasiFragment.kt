package com.example.sarvin_tia.riwayat

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sarvin_tia.data.entity.PrestasiData
import com.example.sarvin_tia.databinding.FragmentListBinding

class PrestasiFragment : Fragment() {

    private var _binding: FragmentListBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvList.layoutManager = LinearLayoutManager(requireContext())
        (requireActivity() as RiwayatActivity).badges.observe(viewLifecycleOwner) { list ->
        binding.rvList.adapter = PrestasiAdapter(list) { item ->
            val status = if (item.terbuka) "Status: sudah kamu raih" else "Status: belum terbuka"
            AlertDialog.Builder(requireContext())
                .setTitle(item.judul)
                .setMessage("${item.deskripsi}\n\n$status")
                .setPositiveButton("Tutup", null)
                .show()
        }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}