package com.example.sarvin_tia.beranda

import com.example.sarvin_tia.data.api.Cloud
import com.example.sarvin_tia.data.api.Mission
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.sarvin_tia.LoginActivity
import com.example.sarvin_tia.MainActivity
import com.example.sarvin_tia.R
import com.example.sarvin_tia.adjustHeightToContent
import com.example.sarvin_tia.data.SessionHelper
import com.example.sarvin_tia.data.api.NetworkHelper
import com.example.sarvin_tia.databinding.FragmentBerandaBinding
import com.example.sarvin_tia.latihan.KategoriActivity
import com.example.sarvin_tia.latihan.TutorialActivity
import com.example.sarvin_tia.riwayat.RiwayatActivity
import java.text.NumberFormat
import java.util.Locale

class BerandaFragment : Fragment() {

    private var _binding: FragmentBerandaBinding? = null
    private val binding get() = _binding!!
    private lateinit var sharedPref: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBerandaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val ctx = requireContext()
        sharedPref = ctx.getSharedPreferences("FitLevelPref", Context.MODE_PRIVATE)

        val savedUser = sharedPref.getString("nama", null)
            ?: sharedPref.getString("username", "Sarvin")
            ?: "Sarvin"
        binding.tvGreeting.text = "Hai, $savedUser 👋"
        binding.tvAvatarBeranda.text = NetworkHelper.userInitials(savedUser)

        val numberFormat = NumberFormat.getInstance(Locale.forLanguageTag("in-ID"))
        parentFragmentManager.setFragmentResultListener("profile", viewLifecycleOwner) { _, result ->
            val name = result.getString("nama") ?: return@setFragmentResultListener
            binding.tvGreeting.text = "Hai, $name 👋"
            binding.tvAvatarBeranda.text = NetworkHelper.userInitials(name)
        }
        val updateMissionProgress = {
            var completed = 0
            if (binding.cbMisi1.isChecked) completed++
            if (binding.cbMisi2.isChecked) completed++
            if (binding.cbMisi3.isChecked) completed++

            binding.tvMisiCounter.text = "$completed dari 3 selesai"
            val currentXp = completed * 50
            val remainingXp = (150 - currentXp).coerceAtLeast(0)
            binding.progressXp.progress = currentXp
            binding.tvXpText.text = "${numberFormat.format(currentXp)} / 150 XP"
            binding.tvXpRemaining.text = "${numberFormat.format(remainingXp)} XP misi tersisa"
        }

        val boxes = listOf(binding.cbMisi1,binding.cbMisi2,binding.cbMisi3)
        binding.progressXp.max = 150
        var loading = false
        var saved = Mission(java.time.LocalDate.now().toString(),false,false,false)
        fun display(m:Mission) {
            loading = true
            saved = m
            boxes.zip(listOf(m.satu,m.dua,m.tiga)).forEach { (box,value) ->
                box.isChecked = value
                box.isEnabled = true
            }
            updateMissionProgress()
            loading = false
        }
        fun store(m:Mission) {
            boxes.forEach { it.isEnabled = false }
            Cloud.run(ctx, { if (_binding != null) display(saved) }) {
                api.save(m).write()
                ui { if (_binding != null) display(m) }
            }
        }
        boxes.forEach { box ->
            box.isEnabled = false
            box.setOnCheckedChangeListener { _, _ ->
                if (!loading) store(Mission(java.time.LocalDate.now().toString(),
                    boxes[0].isChecked,boxes[1].isChecked,boxes[2].isChecked))
            }
        }
        updateMissionProgress()
        viewLifecycleOwner.lifecycle.addObserver(object:androidx.lifecycle.DefaultLifecycleObserver {
            override fun onResume(owner:androidx.lifecycle.LifecycleOwner) {
                val day = java.time.LocalDate.now().toString()
                boxes.forEach { it.isEnabled = false }
                Cloud.run(ctx) {
                    val m = api.missions("eq.$day").read().firstOrNull() ?: Mission(day,false,false,false)
                    ui { if (_binding != null) display(m) }
                }
            }
        })
        parentFragmentManager.setFragmentResultListener("reset_misi", viewLifecycleOwner) { _, _ ->
            store(Mission(java.time.LocalDate.now().toString(),false,false,false))
        }

        binding.tileLatihan.setOnClickListener { (activity as? MainActivity)?.pilihTab(1) }
        binding.tileKategori.setOnClickListener {
            startActivity(Intent(ctx, KategoriActivity::class.java))
        }
        binding.tileRiwayat.setOnClickListener {
            startActivity(Intent(ctx, RiwayatActivity::class.java))
        }
        binding.tileTutorial.setOnClickListener {
            startActivity(Intent(ctx, TutorialActivity::class.java))
        }
        binding.btnAyoBerlatih.setOnClickListener { (activity as? MainActivity)?.pilihTab(1) }

        binding.btnLogout.setOnClickListener {
            SessionHelper.hapusSesi(ctx)
            Toast.makeText(ctx, "Berhasil Logout", Toast.LENGTH_SHORT).show()
            startActivity(Intent(ctx, LoginActivity::class.java))
            requireActivity().finish()
        }

        setupListTips()
    }

    private fun setupListTips() {
        val tips = listOf(
            "• Minum air putih sebelum dan sesudah latihan",
            "• Lakukan pemanasan 5 menit sebelum memulai",
            "• Tidur 7-8 jam agar otot pulih optimal",
            "• Perbanyak asupan protein dan sayur",
            "• Jangan lupa peregangan setelah latihan"
        )

        val ctx = requireContext()
        val adapter = object : ArrayAdapter<String>(
            ctx,
            android.R.layout.simple_list_item_1,
            tips
        ) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val v = super.getView(position, convertView, parent)
                (v as TextView).setTextColor(ContextCompat.getColor(context, R.color.text_dark))
                v.textSize = 14f
                return v
            }
        }
        binding.lvTips.adapter = adapter
        binding.lvTips.adjustHeightToContent()

        binding.lvTips.setOnItemClickListener { _, _, position, _ ->
            Toast.makeText(ctx, tips[position], Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
