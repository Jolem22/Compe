package com.jolemdev.compe

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter

class HomePagerAdapter(
    fragmentManager: FragmentManager,
    lifecycle: Lifecycle
) : FragmentStateAdapter(fragmentManager, lifecycle) {

    // Jumlah tab yang ada
    override fun getItemCount(): Int = 2

    // Tentukan Fragment mana yang tampil di setiap posisi tab
    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> HomeLombaFragment()
            1 -> HomeRekrutmenFragment()
            else -> HomeLombaFragment()
        }
    }
}
