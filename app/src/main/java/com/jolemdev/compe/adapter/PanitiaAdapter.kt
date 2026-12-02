package com.jolemdev.compe.adapter

import com.jolemdev.compe.activity.DetailPanitiaActivity
import com.jolemdev.compe.model.Panitia

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.jolemdev.compe.databinding.CardPanitiaBinding
import com.squareup.picasso.Picasso

class PanitiaAdapter(val panitiaList: ArrayList<Panitia>) : RecyclerView.Adapter<PanitiaAdapter.PanitiaViewHolder>() {

    class PanitiaViewHolder(val binding: CardPanitiaBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PanitiaViewHolder {
        val binding = CardPanitiaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PanitiaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PanitiaViewHolder, position: Int) {
        val panitia = panitiaList[position]

        holder.binding.txtTitlePanitia.text = panitia.nama_acara
        holder.binding.txtDescPanitia.text = panitia.deskripsi
        holder.binding.txtContactPanitia.text = "CP: " + panitia.kontak_telp

        if (panitia.image_url.isNotEmpty()) {
            Picasso.get().load(panitia.image_url).into(holder.binding.imageCardPanitia)
        }

        holder.binding.btnDetailsPanitia.setOnClickListener {
            val intent = Intent(it.context, DetailPanitiaActivity::class.java)
            intent.putExtra("EXTRA_PANITIA", panitia)
            it.context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int {
        return panitiaList.size
    }
}

