package com.example.sarvin_tia.latihan

import android.content.Context
import android.os.Bundle
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.sarvin_tia.R
import com.example.sarvin_tia.databinding.ActivityTutorialBinding

data class HalamanTutorial(
    val judul: String,
    val isi: String,
    val gambar: Int
)

class TutorialActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTutorialBinding
    private var index = 0

    private val halaman = listOf(
        HalamanTutorial(
            "Selamat datang di FITLEVEL",
            "Gerak kecil. Raih prestasi. Naik tingkat lewat latihan sederhana setiap hari.",
            R.drawable.fitnes
        ),
        HalamanTutorial(
            "Selesaikan misi harian",
            "Centang misi di Beranda. Setiap misi yang selesai memberi +50 XP untuk naik tingkat.",
            R.drawable.bintang
        ),
        HalamanTutorial(
            "Pilih gerakan latihan",
            "Buka tab Latihan atau Jelajahi kategori untuk memilih gerakan, lalu ketuk untuk memulai timer.",
            R.drawable.plank
        ),
        HalamanTutorial(
            "Pantau perjalananmu",
            "Lihat XP, hari beruntun, dan prestasi yang kamu raih di tab Profil.",
            R.drawable.muscles
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityTutorialBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }

        tampilkanHalaman()

        binding.btnLanjut.setOnClickListener {
            if (index < halaman.size - 1) {
                index++
                tampilkanHalaman()
            } else {
                selesai()
            }
        }

        binding.btnLewati.setOnClickListener { selesai() }
    }

    private fun tampilkanHalaman() {
        val h = halaman[index]
        binding.tvJudulTutorial.text = h.judul
        binding.tvIsiTutorial.text = h.isi
        binding.ivTutorial.setImageResource(h.gambar)
        binding.tvHalaman.text = "${index + 1} / ${halaman.size}"

        val terakhir = index == halaman.size - 1
        binding.btnLanjut.text = if (terakhir) "Mulai sekarang" else "Lanjut"
        binding.btnLewati.visibility = if (terakhir) android.view.View.INVISIBLE else android.view.View.VISIBLE

        // Indikator titik
        binding.layoutDots.removeAllViews()
        val biru = ContextCompat.getColor(this, R.color.primary_blue)
        val abu = ContextCompat.getColor(this, R.color.text_grey)
        for (i in halaman.indices) {
            val dot = TextView(this).apply {
                text = "●"
                textSize = if (i == index) 16f else 11f
                setTextColor(if (i == index) biru else abu)
                alpha = if (i == index) 1f else 0.4f
                setPadding(8, 0, 8, 0)
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            }
            binding.layoutDots.addView(dot)
        }
    }

    private fun selesai() {
        getSharedPreferences("FitLevelPref", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("tutorial_seen", true)
            .apply()
        finish()
    }
}