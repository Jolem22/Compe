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

data class LombaItem(
    val id: Int,
    val judul: String,
    val kategori: String,
    val deskripsi: String,
    val isBerkelompok: Int,
    val deadline: String,
    val tanggalLomba: String,
    val biaya: String,
    val kontakTelp: String,
    val linkPendaftaran: String,
    val imageUrl: String
)

class MyLombaAdapter(
    val listLomba: ArrayList<LombaItem>,
    val onRefresh: () -> Unit
) : RecyclerView.Adapter<MyLombaAdapter.LombaViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LombaViewHolder {
        val binding = CardMyeventBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return LombaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LombaViewHolder, position: Int) {
        val context = holder.itemView.context
        val item = listLomba[position]

        with(holder.binding) {
            txtTitleMyEvent.text = item.judul
            txtDescMyEvent.text = item.deskripsi
            txtContactMyEvent.text = "CP: " + item.kontakTelp

            if (item.imageUrl.isNotEmpty()) {
                Picasso.get().load(item.imageUrl).into(imgCardMyEvent)
            }

            // Tombol EDIT -> Buka EditLombaActivity + Kirim Data
            btnEditMyEvent.setOnClickListener {
                val intent = Intent(context, EditLombaActivity::class.java).apply {
                    putExtra("lomba_id", item.id)
                    putExtra("nama_lomba", item.judul)
                    putExtra("kategori", item.kategori)
                    putExtra("deskripsi", item.deskripsi)
                    putExtra("is_berkelompok", item.isBerkelompok)
                    putExtra("deadline", item.deadline)
                    putExtra("tanggal_lomba", item.tanggalLomba)
                    putExtra("biaya", item.biaya)
                    putExtra("kontak_telp", item.kontakTelp)
                    putExtra("link_pendaftaran", item.linkPendaftaran)
                    putExtra("image_url", item.imageUrl)
                }
                context.startActivity(intent)
            }

            // Tombol HAPUS -> Hapus dari Database & List
            btnHapusMyEvent.setOnClickListener {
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
    }

    private fun deleteLomba(context: Context, id: Int) {
        val q = Volley.newRequestQueue(context)
        val url = "http://10.0.2.2/uas_nmp/delete_lomba.php"

        val sr = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> { response ->
                try {
                    val obj = JSONObject(response)
                    if (obj.getString("result") == "OK" || obj.getString("result") == "SUCCESS") {
                        Toast.makeText(context, "Lomba berhasil dihapus", Toast.LENGTH_SHORT).show()
                        onRefresh() // Refresh daftar
                    } else {
                        Toast.makeText(context, obj.getString("message"), Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Log.e("apiresult", e.message.toString())
                }
            },
            Response.ErrorListener {
                Toast.makeText(context, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): Map<String, String> {
                val params = HashMap<String, String>()
                params["id"] = id.toString()
                return params
            }
        }
        q.add(sr)
    }

    override fun getItemCount(): Int = listLomba.size

    class LombaViewHolder(val binding: CardMyeventBinding) : RecyclerView.ViewHolder(binding.root)
}