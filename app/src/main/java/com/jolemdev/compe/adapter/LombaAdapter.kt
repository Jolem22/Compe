package com.jolemdev.compe.adapter

import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.jolemdev.compe.activity.DetailLombaActivity
import com.jolemdev.compe.databinding.CardLombaBinding
import com.jolemdev.compe.model.Lomba
import com.squareup.picasso.Picasso
import org.json.JSONObject
import com.jolemdev.compe.R
import com.jolemdev.compe.fragment.BookmarkFragment

class LombaAdapter(val lombaList: ArrayList<Lomba>, val userId: Int = 1, val fragment: BookmarkFragment? = null)
    : RecyclerView.Adapter<LombaAdapter.LombaViewHolder>() {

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
        } else {
            holder.binding.imageCardLomba.setImageResource(R.drawable.ilpc)
        }

        holder.binding.btnMarkLomba.setOnClickListener {
            toggleBookmark(it.context, lomba.id)
        }

        holder.binding.btnDetailsLomba.setOnClickListener {
            val intent = Intent(it.context, DetailLombaActivity::class.java)
            intent.putExtra(DetailLombaActivity.EXTRA_LOMBA, lomba)
            it.context.startActivity(intent)
        }
    }

    private fun toggleBookmark(context: Context, lombaId: Int) {
        val q = Volley.newRequestQueue(context)
        val url = "http://10.0.2.2/uas_nmp/bookmark.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> {
                Log.d("apiresult", it)
                try {
                    val obj = JSONObject(it)
                    Toast.makeText(context, obj.getString("message"), Toast.LENGTH_SHORT).show()
                    if (obj.getString("result") == "OK") {
                        fragment?.loadBookmarkLomba()
                    }
                } catch (e: Exception) {
                    Log.e("apiresult", e.message.toString())
                    Toast.makeText(context, "Respons server tidak valid", Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener {
                Log.e("apiresult", it.message.toString())
                Toast.makeText(context, "Gagal memproses bookmark", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["user_id"] = userId.toString()
                params["tipe"] = "lomba"
                params["item_id"] = lombaId.toString()
                return params
            }
        }
        q.add(stringRequest)
    }

    override fun getItemCount(): Int {
        return lombaList.size
    }


}
