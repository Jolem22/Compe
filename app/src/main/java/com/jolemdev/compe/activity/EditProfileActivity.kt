package com.jolemdev.compe.activity

import com.jolemdev.compe.R

import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.jolemdev.compe.databinding.ActivityEditProfileBinding
import com.squareup.picasso.Picasso
import org.json.JSONObject

class EditProfileActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditProfileBinding

    companion object {
        const val EXTRA_USER_ID = "user_id"
        const val EXTRA_NRP = "nrp"
        const val EXTRA_USERNAME = "username"
        const val EXTRA_EMAIL = "email"
        const val EXTRA_JURUSAN = "jurusan"
        const val EXTRA_JENIS_KELAMIN = "jenis_kelamin"
        const val EXTRA_PHOTO = "photo_profile"

        val DAFTAR_JURUSAN = arrayOf(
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
    }
    private var userId: Int = 1
    private val baseUrl = "http://10.0.2.2/uas_nmp"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            DAFTAR_JURUSAN
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spnEditJurusan.adapter = adapter

        userId = intent.getIntExtra(EXTRA_USER_ID, 1)
        binding.txtEditNrp.setText(intent.getStringExtra(EXTRA_NRP) ?: "")
        binding.txtEditNama.setText(intent.getStringExtra(EXTRA_USERNAME) ?: "")
        binding.txtEditEmail.setText(intent.getStringExtra(EXTRA_EMAIL) ?: "")

        val photoUrl = intent.getStringExtra(EXTRA_PHOTO) ?: ""
        binding.txtEditPhotoProfile.setText(photoUrl)

        if (photoUrl.isNotEmpty()) {
            Picasso.get()
                .load(photoUrl)
                .into(binding.imgEditAvatar)
        }

        val jurusanSaatIni = intent.getStringExtra(EXTRA_JURUSAN) ?: ""
        val pos = DAFTAR_JURUSAN.indexOf(jurusanSaatIni)
        if (pos >= 0) {
            binding.spnEditJurusan.setSelection(pos)
        }

        val jk = intent.getStringExtra(EXTRA_JENIS_KELAMIN) ?: ""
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
        val password = binding.txtEditPassword.text.toString()

        val jenisKelamin = when (binding.rgEditJenisKelamin.checkedRadioButtonId) {
            R.id.rbLakiLaki -> "Laki-laki"
            R.id.rbPerempuan -> "Perempuan"
            else -> ""
        }

        if(nrp == "" || username == "" || email == "") {
            Toast.makeText(this, "NRP, Username, dan Email tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return
        }

        if(jenisKelamin == "") {
            Toast.makeText(this, "Pilih jenis kelamin terlebih dahulu", Toast.LENGTH_SHORT).show()
            return
        }

        val url = "$baseUrl/update_profil.php"
        val queue = Volley.newRequestQueue(this)

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> { response ->
                Log.d("apiresult", response)
                try {
                    val jsonObj = JSONObject(response)
                    Toast.makeText(this, jsonObj.getString("message"), Toast.LENGTH_SHORT).show()
                    if (jsonObj.getString("result") == "OK") {
                        finish()
                    }
                } catch (e: Exception) {
                    Log.e("apiresult", e.message.toString())
                    Toast.makeText(this, "Respons server tidak valid", Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener { error ->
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
