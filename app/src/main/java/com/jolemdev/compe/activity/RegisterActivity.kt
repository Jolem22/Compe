package com.jolemdev.compe.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.jolemdev.compe.R
import com.jolemdev.compe.databinding.ActivityRegisterBinding

import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Toast
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            EditProfileActivity.DAFTAR_JURUSAN
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spnJurusanReg.adapter = adapter

        binding.btnRegisterReg.setOnClickListener {
            val username = binding.ptxtUsernameReg.text.toString().trim()
            val password = binding.editTextTextPassword.text.toString()
            val nrp = binding.ptxtNRPReg.text.toString().trim()
            val jurusan = binding.spnJurusanReg.selectedItem.toString()
            val email = binding.ptxtEmailReg.text.toString().trim()
            val linkpp = binding.ptxtLinkPPReg.text.toString().trim()
            val jenisKelamin = when (binding.rgJenisKelaminReg.checkedRadioButtonId) {
                R.id.rdoPerempuanReg -> "Perempuan"
                else -> "Laki-laki"
            }

            if (nrp == "" || username == "" || email == "" || password == "") {
                Toast.makeText(this, "NRP, Username, Email, dan Password wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val q = Volley.newRequestQueue(this)
            val url = "http://10.0.2.2/uas_nmp/register.php"

            val stringRequest = object : StringRequest(
                Request.Method.POST, url,
                Response.Listener<String> {
                    Log.d("apiresult", it)
                    try {
                        val obj = JSONObject(it)
                        if (obj.getString("result") == "OK" || obj.getString("result") == "SUCCESS") {
                            Toast.makeText(this, "Register Berhasil!", Toast.LENGTH_SHORT).show()
                            finish()
                        } else {
                            Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Log.e("apiresult", e.message.toString())
                        Toast.makeText(this, "Respons server tidak valid", Toast.LENGTH_SHORT).show()
                    }
                },
                Response.ErrorListener { error ->
                    Log.e("apiresult", error.message.toString())
                    Toast.makeText(this, "Gagal koneksi ke server", Toast.LENGTH_SHORT).show()
                }
            ) {
                override fun getParams(): MutableMap<String, String> {
                    val params = HashMap<String, String>()
                    params["username"] = username
                    params["password"] = password
                    params["nrp"] = nrp
                    params["jurusan"] = jurusan
                    params["email"] = email
                    params["photo_profile"] = linkpp
                    params["jenis_kelamin"] = jenisKelamin
                    return params
                }
            }
            q.add(stringRequest)
        }
    }
}
