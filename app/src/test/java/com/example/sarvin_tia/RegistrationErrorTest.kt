package com.example.sarvin_tia
import com.example.sarvin_tia.data.api.RegistrationError
import org.junit.Assert.assertTrue
import org.junit.Test

class RegistrationErrorTest {
    @Test fun invalidEmail() = assertTrue(RegistrationError.message(400, """{"error_code":"email_address_invalid"}""").contains("menolak alamat"))
    @Test fun smtp() = assertTrue(RegistrationError.message(400, """{"error_code":"email_address_not_authorized"}""").contains("SMTP"))
    @Test fun limit() = assertTrue(RegistrationError.message(429, null).contains("tunggu"))
    @Test fun badResponse() = assertTrue(RegistrationError.message(502,"<html>").contains("502"))
}
