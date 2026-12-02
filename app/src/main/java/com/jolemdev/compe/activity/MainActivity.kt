package com.jolemdev.compe.activity

import com.jolemdev.compe.R
import com.jolemdev.compe.adapter.ViewPagerAdapter
import com.jolemdev.compe.fragment.HomeFragment
import com.jolemdev.compe.fragment.ProfileFragment
import com.jolemdev.compe.fragment.ScheduleFragment

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.get
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.jolemdev.compe.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private  val fragments: ArrayList<Fragment> = ArrayList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        fragments.add(HomeFragment())
        fragments.add(ScheduleFragment())
        fragments.add(ProfileFragment())

        binding.viewPager.adapter = ViewPagerAdapter(this, fragments)

        binding.viewPager.registerOnPageChangeCallback(
            object: ViewPager2.OnPageChangeCallback(){
                override fun onPageSelected(position: Int) {
                    val menuId = binding.bottomNav.menu[position].itemId
                    binding.bottomNav.selectedItemId = menuId
                }
            })

        binding.bottomNav.setOnItemSelectedListener {
            if(it.itemId == R.id.itemHome){
                binding.viewPager.currentItem = 0
            } else if(it.itemId == R.id.itemSchedule){
                binding.viewPager.currentItem = 1
            } else {
                binding.viewPager.currentItem = 2
            }
            true
        }


    }
}


