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
import com.jolemdev.compe.databinding.ActivityTambahLombaBinding
import java.util.Calendar
import java.util.Locale

class TambahLombaActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTambahLombaBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityTambahLombaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val daftarKategori = arrayOf(
            "IT & Pemrograman",
            "UI/UX & Desain",
            "Bisnis & Kewirausahaan",
            "Karya Tulis & Esai",
            "Olahraga & E-Sport",
            "Seni & Fotografi",
            "Lainnya"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            daftarKategori
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spnKategoriLomba.adapter = adapter

        binding.txtDeadlineLomba.setOnClickListener {
            showDatePicker(binding.txtDeadlineLomba)
        }

        binding.txtTanggalLomba.setOnClickListener {
            showDatePicker(binding.txtTanggalLomba)
        }

        binding.btnSimpanLomba.setOnClickListener {
            validasiInput()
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
        val namaLomba = binding.txtNamaLomba.text.toString().trim()
        val deadline = binding.txtDeadlineLomba.text.toString().trim()
        val tanggalLomba = binding.txtTanggalLomba.text.toString().trim()

        if (namaLomba.isEmpty() || deadline.isEmpty() || tanggalLomba.isEmpty()) {
            Toast.makeText(
                this,
                "Nama lomba, deadline, dan tanggal pelaksanaan wajib diisi",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        Toast.makeText(this, "Form valid, siap disambungkan ke PHP", Toast.LENGTH_SHORT).show()
    }

}