package com.jolemdev.compe

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.tabs.TabLayout
import com.jolemdev.compe.databinding.FragmentHomeBinding
import com.squareup.picasso.Picasso
import org.json.JSONObject

class HomeFragment : Fragment() {

    private lateinit var binding: FragmentHomeBinding
    private var selectedTabPosition: Int = 0

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        selectedTabPosition = 0

        binding.rvHomeEvents.layoutManager = LinearLayoutManager(activity)

        binding.homeTabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                selectedTabPosition = tab?.position ?: 0
                when (selectedTabPosition) {
                    0 -> loadDataLomba()
                    1 -> loadDataPanitia()
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        binding.fabAdd.setOnClickListener {
            val userId = activity?.intent?.getIntExtra("USER_ID", 1) ?: 1
            if(selectedTabPosition == 0) {
                val intent = Intent(activity, TambahLombaActivity::class.java)
                intent.putExtra("USER_ID", userId)
                startActivity(intent)
            } else {
                val intent = Intent(activity, TambahPanitiaActivity::class.java)
                intent.putExtra("USER_ID", userId)
                startActivity(intent)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Muat data terbaru setiap kali halaman Home tampil
        loadUserHeader()
        if(selectedTabPosition == 0) {
            loadDataLomba()
        } else {
            loadDataPanitia()
        }
    }

    private fun loadDataLomba() {
        val q = Volley.newRequestQueue(activity)
        val url = "http://10.0.2.2/uas_nmp/get_lomba.php"

        val stringRequest = StringRequest(
            Request.Method.GET, url,
            { response ->
                Log.d("apiresult", response)
                try {
                    val obj = JSONObject(response)
                    if(obj.getString("result") == "SUCCESS" || obj.getString("result") == "OK") {
                        val dataArray = obj.getJSONArray("data")
                        val listLomba = ArrayList<Lomba>()

                        for(i in 0 until dataArray.length()) {
                            val item = dataArray.getJSONObject(i)
                            listLomba.add(
                                Lomba(
                                    id = item.getInt("id"),
                                    judul = item.getString("judul"),
                                    tingkat = item.getString("tingkat"),
                                    deskripsi = item.getString("deskripsi"),
                                    is_berkelompok = item.getInt("is_berkelompok"),
                                    deadline = item.getString("deadline"),
                                    link_sumber = item.getString("link_sumber"),
                                    link_pendaftaran = item.getString("link_pendaftaran"),
                                    kontak_telp = item.getString("kontak_telp"),
                                    kontak_email = item.getString("kontak_email"),
                                    image_url = item.getString("image_url")
                                )
                            )
                        }
                        binding.rvHomeEvents.adapter = LombaAdapter(listLomba)
                    } else {
                        binding.rvHomeEvents.adapter = LombaAdapter(ArrayList())
                    }
                } catch (e: Exception) {
                    Log.e("apiresult", e.message.toString())
                    binding.rvHomeEvents.adapter = LombaAdapter(ArrayList())
                }
            },
            { error ->
                Log.e("apiresult", error.message.toString())
                Toast.makeText(activity, "Gagal koneksi ke server", Toast.LENGTH_SHORT).show()
                binding.rvHomeEvents.adapter = LombaAdapter(ArrayList())
            }
        )
        q.add(stringRequest)
    }

    private fun loadDataPanitia() {
        val q = Volley.newRequestQueue(activity)
        val url = "http://10.0.2.2/uas_nmp/get_panitia.php"

        val stringRequest = StringRequest(
            Request.Method.GET, url,
            { response ->
                Log.d("apiresult", response)
                try {
                    val obj = JSONObject(response)
                    if(obj.getString("result") == "SUCCESS" || obj.getString("result") == "OK") {
                        val dataArray = obj.getJSONArray("data")
                        val listPanitia = ArrayList<Panitia>()

                        for (i in 0 until dataArray.length()) {
                            val item = dataArray.getJSONObject(i)
                            listPanitia.add(
                                Panitia(
                                    id = item.getInt("id"),
                                    nama_acara = item.getString("nama_acara"),
                                    deskripsi = item.getString("deskripsi"),
                                    deadline = item.getString("deadline"),
                                    tanggal_acara = item.getString("tanggal_acara"),
                                    lokasi = item.getString("lokasi"),
                                    kontak_telp = item.getString("kontak_telp"),
                                    link_pendaftaran = item.getString("link_pendaftaran"),
                                    image_url = item.getString("image_url")
                                )
                            )
                        }
                        binding.rvHomeEvents.adapter = PanitiaAdapter(listPanitia)
                    } else {
                        binding.rvHomeEvents.adapter = PanitiaAdapter(ArrayList())
                    }
                } catch (e: Exception) {
                    Log.e("apiresult", e.message.toString())
                    binding.rvHomeEvents.adapter = PanitiaAdapter(ArrayList())
                }
            },
            { error ->
                Log.e("apiresult", error.message.toString())
                Toast.makeText(activity, "Gagal koneksi ke server", Toast.LENGTH_SHORT).show()
                binding.rvHomeEvents.adapter = PanitiaAdapter(ArrayList())
            }
        )
        q.add(stringRequest)
    }

    private fun loadUserHeader() {
        val userId = activity?.intent?.getIntExtra("USER_ID", 1) ?: 1
        val q = Volley.newRequestQueue(activity)
        val url = "http://10.0.2.2/uas_nmp/get_profil.php?id=$userId"

        val stringRequest = StringRequest(
            Request.Method.GET, url,
            { response ->
                Log.d("apiresult", response)
                val obj = JSONObject(response)
                if(obj.getString("result") == "OK") {
                    val data = obj.getJSONObject("data")
                    binding.txtUsername.text = data.getString("username")
                    binding.txtNRP.text = data.getString("nrp")

                    val photoUrl = data.getString("photo_profile")
                    if(photoUrl.isNotEmpty()) {
                        Picasso.get().load(photoUrl).into(binding.imageViewProfile)
                    } else {
                        binding.imageViewProfile.setImageResource(R.drawable.baseline_person_24)
                    }
                }
            },
            { error ->
                Log.e("apiresult", error.message.toString())
            }
        )
        q.add(stringRequest)
    }

}