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
import com.jolemdev.compe.databinding.CardMypanitiaBinding
import com.squareup.picasso.Picasso
import org.json.JSONObject

data class PanitiaItem(
    val id: Int,
    val namaAcara: String,
    val deskripsi: String,
    val deadline: String,
    val tanggalAcara: String,
    val lokasi: String,
    val kontakTelp: String,
    val linkPendaftaran: String,
    val imageUrl: String
)

class MyPanitiaAdapter(
    val listPanitia: ArrayList<PanitiaItem>,
    val onRefresh: () -> Unit
) : RecyclerView.Adapter<MyPanitiaAdapter.PanitiaViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PanitiaViewHolder {
        val binding = CardMypanitiaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PanitiaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PanitiaViewHolder, position: Int) {
        val context = holder.itemView.context
        val item = listPanitia[position]

        with(holder.binding) {
            txtTitleMyEvent.text = item.namaAcara
            txtDescMyEvent.text = item.deskripsi
            txtContactMyEvent.text = "CP: " + item.kontakTelp

            if (item.imageUrl.isNotEmpty()) {
                Picasso.get().load(item.imageUrl).into(imgCardMyEvent)
            }

            // Tombol EDIT -> Buka EditPanitiaActivity + Kirim Data
            btnEditMyEvent.setOnClickListener {
                val intent = Intent(context, EditPanitiaActivity::class.java).apply {
                    putExtra("panitia_id", item.id)
                    putExtra("nama_acara", item.namaAcara)
                    putExtra("deskripsi", item.deskripsi)
                    putExtra("deadline", item.deadline)
                    putExtra("tanggal_acara", item.tanggalAcara)
                    putExtra("lokasi", item.lokasi)
                    putExtra("kontak_telp", item.kontakTelp)
                    putExtra("link_pendaftaran", item.linkPendaftaran)
                    putExtra("image_url", item.imageUrl)
                }
                context.startActivity(intent)
            }

            // Tombol HAPUS -> Hapus dari Database & List
            btnHapusMyEvent.setOnClickListener {
                AlertDialog.Builder(context)
                    .setTitle("Hapus Kepanitiaan")
                    .setMessage("Apakah Anda yakin ingin menghapus '${item.namaAcara}'?")
                    .setPositiveButton("Ya") { _, _ ->
                        deletePanitia(context, item.id)
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        }
    }

    private fun deletePanitia(context: Context, id: Int) {
        val q = Volley.newRequestQueue(context)
        val url = "http://10.0.2.2/uas_nmp/delete_panitia.php"

        val sr = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> { response ->
                try {
                    val obj = JSONObject(response)
                    if (obj.getString("result") == "OK" || obj.getString("result") == "SUCCESS") {
                        Toast.makeText(context, "Kepanitiaan berhasil dihapus", Toast.LENGTH_SHORT).show()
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

    override fun getItemCount(): Int = listPanitia.size

    class PanitiaViewHolder(val binding: CardMypanitiaBinding) : RecyclerView.ViewHolder(binding.root)
}