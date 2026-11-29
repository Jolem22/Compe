package com.jolemdev.compe

import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter

class ViewPagerAdapter(val activity: AppCompatActivity, val fragments: ArrayList<Fragment>):
    FragmentStateAdapter(activity) {
    override fun createFragment(position: Int): Fragment { //menghasilkan fargment untuk posisi tertentu
        return fragments[position]
    }

    override fun getItemCount() = fragments.size //jumlah fragment
}
