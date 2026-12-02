package com.jolemdev.compe.activity

import com.jolemdev.compe.R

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
import com.jolemdev.compe.databinding.ActivityEditLombaBinding
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class EditLombaActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditLombaBinding
    private var lombaId: Int = -1

    private val daftarTingkat = arrayOf("Internal", "Nasional", "Internasional")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditLombaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            daftarTingkat
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spnEditTingkatLomba.adapter = adapter

        isiDataAwal()

        binding.txtEditDeadlineLomba.setOnClickListener {
            showDatePicker(binding.txtEditDeadlineLomba)
        }

        binding.btnSimpanEditLomba.setOnClickListener {
            updateDataLomba()
        }

        binding.btnBatalEditLomba.setOnClickListener {
            finish()
        }
    }

    private fun isiDataAwal() {
        lombaId = intent.getIntExtra("id", -1)
        binding.txtEditNamaLomba.setText(intent.getStringExtra("judul") ?: "")
        binding.txtEditDeskripsiLomba.setText(intent.getStringExtra("deskripsi") ?: "")
        binding.txtEditDeadlineLomba.setText(intent.getStringExtra("deadline") ?: "")
        binding.txtEditLinkSumberLomba.setText(intent.getStringExtra("link_sumber") ?: "")
        binding.txtEditLinkPendaftaranLomba.setText(intent.getStringExtra("link_pendaftaran") ?: "")
        binding.txtEditKontakTelpLomba.setText(intent.getStringExtra("kontak_telp") ?: "")
        binding.txtEditKontakEmailLomba.setText(intent.getStringExtra("kontak_email") ?: "")
        binding.txtEditImageUrlLomba.setText(intent.getStringExtra("image_url") ?: "")

        val tingkat = intent.getStringExtra("tingkat") ?: ""
        val posisi = daftarTingkat.indexOf(tingkat)
        if (posisi >= 0) {
            binding.spnEditTingkatLomba.setSelection(posisi)
        }

        val isBerkelompok = intent.getIntExtra("is_berkelompok", 0)
        binding.cbEditBerkelompok.isChecked = (isBerkelompok == 1)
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

    private fun updateDataLomba() {
        val judul = binding.txtEditNamaLomba.text.toString().trim()
        val tingkat = binding.spnEditTingkatLomba.selectedItem.toString()
        val deskripsi = binding.txtEditDeskripsiLomba.text.toString().trim()
        val isBerkelompok = if (binding.cbEditBerkelompok.isChecked) "1" else "0"
        val deadline = binding.txtEditDeadlineLomba.text.toString().trim()
        val linkSumber = binding.txtEditLinkSumberLomba.text.toString().trim()
        val linkPendaftaran = binding.txtEditLinkPendaftaranLomba.text.toString().trim()
        val kontakTelp = binding.txtEditKontakTelpLomba.text.toString().trim()
        val kontakEmail = binding.txtEditKontakEmailLomba.text.toString().trim()
        val imageUrl = binding.txtEditImageUrlLomba.text.toString().trim()

        if (judul == "" || deadline == "") {
            Toast.makeText(this, "Judul lomba dan deadline wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        val q = Volley.newRequestQueue(this)
        val url = "http://10.0.2.2/uas_nmp/update_lomba.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> {
                Log.d("apiresult", it)
                val obj = JSONObject(it)
                Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show()
                if (obj.getString("result") == "OK" || obj.getString("result") == "SUCCESS") {
                    finish()
                }
            },
            Response.ErrorListener {
                Log.e("apiresult", it.message.toString())
                Toast.makeText(this, "Gagal menyimpan perubahan", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["id"] = lombaId.toString()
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
                return params
            }
        }
        q.add(stringRequest)
    }
}


