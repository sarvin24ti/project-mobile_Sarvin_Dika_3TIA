package com.example.sarvin_tia.latihan_custom

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import com.example.sarvin_tia.R
import com.example.sarvin_tia.data.api.RetrofitClient
import com.example.sarvin_tia.databinding.ActivityLatihanCustomFormBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LatihanCustomFormActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = false
        val binding = ActivityLatihanCustomFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            binding.toolbar.setPadding(0, systemBars.top, 0, 0)
            insets
        }

        val isEdit = intent.hasExtra("id")
        val latihanId = intent.getLongExtra("id", 0L)

        binding.toolbar.title = if (isEdit) "Edit Latihan" else "Tambah Latihan"
        binding.toolbar.setNavigationIcon(R.drawable.ic_arrow_back)
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.btnSaveLatihan.text = if (isEdit) "Update" else "Simpan"

        if (isEdit) {
            binding.etNamaGerakan.setText(intent.getStringExtra("nama_gerakan"))
            binding.etKategori.setText(intent.getStringExtra("kategori"))
            binding.etDetailLatihan.setText(intent.getStringExtra("detail_latihan"))
            binding.etXp.setText(intent.getStringExtra("xp"))
        }

        binding.btnSaveLatihan.setOnClickListener {
            val nama = binding.etNamaGerakan.text.toString().trim()
            val kategori = binding.etKategori.text.toString().trim()
            val detail = binding.etDetailLatihan.text.toString().trim()
            val xp = binding.etXp.text.toString().trim()

            if (nama.isBlank() || kategori.isBlank() || detail.isBlank() || xp.isBlank()) {
                Toast.makeText(this, "Lengkapi semua kolom latihan", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val data = mapOf(
                "nama_gerakan" to nama,
                "kategori" to kategori,
                "detail_latihan" to detail,
                "xp" to xp
            )

            binding.btnSaveLatihan.isEnabled = false

            lifecycleScope.launch {
                try {
                    val api = RetrofitClient.service
                    val key = RetrofitClient.API_KEY.trim()
                    val response = if (isEdit) {
                        api.editLatihan(key, "eq.$latihanId", data)
                    } else {
                        api.addLatihan(key, data)
                    }

                    if (response.isSuccessful) {
                        Toast.makeText(
                            this@LatihanCustomFormActivity,
                            "Berhasil disimpan!",
                            Toast.LENGTH_SHORT
                        ).show()
                        finish()
                    } else {
                        val rawError = withContext(Dispatchers.IO) {
                            response.errorBody()?.string()
                        } ?: "(kosong)"
                        val infoKey = "Panjang key: ${key.length}, Awal: ${key.take(18)}"
                        val detailMsg = "HTTP ${response.code()}\n$infoKey\n\nRespon Supabase:\n$rawError"
                        Log.e("REST_API", detailMsg)
                        AlertDialog.Builder(this@LatihanCustomFormActivity)
                            .setTitle("Detail Error (${response.code()})")
                            .setMessage(detailMsg)
                            .setPositiveButton("OK", null)
                            .show()
                    }
                } catch (e: Exception) {
                    val detailMsg = "${e.javaClass.simpleName}: ${e.localizedMessage}"
                    Log.e("REST_API", detailMsg, e)
                    AlertDialog.Builder(this@LatihanCustomFormActivity)
                        .setTitle("Koneksi Gagal")
                        .setMessage(detailMsg)
                        .setPositiveButton("OK", null)
                        .show()
                } finally {
                    binding.btnSaveLatihan.isEnabled = true
                }
            }
        }
    }
}