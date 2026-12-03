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
import com.jolemdev.compe.activity.DetailPanitiaActivity
import com.jolemdev.compe.databinding.CardPanitiaBinding
import com.jolemdev.compe.model.Panitia
import com.squareup.picasso.Picasso
import org.json.JSONObject
import com.jolemdev.compe.R
import com.jolemdev.compe.fragment.BookmarkFragment

class PanitiaAdapter(val panitiaList: ArrayList<Panitia>, val userId: Int = 1, val fragment: BookmarkFragment? = null)
    : RecyclerView.Adapter<PanitiaAdapter.PanitiaViewHolder>() {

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
        } else {
            holder.binding.imageCardPanitia.setImageResource(R.drawable.ilpc)
        }

        holder.binding.btnMarkPanitia.setOnClickListener {
            toggleBookmark(it.context, panitia.id)
        }

        holder.binding.btnDetailsPanitia.setOnClickListener {
            val intent = Intent(it.context, DetailPanitiaActivity::class.java)
            intent.putExtra(DetailPanitiaActivity.EXTRA_PANITIA, panitia)
            it.context.startActivity(intent)
        }
    }

    private fun toggleBookmark(context: Context, panitiaId: Int) {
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
                        fragment?.loadBookmarkPanitia()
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
                params["tipe"] = "panitia"
                params["item_id"] = panitiaId.toString()
                return params
            }
        }
        q.add(stringRequest)
    }

    override fun getItemCount(): Int {
        return panitiaList.size
    }


}
