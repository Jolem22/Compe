package com.jolemdev.compe.activity

import com.jolemdev.compe.model.Panitia

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.jolemdev.compe.databinding.ActivityDetailPanitiaBinding
import com.squareup.picasso.Picasso

class DetailPanitiaActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailPanitiaBinding

    companion object {
        const val EXTRA_PANITIA = "EXTRA_PANITIA"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailPanitiaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val panitia = intent.getSerializableExtra(EXTRA_PANITIA) as Panitia

        if (panitia.image_url.isNotEmpty() && panitia.image_url != "null") {
            Picasso.get().load(panitia.image_url).into(binding.imgDetailPanitia)
        }

        binding.txtDetailNama.text = tampil(panitia.nama_acara)
        binding.txtDetailDeadline.text = tampil(panitia.deadline)
        binding.txtDetailTanggal.text = tampil(panitia.tanggal_acara)
        binding.txtDetailLokasi.text = tampil(panitia.lokasi)
        binding.txtDetailDeskripsi.text = tampil(panitia.deskripsi)
        binding.txtDetailKontakTelp.text = tampil(panitia.kontak_telp)
        binding.txtDetailLinkPendaftaran.text = tampil(panitia.link_pendaftaran)

        binding.btnDaftarPanitia.setOnClickListener {
            bukaLink(panitia.link_pendaftaran)
        }

        binding.btnKembaliPanitia.setOnClickListener {
            finish()
        }
    }

    private fun tampil(teks: String): String {
        return if (teks == "" || teks == "null") "-" else teks
    }

    private fun bukaLink(link: String) {
        if (link == "" || link == "null") {
            Toast.makeText(this, "Link belum tersedia", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Intent.ACTION_VIEW)
        val url = if (link.startsWith("http")) link else "https://$link"
        intent.data = Uri.parse(url)
        startActivity(Intent.createChooser(intent, "Buka link dengan"))
    }
}
