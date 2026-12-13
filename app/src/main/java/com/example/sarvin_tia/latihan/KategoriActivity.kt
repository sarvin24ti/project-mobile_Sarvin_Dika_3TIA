package com.example.sarvin_tia.latihan

import android.content.Intent
import android.os.Bundle
import android.widget.GridLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.sarvin_tia.data.model.GerakanData
import com.example.sarvin_tia.databinding.ActivityKategoriBinding
import com.example.sarvin_tia.databinding.ItemGridGerakanBinding
import com.google.android.material.chip.Chip

class KategoriActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKategoriBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityKategoriBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }

        binding.tvKembali.setOnClickListener { finish() }

        // Tampilan awal: semua gerakan
        tampilkanGerakan("Semua")

        // Chip Group: filter berdasarkan kategori
        binding.chipGroupKategori.setOnCheckedStateChangeListener { group, checkedIds ->
            val kategori = if (checkedIds.isEmpty()) {
                "Semua"
            } else {
                group.findViewById<Chip>(checkedIds[0]).text.toString()
            }
            tampilkanGerakan(kategori)
        }
    }

    private fun tampilkanGerakan(kategori: String) {
        binding.gridGerakan.removeAllViews()

        // Kategori diambil dari bagian akhir teks detail, contoh: "3 set • 30 dtk • Kardio"
        val hasil = GerakanData.list.filter {
            kategori == "Semua" ||
                    it.detail.substringAfterLast("•").trim().equals(kategori, ignoreCase = true)
        }
        binding.tvJumlah.text = "${hasil.size} gerakan"

        for (gerakan in hasil) {
            val item = ItemGridGerakanBinding.inflate(layoutInflater, binding.gridGerakan, false)
            item.imgGrid.setImageResource(gerakan.gambar)
            item.tvNamaGrid.text = gerakan.nama
            item.tvDetailGrid.text = gerakan.detail
            item.tvXpGrid.text = "+${gerakan.xp} XP"

            // Setiap kartu mengisi 1 kolom dengan lebar sama rata
            val params = item.root.layoutParams as GridLayout.LayoutParams
            params.width = 0
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            params.rowSpec = GridLayout.spec(GridLayout.UNDEFINED)
            item.root.layoutParams = params

            item.root.setOnClickListener {
                val intent = Intent(this, DetailActivity::class.java).apply {
                    putExtra("EXTRA_NAMA", gerakan.nama)
                    putExtra("EXTRA_DURASI", gerakan.durasiDetik)
                    putExtra("EXTRA_GAMBAR", gerakan.gambar)
                }
                startActivity(intent)
            }

            binding.gridGerakan.addView(item.root)
        }
    }
}