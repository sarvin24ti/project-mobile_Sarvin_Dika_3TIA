package com.example.sarvin_tia.latihan

import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.sarvin_tia.R
import com.example.sarvin_tia.data.api.Cloud
import com.example.sarvin_tia.data.entity.Riwayat
import com.example.sarvin_tia.databinding.ActivityDetailBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    private var countDownTimer: CountDownTimer? = null
    private var timeLeftInMillis: Long = 45000 // 45 detik sesuai Figma
    private var isTimerRunning = false

    // Data latihan yang sedang dikerjakan (untuk disimpan ke Room)
    private var totalDetik = 45
    private var namaGerakan = "Tahan posisi papan"
    private var gambarNama = "plank"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = false
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Terima data dari Intent (ListView / RecyclerView)
        val namaExtra = intent.getStringExtra("EXTRA_NAMA")
        val durasiDetik = intent.getIntExtra("EXTRA_DURASI", 45)
        val gambarId = intent.getIntExtra("EXTRA_GAMBAR", 0)
        if (namaExtra != null) {
            namaGerakan = namaExtra
            totalDetik = durasiDetik
            binding.tvJudulGerakan.text = namaExtra
            timeLeftInMillis = durasiDetik * 1000L
            binding.tvTimer.text = String.format("%02d:%02d", durasiDetik / 60, durasiDetik % 60)
            if (gambarId != 0) {
                binding.imgGerakan.setImageResource(gambarId)
                gambarNama = try {
                    resources.getResourceEntryName(gambarId)
                } catch (e: Exception) {
                    "plank"
                }
            }
        }

        setSupportActionBar(binding.toolbarDetail)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }
        binding.toolbarDetail.setNavigationOnClickListener { finish() }

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            binding.toolbarDetail.setPadding(0, systemBars.top, 0, 0)
            insets
        }

        // Mulai timer otomatis saat halaman dibuka
        startTimer()

        binding.btnPauseResume.setOnClickListener {
            if (isTimerRunning) {
                pauseTimer()
            } else {
                startTimer()
            }
        }

        // Akhiri latihan sebelum timer habis = BELUM SELESAI (tidak dapat XP)
        binding.btnFinishWorkout.setOnClickListener {
            countDownTimer?.cancel()
            val sudahBerjalan = totalDetik - (timeLeftInMillis / 1000).toInt()
            val tuntas = sudahBerjalan >= totalDetik
            simpanRiwayat(sudahBerjalan, tuntas)

            val pesan = if (tuntas) {
                "Latihan Selesai! Kamu mendapatkan +50 XP"
            } else {
                "Latihan dihentikan sebelum selesai. Belum dapat XP."
            }
            Toast.makeText(this, pesan, Toast.LENGTH_LONG).show()
            finish()
        }
    }

    // CREATE: simpan latihan ke tabel riwayat (Room), lengkap dengan status selesai
    private fun simpanRiwayat(detik: Int, selesai: Boolean) {
        val waktu = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date())
        val data = Riwayat(
            nama = namaGerakan,
            waktu = waktu,
            durasiDetik = detik.coerceAtLeast(1),
            xp = 50,
            gambar = gambarNama,
            selesai = selesai
        )
        val ctx = applicationContext
        Cloud.run(ctx) {
            Cloud.insert(data)
            ui { Toast.makeText(ctx, "Latihan tersimpan", Toast.LENGTH_SHORT).show() }
        }
    }

    private fun startTimer() {
        countDownTimer = object : CountDownTimer(timeLeftInMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timeLeftInMillis = millisUntilFinished
                val seconds = (timeLeftInMillis / 1000).toInt()
                binding.tvTimer.text = String.format("%02d:%02d", seconds / 60, seconds % 60)
            }

            override fun onFinish() {
                isTimerRunning = false
                binding.tvTimer.text = "00:00"
                // Timer habis = SELESAI
                simpanRiwayat(totalDetik, true)
                Toast.makeText(this@DetailActivity, "Target tercapai. Mengirim hasil…", Toast.LENGTH_LONG).show()
                finish()
            }
        }.start()

        isTimerRunning = true
        binding.btnPauseResume.text = "Jeda latihan"
    }

    private fun pauseTimer() {
        countDownTimer?.cancel()
        isTimerRunning = false
        binding.btnPauseResume.text = "Lanjutkan latihan"
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }
}