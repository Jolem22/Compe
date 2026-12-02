package com.jolemdev.compe.model

import java.io.Serializable

data class Lomba(
    val id: Int,
    val judul: String,
    val tingkat: String,
    val deskripsi: String,
    val is_berkelompok: Int,
    val deadline: String,
    val link_sumber: String,
    val link_pendaftaran: String,
    val kontak_telp: String,
    val kontak_email: String,
    val image_url: String
) : Serializable


