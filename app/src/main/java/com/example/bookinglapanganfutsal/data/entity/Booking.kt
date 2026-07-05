package com.example.bookinglapanganfutsal.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "booking",
    foreignKeys = [
        ForeignKey(
            entity = Lapangan::class,
            parentColumns = ["id"],
            childColumns = ["lapanganId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["lapanganId"])]
)
data class Booking(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val namaPemesan: String,
    val lapanganId: Int,
    val tanggal: String,
    val jamMulai: String,
    val jamSelesai: String,
    val status: String = STATUS_AKTIF
) {
    companion object {
        const val STATUS_AKTIF = "aktif"
        const val STATUS_BATAL = "batal"
    }
}
