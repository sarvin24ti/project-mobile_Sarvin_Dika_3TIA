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
            val email = binding.etEmailRegister.text.toString().trim().lowercase(java.util.Locale.ROOT)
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
                val response = com.example.sarvin_tia.data.api.Auth.api.signup(mapOf(
                    "email" to email, "password" to password,
                    "data" to mapOf("nama" to nama, "username" to username)))
                val session = response.body()
                if (response.isSuccessful && session?.access_token == null) {
                    AlertDialog.Builder(this@RegisterActivity)
                        .setTitle("Periksa email Anda")
                        .setMessage("Periksa kotak masuk dan spam di $email. Jika ada tautan konfirmasi, buka satu kali lalu kembali ke FITLEVEL untuk masuk. Jika sudah terdaftar, langsung masuk.")
                        .setPositiveButton("Ke halaman masuk") { _, _ -> finish() }
                        .setCancelable(false).show()
                } else if (session?.access_token != null) {
                    com.example.sarvin_tia.data.api.Auth.save(session)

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
                    val message = com.example.sarvin_tia.data.api.RegistrationError.message(
                        response.code(), response.errorBody()?.string())
                    AlertDialog.Builder(this@RegisterActivity)
                        .setTitle("Pendaftaran belum berhasil")
                        .setMessage(message)
                        .setPositiveButton("Kembali", null).show()
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                val message = if (e is java.io.IOException)
                    "Periksa koneksi internet lalu coba lagi." else "Aplikasi tidak dapat memproses pendaftaran. Coba lagi."
                AlertDialog.Builder(this@RegisterActivity)
                    .setTitle("Pendaftaran belum berhasil")
                    .setMessage(message).setPositiveButton("OK", null).show()
            } finally {
                binding.btnRegister.isEnabled = true
                binding.btnRegister.text = "Daftar Akun"
            }
        }
    }
}
