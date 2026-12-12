package com.example.sarvin_tia.latihan_custom

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.sarvin_tia.R
import com.example.sarvin_tia.databinding.ActivityLatihanCustomBinding

class LatihanCustomActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityLatihanCustomBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainerLatihanCustom, LatihanCustomFragment())
                .commit()
        }
    }
}