package com.jolemdev.compe

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.tabs.TabLayoutMediator
import com.jolemdev.compe.databinding.FragmentHomeBinding
import com.squareup.picasso.Picasso

class HomeFragment : Fragment() {

    private lateinit var binding: FragmentHomeBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        loadUserHeader()

        binding.btnProfile.setOnClickListener {
            val bottomNav = activity?.findViewById<BottomNavigationView>(R.id.bottomNav)
            bottomNav?.selectedItemId = R.id.itemProfile
        }

        binding.fabAdd.setOnClickListener {
            val userId = activity?.intent?.getIntExtra("USER_ID", 1) ?: 1
            if (binding.homeViewPager.currentItem == 0) {
                val intent = Intent(requireContext(), TambahLombaActivity::class.java)
                intent.putExtra("USER_ID", userId)
                startActivity(intent)
            } else {
                val intent = Intent(requireContext(), TambahPanitiaActivity::class.java)
                intent.putExtra("USER_ID", userId)
                startActivity(intent)
            }
        }

        val adapter = HomePagerAdapter(childFragmentManager, lifecycle)
        binding.homeViewPager.adapter = adapter

        TabLayoutMediator(binding.homeTabLayout, binding.homeViewPager) { tab, position ->
            when (position) {
                0 -> tab.text = "Lomba"
                1 -> tab.text = "Rekrutmen"
            }
        }.attach()
    }

    private fun loadUserHeader() {
        val username = activity?.intent?.getStringExtra("USERNAME")
        val nrp = activity?.intent?.getStringExtra("NRP")
        val photoUrl = activity?.intent?.getStringExtra("PHOTO")

        binding.txtUsername.text = username
        binding.txtNRP.text = nrp

        if (!photoUrl.isNullOrEmpty()) {
            Picasso.get()
                .load(photoUrl)
                .into(binding.imageViewProfile)
        }
    }


}