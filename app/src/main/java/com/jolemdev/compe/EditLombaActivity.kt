package com.jolemdev.compe

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.jolemdev.compe.databinding.ActivityEditLombaBinding
import com.jolemdev.compe.databinding.ActivityEditPanitiaBinding
import java.util.Calendar
import java.util.Locale

class EditLombaActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditLombaBinding
    private var lombaId: Int = -1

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

        isiDataAwal()

        binding.txtEditDeadlineLomba.setOnClickListener {
            showDatePicker(binding.txtEditDeadlineLomba)
        }

        binding.txtEditTanggalLomba.setOnClickListener {
            showDatePicker(binding.txtEditTanggalLomba)
        }

        binding.btnSimpanEditLomba.setOnClickListener {
            validasiInput()
        }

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

        val isBerkelompok = intent.getIntExtra("is_berkelompok", 0) == 1 ||
                intent.getBooleanExtra("is_berkelompok", false)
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
                val tanggalFormat = String.format(
                    Locale.US,
                    "%04d-%02d-%02d",
                    selectedYear,
                    selectedMonth + 1,
                    selectedDay
                )
                targetEditText.setText(tanggalFormat)
            },
            tahun,
            bulan,
            hari
        )
        dialog.show()
    }

    private fun validasiInput() {
        val namaLomba = binding.txtEditNamaLomba.text.toString().trim()
        val deadline = binding.txtEditDeadlineLomba.text.toString().trim()
        val tanggalLomba = binding.txtEditTanggalLomba.text.toString().trim()

        if (namaLomba.isEmpty() || deadline.isEmpty() || tanggalLomba.isEmpty()) {
            Toast.makeText(
                this,
                "Nama lomba, deadline, dan tanggal pelaksanaan wajib diisi",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        Toast.makeText(this, "Form edit lomba valid, siap disambungkan ke PHP", Toast.LENGTH_SHORT).show()
    }

}