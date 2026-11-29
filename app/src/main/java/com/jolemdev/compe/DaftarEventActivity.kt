package com.jolemdev.compe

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
import com.jolemdev.compe.databinding.ActivityDaftarEventBinding
import org.json.JSONObject

class DaftarEventActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDaftarEventBinding
    private var userId: Int = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDaftarEventBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Activity pemanggil harus mengirim "USER_ID"
        userId = intent.getIntExtra("USER_ID", 1)

        // Tombol Kembali (Back)
        binding.btnBackDaftarEvent.setOnClickListener { finish() }
        binding.txtBackDaftarEvent.setOnClickListener { finish() }

        // Setup RecyclerView
        binding.rvDaftarEvent.layoutManager = LinearLayoutManager(this)

        // Default muat data Lomba (Tab Index 0)
        loadDataLomba()

        // Listener perpindahan Tab Lomba vs Panitia
        binding.tlDaftarEvent.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> loadDataLomba()
                    1 -> loadDataPanitia()
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun loadDataLomba() {
        val q = Volley.newRequestQueue(this)
        val url = "http://10.0.2.2/uas_nmp/get_my_lomba.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> { response ->
                Log.d("apiresult", response)
                try {
                    val obj = JSONObject(response)
                    if (obj.getString("result") == "SUCCESS" || obj.getString("result") == "OK") {
                        val dataArray = obj.getJSONArray("data")
                        val listLomba = ArrayList<EventItem>()

                        for (i in 0 until dataArray.length()) {
                            val item = dataArray.getJSONObject(i)
                            listLomba.add(
                                EventItem(
                                    id = item.getInt("id"),
                                    title = item.getString("judul"),
                                    description = item.getString("deskripsi"),
                                    contact = item.getString("kontak_telp"),
                                    imageUrl = item.getString("image_url")
                                )
                            )
                        }
                        binding.rvDaftarEvent.adapter = MyEventAdapter(listLomba, "LOMBA")
                    } else {
                        binding.rvDaftarEvent.adapter = MyEventAdapter(ArrayList(), "LOMBA")
                    }
                } catch (e: Exception) {
                    Log.e("apiresult", e.message.toString())
                }
            },
            Response.ErrorListener { error ->
                Log.e("apiresult", error.message.toString())
                Toast.makeText(this, "Gagal memuat data lomba", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): Map<String, String> {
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
            Response.Listener<String> { response ->
                Log.d("apiresult", response)
                try {
                    val obj = JSONObject(response)
                    if (obj.getString("result") == "SUCCESS" || obj.getString("result") == "OK") {
                        val dataArray = obj.getJSONArray("data")
                        val listPanitia = ArrayList<EventItem>()

                        for (i in 0 until dataArray.length()) {
                            val item = dataArray.getJSONObject(i)
                            listPanitia.add(
                                EventItem(
                                    id = item.getInt("id"),
                                    title = item.getString("nama_acara"),
                                    description = item.getString("deskripsi"),
                                    contact = item.getString("kontak_telp"),
                                    imageUrl = item.getString("image_url")
                                )
                            )
                        }
                        binding.rvDaftarEvent.adapter = MyEventAdapter(listPanitia, "PANITIA")
                    } else {
                        binding.rvDaftarEvent.adapter = MyEventAdapter(ArrayList(), "PANITIA")
                    }
                } catch (e: Exception) {
                    Log.e("apiresult", e.message.toString())
                }
            },
            Response.ErrorListener { error ->
                Log.e("apiresult", error.message.toString())
                Toast.makeText(this, "Gagal memuat data panitia", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): Map<String, String> {
                val params = HashMap<String, String>()
                params["user_id"] = userId.toString()
                return params
            }
        }
        q.add(stringRequest)
    }
}
