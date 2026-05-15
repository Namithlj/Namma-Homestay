package com.example.nammahomestay.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Booking(
    val id: String = "",
    val homeId: String = "",
    val userId: String = "",
    val username: String = "",
    val bookingDate: String = ""
)