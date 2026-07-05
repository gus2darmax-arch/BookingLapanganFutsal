package com.example.bookinglapanganfutsal.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lapangan")
data class Lapangan(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val namaLapangan: String,
    val hargaPerJam: Int = 0,
    val keterangan: String = ""
)
