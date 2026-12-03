package com.jolemdev.compe.fragment

import com.jolemdev.compe.activity.LoginActivity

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
import com.jolemdev.compe.adapter.OnRefreshListener
import com.jolemdev.compe.adapter.PanitiaAdapter
import com.jolemdev.compe.databinding.FragmentBookmarkBinding
import com.jolemdev.compe.model.Lomba
import com.jolemdev.compe.model.Panitia
import org.json.JSONObject

class BookmarkFragment : Fragment() {
    private lateinit var binding: FragmentBookmarkBinding
    private var userId: Int = 1

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentBookmarkBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        userId = requireActivity().intent.getIntExtra(LoginActivity.USER_ID, 1)

        binding.recViewBookmark.layoutManager = LinearLayoutManager(requireContext())

        loadBookmarkLomba()

        binding.tabLayoutBookmark.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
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
        if (binding.tabLayoutBookmark.selectedTabPosition == 0) {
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

                    binding.txtEmptyBookmark.visibility = View.GONE
                    binding.recViewBookmark.visibility = View.VISIBLE
                    binding.recViewBookmark.adapter = LombaAdapter(listLomba, userId, object : OnRefreshListener {
                        override fun onRefresh() {
                            loadBookmarkLomba()
                        }
                    })
                } else {
                    binding.recViewBookmark.adapter = LombaAdapter(arrayListOf(), userId, object : OnRefreshListener {
                        override fun onRefresh() {
                            // Tidak ada yang perlu dimuat ulang di sini
                        }
                    })
                    binding.recViewBookmark.visibility = View.GONE
                    binding.txtEmptyBookmark.text = "Belum ada lomba yang di-bookmark"
                    binding.txtEmptyBookmark.visibility = View.VISIBLE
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

                    binding.txtEmptyBookmark.visibility = View.GONE
                    binding.recViewBookmark.visibility = View.VISIBLE
                    binding.recViewBookmark.adapter = PanitiaAdapter(listPanitia, userId, object : OnRefreshListener {
                        override fun onRefresh() {
                            loadBookmarkPanitia()
                        }
                    })
                } else {
                    binding.recViewBookmark.adapter = PanitiaAdapter(arrayListOf(), userId, object : OnRefreshListener {
                        override fun onRefresh() {
                            // Tidak ada yang perlu dimuat ulang di sini
                        }
                    })
                    binding.recViewBookmark.visibility = View.GONE
                    binding.txtEmptyBookmark.text = "Belum ada kepanitiaan yang di-bookmark"
                    binding.txtEmptyBookmark.visibility = View.VISIBLE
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

