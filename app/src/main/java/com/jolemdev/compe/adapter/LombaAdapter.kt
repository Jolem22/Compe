package com.jolemdev.compe.adapter

import com.jolemdev.compe.activity.DetailLombaActivity
import com.jolemdev.compe.model.Lomba

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.jolemdev.compe.databinding.CardLombaBinding
import com.squareup.picasso.Picasso

class LombaAdapter(val lombaList: ArrayList<Lomba>) : RecyclerView.Adapter<LombaAdapter.LombaViewHolder>() {

    class LombaViewHolder(val binding: CardLombaBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LombaViewHolder {
        val binding = CardLombaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return LombaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LombaViewHolder, position: Int) {
        val lomba = lombaList[position]

        holder.binding.txtTitleLomba.text = lomba.judul
        holder.binding.txtDescLomba.text = lomba.deskripsi
        holder.binding.txtContactLomba.text = "CP: " + lomba.kontak_telp

        if (lomba.image_url.isNotEmpty()) {
            Picasso.get().load(lomba.image_url).into(holder.binding.imageCardLomba)
        }

        holder.binding.btnDetailsLomba.setOnClickListener {
            val intent = Intent(it.context, DetailLombaActivity::class.java)
            intent.putExtra("EXTRA_LOMBA", lomba)
            it.context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int {
        return lombaList.size
    }
}

