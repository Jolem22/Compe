package com.jolemdev.compe

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.jolemdev.compe.databinding.FragmentEditProfileBinding
import org.json.JSONObject

private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

class EditProfileFragment : Fragment() {
    private lateinit var binding: FragmentEditProfileBinding
    private var userId: Int = 1
    private val baseUrl = "http://10.0.2.2/uas_nmp"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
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
            binding.txtEditNama.setText(args.getString("nama", ""))
            binding.txtEditEmail.setText(args.getString("email", ""))

            val jurusanSaatIni = args.getString("jurusan", "")
            val pos = daftarJurusan.indexOf(jurusanSaatIni)
            if (pos >= 0) {
                binding.spnEditJurusan.setSelection(pos)
            }

            val jk = args.getString("jenis_kelamin", "")
            if (jk == "Laki-laki") {
                binding.rbLakiLaki.isChecked = true
            } else if (jk == "Perempuan") {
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

    }


    companion object {
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            EditProfileFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}