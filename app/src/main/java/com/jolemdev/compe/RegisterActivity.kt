package com.jolemdev.compe

import android.net.Uri
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.jolemdev.compe.databinding.ActivityRegisterBinding

import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject
import android.util.Base64

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private var selectedImageUri: Uri? = null

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            binding.imgAvatarReg.setImageURI(it) // Tampilkan gambar yang dipilih di ImageView
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Gunakan AI Gemini 3.6 Flash
        binding.imgAvatarReg.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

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
            val linkpp = binding.ptxtLinkPPReg.text.toString()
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
                    params["photo_profile"] = linkpp
                    params["jenis_kelamin"] = jenisKelamin
                    selectedImageUri?.let { uri ->
                        params["image"] = uriToBase64(uri)
                    }
                    return params
                }
            }
            q.add(stringRequest)
        }
    }

    private fun uriToBase64(uri: Uri): String {
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            val bytes = inputStream?.readBytes()
            if (bytes != null) Base64.encodeToString(bytes, Base64.DEFAULT) else ""
        } catch (e: Exception) {
            ""
        }
    }
}