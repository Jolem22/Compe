package com.jolemdev.compe

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import androidx.viewpager2.widget.ViewPager2
import com.jolemdev.compe.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private lateinit var binding: FragmentHomeBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate layout untuk fragment ini
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Ambil referensi ViewPager2 dan TabLayout dari layout
        val viewPager = view.findViewById<ViewPager2>(R.id.homeViewPager)
        val tabLayout = view.findViewById<TabLayout>(R.id.homeTabLayout)

        // Buat adapter dan pasang ke ViewPager2
        val adapter = HomePagerAdapter(childFragmentManager, lifecycle)
        viewPager.adapter = adapter

        // Hubungkan TabLayout dengan ViewPager2 menggunakan TabLayoutMediator
        // Saat tab diklik -> ViewPager geser, saat ViewPager digeser -> tab ikut berubah
        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            when (position) {
                0 -> tab.text = "Lomba"
                1 -> tab.text = "Rekrutmen"
            }
        }.attach()
    }
}
