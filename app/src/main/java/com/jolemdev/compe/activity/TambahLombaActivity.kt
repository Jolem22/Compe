package com.jolemdev.compe.activity

import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.jolemdev.compe.databinding.ActivityTambahLombaBinding
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale
import java.text.SimpleDateFormat

class TambahLombaActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTambahLombaBinding
    private var userId: Int = 1
    private val baseUrl = "http://10.0.2.2/uas_nmp"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTambahLombaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        userId = intent.getIntExtra(LoginActivity.USER_ID, 1)

        val daftarTingkat = arrayOf("Internal", "Nasional", "Internasional")
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            daftarTingkat
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spnTingkatLomba.adapter = adapter
        binding.spnTingkatLomba.setSelection(1)

        binding.txtDeadlineLomba.setOnClickListener {
            showDatePicker(binding.txtDeadlineLomba)
        }

        binding.btnSimpanLomba.setOnClickListener {
            simpanLomba()
        }

        binding.btnBatalLomba.setOnClickListener {
            finish()
        }
    }

    private fun showDatePicker(targetEditText: EditText) {
        val kalender = Calendar.getInstance()
        val tahun = kalender.get(Calendar.YEAR)
        val bulan = kalender.get(Calendar.MONTH)
        val hari = kalender.get(Calendar.DAY_OF_MONTH)

        val dialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                val tanggalDipilih = Calendar.getInstance()
                tanggalDipilih.set(selectedYear, selectedMonth, selectedDay)
                val formatTanggal = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                targetEditText.setText(formatTanggal.format(tanggalDipilih.time))
            },
            tahun,
            bulan,
            hari
        )
        dialog.show()
    }

    private fun simpanLomba() {
        val judul = binding.txtJudulLomba.text.toString().trim()
        val tingkat = binding.spnTingkatLomba.selectedItem.toString()
        val deskripsi = binding.txtDeskripsiLomba.text.toString().trim()
        val isBerkelompok = if (binding.cbBerkelompok.isChecked) "1" else "0"
        val deadline = binding.txtDeadlineLomba.text.toString().trim()
        val linkSumber = binding.txtLinkSumberLomba.text.toString().trim()
        val linkPendaftaran = binding.txtLinkPendaftaranLomba.text.toString().trim()
        val kontakTelp = binding.txtKontakTelpLomba.text.toString().trim()
        val kontakEmail = binding.txtKontakEmailLomba.text.toString().trim()
        val imageUrl = binding.txtImageUrlLomba.text.toString().trim()

        if(judul == "" || deadline == "") {
            Toast.makeText(
                this,
                "Judul lomba dan deadline pendaftaran wajib diisi",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val url = "$baseUrl/tambah_lomba.php"
        val queue = Volley.newRequestQueue(this)

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> { response ->
                Log.d("apiresult", response)
                try {
                    val jsonObj = JSONObject(response)
                    Toast.makeText(this, jsonObj.getString("message"), Toast.LENGTH_SHORT).show()
                    if(jsonObj.getString("result") == "OK") {
                        finish()
                    }
                } catch (e: Exception) {
                    Log.e("apiresult", e.message.toString())
                    Toast.makeText(this, "Respons server tidak valid", Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener { error ->
                Log.e("apiresult", error.message.toString())
                Toast.makeText(this, "Gagal menyimpan: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["judul"] = judul
                params["tingkat"] = tingkat
                params["deskripsi"] = deskripsi
                params["is_berkelompok"] = isBerkelompok
                params["deadline"] = deadline
                params["link_sumber"] = linkSumber
                params["link_pendaftaran"] = linkPendaftaran
                params["kontak_telp"] = kontakTelp
                params["kontak_email"] = kontakEmail
                params["image_url"] = imageUrl
                params["user_id"] = userId.toString()
                return params
            }
        }

        queue.add(stringRequest)
    }


}
