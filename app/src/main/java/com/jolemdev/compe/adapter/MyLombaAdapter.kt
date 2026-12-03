package com.jolemdev.compe.adapter

import com.jolemdev.compe.activity.EditLombaActivity
import com.jolemdev.compe.model.Lomba

import com.jolemdev.compe.R
import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.jolemdev.compe.databinding.CardMyeventBinding
import com.squareup.picasso.Picasso
import org.json.JSONObject

class MyLombaAdapter(
    val listLomba: ArrayList<Lomba>
) : RecyclerView.Adapter<MyLombaAdapter.LombaViewHolder>() {

    class LombaViewHolder(val binding: CardMyeventBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LombaViewHolder {
        val binding = CardMyeventBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return LombaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LombaViewHolder, position: Int) {
        holder.binding.txtTitleMyEventLomba.text = listLomba[position].judul
        holder.binding.txtDescMyEventLomba.text = listLomba[position].deskripsi
        holder.binding.txtContactMyEventLomba.text = "CP: " + listLomba[position].kontak_telp

        if (listLomba[position].image_url.isNotEmpty()) {
            val url = listLomba[position].image_url
            Picasso.get().load(url).into(holder.binding.imgCardMyEventLomba)
        } else {
            holder.binding.imgCardMyEventLomba.setImageResource(R.drawable.ilpc)
        }

        holder.binding.btnEditMyEventLomba.setOnClickListener {
            val intent = Intent(it.context, EditLombaActivity::class.java)
            intent.putExtra(EditLombaActivity.EXTRA_LOMBA, listLomba[position])
            it.context.startActivity(intent)
        }

        holder.binding.btnHapusMyEventLomba.setOnClickListener {
            val dialog = AlertDialog.Builder(it.context)
            dialog.setTitle("Hapus Lomba")
            dialog.setMessage("Apakah Anda yakin ingin menghapus '${listLomba[position].judul}'?")
            dialog.setPositiveButton("Ya") { _, _ ->
                deleteLomba(it.context, listLomba[position], position)
            }
            dialog.setNegativeButton("Batal", null)
            dialog.show()
        }
    }

    private fun deleteLomba(context: Context, lomba: Lomba, position: Int) {
        val q = Volley.newRequestQueue(context)
        val url = "http://10.0.2.2/uas_nmp/delete_lomba.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> {
                Log.d("apiresult", it)
                try {
                    val obj = JSONObject(it)
                    if (obj.getString("result") == "OK" || obj.getString("result") == "SUCCESS") {
                        Toast.makeText(context, "Lomba berhasil dihapus", Toast.LENGTH_SHORT).show()
                        listLomba.removeAt(position)
                        notifyDataSetChanged()
                    } else {
                        Toast.makeText(context, obj.getString("message"), Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Log.e("apiresult", e.message.toString())
                    Toast.makeText(context, "Respons server tidak valid", Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener {
                Toast.makeText(context, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["id"] = lomba.id.toString()
                return params
            }
        }
        q.add(stringRequest)
    }

    override fun getItemCount() = listLomba.size
}
