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

        requireActivity().supportFragmentManager.setFragmentResultListener(
            "update_profil",
            viewLifecycleOwner
        ) { _, _ ->
            loadProfil()
        }

        loadProfil()

        binding.btnEditProfil.setOnClickListener {
            val editFragment = EditProfileFragment()

            val bundle = Bundle()
            bundle.putInt("user_id", userId)
            bundle.putString("nrp", binding.txtNrp.text.toString())
            bundle.putString("username", binding.txtNama.text.toString())
            bundle.putString("jurusan", binding.txtJurusan.text.toString())
            bundle.putString("jenis_kelamin", binding.txtJenisKelamin.text.toString())
            bundle.putString("email", binding.txtEmail.text.toString())
            bundle.putString("photo_profile", currentPhotoUrl)
            editFragment.arguments = bundle

            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, editFragment)
                .addToBackStack(null)
                .commit()
        }

        binding.btnLogout.setOnClickListener {
            val intent = Intent(requireContext(), LoginActivity::class.java)
            startActivity(intent)
            requireActivity().finish()
        }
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
                    binding.txtJurusan.text = data.optString("jurusan", "-").ifEmpty { "-" }
                    binding.txtJenisKelamin.text = data.optString("jenis_kelamin", "-").ifEmpty { "-" }
                    binding.txtEmail.text = data.getString("email")

                    val rawPhoto = data.optString("photo_profile", "")
                    currentPhotoUrl = if(rawPhoto.isNotEmpty() && rawPhoto != "null") rawPhoto else ""

                    val displayUrl = if(currentPhotoUrl.isNotEmpty() && !currentPhotoUrl.startsWith("http")) {
                        "$baseUrl/$currentPhotoUrl"
                    } else {
                        currentPhotoUrl
                    }

                    if(displayUrl.isNotEmpty()) {
                        Picasso.get()
                            .load(displayUrl)
                            .placeholder(R.drawable.baseline_person_24)
                            .error(R.drawable.baseline_person_24)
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