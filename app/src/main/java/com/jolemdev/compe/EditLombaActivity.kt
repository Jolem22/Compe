package com.jolemdev.compe

import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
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
    private val baseUrl = "http://10.0.2.2/uas_nmp"

    private val daftarKategori = arrayOf(
        "IT & Pemrograman",
        "UI/UX & Desain",
        "Bisnis & Kewirausahaan",
        "Karya Tulis & Esai",
        "Olahraga & E-Sport",
        "Seni & Fotografi",
        "Lainnya"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditLombaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            daftarKategori
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spnEditKategoriLomba.adapter = adapter

        // Fill form data from Intent
        isiDataAwal()

        binding.txtEditDeadlineLomba.setOnClickListener {
            showDatePicker(binding.txtEditDeadlineLomba)
        }

        binding.txtEditTanggalLomba.setOnClickListener {
            showDatePicker(binding.txtEditTanggalLomba)
        }

        // Tombol Simpan Perubahan
        binding.btnSimpanEditLomba.setOnClickListener {
            updateDataLomba()
        }

        // Tombol Batal
        binding.btnBatalEditLomba.setOnClickListener {
            finish()
        }
    }

    private fun isiDataAwal() {
        lombaId = intent.getIntExtra("lomba_id", -1)
        binding.txtEditNamaLomba.setText(intent.getStringExtra("nama_lomba") ?: "")
        binding.txtEditDeskripsiLomba.setText(intent.getStringExtra("deskripsi") ?: "")
        binding.txtEditDeadlineLomba.setText(intent.getStringExtra("deadline") ?: "")
        binding.txtEditTanggalLomba.setText(intent.getStringExtra("tanggal_lomba") ?: "")
        binding.txtEditBiayaLomba.setText(intent.getStringExtra("biaya") ?: "")
        binding.txtEditKontakTelpLomba.setText(intent.getStringExtra("kontak_telp") ?: "")
        binding.txtEditLinkPendaftaranLomba.setText(intent.getStringExtra("link_pendaftaran") ?: "")
        binding.txtEditImageUrlLomba.setText(intent.getStringExtra("image_url") ?: "")

        val kategoriSaatIni = intent.getStringExtra("kategori") ?: ""
        val posisiKategori = daftarKategori.indexOf(kategoriSaatIni)
        if (posisiKategori >= 0) {
            binding.spnEditKategoriLomba.setSelection(posisiKategori)
        }

        val isBerkelompok = intent.getIntExtra("is_berkelompok", 0) == 1
        binding.cbEditBerkelompok.isChecked = isBerkelompok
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
        val namaLomba = binding.txtEditNamaLomba.text.toString().trim()
        val deskripsi = binding.txtEditDeskripsiLomba.text.toString().trim()
        val deadline = binding.txtEditDeadlineLomba.text.toString().trim()
        val tanggalLomba = binding.txtEditTanggalLomba.text.toString().trim()
        val biaya = binding.txtEditBiayaLomba.text.toString().trim()
        val kontakTelp = binding.txtEditKontakTelpLomba.text.toString().trim()
        val linkPendaftaran = binding.txtEditLinkPendaftaranLomba.text.toString().trim()
        val imageUrl = binding.txtEditImageUrlLomba.text.toString().trim()
        val kategori = binding.spnEditKategoriLomba.selectedItem.toString()
        val isBerkelompok = if (binding.cbEditBerkelompok.isChecked) "1" else "0"

        if (namaLomba.isEmpty() || deadline.isEmpty()) {
            Toast.makeText(this, "Nama lomba dan deadline wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        val url = "$baseUrl/update_lomba.php"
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
                params["id"] = lombaId.toString()
                params["nama_lomba"] = namaLomba
                params["kategori"] = kategori
                params["deskripsi"] = deskripsi
                params["is_berkelompok"] = isBerkelompok
                params["deadline"] = deadline
                params["tanggal_lomba"] = tanggalLomba
                params["biaya"] = biaya
                params["kontak_telp"] = kontakTelp
                params["link_pendaftaran"] = linkPendaftaran
                params["image_url"] = imageUrl
                return params
            }
        }

        queue.add(stringRequest)
    }
}