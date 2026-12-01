package com.jolemdev.compe

import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Log
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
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
    private val baseUrl = "http://10.0.2.2/uas_nmp"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditPanitiaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Fill form data from Intent
        isiDataAwal()

        binding.txtEditDeadline.setOnClickListener {
            showDatePicker(binding.txtEditDeadline)
        }

        binding.txtEditTanggalAcara.setOnClickListener {
            showDatePicker(binding.txtEditTanggalAcara)
        }

        // Tombol Simpan Perubahan
        binding.btnSimpanEditPanitia.setOnClickListener {
            updateDataPanitia()
        }

        // Tombol Batal
        binding.btnBatalEditPanitia.setOnClickListener {
            finish()
        }
    }

    private fun isiDataAwal() {
        panitiaId = intent.getIntExtra("panitia_id", -1)
        binding.txtEditNamaAcara.setText(intent.getStringExtra("nama_acara") ?: "")
        binding.txtEditDeskripsi.setText(intent.getStringExtra("deskripsi") ?: "")
        binding.txtEditDeadline.setText(intent.getStringExtra("deadline") ?: "")
        binding.txtEditTanggalAcara.setText(intent.getStringExtra("tanggal_acara") ?: "")
        binding.txtEditLokasi.setText(intent.getStringExtra("lokasi") ?: "")
        binding.txtEditKontakTelp.setText(intent.getStringExtra("kontak_telp") ?: "")
        binding.txtEditLinkPendaftaran.setText(intent.getStringExtra("link_pendaftaran") ?: "")
        binding.txtEditImageUrl.setText(intent.getStringExtra("image_url") ?: "")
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

        if (namaAcara.isEmpty() || deadline.isEmpty()) {
            Toast.makeText(this, "Nama acara dan deadline wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        val url = "$baseUrl/update_panitia.php"
        val queue = Volley.newRequestQueue(this)

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                Log.d("apiresult", response)
                try {
                    val jsonObj = JSONObject(response)
                    val result = jsonObj.getString("result")
                    val message = jsonObj.getString("message")

                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                    if (result == "OK" || result == "SUCCESS") {
                        finish() // Tutup activity setelah berhasil simpan
                    }
                } catch (e: Exception) {
                    Log.e("apiresult", e.message.toString())
                }
            },
            { error ->
                Log.e("apiresult", error.message.toString())
                Toast.makeText(this, "Gagal menyimpan perubahan: ${error.message}", Toast.LENGTH_SHORT).show()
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

        queue.add(stringRequest)
    }
}