package com.jolemdev.compe

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.jolemdev.compe.databinding.ChancesCardBinding
import com.squareup.picasso.Picasso

class HomeEventAdapter(
    val events: ArrayList<EventItem>
) : RecyclerView.Adapter<HomeEventAdapter.HomeEventViewHolder>() {

    class HomeEventViewHolder(val binding: ChancesCardBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomeEventViewHolder {
        val binding = ChancesCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return HomeEventViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HomeEventViewHolder, position: Int) {
        val item = events[position]
        with(holder.binding) {
            txtTitle.text = item.title
            txtDesc.text = item.description
            txtContact.text = "CP: ${item.contact}"

            if (item.imageUrl.isNotEmpty()) {
                Picasso.get()
                    .load(item.imageUrl)
                    .into(imageCard)
            } else {
                imageCard.setImageResource(R.drawable.ilpc)
            }
        }
    }

    override fun getItemCount(): Int {
        return events.size
    }
}
