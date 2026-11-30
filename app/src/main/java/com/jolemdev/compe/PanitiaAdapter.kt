package com.jolemdev.compe

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.jolemdev.compe.databinding.CardPanitiaBinding
import com.squareup.picasso.Picasso

class PanitiaAdapter(val panitiaList: ArrayList<Panitia>) : RecyclerView.Adapter<PanitiaAdapter.PanitiaViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): PanitiaViewHolder {
        val binding = CardPanitiaBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PanitiaViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: PanitiaViewHolder,
        position: Int
    ) {
        holder.binding.txtTitlePanitia.text = panitiaList[position].nama_acara
        holder.binding.txtDescPanitia.text = panitiaList[position].deskripsi
        holder.binding.txtContactPanitia.text = "CP: " + panitiaList[position].kontak_telp

        if (panitiaList[position].image_url.isNotEmpty()) {
            val url = panitiaList[position].image_url
            Picasso.get().load(url).into(holder.binding.imageCardPanitia)
        }

        holder.binding.btnJoinPanitia.setOnClickListener {
            val link = panitiaList[position].link_pendaftaran
            if (link.isNotEmpty()) {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(link))
                it.context.startActivity(intent)
            } else {
                Toast.makeText(it.context, "Link pendaftaran belum tersedia", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun getItemCount() = panitiaList.size

    class PanitiaViewHolder(val binding: CardPanitiaBinding) : RecyclerView.ViewHolder(binding.root)
}