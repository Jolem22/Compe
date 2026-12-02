package com.jolemdev.compe.fragment

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.tabs.TabLayout
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.jolemdev.compe.adapter.LombaAdapter
import com.jolemdev.compe.adapter.PanitiaAdapter
import com.jolemdev.compe.databinding.FragmentScheduleBinding
import com.jolemdev.compe.model.Lomba
import com.jolemdev.compe.model.Panitia
import org.json.JSONObject

class ScheduleFragment : Fragment() {
    private lateinit var binding: FragmentScheduleBinding
    private var userId: Int = 1

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentScheduleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sharedPref = requireActivity().getSharedPreferences("USER_SESSION", Context.MODE_PRIVATE)
        userId = requireActivity().intent.getIntExtra("USER_ID", 1)

        binding.recViewSchedule.layoutManager = LinearLayoutManager(requireContext())

        loadBookmarkLomba()

        binding.tabLayoutSchedule.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> loadBookmarkLomba()
                    1 -> loadBookmarkPanitia()
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    override fun onResume() {
        super.onResume()
        if (binding.tabLayoutSchedule.selectedTabPosition == 0) {
            loadBookmarkLomba()
        } else {
            loadBookmarkPanitia()
        }
    }

    private fun loadBookmarkLomba() {
        val q = Volley.newRequestQueue(requireContext())
        val url = "http://10.0.2.2/uas_nmp/get_bookmark_lomba.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener { response ->
                Log.d("apiresult", response)
                val obj = JSONObject(response)
                if (obj.getString("result") == "SUCCESS") {
                    val sType = object : TypeToken<ArrayList<Lomba>>() {}.type
                    val listLomba: ArrayList<Lomba> =
                        Gson().fromJson(obj.getJSONArray("data").toString(), sType)

                    binding.txtEmptySchedule.visibility = View.GONE
                    binding.recViewSchedule.visibility = View.VISIBLE
                    binding.recViewSchedule.adapter = LombaAdapter(listLomba, userId) {
                        loadBookmarkLomba()
                    }
                } else {
                    binding.recViewSchedule.adapter = LombaAdapter(arrayListOf(), userId)
                    binding.recViewSchedule.visibility = View.GONE
                    binding.txtEmptySchedule.text = "Belum ada lomba yang di-bookmark"
                    binding.txtEmptySchedule.visibility = View.VISIBLE
                }
            },
            Response.ErrorListener { error ->
                Log.e("apiresult", error.message.toString())
                Toast.makeText(requireContext(), "Gagal memuat bookmark lomba", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["user_id"] = userId.toString()
                return params
            }
        }
        q.add(stringRequest)
    }

    private fun loadBookmarkPanitia() {
        val q = Volley.newRequestQueue(requireContext())
        val url = "http://10.0.2.2/uas_nmp/get_bookmark_panitia.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener { response ->
                Log.d("apiresult", response)
                val obj = JSONObject(response)
                if (obj.getString("result") == "SUCCESS") {
                    val sType = object : TypeToken<ArrayList<Panitia>>() {}.type
                    val listPanitia: ArrayList<Panitia> =
                        Gson().fromJson(obj.getJSONArray("data").toString(), sType)

                    binding.txtEmptySchedule.visibility = View.GONE
                    binding.recViewSchedule.visibility = View.VISIBLE
                    binding.recViewSchedule.adapter = PanitiaAdapter(listPanitia, userId) {
                        loadBookmarkPanitia()
                    }
                } else {
                    binding.recViewSchedule.adapter = PanitiaAdapter(arrayListOf(), userId)
                    binding.recViewSchedule.visibility = View.GONE
                    binding.txtEmptySchedule.text = "Belum ada kepanitiaan yang di-bookmark"
                    binding.txtEmptySchedule.visibility = View.VISIBLE
                }
            },
            Response.ErrorListener { error ->
                Log.e("apiresult", error.message.toString())
                Toast.makeText(requireContext(), "Gagal memuat bookmark panitia", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["user_id"] = userId.toString()
                return params
            }
        }
        q.add(stringRequest)
    }

}