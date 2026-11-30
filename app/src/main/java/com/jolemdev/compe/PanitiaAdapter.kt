package com.jolemdev.compe

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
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

        holder.binding.btnDetailsPanitia.setOnClickListener {
            val intent = Intent(it.context, DetailPanitiaActivity::class.java)
            intent.putExtra(DetailPanitiaActivity.EXTRA_PANITIA, panitiaList[position])
            it.context.startActivity(intent)
        }
    }

    override fun getItemCount() = panitiaList.size

    class PanitiaViewHolder(val binding: CardPanitiaBinding) : RecyclerView.ViewHolder(binding.root)
}
