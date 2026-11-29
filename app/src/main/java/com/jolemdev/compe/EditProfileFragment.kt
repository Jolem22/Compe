package com.jolemdev.compe

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.jolemdev.compe.databinding.FragmentEditProfileBinding
import com.squareup.picasso.Picasso
import org.json.JSONObject

class EditProfileFragment : Fragment() {
    private lateinit var binding: FragmentEditProfileBinding
    private var userId: Int = 1
    private val baseUrl = "http://10.0.2.2/uas_nmp"

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentEditProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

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
            requireContext(),
            android.R.layout.simple_spinner_item,
            daftarJurusan
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spnEditJurusan.adapter = adapter

        arguments?.let { args ->
            userId = args.getInt("user_id", 1)
            binding.txtEditNrp.setText(args.getString("nrp", ""))
            binding.txtEditNama.setText(args.getString("username", ""))
            binding.txtEditEmail.setText(args.getString("email", ""))

            val photoUrl = args.getString("photo_profile", "")
            binding.txtEditPhotoProfile.setText(photoUrl)
            if(photoUrl.isNotEmpty()) {
                val fullUrl = if (!photoUrl.startsWith("http")) "$baseUrl/$photoUrl" else photoUrl
                Picasso.get()
                    .load(fullUrl)
                    .placeholder(R.drawable.baseline_person_24)
                    .error(R.drawable.baseline_person_24)
                    .into(binding.imgEditAvatar)
            }

            val jurusanSaatIni = args.getString("jurusan", "")
            val pos = daftarJurusan.indexOf(jurusanSaatIni)
            if(pos >= 0) {
                binding.spnEditJurusan.setSelection(pos)
            }

            val jk = args.getString("jenis_kelamin", "")
            if(jk == "Laki-laki") {
                binding.rbLakiLaki.isChecked = true
            } else if(jk == "Perempuan") {
                binding.rbPerempuan.isChecked = true
            }
        }

        binding.btnSimpan.setOnClickListener {
            updateProfil()
        }

        binding.btnBatal.setOnClickListener {
            parentFragmentManager.popBackStack()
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
            Toast.makeText(requireContext(), "NRP, Username, dan Email tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return
        }

        if(jenisKelamin.isEmpty()) {
            Toast.makeText(requireContext(), "Pilih jenis kelamin terlebih dahulu", Toast.LENGTH_SHORT).show()
            return
        }

        val url = "$baseUrl/update_profil.php"
        val queue = Volley.newRequestQueue(requireContext())

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                Log.d("apiresult", response)
                val jsonObj = JSONObject(response)
                Toast.makeText(requireContext(), jsonObj.getString("message"), Toast.LENGTH_SHORT).show()
                if (jsonObj.getString("result") == "OK") {
                    parentFragmentManager.setFragmentResult("update_profil", Bundle())
                    parentFragmentManager.popBackStack()
                }
            },
            { error ->
                Log.e("apiresult", error.message.toString())
                Toast.makeText(requireContext(), "Gagal menyimpan: ${error.message}", Toast.LENGTH_SHORT).show()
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