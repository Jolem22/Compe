package com.jolemdev.compe

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.jolemdev.compe.databinding.ActivityRegisterBinding

import android.util.Log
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

        // Gunakan AI Gemini 3.6 Flash
        // Logika agar Radio Button Laki-laki dan Perempuan saling melepas centang
        binding.rdoLakiReg.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) binding.rdoPerempuanReg.isChecked = false
        }
        binding.rdoPerempuanReg.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) binding.rdoLakiReg.isChecked = false
        }

        binding.btnRegisterReg.setOnClickListener {
            val username = binding.ptxtUsernameReg.text.toString()
            val password = binding.editTextTextPassword.text.toString()
            val nrp = binding.ptxtNRPReg.text.toString()
            val jurusan = binding.ptxtJurusanReg.text.toString()
            val email = binding.ptxtEmailReg.text.toString()
            val jenisKelamin = if (binding.rdoLakiReg.isChecked) "Laki-laki" else "Perempuan"

            val q = Volley.newRequestQueue(this)
            val url = "http://10.0.2.2/uas_nmp/register.php"

            val stringRequest = object : StringRequest(
                Request.Method.POST, url,
                Response.Listener<String> { response ->
                    Log.d("apiresult", response)
                    val obj = JSONObject(response)
                    if (obj.getString("result") == "OK" || obj.getString("result") == "SUCCESS") {
                        Toast.makeText(this, "Register Berhasil!", Toast.LENGTH_SHORT).show()
                        finish() // Kembali ke halaman Login
                    } else {
                        Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show()
                    }
                },
                Response.ErrorListener { error ->
                    Log.e("apiresult", error.message.toString())
                    Toast.makeText(this, "Gagal koneksi ke server", Toast.LENGTH_SHORT).show()
                }
            ) {
                override fun getParams(): Map<String, String> {
                    val params = HashMap<String, String>()
                    params["username"] = username
                    params["password"] = password
                    params["nrp"] = nrp
                    params["jurusan"] = jurusan
                    params["email"] = email
                    params["jenis_kelamin"] = jenisKelamin
                    return params
                }
            }
            q.add(stringRequest)
        }
    }
}