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
    private var currentTabPosition: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDaftarEventBinding.inflate(layoutInflater)
        setContentView(binding.root)

        userId = intent.getIntExtra("USER_ID", 1)

        // Tombol Kembali (Back)
        binding.btnBackDaftarEvent.setOnClickListener { finish() }
        binding.txtBackDaftarEvent.setOnClickListener { finish() }

        // Setup RecyclerView
        binding.rvDaftarEvent.layoutManager = LinearLayoutManager(this)

        // Listener perpindahan Tab
        binding.tlDaftarEvent.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                currentTabPosition = tab?.position ?: 0
                loadCurrentTabData()
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    override fun onResume() {
        super.onResume()
        // Otomatis muat ulang data dari server setiap kali activity aktif kembali (misal setelah dari halaman Edit)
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
            Response.Listener<String> { response ->
                Log.d("apiresult", response)
                try {
                    val obj = JSONObject(response)
                    val listLomba = ArrayList<LombaItem>()

                    if (obj.getString("result") == "SUCCESS" || obj.getString("result") == "OK") {
                        val dataArray = obj.getJSONArray("data")
                        for (i in 0 until dataArray.length()) {
                            val item = dataArray.getJSONObject(i)
                            listLomba.add(
                                LombaItem(
                                    id = item.getInt("id"),
                                    judul = item.optString("judul", ""),
                                    kategori = item.optString("kategori", ""),
                                    deskripsi = item.optString("deskripsi", ""),
                                    isBerkelompok = item.optInt("is_berkelompok", 0),
                                    deadline = item.optString("deadline", ""),
                                    tanggalLomba = item.optString("tanggal_lomba", ""),
                                    biaya = item.optString("biaya", ""),
                                    kontakTelp = item.optString("kontak_telp", ""),
                                    linkPendaftaran = item.optString("link_pendaftaran", ""),
                                    imageUrl = item.optString("image_url", "")
                                )
                            )
                        }
                    }
                    binding.rvDaftarEvent.adapter = MyLombaAdapter(listLomba) { loadDataLomba() }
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
                    val listPanitia = ArrayList<PanitiaItem>()

                    if (obj.getString("result") == "SUCCESS" || obj.getString("result") == "OK") {
                        val dataArray = obj.getJSONArray("data")
                        for (i in 0 until dataArray.length()) {
                            val item = dataArray.getJSONObject(i)
                            listPanitia.add(
                                PanitiaItem(
                                    id = item.getInt("id"),
                                    namaAcara = item.optString("nama_acara", ""),
                                    deskripsi = item.optString("deskripsi", ""),
                                    deadline = item.optString("deadline", ""),
                                    tanggalAcara = item.optString("tanggal_acara", ""),
                                    lokasi = item.optString("lokasi", ""),
                                    kontakTelp = item.optString("kontak_telp", ""),
                                    linkPendaftaran = item.optString("link_pendaftaran", ""),
                                    imageUrl = item.optString("image_url", "")
                                )
                            )
                        }
                    }
                    binding.rvDaftarEvent.adapter = MyPanitiaAdapter(listPanitia) { loadDataPanitia() }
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