package com.jolemdev.compe.fragment

import com.jolemdev.compe.R
import com.jolemdev.compe.activity.DaftarEventActivity
import com.jolemdev.compe.activity.EditProfileActivity
import com.jolemdev.compe.activity.LoginActivity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.jolemdev.compe.databinding.FragmentProfileBinding
import com.squareup.picasso.Picasso
import org.json.JSONObject

class ProfileFragment : Fragment() {
    private lateinit var binding: FragmentProfileBinding
    private var userId: Int = 1
    private var currentPhotoUrl: String = ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        userId = requireActivity().intent.getIntExtra("USER_ID", 1)

        // Menuju halaman Daftar Event (edit / hapus lomba dan panitia milik sendiri)
        binding.btnDaftarEvent.setOnClickListener {
            val intent = Intent(requireContext(), DaftarEventActivity::class.java)
            intent.putExtra("USER_ID", userId)
            startActivity(intent)
        }

        binding.btnEditProfil.setOnClickListener {
            val intent = Intent(requireContext(), EditProfileActivity::class.java)
            intent.putExtra("user_id", userId)
            intent.putExtra("nrp", binding.txtNrp.text.toString())
            intent.putExtra("username", binding.txtNama.text.toString())
            intent.putExtra("jurusan", binding.txtJurusan.text.toString())
            intent.putExtra("jenis_kelamin", binding.txtJenisKelamin.text.toString())
            intent.putExtra("email", binding.txtEmail.text.toString())
            intent.putExtra("photo_profile", currentPhotoUrl)
            startActivity(intent)
        }

        binding.btnLogout.setOnClickListener {
            val intent = Intent(requireContext(), LoginActivity::class.java)
            startActivity(intent)
            requireActivity().finish()
        }
    }

    override fun onResume() {
        super.onResume()
        loadProfil()
    }

    private fun loadProfil() {
        val q = Volley.newRequestQueue(requireContext())
        val url = "http://10.0.2.2/uas_nmp/get_profil.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> {
                Log.d("apiresult", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "OK" || obj.getString("result") == "SUCCESS") {
                    val data = obj.getJSONObject("data")
                    binding.txtNrp.text = data.getString("nrp")
                    binding.txtNama.text = data.getString("username")

                    val jurusan = data.getString("jurusan")
                    binding.txtJurusan.text = if (jurusan == "" || jurusan == "null") "-" else jurusan

                    val jenisKelamin = data.getString("jenis_kelamin")
                    binding.txtJenisKelamin.text = if (jenisKelamin == "" || jenisKelamin == "null") "-" else jenisKelamin

                    binding.txtEmail.text = data.getString("email")

                    currentPhotoUrl = data.getString("photo_profile")
                    if (currentPhotoUrl != "") {
                        Picasso.get().load(currentPhotoUrl).into(binding.imgAvatar)
                    } else {
                        binding.imgAvatar.setImageResource(R.drawable.baseline_person_24)
                    }
                } else {
                    Toast.makeText(requireContext(), obj.getString("message"), Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener {
                Log.e("apiresult", it.message.toString())
                Toast.makeText(requireContext(), "Gagal memuat profil", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["id"] = userId.toString()
                return params
            }
        }
        q.add(stringRequest)
    }
}


