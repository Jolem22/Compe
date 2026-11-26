package com.jolemdev.compe

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.jolemdev.compe.databinding.ActivityEditPanitiaBinding
import com.jolemdev.compe.databinding.ActivityTambahPanitiaBinding
import java.util.Calendar
import java.util.Locale

class EditPanitiaActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditPanitiaBinding
    private var panitiaId: Int = -1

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
            validasiInput()
        }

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
        val namaAcara = binding.txtEditNamaAcara.text.toString().trim()
        val deadline = binding.txtEditDeadline.text.toString().trim()
        val tanggalAcara = binding.txtEditTanggalAcara.text.toString().trim()

        if (namaAcara.isEmpty() || deadline.isEmpty() || tanggalAcara.isEmpty()) {
            Toast.makeText(
                this,
                "Nama acara, deadline, dan tanggal acara wajib diisi",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        Toast.makeText(this, "Form edit valid, siap disambungkan ke PHP", Toast.LENGTH_SHORT).show()
    }

}