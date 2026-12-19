package com.example.sarvin_tia

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.viewpager2.widget.ViewPager2
import com.example.sarvin_tia.databinding.ActivityMainBinding
import com.example.sarvin_tia.latihan.KategoriActivity
import com.example.sarvin_tia.latihan.TutorialActivity
import com.example.sarvin_tia.riwayat.RiwayatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var sharedPref: SharedPreferences

    private val tabItemIds = listOf(
        R.id.nav_beranda,
        R.id.nav_latihan,
        R.id.nav_profil,
        R.id.nav_kustom
    )

    private val tabTitles = listOf(
        "FITLEVEL - Beranda",
        "FITLEVEL - Latihan",
        "FITLEVEL - Profil",
        "FITLEVEL - Latihan Kustom"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = false
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarMain)
        binding.toolbarMain.popupTheme = R.style.ThemeOverlay_FitLevel_Popup

        val density = resources.displayMetrics.density
        val ukuranLogo = (34 * density).toInt()
        supportActionBar?.apply {
            setDisplayShowHomeEnabled(true)
            setDisplayUseLogoEnabled(true)
            setLogo(LogoHelper.drawable(this@MainActivity, ukuranLogo))
        }
        binding.toolbarMain.titleMarginStart = (14 * density).toInt()

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, 0)
            binding.toolbarMain.setPadding(0, systemBars.top, 0, 0)
            insets
        }

        sharedPref = getSharedPreferences("FitLevelPref", Context.MODE_PRIVATE)

        // ===== VIEWPAGER2 + BOTTOM NAVIGATION =====
        binding.viewPagerMain.adapter = MainPagerAdapter(this)

        binding.viewPagerMain.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                val menuId = tabItemIds[position]
                if (binding.bottomNav.selectedItemId != menuId) {
                    binding.bottomNav.selectedItemId = menuId
                }
                supportActionBar?.title = tabTitles[position]
            }
        })

        binding.bottomNav.setOnItemSelectedListener { item ->
            val index = tabItemIds.indexOf(item.itemId)
            if (index != -1) {
                if (binding.viewPagerMain.currentItem != index) {
                    binding.viewPagerMain.setCurrentItem(index, true)
                }
                supportActionBar?.title = tabTitles[index]
                true
            } else {
                false
            }
        }

        if (intent.action == DailyReminder.OPEN && savedInstanceState == null) {
            binding.viewPagerMain.setCurrentItem(1,false)
        }
        val uid = sharedPref.getString("uid",null)
        DailyReminder.schedule(this)
        com.example.sarvin_tia.data.api.Cloud.run(applicationContext) {
            val profile = api.profile().read().firstOrNull()
            ui { DailyReminder.apply(applicationContext,uid,profile) }
        }

        // Tutorial Screen: tampil otomatis sekali saat pertama kali masuk
        if (!sharedPref.getBoolean("tutorial_seen", false)) {
            startActivity(Intent(this, TutorialActivity::class.java))
        }
    }

    fun pilihTab(index: Int) {
        if (index in tabItemIds.indices) {
            binding.viewPagerMain.setCurrentItem(index, true)
        }
    }

    // ---------- Options Menu (Toolbar) ----------
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_riwayat -> {
                startActivity(Intent(this, RiwayatActivity::class.java))
                true
            }
            R.id.action_kategori -> {
                startActivity(Intent(this, KategoriActivity::class.java))
                true
            }
            R.id.action_tutorial -> {
                startActivity(Intent(this, TutorialActivity::class.java))
                true
            }
            R.id.action_reset -> {
                supportFragmentManager.setFragmentResult("reset_misi", Bundle.EMPTY)
                Toast.makeText(this, "Meminta reset misi…", Toast.LENGTH_SHORT).show()
                true
            }
            R.id.action_tentang -> {
                AlertDialog.Builder(this)
                    .setTitle("Tentang FITLEVEL")
                    .setMessage("Fitness Level Up\nGerak kecil. Raih prestasi.\n\nDibuat oleh Sarvin")
                    .setPositiveButton("Tutup", null)
                    .show()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
