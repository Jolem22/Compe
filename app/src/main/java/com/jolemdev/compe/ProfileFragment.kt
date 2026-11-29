package com.jolemdev.compe

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.jolemdev.compe.databinding.FragmentProfileBinding
import com.squareup.picasso.Picasso
import org.json.JSONObject

class ProfileFragment : Fragment() {
    private lateinit var binding: FragmentProfileBinding
    private var userId: Int = 1
    private var currentPhotoUrl:String = ""
    private val baseUrl="http://10.0.2.2/uas_nmp"

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding=FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        userId = requireActivity().intent.getIntExtra("USER_ID", 1)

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
        // Dipanggil saat halaman tampil, termasuk setelah kembali dari Edit Profile
        loadProfil()
    }

    private fun loadProfil() {
        val url = "$baseUrl/get_profil.php?id=$userId"
        val queue = Volley.newRequestQueue(requireContext())

        val stringRequest = StringRequest(
            Request.Method.GET, url,
            { response ->
                Log.d("apiresult", response)
                val jsonObj = JSONObject(response)
                if(jsonObj.getString("result") == "OK") {
                    val data = jsonObj.getJSONObject("data")
                    binding.txtNrp.text = data.getString("nrp")
                    binding.txtNama.text = data.getString("username")
                    val jurusan = data.getString("jurusan")
                    binding.txtJurusan.text = if (jurusan.isEmpty() || jurusan == "null") "-" else jurusan

                    val jenisKelamin = data.getString("jenis_kelamin")
                    binding.txtJenisKelamin.text = if (jenisKelamin.isEmpty() || jenisKelamin == "null") "-" else jenisKelamin

                    binding.txtEmail.text = data.getString("email")

                    val rawPhoto = data.getString("photo_profile")
                    currentPhotoUrl = if(rawPhoto.isNotEmpty() && rawPhoto != "null") rawPhoto else ""

                    val displayUrl = if(currentPhotoUrl.isNotEmpty() && !currentPhotoUrl.startsWith("http")) {
                        "$baseUrl/$currentPhotoUrl"
                    } else {
                        currentPhotoUrl
                    }

                    if(displayUrl.isNotEmpty()) {
                        Picasso.get()
                            .load(displayUrl)
                            .into(binding.imgAvatar)
                    } else {
                        binding.imgAvatar.setImageResource(R.drawable.baseline_person_24)
                    }
                } else {
                    Toast.makeText(requireContext(), jsonObj.getString("message"), Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                Log.e("apiresult", error.message.toString())
                Toast.makeText(requireContext(), "Gagal memuat profil", Toast.LENGTH_SHORT).show()
            }
        )

        queue.add(stringRequest)
    }


}
