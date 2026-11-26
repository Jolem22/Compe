package com.jolemdev.compe

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.jolemdev.compe.databinding.ActivityLoginBinding

import android.content.Intent
import android.util.Log
import android.widget.Toast
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Gunakan AI Gemini 3.6 Flash
        // Tombol untuk membuka RegisterActivity
        binding.btnRegister.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }

        binding.btnLogin.setOnClickListener {
            val username = binding.ptxtUsername.text.toString()
            val password = binding.ptxtPassword.text.toString()

            val q = Volley.newRequestQueue(this)
            val url = "http://10.0.2.2/uas_nmp/login.php"

            val stringRequest = object : StringRequest(
                Request.Method.POST, url,
                Response.Listener<String> { response ->
                    Log.d("apiresult", response)
                    val obj = JSONObject(response)
                    if (obj.getString("result") == "OK" || obj.getString("result") == "SUCCESS") {
                        val user = obj.getJSONObject("data") // <-- Tambahkan baris ini

                        val sharedPref = getSharedPreferences("USER_SESSION", MODE_PRIVATE)
                        with(sharedPref.edit()) {
                            putInt("USER_ID", user.getInt("id"))
                            putString("USERNAME", user.getString("username"))
                            putString("NRP", user.getString("nrp"))
                            putString("PHOTO", user.optString("photo_profile", ""))
                            apply()
                        }

                        Toast.makeText(this, "Login Berhasil!", Toast.LENGTH_SHORT).show()

                        // Pindah ke MainActivity utama
                        val intent = Intent(this, MainActivity::class.java)
                        startActivity(intent)
                        finish()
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
                    return params
                }
            }
            q.add(stringRequest)
        }
    }
}