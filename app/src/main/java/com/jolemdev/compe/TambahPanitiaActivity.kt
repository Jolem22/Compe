package com.jolemdev.compe

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.jolemdev.compe.databinding.ActivityTambahPanitiaBinding
import java.util.Calendar
import java.util.Locale
import java.text.SimpleDateFormat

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
