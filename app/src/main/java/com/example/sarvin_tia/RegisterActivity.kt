package com.example.sarvin_tia

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.util.Patterns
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
import com.example.sarvin_tia.data.model.User
import com.example.sarvin_tia.databinding.ActivityRegisterBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.btnBackRegister.setOnClickListener { finish() }
        binding.tvKembaliLogin.setOnClickListener { finish() }

        binding.btnRegister.setOnClickListener {
            val nama = binding.etNamaRegister.text.toString().trim()
            val username = binding.etUsernameRegister.text.toString().trim()
            val email = binding.etEmailRegister.text.toString().trim()
            val password = binding.etPasswordRegister.text.toString()
            val confirm = binding.etConfirmPasswordRegister.text.toString()

            if (!validasiInput(nama, username, email, password, confirm)) return@setOnClickListener

            if (!NetworkHelper.isInternetAvailable(this)) {
                Toast.makeText(
                    this,
                    "Koneksi internet diperlukan untuk mendaftar ke Supabase!",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            daftarKeSupabase(nama, username, email, password)
        }
    }

    private fun validasiInput(
        nama: String,
        username: String,
        email: String,
        password: String,
        confirm: String
    ): Boolean {
        if (nama.isEmpty() || username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Lengkapi semua kolom pendaftaran!", Toast.LENGTH_SHORT).show()
            return false
        }
        if (username.contains(",") || username.contains("(") || username.contains(")") || username.contains(" ")) {
            binding.etUsernameRegister.error = "Username tidak boleh mengandung spasi atau karakter ,()"
            return false
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmailRegister.error = "Format email tidak valid"
            return false
        }
        if (password.length < 6) {
            binding.etPasswordRegister.error = "Kata sandi minimal 6 karakter"
            return false
        }
        if (password != confirm) {
            binding.etConfirmPasswordRegister.error = "Konfirmasi kata sandi tidak cocok"
            return false
        }
        return true
    }

    private fun daftarKeSupabase(nama: String, username: String, email: String, password: String) {
        binding.btnRegister.isEnabled = false
        binding.btnRegister.text = "Mendaftar..."

        lifecycleScope.launch {
            try {
                val api = RetrofitClient.userService
                val key = RetrofitClient.API_KEY.trim()

                // Cek apakah username atau email sudah digunakan
                val existing = api.findUsers(
                    key,
                    "(username.ilike.$username,email.ilike.$email)"
                )
                if (existing.isNotEmpty()) {
                    Toast.makeText(
                        this@RegisterActivity,
                        "Username atau email sudah terdaftar!",
                        Toast.LENGTH_LONG
                    ).show()
                    return@launch
                }

                val payload = mapOf(
                    "nama" to nama,
                    "username" to username,
                    "email" to email,
                    "password" to password
                )
                val response = api.registerUser(key, payload)

                if (response.isSuccessful) {
                    val createdUser = response.body()?.firstOrNull()
                        ?: User(nama = nama, username = username, email = email)

                    // Simpan cookie sesi ke SharedPreferences
                    SessionHelper.simpanSesi(this@RegisterActivity, createdUser)

                    Toast.makeText(
                        this@RegisterActivity,
                        "Pendaftaran berhasil! Selamat datang, $nama",
                        Toast.LENGTH_SHORT
                    ).show()

                    val intent = Intent(this@RegisterActivity, SplashActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                } else {
                    val errBody = withContext(Dispatchers.IO) {
                        response.errorBody()?.string()
                    } ?: "(kosong)"
                    Log.e("AUTH_API", "Register error ${response.code()}: $errBody")
                    AlertDialog.Builder(this@RegisterActivity)
                        .setTitle("Pendaftaran Gagal (${response.code()})")
                        .setMessage("Pastikan tabel mobile.users di Supabase sudah dibuat.\n\nDetail: $errBody")
                        .setPositiveButton("OK", null)
                        .show()
                }
            } catch (e: Exception) {
                Log.e("AUTH_API", "Register exception", e)
                AlertDialog.Builder(this@RegisterActivity)
                    .setTitle("Koneksi Gagal")
                    .setMessage("Tidak dapat terhubung ke Supabase.\n${e.localizedMessage ?: e.javaClass.simpleName}")
                    .setPositiveButton("OK", null)
                    .show()
            } finally {
                binding.btnRegister.isEnabled = true
                binding.btnRegister.text = "Daftar Akun"
            }
        }
    }
}
