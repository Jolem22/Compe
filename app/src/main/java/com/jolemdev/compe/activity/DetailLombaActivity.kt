package com.jolemdev.compe.activity

import com.jolemdev.compe.model.Lomba

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.jolemdev.compe.databinding.ActivityDetailLombaBinding
import com.squareup.picasso.Picasso

class DetailLombaActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailLombaBinding

    companion object {
        const val EXTRA_LOMBA = "EXTRA_LOMBA"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailLombaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val lomba = intent.getSerializableExtra(EXTRA_LOMBA) as Lomba

        if (lomba.image_url.isNotEmpty() && lomba.image_url != "null") {
            Picasso.get().load(lomba.image_url).into(binding.imgDetailLomba)
        }

        binding.txtDetailJudul.text = tampil(lomba.judul)
        binding.txtDetailTingkat.text = tampil(lomba.tingkat)
        binding.txtDetailKategoriPeserta.text = if (lomba.is_berkelompok == 1) "Berkelompok" else "Individu"
        binding.txtDetailDeadline.text = tampil(lomba.deadline)
        binding.txtDetailDeskripsi.text = tampil(lomba.deskripsi)
        binding.txtDetailKontakTelp.text = tampil(lomba.kontak_telp)
        binding.txtDetailKontakEmail.text = tampil(lomba.kontak_email)
        binding.txtDetailLinkSumber.text = tampil(lomba.link_sumber)
        binding.txtDetailLinkPendaftaran.text = tampil(lomba.link_pendaftaran)

        binding.btnSumberLomba.setOnClickListener {
            bukaLink(lomba.link_sumber)
        }

        binding.btnDaftarLomba.setOnClickListener {
            bukaLink(lomba.link_pendaftaran)
        }

        binding.btnKembaliLomba.setOnClickListener {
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
