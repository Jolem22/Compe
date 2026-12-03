package com.jolemdev.compe.adapter

import com.jolemdev.compe.activity.EditPanitiaActivity
import com.jolemdev.compe.model.Panitia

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
import com.jolemdev.compe.databinding.CardMypanitiaBinding
import com.squareup.picasso.Picasso
import org.json.JSONObject

class MyPanitiaAdapter(
    val listPanitia: ArrayList<Panitia>
) : RecyclerView.Adapter<MyPanitiaAdapter.PanitiaViewHolder>() {

    class PanitiaViewHolder(val binding: CardMypanitiaBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PanitiaViewHolder {
        val binding = CardMypanitiaBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PanitiaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PanitiaViewHolder, position: Int) {
        holder.binding.txtTitleMyEventPanitia.text = listPanitia[position].nama_acara
        holder.binding.txtDescMyEventPanitia.text = listPanitia[position].deskripsi
        holder.binding.txtContactMyEventPanitia.text = "CP: " + listPanitia[position].kontak_telp

        if (listPanitia[position].image_url.isNotEmpty()) {
            val url = listPanitia[position].image_url
            Picasso.get().load(url).into(holder.binding.imgCardMyEventPanitia)
        } else {
            holder.binding.imgCardMyEventPanitia.setImageResource(R.drawable.ilpc)
        }

        holder.binding.btnEditMyEventPanitia.setOnClickListener {
            val intent = Intent(it.context, EditPanitiaActivity::class.java)
            intent.putExtra(EditPanitiaActivity.EXTRA_PANITIA, listPanitia[position])
            it.context.startActivity(intent)
        }

        holder.binding.btnHapusMyEventPanitia.setOnClickListener {
            val dialog = AlertDialog.Builder(it.context)
            dialog.setTitle("Hapus Kepanitiaan")
            dialog.setMessage("Apakah Anda yakin ingin menghapus '${listPanitia[position].nama_acara}'?")
            dialog.setPositiveButton("Ya") { _, _ ->
                deletePanitia(it.context, listPanitia[position], position)
            }
            dialog.setNegativeButton("Batal", null)
            dialog.show()
        }
    }

    private fun deletePanitia(context: Context, panitia: Panitia, position: Int) {
        val q = Volley.newRequestQueue(context)
        val url = "http://10.0.2.2/uas_nmp/delete_panitia.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> {
                Log.d("apiresult", it)
                try {
                    val obj = JSONObject(it)
                    if (obj.getString("result") == "OK" || obj.getString("result") == "SUCCESS") {
                        Toast.makeText(context, "Kepanitiaan berhasil dihapus", Toast.LENGTH_SHORT).show()
                        listPanitia.removeAt(position)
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
                params["id"] = panitia.id.toString()
                return params
            }
        }
        q.add(stringRequest)
    }

    override fun getItemCount() = listPanitia.size
}
