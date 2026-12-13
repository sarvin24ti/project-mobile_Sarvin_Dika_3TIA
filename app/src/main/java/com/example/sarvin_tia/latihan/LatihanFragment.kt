package com.example.sarvin_tia.latihan

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.sarvin_tia.adjustHeightToContent
import com.example.sarvin_tia.data.model.GerakanData
import com.example.sarvin_tia.databinding.FragmentLatihanBinding

class LatihanFragment : Fragment() {

    private var _binding: FragmentLatihanBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLatihanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val ctx = requireContext()

        binding.btnMulaiTimer.setOnClickListener {
            startActivity(Intent(ctx, DetailActivity::class.java))
        }

        val data = GerakanData.list
        binding.lvGerakan.adapter = GerakanAdapter(ctx, data)
        binding.lvGerakan.adjustHeightToContent()

        binding.lvGerakan.setOnItemClickListener { _, _, position, _ ->
            val gerakan = data[position]
            val intent = Intent(ctx, DetailActivity::class.java).apply {
                putExtra("EXTRA_NAMA", gerakan.nama)
                putExtra("EXTRA_DURASI", gerakan.durasiDetik)
                putExtra("EXTRA_GAMBAR", gerakan.gambar)
            }
            startActivity(intent)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
