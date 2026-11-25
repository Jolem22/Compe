package com.jolemdev.compe

import android.app.DatePickerDialog
import android.icu.util.Calendar
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.jolemdev.compe.databinding.ActivityTambahPanitiaBinding
import java.util.Locale

class TambahPanitiaActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTambahPanitiaBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTambahPanitiaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.txtDeadline.setOnClickListener {
            showDatePicker(binding.txtDeadline)
        }

        binding.txtTanggalAcara.setOnClickListener {
            showDatePicker(binding.txtTanggalAcara)
        }

        binding.btnSimpanPanitia.setOnClickListener {
            validasiInput()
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
        val namaAcara = binding.txtNamaAcara.text.toString().trim()
        val deadline = binding.txtDeadline.text.toString().trim()
        val tanggalAcara = binding.txtTanggalAcara.text.toString().trim()

        if (namaAcara.isEmpty() || deadline.isEmpty() || tanggalAcara.isEmpty()) {
            Toast.makeText(
                this,
                "Nama acara, deadline, dan tanggal acara wajib diisi",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        Toast.makeText(this, "Form valid, siap disambungkan ke PHP", Toast.LENGTH_SHORT).show()
    }




}