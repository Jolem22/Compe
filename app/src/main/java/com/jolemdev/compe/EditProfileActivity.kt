package com.jolemdev.compe

import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.jolemdev.compe.databinding.ActivityEditProfileBinding
import com.squareup.picasso.Picasso
import org.json.JSONObject

class EditProfileActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditProfileBinding
    private var userId: Int = 1
    private val baseUrl = "http://10.0.2.2/uas_nmp"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val daftarJurusan = arrayOf(
            "Teknik Informatika",
            "Sistem Informasi",
            "Teknik Industri",
            "Teknik Elektro",
            "Manajemen",
            "Akuntansi",
            "Psikologi",
            "Hukum",
            "Farmasi"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            daftarJurusan
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spnEditJurusan.adapter = adapter

        userId = intent.getIntExtra("user_id", 1)
        binding.txtEditNrp.setText(intent.getStringExtra("nrp") ?: "")
        binding.txtEditNama.setText(intent.getStringExtra("username") ?: "")
        binding.txtEditEmail.setText(intent.getStringExtra("email") ?: "")

        val photoUrl = intent.getStringExtra("photo_profile") ?: ""
        binding.txtEditPhotoProfile.setText(photoUrl)
        if (photoUrl.isNotEmpty()) {
            val fullUrl = if (!photoUrl.startsWith("http")) "$baseUrl/$photoUrl" else photoUrl
            Picasso.get()
                .load(fullUrl)
                .into(binding.imgEditAvatar)
        }

        val jurusanSaatIni = intent.getStringExtra("jurusan") ?: ""
        val pos = daftarJurusan.indexOf(jurusanSaatIni)
        if (pos >= 0) {
            binding.spnEditJurusan.setSelection(pos)
        }

        val jk = intent.getStringExtra("jenis_kelamin") ?: ""
        if (jk == "Laki-laki") {
            binding.rbLakiLaki.isChecked = true
        } else if (jk == "Perempuan") {
            binding.rbPerempuan.isChecked = true
        }

        binding.btnSimpan.setOnClickListener {
            updateProfil()
        }

        binding.btnBatal.setOnClickListener {
            finish()
        }
    }

    private fun updateProfil() {
        val nrp = binding.txtEditNrp.text.toString().trim()
        val username = binding.txtEditNama.text.toString().trim()
        val email = binding.txtEditEmail.text.toString().trim()
        val jurusan = binding.spnEditJurusan.selectedItem.toString()
        val photoProfile = binding.txtEditPhotoProfile.text.toString().trim()
        val password = binding.txtEditPassword.text.toString().trim()

        val jenisKelamin = when (binding.rgEditJenisKelamin.checkedRadioButtonId) {
            R.id.rbLakiLaki -> "Laki-laki"
            R.id.rbPerempuan -> "Perempuan"
            else -> ""
        }

        if(nrp.isEmpty() || username.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "NRP, Username, dan Email tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return
        }

        if(jenisKelamin.isEmpty()) {
            Toast.makeText(this, "Pilih jenis kelamin terlebih dahulu", Toast.LENGTH_SHORT).show()
            return
        }

        val url = "$baseUrl/update_profil.php"
        val queue = Volley.newRequestQueue(this)

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                Log.d("apiresult", response)
                val jsonObj = JSONObject(response)
                Toast.makeText(this, jsonObj.getString("message"), Toast.LENGTH_SHORT).show()
                if (jsonObj.getString("result") == "OK") {
                    finish()
                }
            },
            { error ->
                Log.e("apiresult", error.message.toString())
                Toast.makeText(this, "Gagal menyimpan: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["id"] = userId.toString()
                params["nrp"] = nrp
                params["username"] = username
                params["jurusan"] = jurusan
                params["jenis_kelamin"] = jenisKelamin
                params["email"] = email
                params["photo_profile"] = photoProfile
                params["password"] = password
                return params
            }
        }

        queue.add(stringRequest)
    }
}
