package com.jolemdev.compe.model

import java.io.Serializable

data class Panitia(
    val id: Int,
    val nama_acara: String,
    val deskripsi: String,
    val deadline: String,
    val tanggal_acara: String,
    val lokasi: String,
    val kontak_telp: String,
    val link_pendaftaran: String,
    val image_url: String
) : Serializable


