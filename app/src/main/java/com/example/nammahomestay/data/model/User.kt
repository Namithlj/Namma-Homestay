package com.example.nammahomestay.data.model

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val contactNo: String = "",
    val role: String = ""
)