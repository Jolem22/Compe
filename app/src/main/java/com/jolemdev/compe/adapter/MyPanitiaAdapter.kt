package com.jolemdev.compe.adapter

import com.jolemdev.compe.activity.EditPanitiaActivity
import com.jolemdev.compe.model.Panitia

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
    val listPanitia: ArrayList<Panitia>,
    val onRefresh: () -> Unit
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
        }

        holder.binding.btnEditMyEventPanitia.setOnClickListener {
            val panitia = listPanitia[position]
            val intent = Intent(it.context, EditPanitiaActivity::class.java)
            intent.putExtra("id", panitia.id)
            intent.putExtra("nama_acara", panitia.nama_acara)
            intent.putExtra("deskripsi", panitia.deskripsi)
            intent.putExtra("deadline", panitia.deadline)
            intent.putExtra("tanggal_acara", panitia.tanggal_acara)
            intent.putExtra("lokasi", panitia.lokasi)
            intent.putExtra("kontak_telp", panitia.kontak_telp)
            intent.putExtra("link_pendaftaran", panitia.link_pendaftaran)
            intent.putExtra("image_url", panitia.image_url)
            it.context.startActivity(intent)
        }

        holder.binding.btnHapusMyEventPanitia.setOnClickListener {
            val dialog = AlertDialog.Builder(it.context)
            dialog.setTitle("Hapus Kepanitiaan")
            dialog.setMessage("Apakah Anda yakin ingin menghapus '${listPanitia[position].nama_acara}'?")
            dialog.setPositiveButton("Ya") { _, _ ->
                deletePanitia(it.context, listPanitia[position].id)
            }
            dialog.setNegativeButton("Batal", null)
            dialog.show()
        }
    }

    private fun deletePanitia(context: Context, id: Int) {
        val q = Volley.newRequestQueue(context)
        val url = "http://10.0.2.2/uas_nmp/delete_panitia.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> {
                Log.d("apiresult", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "OK" || obj.getString("result") == "SUCCESS") {
                    Toast.makeText(context, "Kepanitiaan berhasil dihapus", Toast.LENGTH_SHORT).show()
                    onRefresh()
                } else {
                    Toast.makeText(context, obj.getString("message"), Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener {
                Toast.makeText(context, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["id"] = id.toString()
                return params
            }
        }
        q.add(stringRequest)
    }

    override fun getItemCount() = listPanitia.size
}

