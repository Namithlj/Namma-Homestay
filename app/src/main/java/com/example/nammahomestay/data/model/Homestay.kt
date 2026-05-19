package com.example.nammahomestay.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Homestay(
    val id: String = "",
    val title: String = "",
    val location: String = "",
    val price: String = "",
    @SerialName("imageurls")
    val imageUrls: List<String> = emptyList(),
    @SerialName("imageurls_old")
    val imageUrl: String = "", // Added for backward compatibility with old data
    val description: String = "",
    @SerialName("ownerid")
    val ownerId: String = "",
    @SerialName("guestlimit")
    val guestLimit: String = "",
    @SerialName("contactno")
    val contactNo: String = "",
    @SerialName("ownername")
    val ownerName: String = "",
    val latitude: Double = 12.9716,
    val longitude: Double = 77.5946
)
