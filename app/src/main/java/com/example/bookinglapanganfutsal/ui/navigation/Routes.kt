package com.example.bookinglapanganfutsal.ui.navigation

object Routes {
    const val HOME = "home"
    const val ADD_BOOKING = "add_booking"
    const val HISTORY = "history"
    const val PROFILE = "profile"
    const val BOOKING_DETAIL = "booking_detail/{bookingId}"
    const val BOOKING_EDIT = "booking_edit/{bookingId}"
    const val LAPANGAN_DETAIL = "lapangan_detail/{lapanganId}"

    fun bookingDetail(bookingId: Int) = "booking_detail/$bookingId"
    fun bookingEdit(bookingId: Int) = "booking_edit/$bookingId"
    fun lapanganDetail(lapanganId: Int) = "lapangan_detail/$lapanganId"

    val bottomNavRoutes = setOf(HOME, ADD_BOOKING, HISTORY, PROFILE)
}
