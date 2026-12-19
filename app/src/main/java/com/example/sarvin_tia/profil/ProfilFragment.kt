package com.example.sarvin_tia.profil

import com.example.sarvin_tia.data.api.Cloud
import com.example.sarvin_tia.data.api.Profile
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.content.Intent
import android.app.TimePickerDialog
import android.os.Build
import android.provider.Settings
import android.net.Uri
import com.example.sarvin_tia.DailyReminder
import androidx.activity.result.contract.ActivityResultContracts
import com.example.sarvin_tia.riwayat.RiwayatActivity
import android.widget.ArrayAdapter
import android.widget.SeekBar

import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.sarvin_tia.data.api.NetworkHelper
import com.example.sarvin_tia.databinding.FragmentProfilBinding
import com.google.android.material.snackbar.Snackbar

class ProfilFragment : Fragment() {

    private val permission = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        displayReminder()
    }
    private var chosen = "07:00"
    private fun displayReminder() {
        val b = _binding ?: return
        val ctx = requireContext()
        val active = b.swPengingat.isChecked
        b.btnWaktu.visibility = if (active) View.VISIBLE else View.GONE
        b.btnWaktu.text = "Setiap hari pukul $chosen  •  Ubah jam"
        b.reminderHint.visibility = View.GONE
        if (!active) return
        val blocked = !DailyReminder.allowed(ctx)
        if (!blocked && DailyReminder.exact(ctx)) return
        b.reminderHint.visibility = View.VISIBLE
        b.reminderHint.text = if (blocked) "Notifikasi diblokir. Ketuk untuk membuka izin."
            else "Waktu dapat terlambat. Ketuk untuk mengizinkan alarm tepat waktu."
        b.reminderHint.setOnClickListener {
            val settings = if (blocked) Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE,ctx.packageName)
            else Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,Uri.parse("package:" + ctx.packageName))
            if (settings.resolveActivity(ctx.packageManager) != null) startActivity(settings)
            else startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:" + ctx.packageName)))
        }
    }

    private var _binding: FragmentProfilBinding? = null
    private val binding get() = _binding!!

    private val daftarTarget = listOf(
        "Menurunkan berat badan",
        "Membentuk otot",
        "Menjaga kebugaran",
        "Meningkatkan stamina"
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfilBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val ctx = requireContext()
        val sharedPref = ctx.getSharedPreferences("FitLevelPref", Context.MODE_PRIVATE)

        val email = sharedPref.getString("email", null).orEmpty()
        val savedName = sharedPref.getString("nama", null)?.takeIf { it.isNotBlank() }
            ?: email.substringBefore("@")
        binding.accountEmail.text = email
        binding.tvProfilNamaHeader.text = savedName
        binding.tvAvatarProfil.text = NetworkHelper.userInitials(savedName)
        binding.openHistory.setOnClickListener { startActivity(Intent(ctx, RiwayatActivity::class.java)) }
        binding.spTarget.adapter = ArrayAdapter(
            ctx,
            android.R.layout.simple_spinner_dropdown_item,
            daftarTarget
        )
        binding.sbMenit.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                binding.tvMenitValue.text = "$progress menit"
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        val uid = sharedPref.getString("uid", null)
        binding.swPengingat.setOnCheckedChangeListener { _, _ -> displayReminder() }
        binding.btnWaktu.setOnClickListener {
            val t = java.time.LocalTime.parse(chosen)
            TimePickerDialog(ctx, { _, h, m ->
                chosen = java.time.LocalTime.of(h,m).toString()
                displayReminder()
            },t.hour,t.minute,true).show()
        }
        val form = listOf(binding.btnWaktu, binding.spTarget, binding.sbMenit, binding.swPengingat, binding.btnSimpanProfil)
        fun enabled(value:Boolean) = form.forEach { it.isEnabled = value }
        fun loadSettings() {
            enabled(false)
            Cloud.run(ctx, {
                if (_binding?.root === view) Snackbar.make(view,"Rencana belum dimuat",Snackbar.LENGTH_INDEFINITE)
                    .setAction("Coba lagi") { loadSettings() }.show()
            }) {
                val profile = api.profile().read().firstOrNull()
                ui {
                    if (_binding?.root !== view) return@ui
                    binding.spTarget.setSelection(profile?.target?.takeIf { it in daftarTarget.indices } ?: 2)
                    savedMinutes = (profile?.menit ?: 15).coerceIn(1,60)
                    binding.sbMenit.progress = savedMinutes
                    binding.tvMenitValue.text = "$savedMinutes menit"
                    chosen = profile?.jam_pengingat?.take(5) ?: "07:00"
                    binding.swPengingat.isChecked = profile?.pengingat ?: false
                    displayReminder()
                    renderProgress()
                    enabled(true)
                }
            }
        }
        loadSettings()
        binding.btnSimpanProfil.setOnClickListener {
            val target = binding.spTarget.selectedItem.toString()
            val menit = binding.sbMenit.progress
            val pengingat = binding.swPengingat.isChecked

            val ringkasan = """
                Target: $target
                Durasi harian: $menit menit
                Pengingat: ${if (pengingat) "Setiap hari pukul $chosen" else "Nonaktif"}
            """.trimIndent()

            AlertDialog.Builder(ctx)
                .setTitle("Simpan rencana latihan?")
                .setMessage(ringkasan)
                .setPositiveButton("Simpan") { _, _ ->
                    if (_binding?.root !== view) return@setPositiveButton
                    val p = Profile(savedName,binding.spTarget.selectedItemPosition,menit,pengingat,chosen)
                    enabled(false)
                    Cloud.run(ctx, { enabled(true) }) {
                        api.save(p).write()
                        ui {
                            DailyReminder.apply(ctx.applicationContext,uid,p)
                            if (_binding?.root === view) {
                                savedMinutes = menit
                                enabled(true)
                                renderProgress()
                                if (pengingat && Build.VERSION.SDK_INT >= 33 &&
                                    ctx.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                                    permission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                }
                                displayReminder()
                                val message = when {
                                    !pengingat -> "Rencana tersimpan. Pengingat nonaktif."
                                    !DailyReminder.allowed(ctx) -> "Jadwal tersimpan. Izinkan notifikasi di pengaturan."
                                    else -> "Pengingat harian disimpan untuk pukul $chosen"
                                }
                                Snackbar.make(binding.root,message,Snackbar.LENGTH_LONG).show()
                            }
                        }
                    }
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    private var savedMinutes = 15
    private var todaySeconds: Int? = null

    private fun renderProgress() {
        val seconds = todaySeconds ?: return
        binding.profileProgress.max = savedMinutes * 60
        binding.profileProgress.progress = seconds
        val elapsed = when {
            seconds < 60 -> "$seconds dtk"
            seconds % 60 == 0 -> "${seconds / 60} menit"
            else -> "${seconds / 60} m ${seconds % 60} dtk"
        }
        binding.profileXp.text = if (seconds >= savedMinutes * 60)
            "Target tercapai • $elapsed"
        else "Hari ini • $elapsed / $savedMinutes menit"
    }

    override fun onResume() {
        super.onResume()
        displayReminder()
        DailyReminder.schedule(requireContext())
        val root = binding.root
        Cloud.run(requireContext()) {
            val done = getAll().filter { it.selesai }
            val seconds = DailyProgress.seconds(done, java.time.LocalDate.now())
            val xp = done.sumOf { it.xp }
            ui {
                if (_binding?.root !== root) return@ui
                todaySeconds = seconds
                binding.summary.text = "${done.size} latihan selesai • $xp XP"
                renderProgress()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
