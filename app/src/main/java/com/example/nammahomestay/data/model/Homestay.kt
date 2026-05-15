package com.example.nammahomestay.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Homestay(
    val id: String = "",
    val title: String = "",
    val location: String = "",
    val price: String = "",
    val imageUrl: String = "",
    val description: String = "",
    val ownerId: String = "",
    val guestLimit: String = "",
    val latitude: Double = 12.9716, // Default to Bangalore
    val longitude: Double = 77.5946
)