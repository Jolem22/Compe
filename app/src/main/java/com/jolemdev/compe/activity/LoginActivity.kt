package com.jolemdev.compe.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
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

    companion object {
        const val USER_ID = "USER_ID"
        const val USERNAME = "USERNAME"
        const val NRP = "NRP"
        const val PHOTO = "PHOTO"
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnRegister.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }

        binding.btnLogin.setOnClickListener {
            val username = binding.ptxtUsername.text.toString().trim()
            val password = binding.ptxtPassword.text.toString()

            val q = Volley.newRequestQueue(this)
            val url = "http://10.0.2.2/uas_nmp/login.php"

            val stringRequest = object : StringRequest(
                Request.Method.POST, url,
                Response.Listener<String> {
                    Log.d("apiresult", it)
                    try {
                        val obj = JSONObject(it)
                        if (obj.getString("result") == "OK" || obj.getString("result") == "SUCCESS") {
                            val user = obj.getJSONObject("data")

                            val userId = user.getInt("id")
                            val username = user.getString("username")
                            val nrp = user.getString("nrp")
                            val photoUrl = user.getString("photo_profile")

                            Toast.makeText(this, "Login Berhasil!", Toast.LENGTH_SHORT).show()

                            val intent = Intent(this, MainActivity::class.java)
                            intent.putExtra(USER_ID, userId)
                            intent.putExtra(USERNAME, username)
                            intent.putExtra(NRP, nrp)
                            intent.putExtra(PHOTO, photoUrl)
                            startActivity(intent)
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
                    return params
                }
            }
            q.add(stringRequest)
        }
    }
}
