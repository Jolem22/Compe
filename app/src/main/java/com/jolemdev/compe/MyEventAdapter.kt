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

// Model Data Class untuk Event
data class EventItem(
    var id: Int = 0,
    var title: String = "",
    var description: String = "",
    var contact: String = "",
    var imageUrl: String = ""
)

class MyEventAdapter(
    val events: ArrayList<EventItem>,
    val tipeTab: String // "LOMBA" atau "PANITIA"
) : RecyclerView.Adapter<MyEventAdapter.MyEventViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyEventViewHolder {
        val binding = CardMyeventBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyEventViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyEventViewHolder, position: Int) {
        val context = holder.itemView.context
        val item = events[position]

        with(holder.binding) {
            // Tampilkan Data ke Layout card_myevent.xml
            txtTitleMyEvent.text = item.title
            txtDescMyEvent.text = item.description
            txtContactMyEvent.text = "CP: ${item.contact}"

            // Tampilkan gambar dengan Picasso jika ada URL-nya
            if (item.imageUrl.isNotEmpty()) {
                Picasso.get()
                    .load(item.imageUrl)
                    .into(imgCardMyEvent)
            } else {
                imgCardMyEvent.setImageResource(R.drawable.ilpc)
            }

            // 1. Aksi Tombol EDIT
            btnEditMyEvent.setOnClickListener {
                if (tipeTab == "LOMBA") {
                    val intent = Intent(context, EditLombaActivity::class.java)
                    intent.putExtra("lomba_id", item.id)
                    intent.putExtra("nama_lomba", item.title)
                    intent.putExtra("deskripsi", item.description)
                    intent.putExtra("kontak_telp", item.contact)
                    intent.putExtra("image_url", item.imageUrl)
                    context.startActivity(intent)
                } else {
                    val intent = Intent(context, EditPanitiaActivity::class.java)
                    intent.putExtra("panitia_id", item.id)
                    intent.putExtra("nama_acara", item.title)
                    intent.putExtra("deskripsi", item.description)
                    intent.putExtra("kontak_telp", item.contact)
                    intent.putExtra("image_url", item.imageUrl)
                    context.startActivity(intent)
                }
            }

            // 2. Aksi Tombol HAPUS
            btnHapusMyEvent.setOnClickListener {
                AlertDialog.Builder(context)
                    .setTitle("Hapus Event")
                    .setMessage("Apakah Anda yakin ingin menghapus '${item.title}'?")
                    .setPositiveButton("Ya") { _, _ ->
                        deleteEventServer(context, position, item.id)
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        }
    }

    private fun deleteEventServer(context: Context, position: Int, eventId: Int) {
        val q = Volley.newRequestQueue(context)
        val url = if (tipeTab == "LOMBA") {
            "http://10.0.2.2/uas_nmp/delete_lomba.php"
        } else {
            "http://10.0.2.2/uas_nmp/delete_panitia.php"
        }

        val sr = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> { response ->
                Log.d("apiresult", response)
                try {
                    val obj = JSONObject(response)
                    if (obj.getString("result") == "SUCCESS" || obj.getString("result") == "OK") {
                        Toast.makeText(context, "Event berhasil dihapus!", Toast.LENGTH_SHORT).show()
                        events.removeAt(position)
                        notifyItemRemoved(position)
                        notifyItemRangeChanged(position, events.size)
                    } else {
                        Toast.makeText(context, obj.getString("message"), Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Log.e("apiresult", e.message.toString())
                }
            },
            Response.ErrorListener { error ->
                Log.e("apiresult", error.message.toString())
                Toast.makeText(context, "Gagal koneksi ke server", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): Map<String, String> {
                val params = HashMap<String, String>()
                params["id"] = eventId.toString()
                return params
            }
        }
        q.add(sr)
    }

    override fun getItemCount(): Int = events.size

    class MyEventViewHolder(val binding: CardMyeventBinding) : RecyclerView.ViewHolder(binding.root)
}
