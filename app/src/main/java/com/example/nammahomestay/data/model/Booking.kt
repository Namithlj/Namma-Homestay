package com.example.nammahomestay.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Booking(
    val id: String = "",
    @SerialName("homeid")
    val homeId: String = "",
    @SerialName("userid")
    val userId: String = "",
    val username: String = "",
    @SerialName("bookingdate")
    val bookingDate: String = ""
)
