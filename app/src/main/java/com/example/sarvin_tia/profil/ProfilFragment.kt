package com.example.sarvin_tia.profil

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.sarvin_tia.data.api.NetworkHelper
import com.example.sarvin_tia.databinding.FragmentProfilBinding
import com.google.android.material.snackbar.Snackbar

class ProfilFragment : Fragment() {

    private var _binding: FragmentProfilBinding? = null
    private val binding get() = _binding!!

    private val daftarTarget = listOf(
        "Menurunkan berat badan",
        "Membentuk otot",
        "Menjaga kebugaran",
        "Meningkatkan stamina"
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfilBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val ctx = requireContext()
        val sharedPref = ctx.getSharedPreferences("FitLevelPref", Context.MODE_PRIVATE)

        val savedName = sharedPref.getString("nama", null)
            ?: sharedPref.getString("username", "Sarvin")
            ?: "Sarvin"
        binding.tvProfilNamaHeader.text = savedName
        binding.tvAvatarProfil.text = NetworkHelper.userInitials(savedName)

        binding.spTarget.adapter = ArrayAdapter(
            ctx,
            android.R.layout.simple_spinner_dropdown_item,
            daftarTarget
        )
        binding.spTarget.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) {}
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }

        binding.sbMenit.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                binding.tvMenitValue.text = "$progress menit"
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        // Muat data tersimpan dari SharedPreferences
        binding.etNamaProfil.setText(sharedPref.getString("profil_nama", savedName))
        binding.spTarget.setSelection(sharedPref.getInt("profil_target", 0))
        if (sharedPref.getString("profil_gender", "Pria") == "Wanita") {
            binding.rbWanita.isChecked = true
        } else {
            binding.rbPria.isChecked = true
        }
        binding.sbMenit.progress = sharedPref.getInt("profil_menit", 15)
        binding.tvMenitValue.text = "${binding.sbMenit.progress} menit"
        binding.swPengingat.isChecked = sharedPref.getBoolean("profil_pengingat", false)

        binding.swPengingat.setOnCheckedChangeListener { _, isChecked ->
            val pesan = if (isChecked) "Pengingat latihan aktif" else "Pengingat latihan nonaktif"
            Toast.makeText(ctx, pesan, Toast.LENGTH_SHORT).show()
        }

        binding.btnSimpanProfil.setOnClickListener {
            val nama = binding.etNamaProfil.text.toString().trim()
            if (nama.isEmpty()) {
                binding.etNamaProfil.error = "Nama tidak boleh kosong"
                return@setOnClickListener
            }

            val gender = if (binding.rbPria.isChecked) "Pria" else "Wanita"
            val target = binding.spTarget.selectedItem.toString()
            val menit = binding.sbMenit.progress
            val pengingat = binding.swPengingat.isChecked

            val ringkasan = """
                Nama: $nama
                Gender: $gender
                Target: $target
                Durasi harian: $menit menit
                Pengingat: ${if (pengingat) "Aktif" else "Nonaktif"}
            """.trimIndent()

            AlertDialog.Builder(ctx)
                .setTitle("Konfirmasi data")
                .setMessage(ringkasan)
                .setPositiveButton("Simpan") { _, _ ->
                    sharedPref.edit()
                        .putString("profil_nama", nama)
                        .putString("profil_gender", gender)
                        .putInt("profil_target", binding.spTarget.selectedItemPosition)
                        .putInt("profil_menit", menit)
                        .putBoolean("profil_pengingat", pengingat)
                        .apply()
                    binding.tvProfilNamaHeader.text = nama
                    binding.tvAvatarProfil.text = NetworkHelper.userInitials(nama)
                    Snackbar.make(binding.root, "Pengaturan berhasil disimpan", Snackbar.LENGTH_SHORT).show()
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
