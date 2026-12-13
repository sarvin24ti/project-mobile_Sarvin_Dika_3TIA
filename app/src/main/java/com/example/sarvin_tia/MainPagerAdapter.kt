package com.example.sarvin_tia

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.sarvin_tia.beranda.BerandaFragment
import com.example.sarvin_tia.latihan.LatihanFragment
import com.example.sarvin_tia.latihan_custom.LatihanCustomFragment
import com.example.sarvin_tia.profil.ProfilFragment

class MainPagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = 4

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> BerandaFragment()
            1 -> LatihanFragment()
            2 -> ProfilFragment()
            else -> LatihanCustomFragment.newInstance(embedded = true)
        }
    }
}
