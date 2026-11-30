package com.jolemdev.compe

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.jolemdev.compe.databinding.CardLombaBinding
import com.squareup.picasso.Picasso

class LombaAdapter(val lombaList: ArrayList<Lomba>) : RecyclerView.Adapter<LombaAdapter.LombaViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): LombaViewHolder {
        val binding = CardLombaBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return LombaViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: LombaViewHolder,
        position: Int
    ) {
        holder.binding.txtTitleLomba.text = lombaList[position].judul
        holder.binding.txtDescLomba.text = lombaList[position].deskripsi
        holder.binding.txtContactLomba.text = "CP: " + lombaList[position].kontak_telp

        if (lombaList[position].image_url.isNotEmpty()) {
            val url = lombaList[position].image_url
            Picasso.get().load(url).into(holder.binding.imageCardLomba)
        }

        holder.binding.btnJoinLomba.setOnClickListener {
            val link = lombaList[position].link_pendaftaran
            if (link.isNotEmpty()) {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(link))
                it.context.startActivity(intent)
            } else {
                Toast.makeText(it.context, "Link pendaftaran belum tersedia", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun getItemCount() = lombaList.size

    class LombaViewHolder(val binding: CardLombaBinding) : RecyclerView.ViewHolder(binding.root)
}