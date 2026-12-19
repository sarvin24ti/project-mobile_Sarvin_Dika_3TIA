package com.example.sarvin_tia.riwayat

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.sarvin_tia.data.AppDatabase
import com.example.sarvin_tia.data.entity.PrestasiData
import com.example.sarvin_tia.data.entity.Riwayat
import com.example.sarvin_tia.databinding.ActivityRiwayatBinding
import com.google.android.material.tabs.TabLayoutMediator

class RiwayatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRiwayatBinding
    private val judulTab = listOf("Riwayat", "Prestasi")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRiwayatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }

        binding.tvKembali.setOnClickListener { finish() }

        pasangTab()
    }

    val badges = androidx.lifecycle.MutableLiveData<List<com.example.sarvin_tia.data.entity.Prestasi>>()
    fun showStats(rows: List<Riwayat>) {
        val list = PrestasiData.from(rows)
        badges.value = list
        binding.tvStatPrestasi.text = "${list.count { it.terbuka }}/${list.size}"
        binding.tvStatLatihan.text = rows.count { it.selesai }.toString()
        binding.tvStatXp.text = rows.filter { it.selesai }.sumOf { it.xp }.toString()
    }

    private fun pasangTab() {
        binding.viewPager.adapter = RiwayatPagerAdapter(this)
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = judulTab[position]
        }.attach()
    }

}