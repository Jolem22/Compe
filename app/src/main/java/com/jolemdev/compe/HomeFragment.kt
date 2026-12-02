package com.jolemdev.compe

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.tabs.TabLayout
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.jolemdev.compe.databinding.FragmentHomeBinding
import com.squareup.picasso.Picasso
import org.json.JSONObject

class HomeFragment : Fragment() {

    private lateinit var binding: FragmentHomeBinding
    private var selectedTabPosition: Int = 0
    var lombas: ArrayList<Lomba> = ArrayList()
    var panitias: ArrayList<Panitia> = ArrayList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.homeTabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                selectedTabPosition = tab?.position ?: 0
                val cari = binding.edtHomeSearch.text.toString()
                if (selectedTabPosition == 0) {
                    loadDataLomba(cari)
                } else {
                    loadDataPanitia(cari)
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        binding.txtHomeSearchBar.setStartIconOnClickListener {
            val cari = binding.edtHomeSearch.text.toString()
            if (selectedTabPosition == 0) {
                loadDataLomba(cari)
            } else {
                loadDataPanitia(cari)
            }
        }

        binding.fabAdd.setOnClickListener {
            val userId = activity?.intent?.getIntExtra(LoginActivity.USER_ID, 1) ?: 1
            if (selectedTabPosition == 0) {
                val intent = Intent(activity, TambahLombaActivity::class.java)
                intent.putExtra(LoginActivity.USER_ID, userId)
                startActivity(intent)
            } else {
                val intent = Intent(activity, TambahPanitiaActivity::class.java)
                intent.putExtra(LoginActivity.USER_ID, userId)
                startActivity(intent)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadUserHeader()
        selectedTabPosition = binding.homeTabLayout.selectedTabPosition
        val cari = binding.edtHomeSearch.text.toString()
        if (selectedTabPosition == 0) {
            loadDataLomba(cari)
        } else {
            loadDataPanitia(cari)
        }
    }

    fun updateListLomba() {
        val lm = LinearLayoutManager(activity)
        with(binding.rvHomeEvents) {
            layoutManager = lm
            setHasFixedSize(true)
            adapter = LombaAdapter(lombas)
        }
    }

    fun updateListPanitia() {
        val lm = LinearLayoutManager(activity)
        with(binding.rvHomeEvents) {
            layoutManager = lm
            setHasFixedSize(true)
            adapter = PanitiaAdapter(panitias)
        }
    }

    private fun loadDataLomba(cari: String = "") {
        val q = Volley.newRequestQueue(activity)
        val url = "http://10.0.2.2/uas_nmp/get_lomba.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener {
                Log.d("apiresult", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "SUCCESS" || obj.getString("result") == "OK") {
                    val data = obj.getJSONArray("data")
                    val sType = object : TypeToken<List<Lomba>>() {}.type
                    lombas = Gson().fromJson(data.toString(), sType) as ArrayList<Lomba>
                } else {
                    lombas = ArrayList()
                }
                updateListLomba()
            },
            Response.ErrorListener {
                Log.e("apiresult", it.message.toString())
                Toast.makeText(activity, "Gagal koneksi ke server", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["cari"] = cari
                return params
            }
        }
        q.add(stringRequest)
    }

    private fun loadDataPanitia(cari: String = "") {
        val q = Volley.newRequestQueue(activity)
        val url = "http://10.0.2.2/uas_nmp/get_panitia.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener {
                Log.d("apiresult", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "SUCCESS" || obj.getString("result") == "OK") {
                    val data = obj.getJSONArray("data")
                    val sType = object : TypeToken<List<Panitia>>() {}.type
                    panitias = Gson().fromJson(data.toString(), sType) as ArrayList<Panitia>
                } else {
                    panitias = ArrayList()
                }
                updateListPanitia()
            },
            Response.ErrorListener {
                Log.e("apiresult", it.message.toString())
                Toast.makeText(activity, "Gagal koneksi ke server", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["cari"] = cari
                return params
            }
        }
        q.add(stringRequest)
    }

    private fun loadUserHeader() {
        val userId = activity?.intent?.getIntExtra(LoginActivity.USER_ID, 1) ?: 1
        val q = Volley.newRequestQueue(activity)
        val url = "http://10.0.2.2/uas_nmp/get_profil.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener {
                Log.d("apiresult", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "OK" || obj.getString("result") == "SUCCESS") {
                    val data = obj.getJSONObject("data")
                    binding.txtUsername.text = data.getString("username")
                    binding.txtNRP.text = data.getString("nrp")

                    val photoUrl = data.getString("photo_profile")
                    if (photoUrl.isNotEmpty()) {
                        Picasso.get().load(photoUrl).into(binding.imageViewProfile)
                    } else {
                        binding.imageViewProfile.setImageResource(R.drawable.baseline_person_24)
                    }
                }
            },
            Response.ErrorListener {
                Log.e("apiresult", it.message.toString())
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["id"] = userId.toString()
                return params
            }
        }
        q.add(stringRequest)
    }
}