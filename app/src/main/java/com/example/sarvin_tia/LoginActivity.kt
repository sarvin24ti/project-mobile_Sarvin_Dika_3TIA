package com.example.sarvin_tia

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.sarvin_tia.data.SessionHelper
import com.example.sarvin_tia.data.api.NetworkHelper
import com.example.sarvin_tia.data.api.RetrofitClient
import com.example.sarvin_tia.databinding.ActivityLoginBinding
import kotlinx.coroutines.launch
import retrofit2.HttpException

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.tvDaftarAkun.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.tvLupaSandi.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Lupa Kata Sandi")
                .setMessage("Akun bawaan: sarvin / 123456.\nAtau silakan pilih \"Buat akun\" untuk mendaftar akun baru.")
                .setPositiveButton("Tutup", null)
                .show()
        }

        binding.btnLogin.setOnClickListener {
            val emailInput = binding.etUsername.text.toString().trim()
            val passwordInput = binding.etPassword.text.toString()

            if (emailInput.isEmpty() || passwordInput.isEmpty()) {
                Toast.makeText(this, "Email/Username dan Kata Sandi tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (emailInput.contains(",") || emailInput.contains("(") || emailInput.contains(")")) {
                Toast.makeText(this, "Format email atau username tidak valid!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!NetworkHelper.isInternetAvailable(this)) {
                Toast.makeText(
                    this,
                    "Koneksi internet diperlukan untuk login ke Supabase!",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            loginKeSupabase(emailInput, passwordInput)
        }
    }

    private fun loginKeSupabase(emailInput: String, passwordInput: String) {
        binding.btnLogin.isEnabled = false
        binding.btnLogin.text = "Memverifikasi..."

        lifecycleScope.launch {
            try {
                val users = RetrofitClient.userService.findUsers(
                    RetrofitClient.API_KEY.trim(),
                    "(username.ilike.$emailInput,email.ilike.$emailInput)"
                )

                val matchedUser = users.firstOrNull { it.password == passwordInput }
                if (matchedUser != null) {
                    // Simpan cookie sesi login ke SharedPreferences
                    SessionHelper.simpanSesi(this@LoginActivity, matchedUser)

                    Toast.makeText(
                        this@LoginActivity,
                        "Autentikasi Berhasil! Selamat datang, ${matchedUser.nama}",
                        Toast.LENGTH_SHORT
                    ).show()

                    startActivity(Intent(this@LoginActivity, SplashActivity::class.java))
                    finish()
                } else {
                    Toast.makeText(
                        this@LoginActivity,
                        "Email/Username atau Kata Sandi salah!",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: HttpException) {
                Log.e("AUTH_API", "Login HTTP ${e.code()}", e)
                AlertDialog.Builder(this@LoginActivity)
                    .setTitle("Login Gagal (${e.code()})")
                    .setMessage("Pastikan tabel mobile.users di Supabase sudah dibuat dan diberi izin.\n\nDetail: ${e.message()}")
                    .setPositiveButton("OK", null)
                    .show()
            } catch (e: Exception) {
                Log.e("AUTH_API", "Login gagal", e)
                AlertDialog.Builder(this@LoginActivity)
                    .setTitle("Koneksi Gagal")
                    .setMessage("Tidak dapat terhubung ke Supabase.\n${e.localizedMessage ?: e.javaClass.simpleName}")
                    .setPositiveButton("OK", null)
                    .show()
            } finally {
                binding.btnLogin.isEnabled = true
                binding.btnLogin.text = "Masuk"
            }
        }
    }
}
