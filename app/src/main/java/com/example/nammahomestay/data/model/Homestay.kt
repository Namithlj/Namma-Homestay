package com.example.nammahomestay.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Homestay(
    val id: String = "",
    val title: String = "",
    val location: String = "",
    val price: String = "",
    val imageUrls: List<String> = emptyList(),
    val imageUrl: String = "", // Added for backward compatibility with old data
    val description: String = "",
    val ownerId: String = "",
    val guestLimit: String = "",
    val contactNo: String = "",
    val ownerName: String = "",
    val latitude: Double = 12.9716,
    val longitude: Double = 77.5946
)
