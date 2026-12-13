package com.example.sarvin_tia.riwayat

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.sarvin_tia.data.AppDatabase
import com.example.sarvin_tia.data.entity.PrestasiData
import com.example.sarvin_tia.data.entity.RiwayatData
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

        // Prestasi tetap dari data statis
        val prestasi = PrestasiData.list
        binding.tvStatPrestasi.text = "${prestasi.count { it.terbuka }}/${prestasi.size}"

        // Isi data awal ke Room (sekali saja), lalu pasang TabLayout
        val ctx = applicationContext
        AppDatabase.dbExecutor.execute {
            RiwayatData.isiDataAwal(ctx)
            runOnUiThread {
                if (isDestroyed) return@runOnUiThread
                pasangTab()
                muatStatistik()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        muatStatistik()
    }

    private fun pasangTab() {
        binding.viewPager.adapter = RiwayatPagerAdapter(this)
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = judulTab[position]
        }.attach()
    }

    // Kartu ringkasan dihitung langsung dari database
    private fun muatStatistik() {
        val ctx = applicationContext
        AppDatabase.dbExecutor.execute {
            val dao = AppDatabase.getInstance(ctx).riwayatDao()
            val jumlah = dao.jumlah()
            val xp = dao.totalXp()
            runOnUiThread {
                if (isDestroyed) return@runOnUiThread
                binding.tvStatLatihan.text = jumlah.toString()
                binding.tvStatXp.text = xp.toString()
            }
        }
    }
}