package com.jolemdev.compe

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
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

        holder.binding.btnDetailsLomba.setOnClickListener {
            val intent = Intent(it.context, DetailLombaActivity::class.java)
            intent.putExtra(DetailLombaActivity.EXTRA_LOMBA, lombaList[position])
            it.context.startActivity(intent)
        }
    }

    override fun getItemCount() = lombaList.size

    class LombaViewHolder(val binding: CardLombaBinding) : RecyclerView.ViewHolder(binding.root)
}
