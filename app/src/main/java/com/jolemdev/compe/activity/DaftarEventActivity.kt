package com.jolemdev.compe.activity

import com.jolemdev.compe.adapter.MyLombaAdapter
import com.jolemdev.compe.adapter.MyPanitiaAdapter
import com.jolemdev.compe.adapter.OnRefreshListener
import com.jolemdev.compe.model.Lomba
import com.jolemdev.compe.model.Panitia

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.tabs.TabLayout
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.jolemdev.compe.databinding.ActivityDaftarEventBinding
import org.json.JSONObject

class DaftarEventActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDaftarEventBinding
    private var userId: Int = 1
    private var currentTabPosition: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDaftarEventBinding.inflate(layoutInflater)
        setContentView(binding.root)

        userId = intent.getIntExtra(LoginActivity.USER_ID, 1)

        binding.btnBackDaftarEvent.setOnClickListener { finish() }
        binding.txtBackDaftarEvent.setOnClickListener { finish() }

        binding.rvDaftarEvent.layoutManager = LinearLayoutManager(this)

        binding.tlDaftarEvent.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                currentTabPosition = binding.tlDaftarEvent.selectedTabPosition
                loadCurrentTabData()
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    override fun onResume() {
        super.onResume()
        currentTabPosition = binding.tlDaftarEvent.selectedTabPosition
        loadCurrentTabData()
    }

    private fun loadCurrentTabData() {
        if (currentTabPosition == 0) {
            loadDataLomba()
        } else {
            loadDataPanitia()
        }
    }

    private fun loadDataLomba() {
        val q = Volley.newRequestQueue(this)
        val url = "http://10.0.2.2/uas_nmp/get_my_lomba.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> {
                Log.d("apiresult", it)
                try {
                    val obj = JSONObject(it)
                    var lombas = ArrayList<Lomba>()
                    if (obj.getString("result") == "SUCCESS" || obj.getString("result") == "OK") {
                        val data = obj.getJSONArray("data")
                        val sType = object : TypeToken<List<Lomba>>() {}.type
                        lombas = Gson().fromJson(data.toString(), sType) as ArrayList<Lomba>
                    }
                    binding.rvDaftarEvent.adapter = MyLombaAdapter(lombas, object : OnRefreshListener {
                        override fun onRefresh() {
                            loadDataLomba()
                        }
                    })
                } catch (e: Exception) {
                    Log.e("apiresult", e.message.toString())
                    Toast.makeText(this, "Respons server tidak valid", Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener {
                Log.e("apiresult", it.message.toString())
                Toast.makeText(this, "Gagal memuat data lomba", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["user_id"] = userId.toString()
                return params
            }
        }
        q.add(stringRequest)
    }

    private fun loadDataPanitia() {
        val q = Volley.newRequestQueue(this)
        val url = "http://10.0.2.2/uas_nmp/get_my_panitia.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> {
                Log.d("apiresult", it)
                try {
                    val obj = JSONObject(it)
                    var panitias = ArrayList<Panitia>()
                    if (obj.getString("result") == "SUCCESS" || obj.getString("result") == "OK") {
                        val data = obj.getJSONArray("data")
                        val sType = object : TypeToken<List<Panitia>>() {}.type
                        panitias = Gson().fromJson(data.toString(), sType) as ArrayList<Panitia>
                    }
                    binding.rvDaftarEvent.adapter = MyPanitiaAdapter(panitias, object : OnRefreshListener {
                        override fun onRefresh() {
                            loadDataPanitia()
                        }
                    })
                } catch (e: Exception) {
                    Log.e("apiresult", e.message.toString())
                    Toast.makeText(this, "Respons server tidak valid", Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener {
                Log.e("apiresult", it.message.toString())
                Toast.makeText(this, "Gagal memuat data panitia", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["user_id"] = userId.toString()
                return params
            }
        }
        q.add(stringRequest)
    }
}


