package com.example.sarvin_tia.data.api

object RegistrationError {
    private data class Failure(val error_code: String?)
    fun message(status: Int, raw: String?): String {
        val code = runCatching {
            com.google.gson.Gson().fromJson(raw, Failure::class.java)?.error_code
        }.getOrNull()
        return when {
            status == 429 || code == "over_email_send_rate_limit" ->
                "Terlalu banyak percobaan. Periksa kotak masuk atau tunggu beberapa menit sebelum mencoba lagi."
            code == "email_address_invalid" ->
                "Supabase menolak alamat email ini. Periksa ejaan dan gunakan email aktif milik Anda. Jika alamat sudah benar, hubungi pengelola aplikasi untuk memeriksa layanan email."
            code == "email_address_not_authorized" ->
                "Layanan email proyek belum mengizinkan alamat ini. Pengelola perlu mengatur SMTP untuk pengguna di luar tim."
            code == "weak_password" -> "Gunakan kata sandi yang lebih kuat dan unik."
            code == "email_exists" || code == "user_already_exists" -> "Akun sudah terdaftar. Silakan masuk."
            code == "signup_disabled" -> "Pendaftaran sedang dinonaktifkan oleh pengelola."
            else -> "Pendaftaran gagal (HTTP $status). Periksa email dan coba lagi nanti."
        }
    }
}
