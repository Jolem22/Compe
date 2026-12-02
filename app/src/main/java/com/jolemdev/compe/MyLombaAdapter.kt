package com.jolemdev.compe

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
    val listLomba: ArrayList<Lomba>,
    val onRefresh: () -> Unit
) : RecyclerView.Adapter<MyLombaAdapter.LombaViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LombaViewHolder {
        val binding = CardMyeventBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return LombaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LombaViewHolder, position: Int) {
        val context = holder.itemView.context
        val item = listLomba[position]

        holder.binding.txtTitleMyEvent.text = item.judul
        holder.binding.txtDescMyEvent.text = item.deskripsi
        holder.binding.txtContactMyEvent.text = "CP: " + item.kontak_telp

        if (item.image_url.isNotEmpty()) {
            Picasso.get().load(item.image_url).into(holder.binding.imgCardMyEvent)
        }

        holder.binding.btnEditMyEvent.setOnClickListener {
            val intent = Intent(context, EditLombaActivity::class.java)
            intent.putExtra(EditLombaActivity.EXTRA_LOMBA, item)
            context.startActivity(intent)
        }

        holder.binding.btnHapusMyEvent.setOnClickListener {
            AlertDialog.Builder(context)
                .setTitle("Hapus Lomba")
                .setMessage("Apakah Anda yakin ingin menghapus lomba '${item.judul}'?")
                .setPositiveButton("Ya") { _, _ ->
                    deleteLomba(context, item.id)
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    private fun deleteLomba(context: Context, id: Int) {
        val q = Volley.newRequestQueue(context)
        val url = "http://10.0.2.2/uas_nmp/delete_lomba.php"

        val sr = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> {
                Log.d("apiresult", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "OK" || obj.getString("result") == "SUCCESS") {
                    Toast.makeText(context, "Lomba berhasil dihapus", Toast.LENGTH_SHORT).show()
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
        q.add(sr)
    }

    override fun getItemCount() = listLomba.size

    class LombaViewHolder(val binding: CardMyeventBinding) : RecyclerView.ViewHolder(binding.root)
}
