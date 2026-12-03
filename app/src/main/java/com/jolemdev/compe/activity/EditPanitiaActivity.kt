package com.jolemdev.compe.activity

import com.jolemdev.compe.model.Panitia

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
import com.jolemdev.compe.databinding.ActivityEditPanitiaBinding
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class EditPanitiaActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditPanitiaBinding
    private var panitiaId: Int = -1

    companion object {
        const val EXTRA_PANITIA = "EXTRA_PANITIA"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditPanitiaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        isiDataAwal()

        binding.txtEditDeadline.setOnClickListener {
            showDatePicker(binding.txtEditDeadline)
        }

        binding.txtEditTanggalAcara.setOnClickListener {
            showDatePicker(binding.txtEditTanggalAcara)
        }

        binding.btnSimpanEditPanitia.setOnClickListener {
            updateDataPanitia()
        }

        binding.btnBatalEditPanitia.setOnClickListener {
            finish()
        }
    }

    private fun isiDataAwal() {
        val panitia = intent.getSerializableExtra(EXTRA_PANITIA) as Panitia
        panitiaId = panitia.id
        binding.txtEditNamaAcara.setText(panitia.nama_acara)
        binding.txtEditDeskripsi.setText(panitia.deskripsi)
        binding.txtEditDeadline.setText(panitia.deadline)
        binding.txtEditTanggalAcara.setText(panitia.tanggal_acara)
        binding.txtEditLokasi.setText(panitia.lokasi)
        binding.txtEditKontakTelp.setText(panitia.kontak_telp)
        binding.txtEditLinkPendaftaran.setText(panitia.link_pendaftaran)
        binding.txtEditImageUrl.setText(panitia.image_url)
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

    private fun updateDataPanitia() {
        val namaAcara = binding.txtEditNamaAcara.text.toString().trim()
        val deskripsi = binding.txtEditDeskripsi.text.toString().trim()
        val deadline = binding.txtEditDeadline.text.toString().trim()
        val tanggalAcara = binding.txtEditTanggalAcara.text.toString().trim()
        val lokasi = binding.txtEditLokasi.text.toString().trim()
        val kontakTelp = binding.txtEditKontakTelp.text.toString().trim()
        val linkPendaftaran = binding.txtEditLinkPendaftaran.text.toString().trim()
        val imageUrl = binding.txtEditImageUrl.text.toString().trim()

        if (namaAcara == "" || deadline == "" || tanggalAcara == "") {
            Toast.makeText(this, "Nama acara, deadline, dan tanggal acara wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        val q = Volley.newRequestQueue(this)
        val url = "http://10.0.2.2/uas_nmp/update_panitia.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> {
                Log.d("apiresult", it)
                try {
                    val obj = JSONObject(it)
                    Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show()
                    if (obj.getString("result") == "OK" || obj.getString("result") == "SUCCESS") {
                        finish()
                    }
                } catch (e: Exception) {
                    Log.e("apiresult", e.message.toString())
                    Toast.makeText(this, "Respons server tidak valid", Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener {
                Log.e("apiresult", it.message.toString())
                Toast.makeText(this, "Gagal menyimpan perubahan", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["id"] = panitiaId.toString()
                params["nama_acara"] = namaAcara
                params["deskripsi"] = deskripsi
                params["deadline"] = deadline
                params["tanggal_acara"] = tanggalAcara
                params["lokasi"] = lokasi
                params["kontak_telp"] = kontakTelp
                params["link_pendaftaran"] = linkPendaftaran
                params["image_url"] = imageUrl
                return params
            }
        }
        q.add(stringRequest)
    }
}
