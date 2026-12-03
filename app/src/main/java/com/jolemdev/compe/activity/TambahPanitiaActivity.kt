package com.jolemdev.compe.activity

import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Log
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.jolemdev.compe.databinding.ActivityTambahPanitiaBinding
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class TambahPanitiaActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTambahPanitiaBinding
    private var userId: Int = 1
    private val baseUrl="http://10.0.2.2/uas_nmp"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTambahPanitiaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        userId=intent.getIntExtra(LoginActivity.USER_ID, 1)

        binding.txtDeadline.setOnClickListener {
            showDatePicker(binding.txtDeadline)
        }

        binding.txtTanggalAcara.setOnClickListener {
            showDatePicker(binding.txtTanggalAcara)
        }

        binding.btnSimpanPanitia.setOnClickListener {
            simpanPanitia()
        }

        binding.btnBatalPanitia.setOnClickListener {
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

    private fun simpanPanitia() {
        val namaAcara = binding.txtNamaAcara.text.toString().trim()
        val deskripsi = binding.txtDeskripsi.text.toString().trim()
        val deadline = binding.txtDeadline.text.toString().trim()
        val tanggalAcara = binding.txtTanggalAcara.text.toString().trim()
        val lokasi = binding.txtLokasi.text.toString().trim()
        val kontakTelp = binding.txtKontakTelp.text.toString().trim()
        val linkPendaftaran = binding.txtLinkPendaftaran.text.toString().trim()
        val imageUrl = binding.txtImageUrl.text.toString().trim()

        if(namaAcara == "" || deadline == "" || tanggalAcara == "") {
            Toast.makeText(
                this,
                "Nama acara, deadline, dan tanggal acara wajib diisi",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val url = "$baseUrl/tambah_panitia.php"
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
                params["nama_acara"] = namaAcara
                params["deskripsi"] = deskripsi
                params["deadline"] = deadline
                params["tanggal_acara"] = tanggalAcara
                params["lokasi"] = lokasi
                params["kontak_telp"] = kontakTelp
                params["link_pendaftaran"] = linkPendaftaran
                params["image_url"] = imageUrl
                params["user_id"] = userId.toString()
                return params
            }
        }

        queue.add(stringRequest)
    }

}
